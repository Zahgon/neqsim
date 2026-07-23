package neqsim.process.materials;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Consolidated material selection and mitigation recommendation for one reviewed item.
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class MaterialRecommendation implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Recommended material grade or material family.
     */
    private String recommendedMaterial = "";

    /**
     * Recommended corrosion allowance in millimetres.
     */
    private double recommendedCorrosionAllowanceMm = 0.0;

    /**
     * Recommendation rationale.
     */
    private String rationale = "";

    /**
     * Alternative acceptable materials.
     */
    private final List<String> alternativeMaterials = new ArrayList<String>();

    /**
     * Recommended actions or mitigations.
     */
    private final List<String> actions = new ArrayList<String>();

    /**
     * Standards supporting the recommendation.
     */
    private final List<String> standards = new ArrayList<String>();

    /**
     * Creates an empty recommendation.
     */
    public MaterialRecommendation() {
    }

    public MaterialRecommendation setRecommendedMaterial(String recommendedMaterial) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecommendedMaterial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialRecommendation setRecommendedCorrosionAllowanceMm(double recommendedCorrosionAllowanceMm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecommendedCorrosionAllowanceMm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialRecommendation setRationale(String rationale) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialRecommendation addAlternativeMaterial(String material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialRecommendation addAction(String action) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialRecommendation addStandard(String standard) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
