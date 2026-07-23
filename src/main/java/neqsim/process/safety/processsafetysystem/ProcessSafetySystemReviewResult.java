package neqsim.process.safety.processsafetysystem;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Review result for one process safety function or review coverage item.
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class ProcessSafetySystemReviewResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final ProcessSafetySystemReviewItem item;

    private final List<ProcessSafetySystemAssessment> assessments = new ArrayList<ProcessSafetySystemAssessment>();

    private String verdict = "NOT_EVALUATED";

    private double confidence;

    /**
     * Creates a result for one review item.
     *
     * @param item reviewed item
     */
    public ProcessSafetySystemReviewResult(ProcessSafetySystemReviewItem item) {
        this.item = item;
    }

    public void addAssessment(ProcessSafetySystemAssessment assessment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void finalizeVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetySystemReviewItem getItem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessSafetySystemAssessment> getAssessments() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConfidence(double confidence) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
