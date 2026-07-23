package neqsim.process.util.utilitydesign;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.CoolingWaterSystem;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.pump.Pump;
import neqsim.process.equipment.util.UtilityAirSystem;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.processmodel.ProcessModel;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Screening-level utility-system designer for oil &amp; gas process flowsheets.
 *
 * <p>
 * This class is an <b>aggregator</b>: it harvests the heating, cooling, shaft-power and instrument-air demands directly
 * from a fully-run {@link ProcessSystem} (or every area of a {@link ProcessModel}) and sizes the supporting utility
 * systems by reusing the existing NeqSim building blocks ({@link CoolingWaterSystem} and {@link UtilityAirSystem}). It
 * then selects steam levels for the heating duties, splits the cooling duties between cooling water and air coolers,
 * estimates fuel-gas demand for fired/steam duty and turbine drivers, and rolls up the resulting electrical load, fuel
 * demand, CO<sub>2</sub> emissions and operating cost.
 * </p>
 *
 * <p>
 * The designer does <b>not</b> introduce any new process equipment classes. It is a read-only analysis layer intended
 * for early-stage utility screening and as the deterministic core that an agentic optimisation loop can drive.
 * </p>
 *
 * <p>
 * Typical usage:
 * </p>
 *
 * <pre>
 * UtilitySystemDesigner designer = UtilitySystemDesigner.fromProcessSystem(process);
 * designer.setAnnualOperatingHours(8000.0);
 * designer.setElectricityCostPerKWh(0.08);
 * designer.design();
 * String json = designer.toJson();
 * </pre>
 *
 * @author NeqSim
 * @version 1.0
 */
public class UtilitySystemDesigner implements Serializable {

    /**
     * Serialization version identifier.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Schema version for the emitted JSON / results map.
     */
    public static final String SCHEMA_VERSION = "1.0";

    /**
     * Logger instance.
     */
    private static final Logger logger = LogManager.getLogger(UtilitySystemDesigner.class);

    // ==========================================================================
    // Design basis (configurable)
    // ==========================================================================
    /**
     * Minimum approach temperature for utility matching [°C].
     */
    private double minimumApproachTempC = 10.0;

    /**
     * Cooling-water supply temperature [°C].
     */
    private double coolingWaterSupplyTempC = 25.0;

    /**
     * Cooling-water return temperature [°C].
     */
    private double coolingWaterReturnTempC = 35.0;

    /**
     * Cooling-water approach to the process cold-end [°C].
     */
    private double coolingWaterApproachC = 5.0;

    /**
     * Process cold-end outlet temperature below which a cooler must use cooling water rather than an air cooler [°C].
     */
    private double coolingWaterCutoverTempC = 45.0;

    /**
     * Air-cooler fan power as a fraction of rejected duty [-].
     */
    private double airCoolerFanFraction = 0.015;

    /**
     * Available steam levels, ordered from hottest to coldest.
     */
    private final List<SteamLevel> steamLevels = new ArrayList<SteamLevel>();

    /**
     * Boiler thermal efficiency for raising steam [-].
     */
    private double boilerEfficiency = 0.85;

    /**
     * Fired-heater thermal efficiency for direct-fired duty [-].
     */
    private double firedHeaterEfficiency = 0.82;

    /**
     * Turbine driver thermal efficiency for fuel-gas-driven shaft power [-].
     */
    private double driverThermalEfficiency = 0.35;

    /**
     * Whether rotating-equipment drivers are electrically powered (true) or fuel-gas turbines.
     */
    private boolean electrifyDrivers = false;

    /**
     * Fuel-gas lower heating value [MJ/kg].
     */
    private double fuelLowHeatingValueMJperKg = 47.0;

    /**
     * Instrument-air demand per actuator (control valve) [Nm³/hr].
     */
    private double airDemandPerActuatorNm3h = 0.3;

    /**
     * Base instrument-air demand independent of actuator count [Nm³/hr].
     */
    private double baseInstrumentAirNm3h = 50.0;

    /**
     * Annual operating hours [hr/yr].
     */
    private double annualOperatingHours = 8000.0;

    /**
     * Electricity cost [$/kWh].
     */
    private double electricityCostPerKWh = 0.10;

    /**
     * Fuel-gas cost [$/kg].
     */
    private double fuelGasCostPerKg = 0.25;

    /**
     * CO<sub>2</sub> emission factor for fuel gas [kg CO2 / kg fuel].
     */
    private double co2FuelFactorKgPerKg = 2.75;

    /**
     * CO<sub>2</sub> emission factor for imported electricity [kg CO2 / kWh].
     */
    private double co2GridFactorKgPerKWh = 0.0;

    /**
     * Carbon tax [$/tonne CO2].
     */
    private double carbonTaxPerTonne = 0.0;

    // ==========================================================================
    // Harvested demand
    // ==========================================================================
    /**
     * Harvested heating demands.
     */
    private final List<HeatingDemand> heatingDemands = new ArrayList<HeatingDemand>();

    /**
     * Harvested cooling demands.
     */
    private final List<CoolingDemand> coolingDemands = new ArrayList<CoolingDemand>();

    /**
     * Harvested rotating-equipment shaft loads.
     */
    private final List<ShaftLoad> shaftLoads = new ArrayList<ShaftLoad>();

    /**
     * Number of actuated valves contributing to instrument-air demand.
     */
    private int actuatorCount = 0;

    // ==========================================================================
    // Results (populated by design())
    // ==========================================================================
    /**
     * Whether {@link #design()} has been run.
     */
    private boolean designed = false;

    /**
     * Cooling-water sub-system (reused NeqSim component).
     */
    private transient CoolingWaterSystem coolingWaterSystem;

    /**
     * Instrument-air sub-system (reused NeqSim component).
     */
    private transient UtilityAirSystem instrumentAirSystem;

    private double totalHeatingDutyKW = 0.0;

    private double totalCoolingDutyKW = 0.0;

    private double totalShaftPowerKW = 0.0;

    private double coolingWaterDutyKW = 0.0;

    private double airCoolerDutyKW = 0.0;

    private double firedHeatingDutyKW = 0.0;

    private double coolingWaterFlowM3h = 0.0;

    private double coolingWaterPumpPowerKW = 0.0;

    private double airCoolerFanPowerKW = 0.0;

    private double instrumentAirDemandNm3h = 0.0;

    private double instrumentAirCompressorKW = 0.0;

    private double fuelThermalDemandKW = 0.0;

    private double fuelMassDemandKgh = 0.0;

    private double totalElectricalLoadKW = 0.0;

    private double fuelCo2TonnePerYear = 0.0;

    private double electricityCo2TonnePerYear = 0.0;

    private double totalCo2TonnePerYear = 0.0;

    private double fuelOpex = 0.0;

    private double electricityOpex = 0.0;

    private double carbonTaxOpex = 0.0;

    private double totalOpex = 0.0;

    /**
     * Creates a designer with default offshore design-basis values and three default steam levels (HP, MP, LP).
     */
    public UtilitySystemDesigner() {
        steamLevels.add(new SteamLevel("HP", 41.0, 252.0));
        steamLevels.add(new SteamLevel("MP", 11.0, 184.0));
        steamLevels.add(new SteamLevel("LP", 4.5, 148.0));
    }

    public static UtilitySystemDesigner fromProcessSystem(ProcessSystem process) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static UtilitySystemDesigner fromProcessModel(ProcessModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Harvests heating, cooling, shaft-power and actuator demands from one process system.
     *
     * @param process the process system to walk; must not be {@code null}
     * @param area the area label to tag harvested demands with (may be {@code null})
     */
    private void harvest(ProcessSystem process, String area) {
        for (ProcessEquipmentInterface unit : process.getUnitOperations()) {
            if (unit instanceof Heater) {
                Heater heater = (Heater) unit;
                double dutyKW = heater.getDuty("kW");
                if (Math.abs(dutyKW) < 1.0e-6) {
                    continue;
                }
                double outletTempC = Double.NaN;
                if (heater.getOutletStream() != null) {
                    outletTempC = heater.getOutletStream().getTemperature("C");
                }
                boolean cooling = (unit instanceof Cooler) || dutyKW < 0.0;
                if (cooling) {
                    coolingDemands.add(new CoolingDemand(unit.getName(), area, Math.abs(dutyKW), outletTempC));
                } else {
                    heatingDemands.add(new HeatingDemand(unit.getName(), area, dutyKW, outletTempC));
                }
            } else if (unit instanceof Compressor) {
                double powerKW = ((Compressor) unit).getPower("kW");
                if (powerKW > 1.0e-6) {
                    shaftLoads.add(new ShaftLoad(unit.getName(), area, powerKW, "compressor"));
                }
            } else if (unit instanceof Pump) {
                double powerKW = ((Pump) unit).getPower("kW");
                if (powerKW > 1.0e-6) {
                    shaftLoads.add(new ShaftLoad(unit.getName(), area, powerKW, "pump"));
                }
            } else if (unit instanceof ThrottlingValve) {
                actuatorCount++;
            }
        }
    }

    public UtilitySystemDesigner design() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Allocates each heating demand to the lowest viable steam level, or to direct-fired duty when no steam level is hot
     * enough.
     */
    private void designHeating() {
        for (SteamLevel level : steamLevels) {
            level.allocatedDutyKW = 0.0;
        }
        totalHeatingDutyKW = 0.0;
        firedHeatingDutyKW = 0.0;
        for (HeatingDemand demand : heatingDemands) {
            totalHeatingDutyKW += demand.dutyKW;
            SteamLevel selected = selectSteamLevel(demand.outletTempC);
            if (selected != null) {
                selected.allocatedDutyKW += demand.dutyKW;
                demand.assignedUtility = selected.name + " steam";
            } else {
                firedHeatingDutyKW += demand.dutyKW;
                demand.assignedUtility = "fired heater";
            }
        }
    }

    /**
     * Selects the coldest steam level whose saturation temperature exceeds the demand outlet temperature by at least the
     * minimum approach.
     *
     * @param outletTempC the process heating outlet temperature [°C]
     * @return the selected steam level, or {@code null} if none is hot enough
     */
    private SteamLevel selectSteamLevel(double outletTempC) {
        double requiredTempC = Double.isNaN(outletTempC) ? Double.MAX_VALUE : outletTempC;
        SteamLevel best = null;
        for (SteamLevel level : steamLevels) {
            if (level.saturationTempC >= requiredTempC + minimumApproachTempC) {
                if (best == null || level.saturationTempC < best.saturationTempC) {
                    best = level;
                }
            }
        }
        return best;
    }

    /**
     * Splits cooling demands between cooling water and air coolers, then sizes the cooling-water system by reusing
     * {@link CoolingWaterSystem}.
     */
    private void designCooling() {
        totalCoolingDutyKW = 0.0;
        coolingWaterDutyKW = 0.0;
        airCoolerDutyKW = 0.0;
        coolingWaterSystem = new CoolingWaterSystem();
        coolingWaterSystem.setCoolingWaterSupplyTemperature(coolingWaterSupplyTempC);
        coolingWaterSystem.setCoolingWaterReturnTemperature(coolingWaterReturnTempC);
        coolingWaterSystem.setElectricityCost(electricityCostPerKWh);
        coolingWaterSystem.setAnnualOperatingHours(annualOperatingHours);
        int cwCount = 0;
        for (CoolingDemand demand : coolingDemands) {
            totalCoolingDutyKW += demand.dutyKW;
            boolean useCoolingWater = Double.isNaN(demand.outletTempC) || demand.outletTempC < coolingWaterCutoverTempC;
            if (useCoolingWater) {
                coolingWaterDutyKW += demand.dutyKW;
                demand.assignedUtility = "cooling water";
                double outletForCw = Double.isNaN(demand.outletTempC) ? coolingWaterReturnTempC + coolingWaterApproachC : demand.outletTempC;
                coolingWaterSystem.addCoolingRequirement(demand.name, demand.dutyKW, outletForCw, coolingWaterApproachC);
                cwCount++;
            } else {
                airCoolerDutyKW += demand.dutyKW;
                demand.assignedUtility = "air cooler";
            }
        }
        if (cwCount > 0) {
            coolingWaterSystem.calculate();
            coolingWaterFlowM3h = coolingWaterSystem.getTotalCWFlowRate();
            coolingWaterPumpPowerKW = coolingWaterSystem.getTotalElectricalPower();
        } else {
            coolingWaterFlowM3h = 0.0;
            coolingWaterPumpPowerKW = 0.0;
        }
        airCoolerFanPowerKW = airCoolerDutyKW * airCoolerFanFraction;
    }

    /**
     * Sizes the instrument-air system from the actuator count and base demand, reusing {@link UtilityAirSystem}.
     */
    private void designInstrumentAir() {
        instrumentAirDemandNm3h = baseInstrumentAirNm3h + actuatorCount * airDemandPerActuatorNm3h;
        if (instrumentAirDemandNm3h > 1.0e-6) {
            instrumentAirSystem = new UtilityAirSystem("Instrument Air", instrumentAirDemandNm3h);
            instrumentAirSystem.run(UUID.randomUUID());
            instrumentAirCompressorKW = instrumentAirSystem.getCompressorPowerKW();
        } else {
            instrumentAirCompressorKW = 0.0;
        }
    }

    /**
     * Sums harvested rotating-equipment shaft power.
     */
    private void designShaftPower() {
        totalShaftPowerKW = 0.0;
        for (ShaftLoad load : shaftLoads) {
            totalShaftPowerKW += load.powerKW;
        }
    }

    /**
     * Computes fuel-gas demand (steam raising, direct-fired duty and turbine drivers), the total electrical load,
     * CO<sub>2</sub> emissions and operating cost.
     */
    private void designFuelAndEmissions() {
        double steamThermalKW = totalSteamDutyKW() / boilerEfficiency;
        double firedThermalKW = firedHeatingDutyKW / firedHeaterEfficiency;
        double driverThermalKW = electrifyDrivers ? 0.0 : totalShaftPowerKW / driverThermalEfficiency;
        fuelThermalDemandKW = steamThermalKW + firedThermalKW + driverThermalKW;
        double lowHeatingValueKJperKg = fuelLowHeatingValueMJperKg * 1000.0;
        fuelMassDemandKgh = lowHeatingValueKJperKg > 0.0 ? fuelThermalDemandKW * 3600.0 / lowHeatingValueKJperKg : 0.0;
        double electricDriverKW = electrifyDrivers ? totalShaftPowerKW : 0.0;
        totalElectricalLoadKW = coolingWaterPumpPowerKW + airCoolerFanPowerKW + instrumentAirCompressorKW + electricDriverKW;
        double fuelKgPerYear = fuelMassDemandKgh * annualOperatingHours;
        fuelCo2TonnePerYear = fuelKgPerYear * co2FuelFactorKgPerKg / 1000.0;
        double electricityKWhPerYear = totalElectricalLoadKW * annualOperatingHours;
        electricityCo2TonnePerYear = electricityKWhPerYear * co2GridFactorKgPerKWh / 1000.0;
        totalCo2TonnePerYear = fuelCo2TonnePerYear + electricityCo2TonnePerYear;
        fuelOpex = fuelKgPerYear * fuelGasCostPerKg;
        electricityOpex = electricityKWhPerYear * electricityCostPerKWh;
        carbonTaxOpex = totalCo2TonnePerYear * carbonTaxPerTonne;
        totalOpex = fuelOpex + electricityOpex + carbonTaxOpex;
    }

    /**
     * Total duty allocated to steam across all levels [kW].
     *
     * @return the total steam duty [kW]
     */
    private double totalSteamDutyKW() {
        double sum = 0.0;
        for (SteamLevel level : steamLevels) {
            sum += level.allocatedDutyKW;
        }
        return sum;
    }

    public List<String> validate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toResultsMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // Design-basis setters
    // ==========================================================================
    public void setMinimumApproachTempC(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoolingWaterSupplyTempC(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoolingWaterReturnTempC(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoolingWaterCutoverTempC(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setElectrifyDrivers(boolean value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBoilerEfficiency(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFuelLowHeatingValueMJperKg(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAnnualOperatingHours(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setElectricityCostPerKWh(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFuelGasCostPerKg(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCo2GridFactorKgPerKWh(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCarbonTaxPerTonne(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSteamLevels(List<SteamLevel> levels) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // Result getters
    // ==========================================================================
    public double getTotalHeatingDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCoolingDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalShaftPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoolingWaterDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAirCoolerDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoolingWaterFlowM3h() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInstrumentAirDemandNm3h() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInstrumentAirCompressorKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelThermalDemandKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelMassDemandKgh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalElectricalLoadKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCo2TonnePerYear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalOpex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CoolingWaterSystem getCoolingWaterSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UtilityAirSystem getInstrumentAirSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getActuatorCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // Nested data classes
    // ==========================================================================
    /**
     * A steam level available to satisfy process heating duty.
     */
    public static class SteamLevel implements Serializable {

        private static final long serialVersionUID = 1000L;

        /**
         * Level name (e.g. HP, MP, LP).
         */
        private final String name;

        /**
         * Saturation pressure [bara].
         */
        private final double pressureBara;

        /**
         * Saturation temperature [°C].
         */
        private final double saturationTempC;

        /**
         * Heating duty allocated to this level [kW].
         */
        private double allocatedDutyKW = 0.0;

        /**
         * Creates a steam level.
         *
         * @param name the level name (e.g. HP, MP, LP)
         * @param pressureBara the saturation pressure [bara]
         * @param saturationTempC the saturation temperature [°C]
         */
        public SteamLevel(String name, double pressureBara, double saturationTempC) {
            this.name = name;
            this.pressureBara = pressureBara;
            this.saturationTempC = saturationTempC;
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPressureBara() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSaturationTempC() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAllocatedDutyKW() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * A harvested process heating demand.
     */
    private static class HeatingDemand implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String name;

        private final String area;

        private final double dutyKW;

        private final double outletTempC;

        private String assignedUtility = "unassigned";

        HeatingDemand(String name, String area, double dutyKW, double outletTempC) {
            this.name = name;
            this.area = area;
            this.dutyKW = dutyKW;
            this.outletTempC = outletTempC;
        }
    }

    /**
     * A harvested process cooling demand.
     */
    private static class CoolingDemand implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String name;

        private final String area;

        private final double dutyKW;

        private final double outletTempC;

        private String assignedUtility = "unassigned";

        CoolingDemand(String name, String area, double dutyKW, double outletTempC) {
            this.name = name;
            this.area = area;
            this.dutyKW = dutyKW;
            this.outletTempC = outletTempC;
        }
    }

    /**
     * A harvested rotating-equipment shaft load.
     */
    private static class ShaftLoad implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String name;

        private final String area;

        private final double powerKW;

        private final String type;

        ShaftLoad(String name, String area, double powerKW, String type) {
            this.name = name;
            this.area = area;
            this.powerKW = powerKW;
            this.type = type;
        }
    }
}
