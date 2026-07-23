package neqsim.process.materials;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Process-wide materials review report.
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class MaterialsReviewReport implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * JSON serializer for report output.
     */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Project or asset name.
     */
    private String projectName = "materials-review";

    /**
     * Overall review verdict.
     */
    private String overallVerdict = "PASS";

    /**
     * Item results.
     */
    private final List<MaterialReviewResult> results = new ArrayList<MaterialReviewResult>();

    /**
     * Report-level limitations and assumptions.
     */
    private final List<String> limitations = new ArrayList<String>();

    public MaterialsReviewReport setProjectName(String projectName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialsReviewReport addResult(MaterialReviewResult result) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MaterialsReviewReport addLimitation(String limitation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void finalizeVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getOverallVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
