package neqsim.process.materials;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Complete materials-review result for one item.
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class MaterialReviewResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Reviewed item.
     */
    private final MaterialReviewItem item;

    /**
     * Damage-mechanism assessments.
     */
    private final List<DamageMechanismAssessment> assessments = new ArrayList<DamageMechanismAssessment>();

    /**
     * Consolidated material recommendation.
     */
    private MaterialRecommendation recommendation = new MaterialRecommendation();

    /**
     * Integrity life assessment.
     */
    private IntegrityLifeAssessment integrityLifeAssessment = new IntegrityLifeAssessment();

    /**
     * Overall item verdict.
     */
    private String verdict = "PASS";

    /**
     * Data confidence from 0 to 1.
     */
    private double confidence = 1.0;

    /**
     * Creates a result for an item.
     *
     * @param item reviewed item
     */
    public MaterialReviewResult(MaterialReviewItem item) {
        this.item = item;
    }

    public MaterialReviewResult addAssessment(DamageMechanismAssessment assessment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialReviewResult setRecommendation(MaterialRecommendation recommendation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialRecommendation getRecommendation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialReviewResult setIntegrityLifeAssessment(IntegrityLifeAssessment integrityLifeAssessment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialReviewResult setConfidence(double confidence) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void finalizeVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Set<String> getStandardsApplied() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
