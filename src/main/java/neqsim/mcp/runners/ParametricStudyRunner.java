package neqsim.mcp.runners;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import neqsim.process.automation.ProcessAutomation;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.processmodel.SimulationResult;

/**
 * Parametric study runner for sensitivity analysis and optimization sweeps.
 *
 * <p>
 * Enables license-free batch exploration of a process design space. A typical cooperative UniSim–NeqSim workflow:
 * </p>
 * <ol>
 * <li>Engineer builds the base case in UniSim (industry-accepted model)</li>
 * <li>Convert to NeqSim JSON via {@code unisim_reader.py}</li>
 * <li>Run a parametric study with this runner (hundreds of cases, no license)</li>
 * <li>Identify optimal operating point</li>
 * <li>Write the optimal case back to UniSim via {@code unisim_writer.py}</li>
 * </ol>
 *
 * <h2>Input JSON Format:</h2>
 *
 * <pre>{@code { "baseProcess": { ... standard process JSON ... }, "sweeps": [ { "address":
 * "Feed.temperature", "unit": "C", "values": [10.0, 20.0, 30.0, 40.0, 50.0] }, { "address":
 * "Feed.pressure", "unit": "bara", "from": 30.0, "to": 80.0, "steps": 6 } ], "outputs": [
 * {"address": "HP Sep.gasOutStream.flowRate", "unit": "MSm3/day"}, {"address": "Compressor.power",
 * "unit": "kW"} ], "mode": "full_factorial" } }</pre>
 *
 * @author Even Solbraa @version 1.0
 */
public class ParametricStudyRunner {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Maximum total cases to prevent resource exhaustion.
     */
    private static final int MAX_TOTAL_CASES = 5000;

    private ParametricStudyRunner() {
    }

    public static String run(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs a single parametric case.
     *
     * @param baseProcess the base process JSON definition
     * @param sweeps the sweep parameter definitions
     * @param inputValues the input values for this case
     * @param outputs the output definitions to collect
     * @param caseIndex the index of this case
     * @return a JsonObject containing the case results
     */
    private static JsonObject runCase(JsonObject baseProcess, List<SweepDef> sweeps, Map<String, Double> inputValues, List<OutputDef> outputs, int caseIndex) {
        JsonObject caseResult = new JsonObject();
        caseResult.addProperty("caseIndex", caseIndex);
        // Record input values
        JsonObject inputs = new JsonObject();
        for (SweepDef sweep : sweeps) {
            inputs.addProperty(sweep.address, inputValues.get(sweep.address));
        }
        caseResult.add("inputs", inputs);
        try {
            // Build and run base process
            String jsonStr = GSON.toJson(baseProcess);
            SimulationResult simResult = ProcessSystem.fromJsonAndRun(jsonStr);
            if (simResult.isError()) {
                caseResult.addProperty("converged", false);
                caseResult.addProperty("error", simResult.getErrors().toString());
                return caseResult;
            }
            ProcessSystem process = simResult.getProcessSystem();
            ProcessAutomation auto = process.getAutomation();
            // Set sweep variables
            for (SweepDef sweep : sweeps) {
                double value = inputValues.get(sweep.address);
                auto.setVariableValue(sweep.address, value, sweep.unit);
            }
            // Re-run the process
            process.run();
            caseResult.addProperty("converged", true);
            // Extract outputs
            if (!outputs.isEmpty()) {
                JsonObject outputVals = new JsonObject();
                for (OutputDef out : outputs) {
                    try {
                        double val = auto.getVariableValue(out.address, out.unit);
                        outputVals.addProperty(out.address, val);
                    } catch (Exception e) {
                        outputVals.addProperty(out.address + "_error", e.getMessage());
                    }
                }
                caseResult.add("outputs", outputVals);
            }
        } catch (Exception e) {
            caseResult.addProperty("converged", false);
            caseResult.addProperty("error", e.getMessage());
        }
        return caseResult;
    }

    /**
     * Generates all combinations for full-factorial design.
     *
     * @param sweeps the sweep parameter definitions
     * @return a list of maps, each representing one factorial case
     */
    private static List<Map<String, Double>> generateFullFactorialCases(List<SweepDef> sweeps) {
        List<Map<String, Double>> cases = new ArrayList<>();
        generateFactorialRecursive(sweeps, 0, new LinkedHashMap<>(), cases);
        return cases;
    }

    private static void generateFactorialRecursive(List<SweepDef> sweeps, int depth, Map<String, Double> current, List<Map<String, Double>> cases) {
        if (depth == sweeps.size()) {
            cases.add(new LinkedHashMap<>(current));
            return;
        }
        SweepDef sweep = sweeps.get(depth);
        for (double val : sweep.values) {
            current.put(sweep.address, val);
            generateFactorialRecursive(sweeps, depth + 1, current, cases);
        }
    }

    /**
     * Generates one-at-a-time cases: vary one parameter while keeping others at midpoint.
     *
     * @param sweeps the sweep definitions for each parameter
     * @return list of parameter cases, each mapping address to value
     */
    private static List<Map<String, Double>> generateOneAtATimeCases(List<SweepDef> sweeps) {
        List<Map<String, Double>> cases = new ArrayList<>();
        // Compute midpoint for each sweep
        Map<String, Double> midpoints = new LinkedHashMap<>();
        for (SweepDef sweep : sweeps) {
            int midIdx = sweep.values.size() / 2;
            midpoints.put(sweep.address, sweep.values.get(midIdx));
        }
        // For each sweep, vary it while keeping all others at midpoint
        for (SweepDef sweep : sweeps) {
            for (double val : sweep.values) {
                Map<String, Double> caseMap = new LinkedHashMap<>(midpoints);
                caseMap.put(sweep.address, val);
                cases.add(caseMap);
            }
        }
        return cases;
    }

    /**
     * Builds summary statistics for each output variable across all converged cases.
     *
     * @param outputs the output variable definitions
     * @param caseResults the JSON array of individual case results
     * @return JSON object containing min, max, mean, and std for each output
     */
    private static JsonObject buildOutputSummary(List<OutputDef> outputs, JsonArray caseResults) {
        JsonObject summary = new JsonObject();
        for (OutputDef out : outputs) {
            List<Double> values = new ArrayList<>();
            for (JsonElement elem : caseResults) {
                JsonObject c = elem.getAsJsonObject();
                if (c.has("converged") && c.get("converged").getAsBoolean() && c.has("outputs") && c.getAsJsonObject("outputs").has(out.address)) {
                    values.add(c.getAsJsonObject("outputs").get(out.address).getAsDouble());
                }
            }
            if (!values.isEmpty()) {
                JsonObject stats = new JsonObject();
                double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
                double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
                double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                stats.addProperty("min", min);
                stats.addProperty("max", max);
                stats.addProperty("mean", mean);
                stats.addProperty("range", max - min);
                stats.addProperty("rangePct", mean != 0 ? Math.round(((max - min) / Math.abs(mean)) * 10000.0) / 100.0 : 0);
                stats.addProperty("sampleCount", values.size());
                stats.addProperty("unit", out.unit);
                summary.add(out.address, stats);
            }
        }
        return summary;
    }

    // --- Helper classes ---
    private static class SweepDef {

        String address;

        String unit;

        List<Double> values = new ArrayList<>();
    }

    private static class OutputDef {

        final String address;

        final String unit;

        OutputDef(String address, String unit) {
            this.address = address;
            this.unit = unit;
        }
    }

    private static String errorJson(String code, String message, String remediation) {
        JsonObject obj = new JsonObject();
        obj.addProperty("status", "error");
        JsonObject err = new JsonObject();
        err.addProperty("code", code);
        err.addProperty("message", message);
        err.addProperty("remediation", remediation);
        obj.add("error", err);
        return GSON.toJson(obj);
    }
}
