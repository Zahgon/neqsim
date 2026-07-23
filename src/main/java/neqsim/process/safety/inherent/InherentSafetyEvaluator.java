package neqsim.process.safety.inherent;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Inherent Safety Evaluator using the four pillars (Kletz 1978): Substitute, Minimize, Moderate, Simplify.
 *
 * <p>
 * Each pillar accepts a 0–10 score; the overall index is the simple average. Recommendations are collected per pillar
 * and surfaced in {@link #report()}.
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>Kletz T.A. (1978) — What you don't have, can't leak. Chem. Ind., 287–292</li>
 * <li>CCPS — Inherently Safer Chemical Processes: A Life Cycle Approach, 2nd Ed.</li>
 * <li>UK HSE — Inherently safer process design</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class InherentSafetyEvaluator implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The four inherent-safety pillars.
     */
    public enum Pillar {

        /**
         * Substitute hazardous materials with less hazardous ones.
         */
        SUBSTITUTE,
        /**
         * Minimize inventory of hazardous material.
         */
        MINIMIZE,
        /**
         * Moderate process conditions (lower P, T, dilution).
         */
        MODERATE,
        /**
         * Simplify equipment, layout and procedures.
         */
        SIMPLIFY
    }

    private final String designName;

    private final double[] scores = new double[4];

    private final List<String>[] notes;

    /**
     * Construct an inherent-safety evaluator for a design / option.
     *
     * @param designName design or option name
     */
    @SuppressWarnings("unchecked")
    public InherentSafetyEvaluator(String designName) {
        this.designName = designName;
        this.notes = new ArrayList[4];
        for (int i = 0; i < 4; i++) {
            this.notes[i] = new ArrayList<String>();
        }
    }

    public InherentSafetyEvaluator score(Pillar pillar, double score, String note) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getScore(Pillar pillar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double overallIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String report() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
