package neqsim.mcp.runners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import neqsim.mcp.model.ResultProvenance;
import neqsim.process.safety.opendrain.OpenDrainReviewEngine;
import neqsim.process.safety.opendrain.OpenDrainReviewInput;
import neqsim.process.safety.opendrain.OpenDrainReviewReport;

/**
 * Stateless MCP runner for NORSOK S-001 open-drain review.
 *
 * <p>
 * The runner accepts normalized STID/P&amp;ID extracts and optional tagreader/historian evidence. It does not connect
 * to STID or tagreader directly; those systems should feed normalized JSON into the runner.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public final class OpenDrainReviewRunner {

    /**
     * JSON serializer.
     */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Private constructor for a static runner.
     */
    private OpenDrainReviewRunner() {
    }

    public static String run(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a standard error JSON string.
     *
     * @param code error code
     * @param message error message
     * @param remediation recommended remediation
     * @return JSON error string
     */
    private static String errorJson(String code, String message, String remediation) {
        JsonObject error = new JsonObject();
        error.addProperty("status", "error");
        JsonArray errors = new JsonArray();
        JsonObject item = new JsonObject();
        item.addProperty("code", code);
        item.addProperty("message", message);
        item.addProperty("remediation", remediation);
        errors.add(item);
        error.add("errors", errors);
        return GSON.toJson(error);
    }
}
