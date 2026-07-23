package neqsim.mcp.runners;

import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Compares two or more process configurations side by side.
 *
 * <p>
 * Accepts an array of process cases (each with its own fluid and process definition), runs them all, and returns a
 * comparison table highlighting differences in key outputs (temperatures, pressures, duties, compositions).
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public final class ProcessComparisonRunner {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Private constructor — all methods are static.
     */
    private ProcessComparisonRunner() {
    }

    public static String run(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builds a comparison summary from individual case results.
     *
     * @param caseNames list of case names
     * @param caseResults list of result JSON objects
     * @return comparison JSON object
     */
    private static JsonObject buildComparisonSummary(List<String> caseNames, List<JsonObject> caseResults) {
        JsonObject comparison = new JsonObject();
        // Extract key metrics from each case's report
        JsonArray metrics = new JsonArray();
        for (int i = 0; i < caseResults.size(); i++) {
            JsonObject caseMetrics = new JsonObject();
            caseMetrics.addProperty("case", caseNames.get(i));
            JsonObject caseResult = caseResults.get(i);
            if (caseResult != null && caseResult.has("report")) {
                JsonObject report = caseResult.getAsJsonObject("report");
                // Extract equipment summaries
                if (report.has("equipment")) {
                    JsonArray equipment = report.getAsJsonArray("equipment");
                    caseMetrics.addProperty("equipmentCount", equipment.size());
                    // Summarize equipment outputs
                    JsonArray equipSummary = new JsonArray();
                    for (JsonElement eq : equipment) {
                        JsonObject eqObj = eq.getAsJsonObject();
                        JsonObject summary = new JsonObject();
                        if (eqObj.has("name")) {
                            summary.addProperty("name", eqObj.get("name").getAsString());
                        }
                        if (eqObj.has("type")) {
                            summary.addProperty("type", eqObj.get("type").getAsString());
                        }
                        equipSummary.add(summary);
                    }
                    caseMetrics.add("equipment", equipSummary);
                }
                // Extract stream conditions
                if (report.has("streams")) {
                    caseMetrics.add("streams", report.get("streams"));
                }
            } else {
                caseMetrics.addProperty("equipmentCount", 0);
                caseMetrics.addProperty("note", "Simulation did not produce a report");
            }
            metrics.add(caseMetrics);
        }
        comparison.add("caseMetrics", metrics);
        comparison.addProperty("comparisonNote", "Compare 'cases[i].result.report' for detailed equipment and stream data");
        return comparison;
    }

    /**
     * Checks if a result JSON indicates an error.
     *
     * @param result the result JSON object
     * @return true if the result has error status
     */
    private static boolean hasError(JsonObject result) {
        if (result.has("status")) {
            return "error".equals(result.get("status").getAsString());
        }
        return result.has("errors");
    }

    /**
     * Creates an error JSON response.
     *
     * @param message the error message
     * @return JSON string with status error
     */
    private static String errorJson(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("status", "error");
        error.addProperty("message", message);
        return error.toString();
    }
}
