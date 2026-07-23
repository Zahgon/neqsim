package neqsim.process.mechanicaldesign;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Aggregates thermal utility requirements across a process system.
 *
 * <p>
 * Extends the power-focused utility summary with cooling water, steam, fuel gas, and other thermal utility demands.
 * Each cooling or heating duty is mapped to a utility type with flow rate estimation.
 * </p>
 *
 * <p>
 * Supported utility types:
 * </p>
 * <ul>
 * <li><b>Cooling water:</b> estimated flow from duty, supply/return temperatures</li>
 * <li><b>Steam:</b> LP/MP/HP steam consumption from heating duties</li>
 * <li><b>Fuel gas:</b> estimated from fired heater duties</li>
 * <li><b>Instrument air:</b> estimate from equipment count</li>
 * </ul>
 *
 * <p>
 * Usage:
 * </p>
 *
 * <pre>
 * ThermalUtilitySummary util = new ThermalUtilitySummary(process);
 * util.calcUtilities();
 * double cwFlow = util.getCoolingWaterFlowM3hr();
 * String json = util.toJson();
 * </pre>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ThermalUtilitySummary implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * The process system to analyse.
     */
    private ProcessSystem processSystem;

    /**
     * Cooling water supply temperature in Celsius.
     */
    private double cwSupplyTempC = 20.0;

    /**
     * Cooling water return temperature in Celsius.
     */
    private double cwReturnTempC = 35.0;

    /**
     * Cooling water specific heat in kJ/(kg*K).
     */
    private static final double CW_CP = 4.18;

    /**
     * Cooling water density in kg/m3.
     */
    private static final double CW_DENSITY = 1000.0;

    /**
     * Steam latent heat for LP steam in kJ/kg.
     */
    private static final double LP_STEAM_LATENT_HEAT = 2258.0;

    /**
     * Steam latent heat for MP steam in kJ/kg.
     */
    private static final double MP_STEAM_LATENT_HEAT = 2015.0;

    /**
     * Steam latent heat for HP steam in kJ/kg.
     */
    private static final double HP_STEAM_LATENT_HEAT = 1890.0;

    /**
     * LP steam temperature threshold in Celsius.
     */
    private static final double LP_STEAM_THRESHOLD = 160.0;

    /**
     * HP steam temperature threshold in Celsius.
     */
    private static final double HP_STEAM_THRESHOLD = 260.0;

    // Calculated values
    private double totalCoolingDutyKW = 0.0;

    private double totalHeatingDutyKW = 0.0;

    private double coolingWaterFlowM3hr = 0.0;

    private double lpSteamFlowKghr = 0.0;

    private double mpSteamFlowKghr = 0.0;

    private double hpSteamFlowKghr = 0.0;

    private double instrumentAirNm3hr = 0.0;

    private int equipmentCount = 0;

    private List<UtilityConsumer> consumers = new ArrayList<UtilityConsumer>();

    /**
     * Creates a ThermalUtilitySummary for the given process system.
     *
     * @param processSystem the process system to analyse
     */
    public ThermalUtilitySummary(ProcessSystem processSystem) {
        this.processSystem = processSystem;
    }

    public void setCwSupplyTempC(double tempC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCwReturnTempC(double tempC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcUtilities() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates cooling water flow for a given duty.
     *
     * @param dutyKW cooling duty in kW
     * @return cooling water flow in m3/hr
     */
    private double calcCoolingWaterFlow(double dutyKW) {
        double deltaT = cwReturnTempC - cwSupplyTempC;
        if (deltaT <= 0) {
            deltaT = 15.0;
        }
        double massFlowKgS = dutyKW / (CW_CP * deltaT);
        return massFlowKgS * 3600.0 / CW_DENSITY;
    }

    /**
     * Classifies a heating duty as LP/MP/HP steam based on required temperature.
     *
     * @param name equipment name
     * @param dutyKW heating duty in kW
     * @param outTempC outlet temperature in Celsius
     */
    private void classifyHeatingDuty(String name, double dutyKW, double outTempC) {
        if (outTempC >= HP_STEAM_THRESHOLD) {
            double flowKghr = dutyKW * 3.6 / HP_STEAM_LATENT_HEAT * 1000.0;
            hpSteamFlowKghr += flowKghr;
            consumers.add(new UtilityConsumer(name, "HP Steam", dutyKW, flowKghr, "kg/hr"));
        } else if (outTempC >= LP_STEAM_THRESHOLD) {
            double flowKghr = dutyKW * 3.6 / MP_STEAM_LATENT_HEAT * 1000.0;
            mpSteamFlowKghr += flowKghr;
            consumers.add(new UtilityConsumer(name, "MP Steam", dutyKW, flowKghr, "kg/hr"));
        } else {
            double flowKghr = dutyKW * 3.6 / LP_STEAM_LATENT_HEAT * 1000.0;
            lpSteamFlowKghr += flowKghr;
            consumers.add(new UtilityConsumer(name, "LP Steam", dutyKW, flowKghr, "kg/hr"));
        }
    }

    public double getTotalCoolingDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeatingDutyKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoolingWaterFlowM3hr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLpSteamFlowKghr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMpSteamFlowKghr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHpSteamFlowKghr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInstrumentAirNm3hr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<UtilityConsumer> getConsumers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Represents a single utility consumer (equipment with its utility type and flow).
     */
    public static class UtilityConsumer implements Serializable {

        private static final long serialVersionUID = 1000L;

        private String equipmentName;

        private String utilityType;

        private double dutyKW;

        private double flow;

        private String flowUnit;

        /**
         * Creates a utility consumer record.
         *
         * @param equipmentName equipment name
         * @param utilityType utility type (e.g. "Cooling Water", "LP Steam")
         * @param dutyKW duty in kW
         * @param flow utility flow rate
         * @param flowUnit unit for the flow rate
         */
        public UtilityConsumer(String equipmentName, String utilityType, double dutyKW, double flow, String flowUnit) {
            this.equipmentName = equipmentName;
            this.utilityType = utilityType;
            this.dutyKW = dutyKW;
            this.flow = flow;
            this.flowUnit = flowUnit;
        }

        public String getEquipmentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUtilityType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDutyKW() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFlow() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
