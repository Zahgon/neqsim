package neqsim.process.fielddevelopment.evaluation;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import neqsim.process.fielddevelopment.screening.EconomicsEstimator.EconomicsReport;
import neqsim.process.fielddevelopment.screening.EmissionsTracker.EmissionsReport;
import neqsim.process.fielddevelopment.screening.FlowAssuranceReport;
import neqsim.process.fielddevelopment.screening.FlowAssuranceResult;
import neqsim.process.fielddevelopment.screening.SafetyReport;

/**
 * Key Performance Indicators from concept evaluation.
 *
 * <p>
 * Aggregates all screening results into a single, comparable KPI set for concept ranking and decision support.
 *
 * @author ESOL
 * @version 1.0
 */
public final class ConceptKPIs implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String conceptName;

    private final LocalDateTime evaluationTime;

    // Production KPIs
    private final double plateauRateMsm3d;

    private final double estimatedRecoveryPercent;

    private final double fieldLifeYears;

    // Economic KPIs
    private final double totalCapexMUSD;

    private final double annualOpexMUSD;

    private final double breakEvenOilPriceUSD;

    private final double npv10MUSD;

    // Flow assurance KPIs
    private final FlowAssuranceResult flowAssuranceOverall;

    private final double hydrateMarginC;

    private final double waxMarginC;

    // Safety KPIs
    private final SafetyReport.SafetyLevel safetyLevel;

    private final double blowdownTimeMinutes;

    private final double minMetalTempC;

    // Emissions KPIs
    private final double co2IntensityKgPerBoe;

    private final double annualEmissionsTonnes;

    private final String emissionsClass;

    // Aggregated scores
    private final double technicalScore;

    private final double economicScore;

    private final double environmentalScore;

    private final double overallScore;

    // Full reports
    private final FlowAssuranceReport flowAssuranceReport;

    private final SafetyReport safetyReport;

    private final EmissionsReport emissionsReport;

    private final EconomicsReport economicsReport;

    // Notes and warnings
    private final Map<String, String> notes;

    private final Map<String, String> warnings;

    private ConceptKPIs(Builder builder) {
        this.conceptName = builder.conceptName;
        this.evaluationTime = builder.evaluationTime;
        this.plateauRateMsm3d = builder.plateauRateMsm3d;
        this.estimatedRecoveryPercent = builder.estimatedRecoveryPercent;
        this.fieldLifeYears = builder.fieldLifeYears;
        this.totalCapexMUSD = builder.totalCapexMUSD;
        this.annualOpexMUSD = builder.annualOpexMUSD;
        this.breakEvenOilPriceUSD = builder.breakEvenOilPriceUSD;
        this.npv10MUSD = builder.npv10MUSD;
        this.flowAssuranceOverall = builder.flowAssuranceOverall;
        this.hydrateMarginC = builder.hydrateMarginC;
        this.waxMarginC = builder.waxMarginC;
        this.safetyLevel = builder.safetyLevel;
        this.blowdownTimeMinutes = builder.blowdownTimeMinutes;
        this.minMetalTempC = builder.minMetalTempC;
        this.co2IntensityKgPerBoe = builder.co2IntensityKgPerBoe;
        this.annualEmissionsTonnes = builder.annualEmissionsTonnes;
        this.emissionsClass = builder.emissionsClass;
        this.technicalScore = builder.technicalScore;
        this.economicScore = builder.economicScore;
        this.environmentalScore = builder.environmentalScore;
        this.overallScore = builder.overallScore;
        this.flowAssuranceReport = builder.flowAssuranceReport;
        this.safetyReport = builder.safetyReport;
        this.emissionsReport = builder.emissionsReport;
        this.economicsReport = builder.economicsReport;
        this.notes = new LinkedHashMap<>(builder.notes);
        this.warnings = new LinkedHashMap<>(builder.warnings);
    }

    public static Builder builder(String conceptName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Production KPIs
    public String getConceptName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LocalDateTime getEvaluationTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPlateauRateMsm3d() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedRecoveryPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFieldLifeYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Economic KPIs
    public double getTotalCapexMUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAnnualOpexMUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBreakEvenOilPriceUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNpv10MUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Flow assurance KPIs
    public FlowAssuranceResult getFlowAssuranceOverall() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrateMarginC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaxMarginC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Safety KPIs
    public SafetyReport.SafetyLevel getSafetyLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBlowdownTimeMinutes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinMetalTempC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Emissions KPIs
    public double getCo2IntensityKgPerBoe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAnnualEmissionsTonnes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEmissionsClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Scores
    public double getTechnicalScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEconomicScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnvironmentalScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Full reports
    public FlowAssuranceReport getFlowAssuranceReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SafetyReport getSafetyReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EmissionsReport getEmissionsReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicsReport getEconomicsReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getNotes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasBlockingIssues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getOneLiner() {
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
     * Builder for ConceptKPIs.
     */
    public static final class Builder {

        private final String conceptName;

        private LocalDateTime evaluationTime = LocalDateTime.now();

        private double plateauRateMsm3d;

        private double estimatedRecoveryPercent;

        private double fieldLifeYears = 20.0;

        private double totalCapexMUSD;

        private double annualOpexMUSD;

        private double breakEvenOilPriceUSD;

        private double npv10MUSD;

        private FlowAssuranceResult flowAssuranceOverall = FlowAssuranceResult.PASS;

        private double hydrateMarginC;

        private double waxMarginC;

        private SafetyReport.SafetyLevel safetyLevel = SafetyReport.SafetyLevel.STANDARD;

        private double blowdownTimeMinutes;

        private double minMetalTempC;

        private double co2IntensityKgPerBoe;

        private double annualEmissionsTonnes;

        private String emissionsClass = "MEDIUM";

        private double technicalScore;

        private double economicScore;

        private double environmentalScore;

        private double overallScore;

        private FlowAssuranceReport flowAssuranceReport;

        private SafetyReport safetyReport;

        private EmissionsReport emissionsReport;

        private EconomicsReport economicsReport;

        private final Map<String, String> notes = new LinkedHashMap<>();

        private final Map<String, String> warnings = new LinkedHashMap<>();

        public Builder(String conceptName) {
            this.conceptName = conceptName;
        }

        public Builder evaluationTime(LocalDateTime time) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder plateauRate(double msm3d) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder estimatedRecovery(double percent) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fieldLife(double years) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder totalCapex(double musd) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder annualOpex(double musd) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder breakEvenPrice(double usd) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder npv10(double musd) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder flowAssuranceOverall(FlowAssuranceResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder hydrateMargin(double c) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waxMargin(double c) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder safetyLevel(SafetyReport.SafetyLevel level) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder blowdownTime(double minutes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder minMetalTemp(double c) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder co2Intensity(double kgPerBoe) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder annualEmissions(double tonnes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder emissionsClass(String cls) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder technicalScore(double score) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder economicScore(double score) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder environmentalScore(double score) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder overallScore(double score) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder flowAssuranceReport(FlowAssuranceReport report) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder safetyReport(SafetyReport report) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder emissionsReport(EmissionsReport report) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder economicsReport(EconomicsReport report) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addNote(String key, String note) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addWarning(String key, String warning) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ConceptKPIs build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
