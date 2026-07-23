package neqsim.process.safety.opendrain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Review result for one open-drain area or drain system.
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class OpenDrainReviewResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Reviewed item.
     */
    private final OpenDrainReviewItem item;

    /**
     * Requirement assessments.
     */
    private final List<OpenDrainAssessment> assessments = new ArrayList<OpenDrainAssessment>();

    /**
     * Final verdict.
     */
    private String verdict = "NOT_EVALUATED";

    /**
     * Evidence confidence from 0 to 1.
     */
    private double confidence;

    /**
     * Creates a result for one item.
     *
     * @param item reviewed item
     */
    public OpenDrainReviewResult(OpenDrainReviewItem item) {
        this.item = item;
    }

    public void addAssessment(OpenDrainAssessment assessment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void finalizeVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OpenDrainReviewItem getItem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<OpenDrainAssessment> getAssessments() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConfidence(double confidence) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConfidence() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
