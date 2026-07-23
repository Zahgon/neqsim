package neqsim.process.chemistry.rca;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A candidate root cause produced by {@link RootCauseAnalyser}.
 *
 * <p>
 * Each candidate carries a code, a human-readable description, the supporting evidence chain, a normalised score (0..1)
 * and a tag indicating whether it is the PRIMARY cause, a CONTRIBUTING factor, or merely POSSIBLE.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class RootCauseCandidate implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Severity tag for ranking.
     */
    public enum Tag {

        /**
         * The most likely root cause given the evidence.
         */
        PRIMARY,
        /**
         * A contributing factor that aggravates the primary cause.
         */
        CONTRIBUTING,
        /**
         * A possible cause that could not be ruled out.
         */
        POSSIBLE,
        /**
         * Considered and ruled out.
         */
        RULED_OUT
    }

    private final String code;

    private final String description;

    private final double score;

    private Tag tag;

    private final String evidence;

    private final String recommendation;

    /**
     * Builds a candidate.
     *
     * @param code stable machine-readable code
     * @param description plain-language description
     * @param score normalised 0..1 score
     * @param evidence narrative evidence chain
     * @param recommendation suggested mitigation
     */
    public RootCauseCandidate(String code, String description, double score, String evidence, String recommendation) {
        this.code = code;
        this.description = description;
        this.score = score;
        this.evidence = evidence;
        this.recommendation = recommendation;
        if (score >= 0.7) {
            this.tag = Tag.PRIMARY;
        } else if (score >= 0.4) {
            this.tag = Tag.CONTRIBUTING;
        } else if (score >= 0.15) {
            this.tag = Tag.POSSIBLE;
        } else {
            this.tag = Tag.RULED_OUT;
        }
    }

    public void setTag(Tag tag) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getScore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Tag getTag() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEvidence() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecommendation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
