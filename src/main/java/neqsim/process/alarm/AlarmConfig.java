package neqsim.process.alarm;

import java.io.Serializable;
import java.util.Objects;

/**
 * Configuration describing the alarm limits, deadband and delay for a measurement signal.
 */
public final class AlarmConfig implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final Double lowLowLimit;

    private final Double lowLimit;

    private final Double highLimit;

    private final Double highHighLimit;

    private final double deadband;

    private final double delay;

    private final String unit;

    private AlarmConfig(Builder builder) {
        this.lowLowLimit = builder.lowLowLimit;
        this.lowLimit = builder.lowLimit;
        this.highLimit = builder.highLimit;
        this.highHighLimit = builder.highHighLimit;
        this.deadband = builder.deadband;
        this.delay = builder.delay;
        this.unit = builder.unit;
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getLowLowLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getLowLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getHighLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getHighHighLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeadband() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDelay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasLimit(AlarmLevel level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getLimit(AlarmLevel level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for {@link AlarmConfig} instances.
     */
    public static final class Builder {

        private Double lowLowLimit;

        private Double lowLimit;

        private Double highLimit;

        private Double highHighLimit;

        private double deadband;

        private double delay;

        private String unit = "";

        private Builder() {
        }

        public Builder lowLowLimit(Double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder lowLimit(Double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder highLimit(Double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder highHighLimit(Double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder deadband(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder delay(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder unit(String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AlarmConfig build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private static double sanitizeNonNegative(double value) {
            return Double.isFinite(value) ? Math.max(0.0, value) : 0.0;
        }
    }
}
