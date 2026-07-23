package neqsim.process.safety.rupture;

import java.io.Serializable;
import neqsim.process.safety.inventory.TrappedInventoryCalculator.InventoryResult;
import neqsim.process.util.fire.TransientWallHeatTransfer;
import neqsim.process.util.fire.VesselRuptureCalculator;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.unit.PressureUnit;

/**
 * Transient trapped-liquid fire rupture screening study for blocked-in piping segments.
 *
 * <p>
 * The study combines an evidence-linked {@link InventoryResult}, fire heat exposure, transient wall heating, thermal
 * expansion pressure rise, temperature-reduced material strength, and optional flange/relief checks. It is a structured
 * screening model intended to identify segments that need pressure relief, passive fire protection, operational
 * safeguards, or detailed specialist analysis.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class TrappedLiquidFireRuptureStudy implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final double PA_PER_BARA = 1.0e5;

    private static final double DEFAULT_STEEL_DENSITY = 7850.0;

    private static final double DEFAULT_STEEL_CP = 500.0;

    private static final double DEFAULT_STEEL_K = 45.0;

    private static final double DEFAULT_LIQUID_CP = 2200.0;

    private static final double DEFAULT_LIQUID_EXPANSION = 7.0e-4;

    private static final double DEFAULT_LIQUID_BULK_MODULUS = 1.2e9;

    private static final double DEFAULT_INNER_HTC = 500.0;

    private static final double DEFAULT_OUTER_HTC = 35.0;

    private static final double DEFAULT_TENSILE_FACTOR = 0.75;

    private final Builder builder;

    /**
     * Creates a trapped-liquid fire rupture study.
     *
     * @param builder populated builder
     */
    private TrappedLiquidFireRuptureStudy(Builder builder) {
        this.builder = builder;
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TrappedLiquidFireRuptureResult run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Records event times for the current transient state.
     *
     * @param result result builder
     * @param timeS current time in s
     * @param pressurePa current pressure in Pa
     * @param vonMisesStressPa current von Mises stress in Pa
     * @param allowableStressPa current allowable stress in Pa
     * @param flangeRatingPa current temperature-reduced flange rating in Pa
     * @param liquidTemperatureK current liquid temperature in K
     */
    private void recordEvents(TrappedLiquidFireRuptureResult.Builder result, double timeS, double pressurePa, double vonMisesStressPa, double allowableStressPa, double flangeRatingPa, double liquidTemperatureK) {
        if (builder.reliefSetPressurePa > 0.0 && pressurePa >= builder.reliefSetPressurePa) {
            result.recordReliefSet(timeS);
        }
        if (builder.vaporPocketDetectionEnabled && vaporPhaseLikely(pressurePa, liquidTemperatureK)) {
            result.recordVaporPocket(timeS);
        }
        if (vonMisesStressPa >= allowableStressPa) {
            result.recordPipeRupture(timeS);
        }
        if (pressurePa >= flangeRatingPa) {
            result.recordFlangeFailure(timeS);
        }
    }

    /**
     * Adds applied standard references to the result.
     *
     * @param result result builder
     */
    private void addStandards(TrappedLiquidFireRuptureResult.Builder result) {
        result.addStandard("API 521 / ISO 23251 fire exposure and relief screening basis");
        result.addStandard("ASME B31.3/B31.4 pressure piping stress screening");
        result.addStandard("ASME B16.5 flange class pressure-temperature screening");
        result.addStandard("CCPS/TNO consequence handoff basis for post-rupture source terms");
    }

    /**
     * Adds setup warnings to the result.
     *
     * @param result result builder
     * @param liquidMassKg effective liquid mass in kg
     */
    private void addInputWarnings(TrappedLiquidFireRuptureResult.Builder result, double liquidMassKg) {
        if (builder.inventory.getTotalLiquidMassKg() <= 0.0) {
            result.addWarning("No liquid inventory was reported; total mass was used for thermal capacity.");
        }
        if (builder.inventory.getWarnings() != null) {
            for (String warning : builder.inventory.getWarnings()) {
                result.addWarning("Inventory warning: " + warning);
            }
        }
        if (liquidMassKg <= 0.0) {
            result.addWarning("Effective liquid mass is non-positive; result should not be used.");
        }
    }

    /**
     * Adds engineering recommendations after the run.
     *
     * @param result result builder
     */
    private void addRecommendations(TrappedLiquidFireRuptureResult.Builder result) {
        result.addRecommendation("Verify trapped inventory and isolation boundaries from current P&IDs, line lists, and valve positions.");
        result.addRecommendation("Use certified material, flange, bolt, and gasket pressure-temperature data for final design decisions.");
        result.addRecommendation("Evaluate PSV, thermal relief, drain/vent, or procedural safeguards for blocked-in liquid segments exposed to fire.");
        result.addRecommendation("Use the source-term handoff for consequence screening if pipe or flange failure is predicted.");
    }

    /**
     * Calculates pressure rise from blocked-liquid thermal expansion.
     *
     * @param initialPressurePa initial pressure in Pa
     * @param initialTemperatureK initial temperature in K
     * @param liquidTemperatureK current liquid temperature in K
     * @return pressure in Pa
     */
    private double pressureFromThermalExpansion(double initialPressurePa, double initialTemperatureK, double liquidTemperatureK) {
        double deltaTemperature = Math.max(0.0, liquidTemperatureK - initialTemperatureK);
        double pressureRisePa = builder.liquidBulkModulusPa * builder.liquidThermalExpansionPerK * deltaTemperature;
        return initialPressurePa + pressureRisePa;
    }

    /**
     * Checks whether a vapor phase appears at the current state.
     *
     * @param pressurePa pressure in Pa
     * @param temperatureK temperature in K
     * @return true if a gas phase is detected in the NeqSim flash
     */
    private boolean vaporPhaseLikely(double pressurePa, double temperatureK) {
        if (builder.fluid == null) {
            return false;
        }
        try {
            SystemInterface state = builder.fluid.clone();
            state.setPressure(pressurePa / PA_PER_BARA, "bara");
            state.setTemperature(temperatureK);
            ThermodynamicOperations operations = new ThermodynamicOperations(state);
            operations.TPflash();
            state.initProperties();
            return state.hasPhaseType("gas") && state.getPhase("gas").getNumberOfMolesInPhase() > 1.0e-10;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /**
     * Gets ambient flange class rating in Pa.
     *
     * @param flangeClass ASME B16.5 pressure class, or zero when not configured
     * @return ambient pressure rating in Pa, or positive infinity when no flange is configured
     */
    private static double flangeClassRatingPa(int flangeClass) {
        switch(flangeClass) {
            case 150:
                return 19.6 * PA_PER_BARA;
            case 300:
                return 51.0 * PA_PER_BARA;
            case 600:
                return 102.0 * PA_PER_BARA;
            case 900:
                return 153.0 * PA_PER_BARA;
            case 1500:
                return 255.0 * PA_PER_BARA;
            case 2500:
                return 425.0 * PA_PER_BARA;
            default:
                return Double.POSITIVE_INFINITY;
        }
    }

    /**
     * Applies a generic high-temperature derating to an ambient flange pressure class.
     *
     * @param ambientRatingPa ambient flange rating in Pa
     * @param metalTemperatureK metal temperature in K
     * @return temperature-reduced rating in Pa
     */
    private static double temperatureReducedFlangeRating(double ambientRatingPa, double metalTemperatureK) {
        if (!Double.isFinite(ambientRatingPa)) {
            return ambientRatingPa;
        }
        double temperatureC = metalTemperatureK - 273.15;
        double factor;
        if (temperatureC <= 100.0) {
            factor = 1.0;
        } else if (temperatureC <= 200.0) {
            factor = 0.90;
        } else if (temperatureC <= 300.0) {
            factor = 0.75;
        } else if (temperatureC <= 400.0) {
            factor = 0.55;
        } else if (temperatureC <= 500.0) {
            factor = 0.35;
        } else if (temperatureC <= 600.0) {
            factor = 0.20;
        } else {
            factor = 0.10;
        }
        return ambientRatingPa * factor;
    }

    /**
     * Builder for {@link TrappedLiquidFireRuptureStudy}.
     */
    public static final class Builder {

        private String segmentId = "trapped-segment";

        private InventoryResult inventory;

        private SystemInterface fluid;

        private FireExposureScenario fireScenario;

        private MaterialStrengthCurve material = MaterialStrengthCurve.forApi5LPipeGrade("B");

        private double pipeInternalDiameterM = Double.NaN;

        private double pipeOuterDiameterM = Double.NaN;

        private double wallThicknessM = Double.NaN;

        private double exposedLengthM = Double.NaN;

        private int flangeClass;

        private double reliefSetPressurePa = Double.NaN;

        private boolean reliefLimitsPressure;

        private double maxTimeSeconds = 1800.0;

        private double timeStepSeconds = 2.0;

        private double wallDensityKgPerM3 = DEFAULT_STEEL_DENSITY;

        private double wallHeatCapacityJPerKgK = DEFAULT_STEEL_CP;

        private double wallThermalConductivityWPerMK = DEFAULT_STEEL_K;

        private double liquidHeatCapacityJPerKgK = DEFAULT_LIQUID_CP;

        private double liquidThermalExpansionPerK = DEFAULT_LIQUID_EXPANSION;

        private double liquidBulkModulusPa = DEFAULT_LIQUID_BULK_MODULUS;

        private double innerHeatTransferCoefficientWPerM2K = DEFAULT_INNER_HTC;

        private double outerHeatTransferCoefficientWPerM2K = DEFAULT_OUTER_HTC;

        private double tensileStrengthFactor = DEFAULT_TENSILE_FACTOR;

        private int wallNodes = 15;

        private boolean vaporPocketDetectionEnabled = true;

        public Builder segmentId(String segmentId) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder inventory(InventoryResult inventory) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fluid(SystemInterface fluid) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fireScenario(FireExposureScenario fireScenario) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder material(MaterialStrengthCurve material) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder api5lMaterial(String grade) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder pipeGeometry(double pipeInternalDiameterM, double wallThicknessM, double exposedLengthM) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder pipeGeometry(double pipeInternalDiameter, String diameterUnit, double wallThickness, String thicknessUnit, double exposedLength, String lengthUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder flangeClass(int flangeClass) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder reliefSetPressure(double pressure, String unit, boolean limitsPressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder timeControls(double maxTimeSeconds, double timeStepSeconds) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder liquidThermalProperties(double heatCapacityJPerKgK, double thermalExpansionPerK, double bulkModulusPa) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder wallThermalProperties(double densityKgPerM3, double heatCapacityJPerKgK, double thermalConductivityWPerMK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder heatTransferCoefficients(double innerHeatTransferCoefficientWPerM2K, double outerHeatTransferCoefficientWPerM2K) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder tensileStrengthFactor(double tensileStrengthFactor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder vaporPocketDetectionEnabled(boolean enabled) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public TrappedLiquidFireRuptureStudy build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Calculates exposed pipe area.
         *
         * @return exposed area in m2
         */
        private double exposedAreaM2() {
            return Math.PI * pipeOuterDiameterM * exposedLengthM;
        }

        /**
         * Validates builder setup.
         *
         * @throws IllegalStateException if required input is missing
         * @throws IllegalArgumentException if a numeric value is invalid
         */
        private void validate() {
            if (inventory == null) {
                throw new IllegalStateException("inventory must be set");
            }
            if (material == null) {
                throw new IllegalStateException("material must be set");
            }
            validatePositive(pipeInternalDiameterM, "pipeInternalDiameterM");
            validatePositive(pipeOuterDiameterM, "pipeOuterDiameterM");
            validatePositive(wallThicknessM, "wallThicknessM");
            validatePositive(exposedLengthM, "exposedLengthM");
            if (fireScenario == null) {
                fireScenario = FireExposureScenario.api521PoolFire(exposedAreaM2(), 1.0);
            }
            validatePositive(maxTimeSeconds, "maxTimeSeconds");
            validatePositive(timeStepSeconds, "timeStepSeconds");
            validatePositive(wallDensityKgPerM3, "wallDensityKgPerM3");
            validatePositive(wallHeatCapacityJPerKgK, "wallHeatCapacityJPerKgK");
            validatePositive(wallThermalConductivityWPerMK, "wallThermalConductivityWPerMK");
            validatePositive(liquidHeatCapacityJPerKgK, "liquidHeatCapacityJPerKgK");
            validatePositive(liquidThermalExpansionPerK, "liquidThermalExpansionPerK");
            validatePositive(liquidBulkModulusPa, "liquidBulkModulusPa");
            validatePositive(innerHeatTransferCoefficientWPerM2K, "innerHeatTransferCoefficientWPerM2K");
            validatePositive(outerHeatTransferCoefficientWPerM2K, "outerHeatTransferCoefficientWPerM2K");
            validatePositive(tensileStrengthFactor, "tensileStrengthFactor");
            if (wallNodes < 3) {
                throw new IllegalArgumentException("wallNodes must be at least 3");
            }
        }
    }

    /**
     * Converts a length value to meters.
     *
     * @param value length value
     * @param unit length unit
     * @return length in m
     */
    private static double toMeters(double value, String unit) {
        validatePositive(value, "length");
        if (unit == null) {
            return value;
        }
        String normalized = unit.trim().toLowerCase();
        if ("mm".equals(normalized)) {
            return value / 1000.0;
        }
        if ("cm".equals(normalized)) {
            return value / 100.0;
        }
        if ("in".equals(normalized) || "inch".equals(normalized)) {
            return value * 0.0254;
        }
        if ("ft".equals(normalized) || "foot".equals(normalized) || "feet".equals(normalized)) {
            return value * 0.3048;
        }
        return value;
    }

    /**
     * Validates that a numeric value is positive and finite.
     *
     * @param value value to validate
     * @param name parameter name used in exception messages
     * @throws IllegalArgumentException if value is invalid
     */
    private static void validatePositive(double value, String name) {
        if (value <= 0.0 || Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be positive and finite");
        }
    }
}
