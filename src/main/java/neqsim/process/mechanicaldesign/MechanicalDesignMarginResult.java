package neqsim.process.mechanicaldesign;

import java.io.Serializable;
import java.util.Objects;

/**
 * Result object describing operating margins relative to design limits.
 */
public final class MechanicalDesignMarginResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Empty result with undefined margins.
     */
    public static final MechanicalDesignMarginResult EMPTY = new MechanicalDesignMarginResult(Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN);

    private final double maxPressureMargin;

    private final double minPressureMargin;

    private final double maxTemperatureMargin;

    private final double minTemperatureMargin;

    private final double corrosionAllowanceMargin;

    private final double jointEfficiencyMargin;

    public MechanicalDesignMarginResult(double maxPressureMargin, double minPressureMargin, double maxTemperatureMargin, double minTemperatureMargin, double corrosionAllowanceMargin, double jointEfficiencyMargin) {
        this.maxPressureMargin = maxPressureMargin;
        this.minPressureMargin = minPressureMargin;
        this.maxTemperatureMargin = maxTemperatureMargin;
        this.minTemperatureMargin = minTemperatureMargin;
        this.corrosionAllowanceMargin = corrosionAllowanceMargin;
        this.jointEfficiencyMargin = jointEfficiencyMargin;
    }

    public double getMaxPressureMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinPressureMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTemperatureMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinTemperatureMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorrosionAllowanceMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getJointEfficiencyMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWithinDesignEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean isNonNegativeOrNaN(double value) {
        return Double.isNaN(value) || value >= 0.0;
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
