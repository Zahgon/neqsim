package neqsim.process.equipment.flare;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.flare.dto.FlareCapacityDTO;
import neqsim.process.equipment.flare.dto.FlareDispersionSurrogateDTO;
import neqsim.process.equipment.flare.dto.FlarePerformanceDTO;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.unit.PowerUnit;

/**
 * Flare unit operation for combustion of a process stream.
 *
 * @author esol
 */
public class Flare extends TwoPortEquipment {

    private static final long serialVersionUID = 1000;

    // J/s
    private double heatDuty = 0.0;

    // kg/s
    private double co2Emission = 0.0;

    // m, default radiation height
    private double flameHeight = 30.0;

    // fraction of heat to radiation
    private double radiantFraction = 0.18;

    // m, used for dispersion surrogate
    private double tipDiameter = 0.3;

    private double designHeatDutyCapacityW = Double.NaN;

    private double designMassFlowCapacityKgS = Double.NaN;

    private double designMolarFlowCapacityMoleS = Double.NaN;

    private transient CapacityCheckResult lastCapacityCheck = CapacityCheckResult.empty();

    // Dynamic/transient operation tracking
    // Total heat released in GJ
    private double cumulativeHeatReleasedGJ = 0.0;

    // Total gas burned in kg
    private double cumulativeGasBurnedKg = 0.0;

    // Total CO2 emissions in kg
    private double cumulativeCO2EmissionKg = 0.0;

    // Last time step for transient tracking
    private double lastTransientTime = 0.0;

    /**
     * Default constructor.
     *
     * @param name name of the flare
     */
    public Flare(String name) {
        super(name);
    }

    /**
     * Constructor setting inlet stream.
     *
     * @param name name of flare
     * @param inletStream inlet stream
     */
    public Flare(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
    }

    @Override
    public void setInletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void updateCumulative(double timeStep) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void resetCumulative() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCumulativeHeatReleased(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCumulativeGasBurned(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCumulativeCO2Emission(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTransientTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLCV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2Emission() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2Emission(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlameHeight(double flameHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRadiantFraction(double radiantFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTipDiameter(double tipDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignHeatDutyCapacity(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignMassFlowCapacity(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignMolarFlowCapacity(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double estimateRadiationHeatFlux(double groundDistanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double estimateRadiationHeatFlux(double scenarioHeatDutyW, double groundDistanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double radiationDistanceForFlux(double fluxThresholdWm2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double radiationDistanceForFlux(double scenarioHeatDutyW, double fluxThresholdWm2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlareDispersionSurrogateDTO getDispersionSurrogate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlareDispersionSurrogateDTO getDispersionSurrogate(double massRateKgS, double molarRateMoleS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityCheckResult evaluateCapacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityCheckResult evaluateCapacity(double scenarioHeatDutyW, double massRateKgS, double molarRateMoleS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private CapacityCheckResult evaluateCapacityInternal(double scenarioHeatDutyW, double massRateKgS, double molarRateMoleS) {
        double heatCapacity = designHeatDutyCapacityW;
        double massCapacity = designMassFlowCapacityKgS;
        double molarCapacity = designMolarFlowCapacityMoleS;
        double heatUtil = (Double.isFinite(heatCapacity) && heatCapacity > 0.0) ? scenarioHeatDutyW / heatCapacity : Double.NaN;
        double massUtil = (Double.isFinite(massCapacity) && massCapacity > 0.0) ? massRateKgS / massCapacity : Double.NaN;
        double molarUtil = (Double.isFinite(molarCapacity) && molarCapacity > 0.0) ? molarRateMoleS / molarCapacity : Double.NaN;
        return new CapacityCheckResult(scenarioHeatDutyW, heatCapacity, massRateKgS, massCapacity, molarRateMoleS, molarCapacity, heatUtil, massUtil, molarUtil);
    }

    public CapacityCheckResult getLastCapacityCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlarePerformanceDTO getPerformanceSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlarePerformanceDTO getPerformanceSummary(String scenarioName, double scenarioHeatDutyW, double massRateKgS, double molarRateMoleS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private FlarePerformanceDTO buildPerformanceSummary(String label, double scenarioHeatDutyW, double massRateKgS, double molarRateMoleS, double co2RateKgS, Map<String, Double> emissionMap) {
        double flux30m = estimateRadiationHeatFlux(scenarioHeatDutyW, 30.0);
        double distance4kW = radiationDistanceForFlux(scenarioHeatDutyW, 4000.0);
        FlareDispersionSurrogateDTO dispersion = getDispersionSurrogate(massRateKgS, molarRateMoleS);
        CapacityCheckResult capacity = evaluateCapacityInternal(scenarioHeatDutyW, massRateKgS, molarRateMoleS);
        return new FlarePerformanceDTO(label, scenarioHeatDutyW, massRateKgS, molarRateMoleS, co2RateKgS, flux30m, distance4kW, dispersion, emissionMap, capacity.toDTO());
    }

    private double estimateHeatDutyFromMassRate(double massRateKgS) {
        double baseMassRate = inStream != null ? inStream.getFlowRate("kg/sec") : 0.0;
        if (baseMassRate > 1.0e-12) {
            return heatDuty * (massRateKgS / baseMassRate);
        }
        return heatDuty;
    }

    private double estimateMolarRateFromMassRate(double massRateKgS) {
        double baseMassRate = inStream != null ? inStream.getFlowRate("kg/sec") : 0.0;
        double baseMolarRate = inStream != null ? inStream.getFlowRate("mole/sec") : 0.0;
        if (baseMassRate > 1.0e-12 && baseMolarRate > 0.0) {
            return baseMolarRate * (massRateKgS / baseMassRate);
        }
        double mw = inStream != null ? inStream.getThermoSystem().getMolarMass() : Double.NaN;
        if (Double.isFinite(mw) && mw > 1.0e-12) {
            return massRateKgS / mw;
        }
        return 0.0;
    }

    private double estimateCO2EmissionFromMassRate(double massRateKgS) {
        double baseMassRate = inStream != null ? inStream.getFlowRate("kg/sec") : 0.0;
        if (baseMassRate > 1.0e-12) {
            return co2Emission * (massRateKgS / baseMassRate);
        }
        return co2Emission;
    }

    private Map<String, Double> buildEmissionMap() {
        Map<String, Double> emissionMap = new HashMap<>();
        emissionMap.put("CO2_kg_s", co2Emission);
        emissionMap.put("HeatDuty_MW", heatDuty * 1.0e-6);
        return emissionMap;
    }

    private Map<String, Double> scaleEmissionMap(double massRateKgS) {
        if (inStream == null) {
            return Collections.singletonMap("CO2_kg_s", estimateCO2EmissionFromMassRate(massRateKgS));
        }
        double baseMassRate = inStream.getFlowRate("kg/sec");
        if (baseMassRate <= 1.0e-12) {
            return buildEmissionMap();
        }
        Map<String, Double> emissionMap = new HashMap<>();
        for (Map.Entry<String, Double> entry : buildEmissionMap().entrySet()) {
            emissionMap.put(entry.getKey(), entry.getValue() * massRateKgS / baseMassRate);
        }
        return emissionMap;
    }

    private double convertMassFlowToKgPerSec(double value, String unit) {
        if (Double.isNaN(value)) {
            return Double.NaN;
        }
        switch(unit) {
            case "kg/sec":
            case "kg/s":
                return value;
            case "kg/hr":
                return value / 3600.0;
            case "kg/day":
                return value / (3600.0 * 24.0);
            default:
                throw new IllegalArgumentException("Unsupported mass flow unit: " + unit);
        }
    }

    private double convertMolarFlowToMolePerSec(double value, String unit) {
        if (Double.isNaN(value)) {
            return Double.NaN;
        }
        switch(unit) {
            case "mole/sec":
            case "mol/sec":
                return value;
            case "kmole/hr":
            case "kmol/hr":
                return value * 1000.0 / 3600.0;
            default:
                throw new IllegalArgumentException("Unsupported molar flow unit: " + unit);
        }
    }

    /**
     * Result object containing utilization against the configured design capacities.
     */
    public static class CapacityCheckResult implements Serializable {

        private static final long serialVersionUID = 1L;

        private final double heatDutyW;

        private final double designHeatDutyW;

        private final double massRateKgS;

        private final double designMassRateKgS;

        private final double molarRateMoleS;

        private final double designMolarRateMoleS;

        private final double heatUtilization;

        private final double massUtilization;

        private final double molarUtilization;

        CapacityCheckResult(double heatDutyW, double designHeatDutyW, double massRateKgS, double designMassRateKgS, double molarRateMoleS, double designMolarRateMoleS, double heatUtilization, double massUtilization, double molarUtilization) {
            this.heatDutyW = heatDutyW;
            this.designHeatDutyW = designHeatDutyW;
            this.massRateKgS = massRateKgS;
            this.designMassRateKgS = designMassRateKgS;
            this.molarRateMoleS = molarRateMoleS;
            this.designMolarRateMoleS = designMolarRateMoleS;
            this.heatUtilization = heatUtilization;
            this.massUtilization = massUtilization;
            this.molarUtilization = molarUtilization;
        }

        static CapacityCheckResult empty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHeatDutyW() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDesignHeatDutyW() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMassRateKgS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDesignMassRateKgS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMolarRateMoleS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDesignMolarRateMoleS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHeatUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMassUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMolarUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isOverloaded() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private boolean exceeds(double utilization) {
            return Double.isFinite(utilization) && utilization > 1.0 + 1.0e-6;
        }

        public FlareCapacityDTO toDTO() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(neqsim.process.util.report.ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
