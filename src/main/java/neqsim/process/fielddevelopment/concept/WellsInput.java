package neqsim.process.fielddevelopment.concept;

import java.io.Serializable;
import java.util.Objects;

/**
 * Well configuration input for field concept definition.
 *
 * <p>
 * Captures the key well-related parameters needed for concept screening:
 * <ul>
 * <li>Number of wells</li>
 * <li>Tubing head pressure (THP)</li>
 * <li>Production rates per well</li>
 * <li>Well type (producer, injector)</li>
 * <li>Artificial lift requirements</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public final class WellsInput implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Well type classification.
     */
    public enum WellType {

        /**
         * Natural flow producer.
         */
        NATURAL_FLOW,
        /**
         * Gas lift producer.
         */
        GAS_LIFT,
        /**
         * ESP producer.
         */
        ESP,
        /**
         * Water injector.
         */
        WATER_INJECTOR,
        /**
         * Gas injector.
         */
        GAS_INJECTOR
    }

    /**
     * Completion type.
     */
    public enum CompletionType {

        /**
         * Subsea tree.
         */
        SUBSEA,
        /**
         * Platform wellhead.
         */
        PLATFORM,
        /**
         * Onshore.
         */
        ONSHORE
    }

    private final int producerCount;

    private final int injectorCount;

    private final WellType producerType;

    private final CompletionType completionType;

    // bara
    private final double thp;

    private final double ratePerWell;

    private final String rateUnit;

    // bara
    private final double shutInPressure;

    // Sm3/d/bar
    private final double productivityIndex;

    private final double waterInjectionRate;

    private final String waterInjectionUnit;

    private final double gasLiftRate;

    private final String gasLiftUnit;

    private WellsInput(Builder builder) {
        this.producerCount = builder.producerCount;
        this.injectorCount = builder.injectorCount;
        this.producerType = builder.producerType;
        this.completionType = builder.completionType;
        this.thp = builder.thp;
        this.ratePerWell = builder.ratePerWell;
        this.rateUnit = builder.rateUnit;
        this.shutInPressure = builder.shutInPressure;
        this.productivityIndex = builder.productivityIndex;
        this.waterInjectionRate = builder.waterInjectionRate;
        this.waterInjectionUnit = builder.waterInjectionUnit;
        this.gasLiftRate = builder.gasLiftRate;
        this.gasLiftUnit = builder.gasLiftUnit;
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Getters
    public int getProducerCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getInjectorCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTotalWellCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WellType getProducerType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CompletionType getCompletionType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatePerWell() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRateUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShutInPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductivityIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterInjectionRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getWaterInjectionUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasLiftRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getGasLiftUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean needsArtificialLift() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTubeheadPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatePerWellSm3d() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSubsea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for WellsInput.
     */
    public static final class Builder {

        private int producerCount = 4;

        private int injectorCount = 0;

        private WellType producerType = WellType.NATURAL_FLOW;

        private CompletionType completionType = CompletionType.SUBSEA;

        private double thp = 100.0;

        private double ratePerWell = 1.0e6;

        private String rateUnit = "Sm3/d";

        private double shutInPressure = 250.0;

        private double productivityIndex = 10000.0;

        private double waterInjectionRate = 0.0;

        private String waterInjectionUnit = "m3/d";

        private double gasLiftRate = 0.0;

        private String gasLiftUnit = "MSm3/d";

        private Builder() {
        }

        public Builder producerCount(int count) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder injectorCount(int count) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder producerType(WellType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder completionType(CompletionType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder thp(double bara) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder tubeheadPressure(double bara) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder ratePerWell(double rate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder shutInPressure(double bara) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder productivityIndex(double pi) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waterInjection(double rate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasLift(double rate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public WellsInput build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
