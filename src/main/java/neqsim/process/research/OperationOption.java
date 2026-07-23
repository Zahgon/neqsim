package neqsim.process.research;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * Candidate unit operation used in process-network synthesis.
 *
 * <p>
 * Operation options are the operation vertices in a P-graph-style representation: they consume one or more named
 * material states and produce one or more named material states. The class also keeps the NeqSim JSON equipment type
 * and property values required to build the candidate process.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class OperationOption {

    private final String name;

    private final String equipmentType;

    private final List<String> inputMaterials = new ArrayList<>();

    private final List<String> outputMaterials = new ArrayList<>();

    private final Map<String, JsonElement> properties = new LinkedHashMap<>();

    private String description = "";

    /**
     * Creates an operation option.
     *
     * @param name operation name; must be non-empty
     * @param equipmentType NeqSim JSON equipment type, e.g. Separator or GibbsReactor
     */
    public OperationOption(String name, String equipmentType) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation option name cannot be empty");
        }
        if (equipmentType == null || equipmentType.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment type cannot be empty");
        }
        this.name = name;
        this.equipmentType = equipmentType;
    }

    public OperationOption addInputMaterial(String materialName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationOption addOutputMaterial(String materialName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationOption setProperty(String propertyName, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationOption setProperty(String propertyName, String value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationOption setProperty(String propertyName, double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationOption setDescription(String description) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipmentType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getInputMaterials() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getOutputMaterials() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, JsonElement> getProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject propertiesToJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
