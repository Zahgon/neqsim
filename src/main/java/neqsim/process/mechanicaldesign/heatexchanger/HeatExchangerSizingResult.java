package neqsim.process.mechanicaldesign.heatexchanger;

import java.util.Objects;

/**
 * Result structure capturing calculated geometry and performance indicators for a candidate heat exchanger type.
 */
public final class HeatExchangerSizingResult {

    private final HeatExchangerType type;

    private final double requiredArea;

    private final double requiredUA;

    private final double overallHeatTransferCoefficient;

    private final double approachTemperature;

    private final double estimatedLength;

    private final double innerDiameter;

    private final double outerDiameter;

    private final double wallThickness;

    private final int tubeCount;

    private final int tubePasses;

    private final double finSurfaceArea;

    private final double estimatedPressureDrop;

    private final double estimatedWeight;

    private final double moduleLength;

    private final double moduleWidth;

    private final double moduleHeight;

    private HeatExchangerSizingResult(Builder builder) {
        this.type = Objects.requireNonNull(builder.type, "type");
        this.requiredArea = builder.requiredArea;
        this.requiredUA = builder.requiredUA;
        this.overallHeatTransferCoefficient = builder.overallHeatTransferCoefficient;
        this.approachTemperature = builder.approachTemperature;
        this.estimatedLength = builder.estimatedLength;
        this.innerDiameter = builder.innerDiameter;
        this.outerDiameter = builder.outerDiameter;
        this.wallThickness = builder.wallThickness;
        this.tubeCount = builder.tubeCount;
        this.tubePasses = builder.tubePasses;
        this.finSurfaceArea = builder.finSurfaceArea;
        this.estimatedPressureDrop = builder.estimatedPressureDrop;
        this.estimatedWeight = builder.estimatedWeight;
        this.moduleLength = builder.moduleLength;
        this.moduleWidth = builder.moduleWidth;
        this.moduleHeight = builder.moduleHeight;
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HeatExchangerType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRequiredArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRequiredUA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getApproachTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInnerDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOuterDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTubeCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTubePasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinSurfaceArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getModuleLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getModuleWidth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getModuleHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMetric(HeatExchangerMechanicalDesign.SelectionCriterion criterion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for {@link HeatExchangerSizingResult}.
     */
    public static final class Builder {

        private HeatExchangerType type;

        private double requiredArea;

        private double requiredUA;

        private double overallHeatTransferCoefficient;

        private double approachTemperature;

        private double estimatedLength;

        private double innerDiameter;

        private double outerDiameter;

        private double wallThickness;

        private int tubeCount;

        private int tubePasses;

        private double finSurfaceArea;

        private double estimatedPressureDrop;

        private double estimatedWeight;

        private double moduleLength;

        private double moduleWidth;

        private double moduleHeight;

        private Builder() {
        }

        public Builder type(HeatExchangerType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder requiredArea(double requiredArea) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder requiredUA(double requiredUA) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder overallHeatTransferCoefficient(double overallHeatTransferCoefficient) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder approachTemperature(double approachTemperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder estimatedLength(double estimatedLength) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder innerDiameter(double innerDiameter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder outerDiameter(double outerDiameter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder wallThickness(double wallThickness) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder tubeCount(int tubeCount) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder tubePasses(int tubePasses) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder finSurfaceArea(double finSurfaceArea) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder estimatedPressureDrop(double estimatedPressureDrop) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder estimatedWeight(double estimatedWeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder moduleLength(double moduleLength) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder moduleWidth(double moduleWidth) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder moduleHeight(double moduleHeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public HeatExchangerSizingResult build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
