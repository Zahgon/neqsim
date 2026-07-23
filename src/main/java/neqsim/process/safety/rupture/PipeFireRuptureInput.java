package neqsim.process.safety.rupture;

import com.google.gson.GsonBuilder;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Input data for one blowdown pipe fire-rupture strain-rate calculation.
 *
 * <p>
 * Geometry is stored as pipe outside diameter and nominal wall thickness with explicit corrosion allowance and
 * wall-thickness undertolerance. The effective wall is calculated as
 * {@code nominalWall * (1 - undertolerance) - corrosionAllowance}, matching the benchmark workbook.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class PipeFireRuptureInput implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String segmentId;

    private final String pipeClass;

    private final double nominalDiameterInches;

    private final double outsideDiameterM;

    private final double nominalWallThicknessM;

    private final double corrosionAllowanceM;

    private final double wallThicknessUndertoleranceFraction;

    private final double weldFactor;

    private final double weightStressMPa;

    private final double fluidDensityKgPerM3;

    private final double fluidHeatCapacityJPerKgK;

    private final double gasMolecularWeightKgPerKmol;

    private final double initialTemperatureC;

    private final double exposedLengthM;

    private final List<SafetyEvidenceReference> evidenceReferences;

    /**
     * Creates a pipe fire-rupture input object.
     *
     * @param builder populated input builder
     */
    private PipeFireRuptureInput(Builder builder) {
        builder.validate();
        this.segmentId = builder.segmentId;
        this.pipeClass = builder.pipeClass;
        this.nominalDiameterInches = builder.nominalDiameterInches;
        this.outsideDiameterM = builder.outsideDiameterM;
        this.nominalWallThicknessM = builder.nominalWallThicknessM;
        this.corrosionAllowanceM = builder.corrosionAllowanceM;
        this.wallThicknessUndertoleranceFraction = builder.wallThicknessUndertoleranceFraction;
        this.weldFactor = builder.weldFactor;
        this.weightStressMPa = builder.weightStressMPa;
        this.fluidDensityKgPerM3 = builder.fluidDensityKgPerM3;
        this.fluidHeatCapacityJPerKgK = builder.fluidHeatCapacityJPerKgK;
        this.gasMolecularWeightKgPerKmol = builder.gasMolecularWeightKgPerKmol;
        this.initialTemperatureC = builder.initialTemperatureC;
        this.exposedLengthM = builder.exposedLengthM;
        this.evidenceReferences = Collections.unmodifiableList(new ArrayList<SafetyEvidenceReference>(builder.evidenceReferences));
    }

    public static Builder builder(String segmentId) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSegmentId() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPipeClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNominalDiameterInches() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutsideDiameterM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNominalWallThicknessM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEffectiveWallThicknessM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInitialInsideDiameterM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorrosionAllowanceM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWallThicknessUndertoleranceFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeldFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeightStressMPa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFluidDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFluidHeatCapacityJPerKgK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasMolecularWeightKgPerKmol() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInitialTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExposedLengthM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<SafetyEvidenceReference> getEvidenceReferences() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Builder toBuilder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExposedAreaM2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInternalVolumeM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for {@link PipeFireRuptureInput}.
     */
    public static final class Builder {

        private final String segmentId;

        private String pipeClass = "";

        private double nominalDiameterInches = 0.0;

        private double outsideDiameterM = 0.0;

        private double nominalWallThicknessM = 0.0;

        private double corrosionAllowanceM = 0.0;

        private double wallThicknessUndertoleranceFraction = 0.0;

        private double weldFactor = 1.0;

        private double weightStressMPa = 0.0;

        private double fluidDensityKgPerM3 = 1.0;

        private double fluidHeatCapacityJPerKgK = 2000.0;

        private double gasMolecularWeightKgPerKmol = 18.0;

        private double initialTemperatureC = 20.0;

        private double exposedLengthM = 1.0;

        private final List<SafetyEvidenceReference> evidenceReferences = new ArrayList<SafetyEvidenceReference>();

        /**
         * Creates a builder.
         *
         * @param segmentId pipe segment identifier
         */
        private Builder(String segmentId) {
            if (segmentId == null || segmentId.trim().isEmpty()) {
                throw new IllegalArgumentException("segmentId must not be empty");
            }
            this.segmentId = segmentId.trim();
        }

        public Builder pipeClass(String pipeClass) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder nominalDiameterInches(double nominalDiameterInches) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder outsideDiameter(double outsideDiameter, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder nominalWallThickness(double wallThickness, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder corrosionAllowance(double corrosionAllowance, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder wallThicknessUndertoleranceFraction(double undertoleranceFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder weldFactor(double weldFactor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder weightStressMPa(double weightStressMPa) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fluidDensityKgPerM3(double fluidDensityKgPerM3) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fluidHeatCapacityJPerKgK(double fluidHeatCapacityJPerKgK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasMolecularWeightKgPerKmol(double gasMolecularWeightKgPerKmol) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder initialTemperatureC(double initialTemperatureC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder exposedLength(double exposedLength, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder evidenceReference(SafetyEvidenceReference reference) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public PipeFireRuptureInput build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Validates the builder state.
         *
         * @throws IllegalArgumentException if any required input is invalid
         */
        private void validate() {
            validatePositive(outsideDiameterM, "outsideDiameterM");
            validatePositive(nominalWallThicknessM, "nominalWallThicknessM");
            validatePositive(exposedLengthM, "exposedLengthM");
            if (nominalWallThicknessM * (1.0 - wallThicknessUndertoleranceFraction) - corrosionAllowanceM <= 0.0) {
                throw new IllegalArgumentException("effective wall thickness must be positive");
            }
            if (outsideDiameterM <= 2.0 * (nominalWallThicknessM * (1.0 - wallThicknessUndertoleranceFraction) - corrosionAllowanceM)) {
                throw new IllegalArgumentException("effective inside diameter must be positive");
            }
        }

        /**
         * Converts length values to metres.
         *
         * @param value length value
         * @param unit unit text
         * @return length in m
         */
        private static double convertLengthToM(double value, String unit) {
            validateNonNegative(value, "length");
            String normalized = unit == null ? "m" : unit.trim().toLowerCase();
            if ("m".equals(normalized) || "meter".equals(normalized) || "metre".equals(normalized)) {
                return value;
            }
            if ("mm".equals(normalized) || "millimeter".equals(normalized) || "millimetre".equals(normalized)) {
                return value / 1000.0;
            }
            throw new IllegalArgumentException("Unsupported length unit: " + unit);
        }
    }

    /**
     * Validates a positive finite value.
     *
     * @param value value to validate
     * @param name parameter name for messages
     * @throws IllegalArgumentException if the value is invalid
     */
    private static void validatePositive(double value, String name) {
        if (value <= 0.0 || Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be positive and finite");
        }
    }

    /**
     * Validates a non-negative finite value.
     *
     * @param value value to validate
     * @param name parameter name for messages
     * @throws IllegalArgumentException if the value is invalid
     */
    private static void validateNonNegative(double value, String name) {
        if (value < 0.0 || Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be non-negative and finite");
        }
    }

    /**
     * Validates a fraction that must be lower than one.
     *
     * @param value value to validate
     * @param name parameter name for messages
     * @throws IllegalArgumentException if the value is invalid
     */
    private static void validateFractionBelowOne(double value, String name) {
        if (value < 0.0 || value >= 1.0 || Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be in [0,1)");
        }
    }
}
