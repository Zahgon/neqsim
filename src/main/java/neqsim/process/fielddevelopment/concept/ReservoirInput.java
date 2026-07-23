package neqsim.process.fielddevelopment.concept;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Reservoir fluid and conditions input for field concept definition.
 *
 * <p>
 * Captures the key reservoir characteristics needed for concept screening:
 * <ul>
 * <li>Fluid type (lean gas, rich gas, volatile oil, black oil, etc.)</li>
 * <li>GOR - Gas/Oil ratio</li>
 * <li>CO2 and H2S content</li>
 * <li>Water cut and salinity</li>
 * <li>Reservoir pressure and temperature</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ReservoirInput implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Common fluid type classifications.
     */
    public enum FluidType {

        /**
         * Lean gas - primarily methane, low liquids.
         */
        LEAN_GAS,
        /**
         * Rich gas - significant NGL content.
         */
        RICH_GAS,
        /**
         * Gas condensate - high shrinkage, retrograde behavior.
         */
        GAS_CONDENSATE,
        /**
         * Volatile oil - high GOR, near-critical.
         */
        VOLATILE_OIL,
        /**
         * Black oil - moderate GOR, undersaturated.
         */
        BLACK_OIL,
        /**
         * Heavy oil - low API, high viscosity.
         */
        HEAVY_OIL,
        /**
         * Custom - user-defined composition.
         */
        CUSTOM
    }

    private final FluidType fluidType;

    // Sm3/Sm3 for gas, Sm3/m3 for oil
    private final double gor;

    private final String gorUnit;

    private final double co2Percent;

    private final double h2sPercent;

    private final double n2Percent;

    // fraction 0-1
    private final double waterCut;

    // ppm TDS
    private final double waterSalinity;

    // bara
    private final double reservoirPressure;

    // degC
    private final double reservoirTemperature;

    // API for oil
    private final double apiGravity;

    // specific gravity for gas
    private final double gasGravity;

    private final double resourceEstimate;

    private final String resourceUnit;

    private final double recoveryFactor;

    private final double resourceP10;

    private final double resourceP50;

    private final double resourceP90;

    private final Map<String, Double> customComposition;

    private ReservoirInput(Builder builder) {
        this.fluidType = builder.fluidType;
        this.gor = builder.gor;
        this.gorUnit = builder.gorUnit;
        this.co2Percent = builder.co2Percent;
        this.h2sPercent = builder.h2sPercent;
        this.n2Percent = builder.n2Percent;
        this.waterCut = builder.waterCut;
        this.waterSalinity = builder.waterSalinity;
        this.reservoirPressure = builder.reservoirPressure;
        this.reservoirTemperature = builder.reservoirTemperature;
        this.apiGravity = builder.apiGravity;
        this.gasGravity = builder.gasGravity;
        this.resourceEstimate = builder.resourceEstimate;
        this.resourceUnit = builder.resourceUnit;
        this.recoveryFactor = builder.recoveryFactor;
        this.resourceP10 = builder.resourceP10;
        this.resourceP50 = builder.resourceP50;
        this.resourceP90 = builder.resourceP90;
        this.customComposition = new LinkedHashMap<>(builder.customComposition);
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder leanGas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder richGas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder gasCondensate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder blackOil() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Getters
    public FluidType getFluidType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getGorUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2Percent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2sPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getN2Percent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterCut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterSalinity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getApiGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getResourceEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getResourceUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoveryFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoverableResourceEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasResourceUncertainty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getResourceP10() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getResourceP50() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getResourceP90() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoverableResourceP10() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoverableResourceP50() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoverableResourceP90() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getCustomComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSour() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isHighCO2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasSignificantWater() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterCutPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasLiquidProduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for ReservoirInput.
     */
    public static final class Builder {

        private FluidType fluidType = FluidType.RICH_GAS;

        private double gor = 1000.0;

        private String gorUnit = "Sm3/Sm3";

        private double co2Percent = 1.0;

        private double h2sPercent = 0.0;

        private double n2Percent = 0.5;

        private double waterCut = 0.0;

        private double waterSalinity = 35000.0;

        private double reservoirPressure = 250.0;

        private double reservoirTemperature = 80.0;

        private double apiGravity = 45.0;

        private double gasGravity = 0.65;

        private double resourceEstimate = 25.0;

        private String resourceUnit = "GSm3";

        private double recoveryFactor = 0.65;

        private double resourceP10 = Double.NaN;

        private double resourceP50 = Double.NaN;

        private double resourceP90 = Double.NaN;

        private final Map<String, Double> customComposition = new LinkedHashMap<>();

        private Builder() {
        }

        public Builder fluidType(FluidType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gor(double gor, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gor(double gor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder co2Percent(double percent) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder h2sPercent(double percent) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder n2Percent(double percent) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waterCut(double fraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waterSalinity(double ppm) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder reservoirPressure(double bara) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder reservoirTemperature(double degC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder apiGravity(double api) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasGravity(double sg) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder resourceEstimate(double estimate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder resourceUncertainty(double p10, double p50, double p90, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder resourceUncertainty(double p10, double p50, double p90) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder recoveryFactor(double factor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addComponent(String name, double moleFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ReservoirInput build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
