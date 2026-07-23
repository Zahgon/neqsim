package neqsim.process.measurementdevice.vfm;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Result from a Virtual Flow Meter calculation.
 *
 * <p>
 * Contains calculated flow rates for oil, gas, and water phases along with uncertainty bounds and quality indicators.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class VFMResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final Instant timestamp;

    private final double oilFlowRate;

    private final double gasFlowRate;

    private final double waterFlowRate;

    private final double totalLiquidFlowRate;

    private final double gasOilRatio;

    private final double waterCut;

    private final UncertaintyBounds oilUncertainty;

    private final UncertaintyBounds gasUncertainty;

    private final UncertaintyBounds waterUncertainty;

    private final Quality quality;

    private final Map<String, Double> additionalProperties;

    /**
     * Quality indicator for VFM result.
     */
    public enum Quality {

        /**
         * High confidence result based on recent calibration.
         */
        HIGH,
        /**
         * Normal confidence result.
         */
        NORMAL,
        /**
         * Low confidence, model may need recalibration.
         */
        LOW,
        /**
         * Result is extrapolated outside calibration range.
         */
        EXTRAPOLATED,
        /**
         * Result should not be used.
         */
        INVALID
    }

    /**
     * Builder for VFMResult.
     */
    public static class Builder {

        private Instant timestamp = Instant.now();

        private double oilFlowRate;

        private double gasFlowRate;

        private double waterFlowRate;

        private UncertaintyBounds oilUncertainty;

        private UncertaintyBounds gasUncertainty;

        private UncertaintyBounds waterUncertainty;

        private Quality quality = Quality.NORMAL;

        private Map<String, Double> additionalProperties = new HashMap<>();

        public Builder timestamp(Instant timestamp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder oilFlowRate(double rate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder oilFlowRate(double rate, double stdDev, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasFlowRate(double rate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasFlowRate(double rate, double stdDev, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waterFlowRate(double rate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waterFlowRate(double rate, double stdDev, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder quality(Quality quality) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addProperty(String name, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public VFMResult build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private VFMResult(Builder builder) {
        this.timestamp = builder.timestamp;
        this.oilFlowRate = builder.oilFlowRate;
        this.gasFlowRate = builder.gasFlowRate;
        this.waterFlowRate = builder.waterFlowRate;
        this.totalLiquidFlowRate = builder.oilFlowRate + builder.waterFlowRate;
        this.gasOilRatio = (builder.oilFlowRate > 0) ? builder.gasFlowRate / builder.oilFlowRate : 0;
        this.waterCut = (totalLiquidFlowRate > 0) ? builder.waterFlowRate / totalLiquidFlowRate * 100.0 : 0;
        this.oilUncertainty = builder.oilUncertainty;
        this.gasUncertainty = builder.gasUncertainty;
        this.waterUncertainty = builder.waterUncertainty;
        this.quality = builder.quality;
        this.additionalProperties = new HashMap<>(builder.additionalProperties);
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Instant getTimestamp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalLiquidFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasOilRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterCut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyBounds getOilUncertainty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyBounds getGasUncertainty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyBounds getWaterUncertainty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Quality getQuality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getProperty(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getAdditionalProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUsable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
