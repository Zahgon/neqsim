package neqsim.process.fielddevelopment.screening;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Detailed results from flow assurance screening.
 *
 * <p>
 * Contains individual pass/marginal/fail assessments for each flow assurance concern along with margins and recommended
 * mitigations.
 *
 * @author ESOL
 * @version 1.0
 */
public final class FlowAssuranceReport implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final FlowAssuranceResult hydrateResult;

    private final FlowAssuranceResult waxResult;

    private final FlowAssuranceResult asphalteneResult;

    private final FlowAssuranceResult corrosionResult;

    private final FlowAssuranceResult scalingResult;

    private final FlowAssuranceResult erosionResult;

    private final double hydrateMarginC;

    private final double waxMarginC;

    private final double minOperatingTempC;

    private final double hydrateFormationTempC;

    private final double waxAppearanceTempC;

    private final Map<String, String> recommendations;

    private final Map<String, String> mitigationOptions;

    private FlowAssuranceReport(Builder builder) {
        this.hydrateResult = builder.hydrateResult;
        this.waxResult = builder.waxResult;
        this.asphalteneResult = builder.asphalteneResult;
        this.corrosionResult = builder.corrosionResult;
        this.scalingResult = builder.scalingResult;
        this.erosionResult = builder.erosionResult;
        this.hydrateMarginC = builder.hydrateMarginC;
        this.waxMarginC = builder.waxMarginC;
        this.minOperatingTempC = builder.minOperatingTempC;
        this.hydrateFormationTempC = builder.hydrateFormationTempC;
        this.waxAppearanceTempC = builder.waxAppearanceTempC;
        this.recommendations = new LinkedHashMap<>(builder.recommendations);
        this.mitigationOptions = new LinkedHashMap<>(builder.mitigationOptions);
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowAssuranceResult getOverallResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean allPass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean anyFail() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Individual results
    public FlowAssuranceResult getHydrateResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowAssuranceResult getWaxResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowAssuranceResult getAsphalteneResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowAssuranceResult getCorrosionResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowAssuranceResult getScalingResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowAssuranceResult getErosionResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Margins and temperatures
    public double getHydrateMarginC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaxMarginC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinOperatingTempC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrateFormationTempC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaxAppearanceTempC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getRecommendations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getMitigationOptions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for FlowAssuranceReport.
     */
    public static final class Builder {

        private FlowAssuranceResult hydrateResult = FlowAssuranceResult.PASS;

        private FlowAssuranceResult waxResult = FlowAssuranceResult.PASS;

        private FlowAssuranceResult asphalteneResult = FlowAssuranceResult.PASS;

        private FlowAssuranceResult corrosionResult = FlowAssuranceResult.PASS;

        private FlowAssuranceResult scalingResult = FlowAssuranceResult.PASS;

        private FlowAssuranceResult erosionResult = FlowAssuranceResult.PASS;

        private double hydrateMarginC = Double.NaN;

        private double waxMarginC = Double.NaN;

        private double minOperatingTempC = Double.NaN;

        private double hydrateFormationTempC = Double.NaN;

        private double waxAppearanceTempC = Double.NaN;

        private final Map<String, String> recommendations = new LinkedHashMap<>();

        private final Map<String, String> mitigationOptions = new LinkedHashMap<>();

        public Builder hydrateResult(FlowAssuranceResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waxResult(FlowAssuranceResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder asphalteneResult(FlowAssuranceResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder corrosionResult(FlowAssuranceResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder scalingResult(FlowAssuranceResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder erosionResult(FlowAssuranceResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder hydrateMargin(double marginC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waxMargin(double marginC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder minOperatingTemp(double tempC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder hydrateFormationTemp(double tempC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waxAppearanceTemp(double tempC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addRecommendation(String key, String recommendation) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addMitigationOption(String key, String option) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FlowAssuranceReport build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
