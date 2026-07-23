package neqsim.mcp.runners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import neqsim.mcp.model.ApiEnvelope;
import neqsim.mcp.model.ResultProvenance;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.util.DynamicProcessHelper;

/**
 * Stateless dynamic simulation runner for MCP integration.
 *
 * <p>
 * Takes a process JSON (same format as {@link ProcessRunner}), instruments it with controllers and measurement devices
 * using {@link DynamicProcessHelper}, then runs a transient simulation for a specified duration. Returns time-series
 * data from all transmitters and controllers.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class DynamicRunner {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Private constructor — all methods are static.
     */
    private DynamicRunner() {
    }

    public static String run(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a standard error JSON string.
     *
     * @param code the error code
     * @param message the error message
     * @param remediation the fix suggestion
     * @return the error JSON string
     */
    private static String errorJson(String code, String message, String remediation) {
        JsonObject error = new JsonObject();
        error.addProperty("status", "error");
        JsonArray errors = new JsonArray();
        JsonObject err = new JsonObject();
        err.addProperty("code", code);
        err.addProperty("message", message);
        err.addProperty("remediation", remediation);
        errors.add(err);
        error.add("errors", errors);
        ApiEnvelope.applyStandardFields(error, "runDynamic", null, ApiEnvelope.validationStatus(false, "transient", message), ApiEnvelope.qualityGate("failed", message, true));
        return GSON.toJson(error);
    }
}
