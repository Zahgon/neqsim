package neqsim.process.safety.opendrain;

import java.io.Serializable;
import java.util.List;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Builds open-drain review evidence directly from NeqSim process and thermodynamic objects.
 *
 * <p>
 * The calculator keeps NeqSim central in open-drain reviews by deriving credible process liquid leak rates, liquid
 * density, operating pressure, fire-water load, and gravity-drain hydraulic capacity from {@link StreamInterface},
 * {@link ProcessEquipmentInterface}, or {@link ProcessSystem} objects. The calculated values are written to
 * {@link OpenDrainReviewItem} fields consumed by {@link OpenDrainReviewEngine}.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public final class OpenDrainProcessEvidenceCalculator {

    /**
     * Standard acceleration of gravity [m/s2].
     */
    private static final double GRAVITY_M_PER_S2 = 9.80665;

    /**
     * Conversion from litre per minute to cubic metre per second.
     */
    private static final double LITRE_PER_MINUTE_TO_M3_PER_S = 1.0 / 60000.0;

    /**
     * Conversion from bara or barg to Pa.
     */
    private static final double BAR_TO_PA = 1.0e5;

    /**
     * Utility class constructor.
     */
    private OpenDrainProcessEvidenceCalculator() {
    }

    public static OpenDrainReviewInput createInputFromStream(String projectName, StreamInterface stream, DesignBasis designBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static OpenDrainReviewItem createItemFromStream(StreamInterface stream, DesignBasis designBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static OpenDrainReviewItem createItemFromEquipment(ProcessEquipmentInterface equipment, DesignBasis designBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static OpenDrainReviewInput createInputFromProcessSystem(ProcessSystem process, DesignBasis designBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateCredibleLiquidLeakRateKgPerS(double liquidMassFlowKgPerS, double leakFractionOfLiquidFlow, double maximumCredibleLeakKgPerS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateFireWaterLoadKgPerS(double fireWaterAreaM2, double applicationRateLPerMinM2, double fireWaterDensityKgPerM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateGravityDrainCapacityKgPerS(double liquidDensityKgPerM3, double drainPipeDiameterM, double availableHeadM, double dischargeCoefficient, double backpressureBarg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a base review item from design-basis metadata.
     *
     * @param areaId calculated area identifier
     * @param designBasis design and safeguard basis
     * @return base review item
     */
    private static OpenDrainReviewItem createBaseItem(String areaId, DesignBasis designBasis) {
        OpenDrainReviewItem item = new OpenDrainReviewItem().setAreaId(areaId).setAreaType(designBasis.getAreaType()).setDrainSystemType(designBasis.getDrainSystemType()).put("standards", designBasis.getStandards());
        if (!designBasis.getSourceReference().isEmpty()) {
            item.addSourceReference(designBasis.getSourceReference());
        }
        return item;
    }

    /**
     * Applies document or design-basis safeguards that the numerical calculation cannot infer.
     *
     * @param item item receiving safeguard evidence
     * @param designBasis safeguard basis
     */
    private static void applySafeguardEvidence(OpenDrainReviewItem item, DesignBasis designBasis) {
        item.put("hasOpenDrainMeasures", Boolean.valueOf(designBasis.hasOpenDrainMeasures()));
        item.put("backflowPrevented", Boolean.valueOf(designBasis.isBackflowPrevented()));
        item.put("closedOpenDrainInteractionPrevented", Boolean.valueOf(designBasis.isClosedOpenDrainInteractionPrevented()));
        item.put("hazardousNonHazardousPhysicallySeparated", Boolean.valueOf(designBasis.isHazardousNonHazardousPhysicallySeparated()));
        item.put("sealDesignedForMaxBackpressure", Boolean.valueOf(designBasis.isSealDesignedForMaxBackpressure()));
        item.put("ventTerminatedSafe", Boolean.valueOf(designBasis.isVentTerminatedSafe()));
        item.put("openDrainDependsOnUtility", Boolean.valueOf(designBasis.isOpenDrainDependsOnUtility()));
    }

    /**
     * Prepares a cloned fluid for property reads without mutating the source stream.
     *
     * @param stream stream providing the fluid state
     * @return cloned and initialized fluid
     */
    private static SystemInterface prepareFluid(StreamInterface stream) {
        SystemInterface source = stream.getThermoSystem();
        if (source == null) {
            throw new IllegalArgumentException("stream must contain a thermodynamic system");
        }
        SystemInterface fluid = source.clone();
        try {
            ThermodynamicOperations operations = new ThermodynamicOperations(fluid);
            operations.TPflash();
        } catch (RuntimeException ex) {
            fluid.init(0);
        }
        fluid.initProperties();
        return fluid;
    }

    /**
     * Selects representative stream evidence from equipment.
     *
     * @param equipment process equipment to inspect
     * @return first inlet stream, or first outlet stream if no inlet exists
     * @throws IllegalArgumentException if no streams are connected
     */
    private static StreamInterface selectRepresentativeStream(ProcessEquipmentInterface equipment) {
        List<StreamInterface> inletStreams = equipment.getInletStreams();
        if (inletStreams != null && !inletStreams.isEmpty()) {
            return inletStreams.get(0);
        }
        List<StreamInterface> outletStreams = equipment.getOutletStreams();
        if (outletStreams != null && !outletStreams.isEmpty()) {
            return outletStreams.get(0);
        }
        if (equipment instanceof StreamInterface) {
            return (StreamInterface) equipment;
        }
        throw new IllegalArgumentException("equipment has no inlet or outlet streams");
    }

    /**
     * Gets total liquid mass flow rate from oil, aqueous, liquid, and asphaltene-liquid phases.
     *
     * @param fluid initialized fluid
     * @return liquid mass flow rate in kg/s
     */
    private static double getLiquidMassFlowRateKgPerS(SystemInterface fluid) {
        double liquidMassFlowKgPerS = 0.0;
        for (int phaseIndex = 0; phaseIndex < fluid.getNumberOfPhases(); phaseIndex++) {
            PhaseInterface phase = fluid.getPhase(phaseIndex);
            if (isLiquidPhase(phase.getType())) {
                liquidMassFlowKgPerS += Math.max(0.0, phase.getFlowRate("kg/sec"));
            }
        }
        return liquidMassFlowKgPerS;
    }

    /**
     * Gets representative liquid density from liquid phases.
     *
     * @param fluid initialized fluid
     * @return mass-flow-weighted liquid density in kg/m3, or total density when no liquid exists
     */
    private static double getLiquidDensityKgPerM3(SystemInterface fluid) {
        double weightedDensity = 0.0;
        double liquidMassFlowKgPerS = 0.0;
        for (int phaseIndex = 0; phaseIndex < fluid.getNumberOfPhases(); phaseIndex++) {
            PhaseInterface phase = fluid.getPhase(phaseIndex);
            if (isLiquidPhase(phase.getType())) {
                double phaseMassFlowKgPerS = Math.max(0.0, phase.getFlowRate("kg/sec"));
                double phaseDensityKgPerM3 = phase.getPhysicalProperties().getDensity();
                if (Double.isFinite(phaseDensityKgPerM3) && phaseDensityKgPerM3 > 0.0) {
                    weightedDensity += phaseDensityKgPerM3 * Math.max(phaseMassFlowKgPerS, 1.0e-12);
                    liquidMassFlowKgPerS += Math.max(phaseMassFlowKgPerS, 1.0e-12);
                }
            }
        }
        if (liquidMassFlowKgPerS > 0.0) {
            return weightedDensity / liquidMassFlowKgPerS;
        }
        return fluid.getDensity("kg/m3");
    }

    /**
     * Tests whether a phase type should be treated as liquid for open-drain leak evidence.
     *
     * @param phaseType phase type to test
     * @return true for liquid-like phases
     */
    private static boolean isLiquidPhase(PhaseType phaseType) {
        return phaseType == PhaseType.LIQUID || phaseType == PhaseType.OIL || phaseType == PhaseType.AQUEOUS || phaseType == PhaseType.LIQUID_ASPHALTENE;
    }

    /**
     * Gets stream pressure from the stream or cloned fluid.
     *
     * @param stream source stream
     * @param fluid prepared fluid fallback
     * @return pressure in bara
     */
    private static double getStreamPressureBara(StreamInterface stream, SystemInterface fluid) {
        try {
            return stream.getPressure("bara");
        } catch (RuntimeException ex) {
            return fluid.getPressure("bara");
        }
    }

    /**
     * Gets stream temperature from the stream or cloned fluid.
     *
     * @param stream source stream
     * @param fluid prepared fluid fallback
     * @return temperature in deg C
     */
    private static double getStreamTemperatureC(StreamInterface stream, SystemInterface fluid) {
        try {
            return stream.getTemperature("C");
        } catch (RuntimeException ex) {
            return fluid.getTemperature("C");
        }
    }

    /**
     * Adds a finite numeric value to a review item.
     *
     * @param item item receiving the value
     * @param key evidence key
     * @param value numeric value
     */
    private static void putIfFinite(OpenDrainReviewItem item, String key, double value) {
        if (Double.isFinite(value)) {
            item.put(key, Double.valueOf(value));
        }
    }

    /**
     * Design and safeguard basis for converting NeqSim process evidence into open-drain evidence.
     */
    public static class DesignBasis implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000L;

        /**
         * Area identifier overriding stream or equipment name.
         */
        private String areaId = "";

        /**
         * Area type used by the open-drain review.
         */
        private String areaType = "process area";

        /**
         * Drain system type used by the open-drain review.
         */
        private String drainSystemType = "hazardous open drain";

        /**
         * Design standards reference text.
         */
        private String standards = "NORSOK S-001; NORSOK P-002; ISO 13702";

        /**
         * Optional source reference for document evidence.
         */
        private String sourceReference = "";

        /**
         * Credible leak fraction of liquid mass flow.
         */
        private double credibleLeakFractionOfLiquidFlow = 1.0;

        /**
         * Maximum credible liquid leak rate in kg/s.
         */
        private double maximumCredibleLiquidLeakRateKgPerS = 5.0;

        /**
         * Fire-water area in m2.
         */
        private double fireWaterAreaM2 = 0.0;

        /**
         * Fire-water application rate in L/min/m2.
         */
        private double fireWaterApplicationRateLPerMinM2 = 0.0;

        /**
         * Fire-water density in kg/m3.
         */
        private double fireWaterDensityKgPerM3 = 1000.0;

        /**
         * Drain pipe internal diameter in m.
         */
        private double drainPipeDiameterM = 0.0;

        /**
         * Available hydraulic head in m liquid.
         */
        private double availableDrainHeadM = 0.0;

        /**
         * Drain discharge coefficient.
         */
        private double drainDischargeCoefficient = 0.62;

        /**
         * Drain backpressure in barg.
         */
        private double drainBackpressureBarg = 0.0;

        /**
         * Evidence that open-drain measures are installed.
         */
        private boolean hasOpenDrainMeasures = true;

        /**
         * Evidence that backflow is prevented.
         */
        private boolean backflowPrevented = true;

        /**
         * Evidence that closed and open drains cannot interact.
         */
        private boolean closedOpenDrainInteractionPrevented = true;

        /**
         * Evidence that hazardous and non-hazardous drains are separated.
         */
        private boolean hazardousNonHazardousPhysicallySeparated = true;

        /**
         * Evidence that seals are designed for maximum backpressure.
         */
        private boolean sealDesignedForMaxBackpressure = true;

        /**
         * Evidence that vent routing is safe.
         */
        private boolean ventTerminatedSafe = true;

        /**
         * Evidence that open-drain function depends on utilities.
         */
        private boolean openDrainDependsOnUtility = false;

        public DesignBasis copy() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setAreaId(String areaId) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getAreaId() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setAreaType(String areaType) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getAreaType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setDrainSystemType(String drainSystemType) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getDrainSystemType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setStandards(String standards) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getStandards() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setSourceReference(String sourceReference) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getSourceReference() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setCredibleLeakFractionOfLiquidFlow(double fraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCredibleLeakFractionOfLiquidFlow() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setMaximumCredibleLiquidLeakRateKgPerS(double rateKgPerS) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaximumCredibleLiquidLeakRateKgPerS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setFireWaterAreaM2(double areaM2) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFireWaterAreaM2() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setFireWaterApplicationRateLPerMinM2(double rateLPerMinM2) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFireWaterApplicationRateLPerMinM2() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setFireWaterDensityKgPerM3(double densityKgPerM3) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFireWaterDensityKgPerM3() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setDrainPipeDiameterM(double diameterM) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDrainPipeDiameterM() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setAvailableDrainHeadM(double headM) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAvailableDrainHeadM() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setDrainDischargeCoefficient(double coefficient) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDrainDischargeCoefficient() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setDrainBackpressureBarg(double backpressureBarg) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDrainBackpressureBarg() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setHasOpenDrainMeasures(boolean value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean hasOpenDrainMeasures() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setBackflowPrevented(boolean value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isBackflowPrevented() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setClosedOpenDrainInteractionPrevented(boolean value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isClosedOpenDrainInteractionPrevented() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setHazardousNonHazardousPhysicallySeparated(boolean value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isHazardousNonHazardousPhysicallySeparated() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setSealDesignedForMaxBackpressure(boolean value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isSealDesignedForMaxBackpressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setVentTerminatedSafe(boolean value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isVentTerminatedSafe() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignBasis setOpenDrainDependsOnUtility(boolean value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isOpenDrainDependsOnUtility() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Normalizes nullable text.
         *
         * @param value value to normalize
         * @return trimmed text or an empty string
         */
        private static String normalize(String value) {
            return value == null ? "" : value.trim();
        }
    }
}
