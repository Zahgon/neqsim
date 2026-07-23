package neqsim.process.safety.alarp;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * ALARP (As Low As Reasonably Practicable) audit report builder.
 *
 * <p>
 * Captures the demonstration that residual risk has been reduced ALARP per UK HSE R2P2 and NORSOK Z-013: each candidate
 * risk-reduction measure is evaluated in terms of risk reduction (averted-fatalities-per-year-equivalent),
 * implementation cost and resulting cost-per-averted- fatality (ICAF). A measure is rejected only if ICAF exceeds the
 * disproportion-adjusted gross threshold (typically £4–10 M / fatality, NOK 30–80 M).
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>UK HSE R2P2 — Reducing risks, protecting people (2001)</li>
 * <li>NORSOK Z-013 — Risk and emergency preparedness assessment</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class ALARPAuditReport implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String studyName;

    private final List<MeasureRecord> measures = new ArrayList<>();

    private double valueOfStatisticalLifeNOK = 30.0e6;

    private double disproportionFactor = 3.0;

    /**
     * Construct an ALARP audit report.
     *
     * @param studyName study identifier
     */
    public ALARPAuditReport(String studyName) {
        this.studyName = studyName;
    }

    public ALARPAuditReport setValueOfStatisticalLife(double vslNOK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ALARPAuditReport setDisproportionFactor(double dispFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ALARPAuditReport addMeasure(String description, double riskReductionPerYear, double annualisedCostNOK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<EvaluationResult> evaluate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String report() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Internal record of a candidate measure.
     */
    private static class MeasureRecord implements Serializable {

        private static final long serialVersionUID = 1L;

        final String description;

        final double riskReductionPerYear;

        final double annualisedCostNOK;

        MeasureRecord(String description, double riskReductionPerYear, double annualisedCostNOK) {
            this.description = description;
            this.riskReductionPerYear = riskReductionPerYear;
            this.annualisedCostNOK = annualisedCostNOK;
        }
    }

    /**
     * Per-measure evaluation result.
     */
    public static class EvaluationResult implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Measure description.
         */
        public final String description;

        /**
         * Risk reduction (averted fatalities per year).
         */
        public final double riskReductionPerYear;

        /**
         * Annualised cost in NOK/year.
         */
        public final double annualisedCostNOK;

        /**
         * Implied cost of averting a fatality.
         */
        public final double icaf;

        /**
         * ALARP verdict text.
         */
        public final String verdict;

        EvaluationResult(String description, double riskReductionPerYear, double annualisedCostNOK, double icaf, String verdict) {
            this.description = description;
            this.riskReductionPerYear = riskReductionPerYear;
            this.annualisedCostNOK = annualisedCostNOK;
            this.icaf = icaf;
            this.verdict = verdict;
        }
    }
}
