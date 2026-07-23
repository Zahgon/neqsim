package neqsim.process.equipment.separator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.util.monitor.SeparatorResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * ThreePhaseSeparator class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ThreePhaseSeparator extends Separator {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ThreePhaseSeparator.class);

    StreamInterface waterOutStream = new Stream("waterOutStream", waterSystem);

    String specifiedStream = "feed";

    double gasInAqueous = 0.00;

    String gasInAqueousSpec = "mole";

    double gasInOil = 0.00;

    String gasInOilSpec = "mole";

    double oilInGas = 0.00;

    String oilInGasSpec = "mole";

    double oilInAqueous = 0.00;

    String oilInAqueousSpec = "mole";

    double aqueousInGas = 0.00;

    String aqueousInGasSpec = "mole";

    double aqueousInOil = 0.00;

    String aqueousInOilSpec = "mole";

    boolean useTempMultiPhaseCheck = false;

    private double lastEnthalpy;

    private double lastFlowRate;

    private double lastPressure;

    /**
     * Water level height in meters (bottom of separator to water-oil interface).
     */
    private double waterLevel = 0.0;

    /**
     * Oil level height in meters (bottom of separator to top of oil phase).
     */
    private double oilLevel = 0.0;

    /**
     * Gas outlet valve flow fraction (0.0 = fully closed, 1.0 = fully open).
     */
    private double gasOutletFlowFraction = 1.0;

    /**
     * Oil outlet valve flow fraction (0.0 = fully closed, 1.0 = fully open).
     */
    private double oilOutletFlowFraction = 1.0;

    /**
     * Water outlet valve flow fraction (0.0 = fully closed, 1.0 = fully open).
     */
    private double waterOutletFlowFraction = 1.0;

    /**
     * Constructor for ThreePhaseSeparator.
     *
     * @param name name of separator
     */
    public ThreePhaseSeparator(String name) {
        super(name);
    }

    /**
     * Constructor for ThreePhaseSeparator.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public ThreePhaseSeparator(String name, StreamInterface inletStream) {
        super(name, inletStream);
    }

    @Override
    public void setEntrainment(double val, String specType, String specifiedStream, String phaseFrom, String phaseTo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Updates all six entrainment fractions from the detailed performance calculator for three-phase separation. Called
     * during {@code run()} when detailed entrainment is enabled.
     */
    private void updateThreePhaseEntrainment() {
        thermoSystem2.initPhysicalProperties();
        double gasDensity = 0.0;
        double gasViscosity = 0.0;
        double oilDensityVal = 0.0;
        double oilViscosityVal = 0.0;
        double waterDensityVal = 0.0;
        double waterViscosityVal = 0.0;
        if (thermoSystem2.hasPhaseType("gas")) {
            gasDensity = thermoSystem2.getPhase("gas").getPhysicalProperties().getDensity();
            gasViscosity = thermoSystem2.getPhase("gas").getPhysicalProperties().getViscosity();
        }
        if (thermoSystem2.hasPhaseType("oil")) {
            oilDensityVal = thermoSystem2.getPhase("oil").getPhysicalProperties().getDensity();
            oilViscosityVal = thermoSystem2.getPhase("oil").getPhysicalProperties().getViscosity();
        }
        if (thermoSystem2.hasPhaseType("aqueous")) {
            waterDensityVal = thermoSystem2.getPhase("aqueous").getPhysicalProperties().getDensity();
            waterViscosityVal = thermoSystem2.getPhase("aqueous").getPhysicalProperties().getViscosity();
        }
        double gasVelocity = 0.0;
        if (gasDensity > 0) {
            gasVelocity = getGasSuperficialVelocity();
        }
        double liquidLevelFrac = liquidLevel / getInternalDiameter();
        if (liquidLevelFrac < 0.0) {
            liquidLevelFrac = 0.0;
        }
        if (liquidLevelFrac > 1.0) {
            liquidLevelFrac = 1.0;
        }
        neqsim.process.equipment.separator.entrainment.SeparatorPerformanceCalculator calc = getPerformanceCalculator();
        // Compute actual oil volume fraction from phase volumetric flow (n * V_m) for
        // three-phase geometry in the performance calculator.
        double oilVolFlow = 0.0;
        double waterVolFlow = 0.0;
        if (thermoSystem2.hasPhaseType("oil")) {
            int oilPhaseIdx = thermoSystem2.getPhaseIndex("oil");
            oilVolFlow = thermoSystem2.getPhase(oilPhaseIdx).getNumberOfMolesInPhase() * thermoSystem2.getPhase(oilPhaseIdx).getMolarVolume();
        }
        if (thermoSystem2.hasPhaseType("aqueous")) {
            int aqPhaseIdx = thermoSystem2.getPhaseIndex("aqueous");
            waterVolFlow = thermoSystem2.getPhase(aqPhaseIdx).getNumberOfMolesInPhase() * thermoSystem2.getPhase(aqPhaseIdx).getMolarVolume();
        }
        double totalLiqVol = oilVolFlow + waterVolFlow;
        if (totalLiqVol > 1e-30) {
            calc.setOilVolumeFraction(oilVolFlow / totalLiqVol);
        }
        calc.calculate(gasDensity, oilDensityVal, waterDensityVal, gasViscosity, oilViscosityVal, waterViscosityVal, gasVelocity, getInternalDiameter(), getSeparatorLength(), getOrientation(), liquidLevelFrac);
        // Update the six entrainment paths with calculated values
        if (calc.getOilInGasFraction() > 0) {
            oilInGas = calc.getOilInGasFraction();
            oilInGasSpec = "volume";
        }
        if (calc.getWaterInGasFraction() > 0) {
            aqueousInGas = calc.getWaterInGasFraction();
            aqueousInGasSpec = "volume";
        }
        if (calc.getGasInOilFraction() > 0) {
            gasInOil = calc.getGasInOilFraction();
            gasInOilSpec = "volume";
        }
        if (calc.getGasInWaterFraction() > 0) {
            gasInAqueous = calc.getGasInWaterFraction();
            gasInAqueousSpec = "volume";
        }
        if (calc.getOilInWaterFraction() > 0) {
            oilInAqueous = calc.getOilInWaterFraction();
            oilInAqueousSpec = "volume";
        }
        if (calc.getWaterInOilFraction() > 0) {
            aqueousInOil = calc.getWaterInOilFraction();
            aqueousInOilSpec = "volume";
        }
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getWaterOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOilOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Map<String, Map<String, Object>> getEquipmentState(String temperatureUnit, String pressureUnit, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterLevel(double level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilLevel(double level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasOutletFlowFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasOutletFlowFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilOutletFlowFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilOutletFlowFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterOutletFlowFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterOutletFlowFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Updates the parent class liquidLevel based on water and oil levels.
     */
    private void updateLiquidLevelFromWaterAndOil() {
        // Total liquid level is the oil level (which includes water below it)
        liquidLevel = oilLevel;
        liquidVolume = calcLiquidVolume();
    }

    /**
     * Updates water and oil levels from phase volumes in the thermodynamic system.
     */
    private void updateWaterAndOilLevelsFromPhases() {
        if (thermoSystem == null) {
            return;
        }
        thermoSystem.initPhysicalProperties(PhysicalPropertyType.MASS_DENSITY);
        double waterVolume = 0.0;
        double oilVolume = 0.0;
        if (thermoSystem.hasPhaseType("aqueous")) {
            waterVolume = thermoSystem.getPhase("aqueous").getVolume("m3");
        }
        if (thermoSystem.hasPhaseType("oil")) {
            oilVolume = thermoSystem.getPhase("oil").getVolume("m3");
        }
        // For horizontal separator
        if ("horizontal".equalsIgnoreCase(getOrientation())) {
            waterLevel = levelFromVolume(waterVolume);
            oilLevel = levelFromVolume(waterVolume + oilVolume);
        } else if ("vertical".equalsIgnoreCase(getOrientation())) {
            // For vertical separator, levels are simply heights
            double crossArea = Math.PI * Math.pow(getInternalDiameter() / 2.0, 2);
            if (crossArea > 0) {
                waterLevel = waterVolume / crossArea;
                oilLevel = (waterVolume + oilVolume) / crossArea;
            }
        }
        liquidLevel = oilLevel;
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeTransientCalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Updates all six entrainment fractions from the performance calculator using the live vessel state. This method is
     * the transient counterpart of {@link #updateThreePhaseEntrainment()} and reads fluid properties from
     * {@code thermoSystem} (post-VU-flash vessel inventory) instead of the steady-state {@code thermoSystem2}. Gas
     * velocity is estimated from the gas outlet stream throughput.
     */
    private void updateThreePhaseEntrainmentForTransient() {
        thermoSystem.initPhysicalProperties();
        double gasDensity = 0.0;
        double gasViscosity = 0.0;
        double oilDensityVal = 0.0;
        double oilViscosityVal = 0.0;
        double waterDensityVal = 0.0;
        double waterViscosityVal = 0.0;
        if (thermoSystem.hasPhaseType("gas")) {
            gasDensity = thermoSystem.getPhase("gas").getPhysicalProperties().getDensity();
            gasViscosity = thermoSystem.getPhase("gas").getPhysicalProperties().getViscosity();
        }
        if (thermoSystem.hasPhaseType("oil")) {
            oilDensityVal = thermoSystem.getPhase("oil").getPhysicalProperties().getDensity();
            oilViscosityVal = thermoSystem.getPhase("oil").getPhysicalProperties().getViscosity();
        }
        if (thermoSystem.hasPhaseType("aqueous")) {
            waterDensityVal = thermoSystem.getPhase("aqueous").getPhysicalProperties().getDensity();
            waterViscosityVal = thermoSystem.getPhase("aqueous").getPhysicalProperties().getViscosity();
        }
        // Estimate gas velocity from the outlet stream throughput (previous timestep).
        double gasVelocity = 0.0;
        if (gasDensity > 0 && gasOutStream != null) {
            try {
                double gasVolFlow = gasOutStream.getFluid().getFlowRate("m3/sec");
                double diameter = getInternalDiameter();
                double crossArea = Math.PI * diameter * diameter / 4.0;
                double liquidCrossArea = liquidArea(liquidLevel);
                double gasCrossArea;
                if (getOrientation().equals("horizontal")) {
                    gasCrossArea = crossArea - liquidCrossArea;
                } else {
                    gasCrossArea = crossArea;
                }
                if (gasCrossArea > 1e-10) {
                    gasVelocity = gasVolFlow / gasCrossArea;
                }
            } catch (Exception ex) {
                gasVelocity = 0.0;
            }
        }
        double liquidLevelFrac = liquidLevel / getInternalDiameter();
        liquidLevelFrac = Math.max(0.0, Math.min(1.0, liquidLevelFrac));
        neqsim.process.equipment.separator.entrainment.SeparatorPerformanceCalculator calc = getPerformanceCalculator();
        // Compute oil volume fraction from vessel inventory phase volumes.
        double oilVolFlowVal = 0.0;
        double waterVolFlowVal = 0.0;
        if (thermoSystem.hasPhaseType("oil")) {
            int oilPhaseIdx = thermoSystem.getPhaseIndex("oil");
            oilVolFlowVal = thermoSystem.getPhase(oilPhaseIdx).getNumberOfMolesInPhase() * thermoSystem.getPhase(oilPhaseIdx).getMolarVolume();
        }
        if (thermoSystem.hasPhaseType("aqueous")) {
            int aqPhaseIdx = thermoSystem.getPhaseIndex("aqueous");
            waterVolFlowVal = thermoSystem.getPhase(aqPhaseIdx).getNumberOfMolesInPhase() * thermoSystem.getPhase(aqPhaseIdx).getMolarVolume();
        }
        double totalLiqVol = oilVolFlowVal + waterVolFlowVal;
        if (totalLiqVol > 1e-30) {
            calc.setOilVolumeFraction(oilVolFlowVal / totalLiqVol);
        }
        calc.calculate(gasDensity, oilDensityVal, waterDensityVal, gasViscosity, oilViscosityVal, waterViscosityVal, gasVelocity, getInternalDiameter(), getSeparatorLength(), getOrientation(), liquidLevelFrac);
        if (calc.getOilInGasFraction() > 0) {
            oilInGas = calc.getOilInGasFraction();
            oilInGasSpec = "volume";
        }
        if (calc.getWaterInGasFraction() > 0) {
            aqueousInGas = calc.getWaterInGasFraction();
            aqueousInGasSpec = "volume";
        }
        if (calc.getGasInOilFraction() > 0) {
            gasInOil = calc.getGasInOilFraction();
            gasInOilSpec = "volume";
        }
        if (calc.getGasInWaterFraction() > 0) {
            gasInAqueous = calc.getGasInWaterFraction();
            gasInAqueousSpec = "volume";
        }
        if (calc.getOilInWaterFraction() > 0) {
            oilInAqueous = calc.getOilInWaterFraction();
            oilInAqueousSpec = "volume";
        }
        if (calc.getWaterInOilFraction() > 0) {
            aqueousInOil = calc.getWaterInOilFraction();
            aqueousInOilSpec = "volume";
        }
    }

    /**
     * Refreshes a transient outlet directly from a phase of the freshly flashed vessel inventory.
     *
     * <p>
     * The outlet's configured flow rate is retained because it represents the available valve capacity. Creating the
     * outlet from the vessel phase keeps composition, temperature, and pressure current without performing a redundant
     * multiphase stream flash.
     * </p>
     *
     * @param outletStream outlet stream to refresh
     * @param sourceSystem freshly flashed vessel system, optionally including entrainment
     * @param phaseType phase type to copy to the outlet
     * @param id calculation identifier
     */
    private void refreshTransientOutlet(StreamInterface outletStream, SystemInterface sourceSystem, String phaseType, UUID id) {
        double configuredFlowRate = outletStream.getFlowRate("kg/hr");
        if (sourceSystem.hasPhaseType(phaseType)) {
            outletStream.setThermoSystemFromPhase(sourceSystem, phaseType);
            outletStream.setFlowRate(configuredFlowRate, "kg/hr");
        } else {
            SystemInterface emptySystem = sourceSystem.getEmptySystemClone();
            emptySystem.setTotalFlowRate(1e-20, "kg/hr");
            emptySystem.init(0);
            outletStream.setThermoSystem(emptySystem);
        }
        finalizePhaseOutlet(outletStream, id);
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTempPres(double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExergyChange(String unit, double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Three-Phase Separator Performance Overrides
    // ====================
    @Override
    public double calcOilRetentionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWaterRetentionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcInterfaceSettlingTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isWithinAllLimits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getPerformanceSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
