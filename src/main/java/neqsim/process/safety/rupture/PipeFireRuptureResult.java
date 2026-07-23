package neqsim.process.safety.rupture;

import com.google.gson.GsonBuilder;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Result from a blowdown pipe fire-rupture strain-rate study.
 *
 * <p>
 * The result keeps the calculation trace needed for an engineering review: pressure, mean and surface temperatures,
 * heat flux, stresses, strain rate, accumulated strain, rupture limit, and a spreadsheet-style release estimate at the
 * limiting condition.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class PipeFireRuptureResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Limiting status for the rupture calculation.
     */
    public enum Status {

        /**
         * Rupture strain was not reached within the simulated time.
         */
        NO_RUPTURE,
        /**
         * Accumulated strain exceeded the temperature-dependent rupture strain limit.
         */
        RUPTURE
    }

    private final PipeFireRuptureInput input;

    private final PipeFireRuptureMaterial material;

    private final PipeFireRuptureScenario scenario;

    private final BlowdownPressureProfile pressureProfile;

    private final List<Double> timeSeconds;

    private final List<Double> pressureBarg;

    private final List<Double> meanWallTemperatureC;

    private final List<Double> outerSurfaceTemperatureC;

    private final List<Double> heatFluxKWPerM2;

    private final List<Double> vonMisesStressMPa;

    private final List<Double> strainRatePerMinute;

    private final List<Double> accumulatedStrain;

    private final List<Double> ruptureStrainLimit;

    private final List<String> warnings;

    private final List<String> recommendations;

    private final Status status;

    private final double ruptureTimeSeconds;

    private final double rupturePressureBarg;

    private final double ruptureMeanWallTemperatureC;

    private final double ruptureOuterSurfaceTemperatureC;

    private final double ruptureAccumulatedStrain;

    private final double ruptureStrainLimitValue;

    private final ReleaseEstimate releaseEstimate;

    /**
     * Creates a result object.
     *
     * @param builder populated builder
     */
    private PipeFireRuptureResult(Builder builder) {
        this.input = builder.input;
        this.material = builder.material;
        this.scenario = builder.scenario;
        this.pressureProfile = builder.pressureProfile;
        this.timeSeconds = immutableCopy(builder.timeSeconds);
        this.pressureBarg = immutableCopy(builder.pressureBarg);
        this.meanWallTemperatureC = immutableCopy(builder.meanWallTemperatureC);
        this.outerSurfaceTemperatureC = immutableCopy(builder.outerSurfaceTemperatureC);
        this.heatFluxKWPerM2 = immutableCopy(builder.heatFluxKWPerM2);
        this.vonMisesStressMPa = immutableCopy(builder.vonMisesStressMPa);
        this.strainRatePerMinute = immutableCopy(builder.strainRatePerMinute);
        this.accumulatedStrain = immutableCopy(builder.accumulatedStrain);
        this.ruptureStrainLimit = immutableCopy(builder.ruptureStrainLimit);
        this.warnings = Collections.unmodifiableList(new ArrayList<String>(builder.warnings));
        this.recommendations = Collections.unmodifiableList(new ArrayList<String>(builder.recommendations));
        this.status = builder.status;
        this.ruptureTimeSeconds = builder.ruptureTimeSeconds;
        this.rupturePressureBarg = builder.rupturePressureBarg;
        this.ruptureMeanWallTemperatureC = builder.ruptureMeanWallTemperatureC;
        this.ruptureOuterSurfaceTemperatureC = builder.ruptureOuterSurfaceTemperatureC;
        this.ruptureAccumulatedStrain = builder.ruptureAccumulatedStrain;
        this.ruptureStrainLimitValue = builder.ruptureStrainLimitValue;
        this.releaseEstimate = builder.releaseEstimate;
    }

    static Builder builder(PipeFireRuptureInput input, PipeFireRuptureMaterial material, PipeFireRuptureScenario scenario, BlowdownPressureProfile pressureProfile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Status getStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRupturePredicted() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRuptureTimeSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRupturePressureBarg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRuptureMeanWallTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRuptureOuterSurfaceTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRuptureAccumulatedStrain() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRuptureStrainLimitValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseEstimate getReleaseEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getTimeSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getPressureBarg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getRecommendations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a JSON-friendly time-series map.
     *
     * @return ordered time-series map
     */
    private Map<String, Object> timeSeriesMap() {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("timeSeconds", timeSeconds);
        map.put("pressureBarg", pressureBarg);
        map.put("meanWallTemperatureC", meanWallTemperatureC);
        map.put("outerSurfaceTemperatureC", outerSurfaceTemperatureC);
        map.put("heatFluxKWPerM2", heatFluxKWPerM2);
        map.put("vonMisesStressMPa", vonMisesStressMPa);
        map.put("strainRatePerMinute", strainRatePerMinute);
        map.put("accumulatedStrain", accumulatedStrain);
        map.put("ruptureStrainLimit", ruptureStrainLimit);
        return map;
    }

    /**
     * Copies a list to an immutable list.
     *
     * @param values list values
     * @return immutable copy
     */
    private static List<Double> immutableCopy(List<Double> values) {
        return Collections.unmodifiableList(new ArrayList<Double>(values));
    }

    /**
     * Converts finite values to JSON numbers and non-finite values to null.
     *
     * @param value numeric value
     * @return boxed value or null
     */
    private static Object finiteOrNull(double value) {
        return Double.isFinite(value) ? Double.valueOf(value) : null;
    }

    /**
     * Spreadsheet-style release estimate at rupture.
     */
    public static final class ReleaseEstimate implements Serializable {

        private static final long serialVersionUID = 1L;

        private final double longPipeGasTwoSidesKgPerS;

        private final double longPipeGasOneSideKgPerS;

        private final double shortPipeGasOneSideKgPerS;

        private final double liquidOneSideKgPerS;

        private final double gasTemperatureC;

        private final String basis;

        /**
         * Creates a release estimate.
         *
         * @param longPipeGasTwoSidesKgPerS long-pipe gas release from two sides in kg/s
         * @param longPipeGasOneSideKgPerS long-pipe gas release from one side in kg/s
         * @param shortPipeGasOneSideKgPerS short-pipe gas release from one side in kg/s
         * @param liquidOneSideKgPerS liquid release from one side in kg/s
         * @param gasTemperatureC gas temperature used in the release estimate in degrees Celsius
         * @param basis calculation basis text
         */
        public ReleaseEstimate(double longPipeGasTwoSidesKgPerS, double longPipeGasOneSideKgPerS, double shortPipeGasOneSideKgPerS, double liquidOneSideKgPerS, double gasTemperatureC, String basis) {
            this.longPipeGasTwoSidesKgPerS = longPipeGasTwoSidesKgPerS;
            this.longPipeGasOneSideKgPerS = longPipeGasOneSideKgPerS;
            this.shortPipeGasOneSideKgPerS = shortPipeGasOneSideKgPerS;
            this.liquidOneSideKgPerS = liquidOneSideKgPerS;
            this.gasTemperatureC = gasTemperatureC;
            this.basis = basis == null ? "" : basis;
        }

        public double getLongPipeGasTwoSidesKgPerS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLongPipeGasOneSideKgPerS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getShortPipeGasOneSideKgPerS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLiquidOneSideKgPerS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Object> toMap() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Builder used by {@link PipeFireRuptureStudy}.
     */
    static final class Builder {

        private final PipeFireRuptureInput input;

        private final PipeFireRuptureMaterial material;

        private final PipeFireRuptureScenario scenario;

        private final BlowdownPressureProfile pressureProfile;

        private final List<Double> timeSeconds = new ArrayList<Double>();

        private final List<Double> pressureBarg = new ArrayList<Double>();

        private final List<Double> meanWallTemperatureC = new ArrayList<Double>();

        private final List<Double> outerSurfaceTemperatureC = new ArrayList<Double>();

        private final List<Double> heatFluxKWPerM2 = new ArrayList<Double>();

        private final List<Double> vonMisesStressMPa = new ArrayList<Double>();

        private final List<Double> strainRatePerMinute = new ArrayList<Double>();

        private final List<Double> accumulatedStrain = new ArrayList<Double>();

        private final List<Double> ruptureStrainLimit = new ArrayList<Double>();

        private final List<String> warnings = new ArrayList<String>();

        private final List<String> recommendations = new ArrayList<String>();

        private Status status = Status.NO_RUPTURE;

        private double ruptureTimeSeconds = Double.NaN;

        private double rupturePressureBarg = Double.NaN;

        private double ruptureMeanWallTemperatureC = Double.NaN;

        private double ruptureOuterSurfaceTemperatureC = Double.NaN;

        private double ruptureAccumulatedStrain = Double.NaN;

        private double ruptureStrainLimitValue = Double.NaN;

        private ReleaseEstimate releaseEstimate;

        /**
         * Creates a builder.
         *
         * @param input pipe input object
         * @param material material curve
         * @param scenario fire scenario
         * @param pressureProfile pressure profile
         */
        private Builder(PipeFireRuptureInput input, PipeFireRuptureMaterial material, PipeFireRuptureScenario scenario, BlowdownPressureProfile pressureProfile) {
            this.input = input;
            this.material = material;
            this.scenario = scenario;
            this.pressureProfile = pressureProfile;
        }

        void addPoint(double timeS, double pressure, double meanTemperature, double surfaceTemperature, double heatFlux, double stress, double strainRate, double strain, double strainLimit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void recordRupture(double timeS, double pressure, double meanTemperature, double surfaceTemperature, double strain, double strainLimit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void addWarning(String warning) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void addRecommendation(String recommendation) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void releaseEstimate(ReleaseEstimate releaseEstimate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        PipeFireRuptureResult build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
