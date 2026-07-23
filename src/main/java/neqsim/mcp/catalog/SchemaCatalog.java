package neqsim.mcp.catalog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Catalog of JSON schemas for MCP tool input and output declarations.
 *
 * <p>
 * Provides JSON Schema strings describing the input/output format of each MCP tool. These schemas are designed to be
 * served as MCP Resources via URIs like {@code neqsim://schemas/run_flash/input}, enabling language models to
 * understand the expected data format without trial and error.
 * </p>
 *
 * <p>
 * Schemas follow JSON Schema Draft 2020-12 format and can also be used as {@code inputSchema}/{@code outputSchema}
 * declarations in MCP tool definitions.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public final class SchemaCatalog {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Private constructor — all methods are static.
     */
    private SchemaCatalog() {
    }

    // ========== Flash Schemas ==========
    public static String flashInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String flashOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Process Schemas ==========
    public static String processInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String processOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Validate Schema ==========
    public static String validateInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String validateOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Component Query Schema ==========
    public static String componentSearchInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String componentSearchOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Capabilities Discovery Schemas ==========
    public static String capabilitiesInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Batch Schemas ==========
    public static String batchInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String batchOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Property Table Schemas ==========
    public static String propertyTableInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String propertyTableOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Phase Envelope Schemas ==========
    public static String phaseEnvelopeInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String phaseEnvelopeOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Capabilities Schema ==========
    public static String capabilitiesOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== PVT Schemas ==========
    public static String pvtInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String pvtOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Flow Assurance Schemas ==========
    public static String flowAssuranceInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Standards Schemas ==========
    public static String standardsInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Pipeline Schemas ==========
    public static String pipelineInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String waterHammerInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Root-Cause Analysis Schemas ==========
    public static String rootCauseInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String rootCauseOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Reservoir Schemas ==========
    public static String reservoirInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Field Economics Schemas ==========
    public static String fieldEconomicsInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Dynamic Simulation Schemas ==========
    public static String dynamicInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String dynamicOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Bioprocess Schemas ==========
    public static String bioprocessInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Equipment Sizing Schemas ==========
    public static String equipmentSizingInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String equipmentSizingOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Process Comparison Schemas ==========
    public static String comparisonInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Session Schemas ==========
    public static String sessionInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Visualization Schemas ==========
    public static String visualizationInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== HAZOP Study Schemas ==========
    public static String hazopInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String hazopOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Safety Barrier Register Schemas ==========
    public static String barrierRegisterInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String barrierRegisterOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String safetySystemPerformanceInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String safetySystemPerformanceOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String materialsReviewInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String materialsReviewOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String openDrainReviewInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String openDrainReviewOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String norsokS001Clause10ReviewInputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String norsokS001Clause10ReviewOutputSchema() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Catalog Metadata ==========
    public static List<String> getToolNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String getSchema(String toolName, String schemaType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String getCatalogJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Helpers ==========
    /**
     * Adds shared MCP response-envelope properties to an output schema.
     *
     * @param properties mutable schema properties map
     */
    private static void addStandardOutputProperties(Map<String, Object> properties) {
        properties.put("apiVersion", stringProp("MCP response contract version"));
        properties.put("tool", stringProp("MCP tool name that produced the response"));
        properties.put("data", objectProp("Canonical result payload; legacy top-level fields remain"));
        properties.put("provenance", objectProp("Calculation provenance including model, convergence, trust level, and limitations"));
        properties.put("validation", objectProp("Validation status, phase, issues, and remediation"));
        properties.put("qualityGate", objectProp("Machine-readable result quality gate"));
        Map<String, Object> warnings = new LinkedHashMap<String, Object>();
        warnings.put("type", "array");
        Map<String, Object> warningItems = new LinkedHashMap<String, Object>();
        warningItems.put("type", "string");
        warnings.put("items", warningItems);
        warnings.put("description", "Non-fatal warnings and applicability notes");
        properties.put("warnings", warnings);
    }

    /**
     * Creates a generic JSON Schema for tools whose detailed output structure is tool-specific.
     *
     * @param toolName the schema-backed MCP tool name
     * @return JSON Schema string for a standard JSON object response
     */
    private static String genericToolOutputSchema(String toolName) {
        Map<String, Object> schema = new LinkedHashMap<String, Object>();
        schema.put("$schema", "https://json-schema.org/draft/2020-12/schema");
        schema.put("title", toSchemaTitle(toolName) + "Output");
        schema.put("description", "Generic output object for " + toolName + ". Tool-specific fields are documented in the capability map and examples.");
        schema.put("type", "object");
        Map<String, Object> properties = new LinkedHashMap<String, Object>();
        addStandardOutputProperties(properties);
        properties.put("status", enumProp("Result status", Arrays.asList("success", "ok", "error")));
        properties.put("message", stringProp("Human-readable status or error message"));
        properties.put("errors", typedArraySchema("Tool-specific error details"));
        schema.put("properties", properties);
        return GSON.toJson(schema);
    }

    /**
     * Creates a generic JSON Schema for tools whose detailed input structure is server-specific.
     *
     * @param toolName the schema-backed MCP tool name
     * @return JSON Schema string for a standard JSON object input
     */
    private static String genericToolInputSchema(String toolName) {
        Map<String, Object> schema = new LinkedHashMap<String, Object>();
        schema.put("$schema", "https://json-schema.org/draft/2020-12/schema");
        schema.put("title", toSchemaTitle(toolName) + "Input");
        schema.put("description", "Generic input object for " + toolName + ". Tool-specific examples, required fields, units, and setup templates are documented " + "in getCapabilities.");
        schema.put("type", "object");
        Map<String, Object> properties = new LinkedHashMap<String, Object>();
        properties.put("action", stringProp("Optional action selector for multi-mode tools"));
        properties.put("inputJson", stringProp("Serialized JSON payload accepted by string-based tools"));
        properties.put("processJson", objectProp("Process JSON definition when the tool operates on a model"));
        properties.put("arguments", objectProp("Tool-specific argument object"));
        properties.put("options", objectProp("Optional execution, validation, or reporting options"));
        properties.put("unitSystem", stringProp("Preferred unit system or unit profile"));
        schema.put("properties", properties);
        return GSON.toJson(schema);
    }

    /**
     * Converts a snake_case tool name to a compact schema title prefix.
     *
     * @param toolName the snake_case tool name
     * @return title-cased schema prefix without separators
     */
    private static String toSchemaTitle(String toolName) {
        StringBuilder builder = new StringBuilder();
        boolean upperNext = true;
        for (int i = 0; i < toolName.length(); i++) {
            char ch = toolName.charAt(i);
            if (ch == '_' || ch == '-') {
                upperNext = true;
            } else if (upperNext) {
                builder.append(Character.toUpperCase(ch));
                upperNext = false;
            } else {
                builder.append(ch);
            }
        }
        return builder.toString();
    }

    /**
     * Creates a ValueWithUnit JSON Schema fragment (oneOf: number or object).
     *
     * @param description the field description
     * @param unitDescription the unit field description
     * @param allowedUnits the allowed unit values
     * @param defaultUnit the default unit
     * @return the schema map
     */
    private static Map<String, Object> valueWithUnitSchema(String description, String unitDescription, List<String> allowedUnits, String defaultUnit) {
        Map<String, Object> schema = new LinkedHashMap<String, Object>();
        schema.put("description", description + " (bare number uses " + defaultUnit + ")");
        List<Object> oneOf = new java.util.ArrayList<Object>();
        // Option 1: bare number
        Map<String, Object> bareNumber = new LinkedHashMap<String, Object>();
        bareNumber.put("type", "number");
        oneOf.add(bareNumber);
        // Option 2: object with value and unit
        Map<String, Object> withUnit = new LinkedHashMap<String, Object>();
        withUnit.put("type", "object");
        Map<String, Object> unitProps = new LinkedHashMap<String, Object>();
        Map<String, Object> valueProp = new LinkedHashMap<String, Object>();
        valueProp.put("type", "number");
        unitProps.put("value", valueProp);
        Map<String, Object> unitProp = new LinkedHashMap<String, Object>();
        unitProp.put("type", "string");
        unitProp.put("description", unitDescription);
        unitProp.put("enum", allowedUnits);
        unitProp.put("default", defaultUnit);
        unitProps.put("unit", unitProp);
        withUnit.put("properties", unitProps);
        withUnit.put("required", Collections.singletonList("value"));
        oneOf.add(withUnit);
        schema.put("oneOf", oneOf);
        return schema;
    }

    /**
     * Creates a simple string property schema.
     *
     * @param description the property description
     * @return the schema map
     */
    private static Map<String, Object> stringProp(String description) {
        Map<String, Object> prop = new LinkedHashMap<String, Object>();
        prop.put("type", "string");
        prop.put("description", description);
        return prop;
    }

    /**
     * Creates a simple integer property schema.
     *
     * @param description the property description
     * @return the schema map
     */
    private static Map<String, Object> intProp(String description) {
        Map<String, Object> prop = new LinkedHashMap<String, Object>();
        prop.put("type", "integer");
        prop.put("description", description);
        return prop;
    }

    /**
     * Creates a simple number property schema.
     *
     * @param description the property description
     * @return the schema map
     */
    private static Map<String, Object> numberProp(String description) {
        Map<String, Object> prop = new LinkedHashMap<String, Object>();
        prop.put("type", "number");
        prop.put("description", description);
        return prop;
    }

    /**
     * Creates a simple boolean property schema.
     *
     * @param description the property description
     * @return the schema map
     */
    private static Map<String, Object> boolProp(String description) {
        Map<String, Object> prop = new LinkedHashMap<String, Object>();
        prop.put("type", "boolean");
        prop.put("description", description);
        return prop;
    }

    /**
     * Creates an enum string property schema.
     *
     * @param description the property description
     * @param values the enum values
     * @return the schema map
     */
    private static Map<String, Object> enumProp(String description, List<String> values) {
        Map<String, Object> prop = new LinkedHashMap<String, Object>();
        prop.put("type", "string");
        prop.put("description", description);
        prop.put("enum", values);
        return prop;
    }

    /**
     * Creates a generic object property schema.
     *
     * @param description the property description
     * @return the schema map
     */
    private static Map<String, Object> objectProp(String description) {
        Map<String, Object> prop = new LinkedHashMap<String, Object>();
        prop.put("type", "object");
        prop.put("description", description);
        return prop;
    }

    /**
     * Creates a generic array of object schema.
     *
     * @param description the array description
     * @return the schema map
     */
    private static Map<String, Object> typedArraySchema(String description) {
        Map<String, Object> array = new LinkedHashMap<String, Object>();
        array.put("type", "array");
        array.put("description", description);
        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("type", "object");
        array.put("items", item);
        return array;
    }

    /**
     * Creates a minimal JSON Schema required-field alternative.
     *
     * @param fields field names that must be present
     * @return the schema map
     */
    private static Map<String, Object> requiredSchema(String... fields) {
        Map<String, Object> required = new LinkedHashMap<String, Object>();
        required.put("required", Arrays.asList(fields));
        return required;
    }
}
