package neqsim.process.mechanicaldesign;

import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable mechanical design limits for a unit of equipment.
 */
public final class DesignLimitData implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Empty data set with undefined limits.
     */
    public static final DesignLimitData EMPTY = DesignLimitData.builder().build();

    private final double maxPressure;

    private final double minPressure;

    private final double maxTemperature;

    private final double minTemperature;

    private final double corrosionAllowance;

    private final double jointEfficiency;

    private DesignLimitData(Builder builder) {
        this.maxPressure = builder.maxPressure;
        this.minPressure = builder.minPressure;
        this.maxTemperature = builder.maxTemperature;
        this.minTemperature = builder.minTemperature;
        this.corrosionAllowance = builder.corrosionAllowance;
        this.jointEfficiency = builder.jointEfficiency;
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorrosionAllowance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getJointEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for {@link DesignLimitData}.
     */
    public static final class Builder {

        private double maxPressure = Double.NaN;

        private double minPressure = Double.NaN;

        private double maxTemperature = Double.NaN;

        private double minTemperature = Double.NaN;

        private double corrosionAllowance = Double.NaN;

        private double jointEfficiency = Double.NaN;

        private Builder() {
        }

        public Builder maxPressure(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder minPressure(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder maxTemperature(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder minTemperature(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder corrosionAllowance(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder jointEfficiency(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DesignLimitData build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
