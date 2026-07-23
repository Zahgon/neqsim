package neqsim.mcp.runners;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Task solver and multi-domain composition runner.
 *
 * <p>
 * Two capabilities in one class:
 * </p>
 * <ul>
 * <li><b>solve_task</b> — Takes a high-level engineering task description and structured parameters, classifies the
 * task, builds a multi-step execution plan (sequence of existing runners), executes each step passing results between
 * them, validates the combined output, and returns a structured engineering report.</li>
 * <li><b>compose_workflow</b> — Chains multiple domain runners in sequence (e.g., Reservoir → Process → Pipeline →
 * Economics) with automatic data flow between stages.</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public final class TaskSolverRunner {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Private constructor — all methods are static.
     */
    private TaskSolverRunner() {
    }

    public static String solveTask(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String composeWorkflow(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Task classification
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Classifies a task description into a category.
     *
     * @param task the task description
     * @param input the full input JSON
     * @return the task category
     */
    private static String classifyTask(String task, JsonObject input) {
        String lower = task.toLowerCase();
        if (lower.contains("compress") || lower.contains("compressor")) {
            return "compression";
        }
        if (lower.contains("separat")) {
            return "separation";
        }
        if (lower.contains("dehydra") || lower.contains("teg") || lower.contains("glycol")) {
            return "dehydration";
        }
        if (lower.contains("pipeline") || lower.contains("flowline") || lower.contains("pipe")) {
            return "pipeline";
        }
        if (lower.contains("pvt") || lower.contains("phase envelope") || lower.contains("flash")) {
            return "pvt";
        }
        if (lower.contains("hydrate") || lower.contains("wax") || lower.contains("flow assurance")) {
            return "flow_assurance";
        }
        if (lower.contains("co2") || lower.contains("carbon capture") || lower.contains("ccs")) {
            return "ccs";
        }
        if (lower.contains("hydrogen") || lower.contains("h2")) {
            return "hydrogen";
        }
        if (lower.contains("distill") || lower.contains("column") || lower.contains("tower")) {
            return "distillation";
        }
        if (lower.contains("reservoir") || lower.contains("depletion")) {
            return "reservoir";
        }
        if (lower.contains("economic") || lower.contains("npv") || lower.contains("cost")) {
            return "economics";
        }
        if (lower.contains("dynamic") || lower.contains("transient") || lower.contains("blowdown")) {
            return "dynamic";
        }
        if (lower.contains("heat exchang") || lower.contains("cooler") || lower.contains("heater")) {
            return "heat_exchange";
        }
        return "general_process";
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Plan building
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Builds an execution plan based on task type.
     *
     * @param taskType the classified task type
     * @param input the full input JSON
     * @return list of plan steps
     */
    private static List<PlanStep> buildPlan(String taskType, JsonObject input) {
        List<PlanStep> plan = new ArrayList<PlanStep>();
        switch(taskType) {
            case "compression":
                plan.add(new PlanStep("flash_feed", "flash", "Flash the feed fluid to establish inlet conditions", false));
                plan.add(new PlanStep("process_simulation", "process", "Build and run compression process with intercooling", false));
                plan.add(new PlanStep("validate", "validate", "Validate compressor design parameters", true));
                break;
            case "separation":
                plan.add(new PlanStep("flash_feed", "flash", "Flash the feed to establish phase split", false));
                plan.add(new PlanStep("process_simulation", "process", "Build and run separation train", false));
                plan.add(new PlanStep("validate", "validate", "Validate separator design parameters", true));
                break;
            case "dehydration":
                plan.add(new PlanStep("flash_feed", "flash", "Flash wet gas feed", false));
                plan.add(new PlanStep("water_content", "flow_assurance", "Calculate water content and dew point", false));
                plan.add(new PlanStep("process_simulation", "process", "Build TEG dehydration process", false));
                break;
            case "pipeline":
                plan.add(new PlanStep("flash_feed", "flash", "Flash fluid at pipeline inlet conditions", false));
                plan.add(new PlanStep("pipeline_simulation", "pipeline", "Run pipeline hydraulics", false));
                plan.add(new PlanStep("flow_assurance_check", "flow_assurance", "Check hydrate and wax risk", true));
                break;
            case "pvt":
                plan.add(new PlanStep("pvt_study", "pvt", "Run PVT analysis", false));
                break;
            case "flow_assurance":
                plan.add(new PlanStep("flash_feed", "flash", "Flash fluid at operating conditions", false));
                plan.add(new PlanStep("flow_assurance", "flow_assurance", "Run flow assurance analysis", false));
                break;
            case "economics":
                plan.add(new PlanStep("economics", "economics", "Run field development economics", false));
                break;
            case "reservoir":
                plan.add(new PlanStep("reservoir_sim", "reservoir", "Run reservoir simulation", false));
                break;
            case "dynamic":
                plan.add(new PlanStep("dynamic_sim", "dynamic", "Run dynamic simulation", false));
                break;
            default:
                plan.add(new PlanStep("flash_feed", "flash", "Flash the feed fluid", false));
                plan.add(new PlanStep("process_simulation", "process", "Build and run process", false));
                break;
        }
        return plan;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Step execution
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Builds input JSON for a specific step.
     *
     * @param step the plan step
     * @param originalInput the original task input
     * @param carryForward data carried from previous steps
     * @return JSON input for the step runner
     */
    private static String buildStepInput(PlanStep step, JsonObject originalInput, JsonObject carryForward) {
        JsonObject stepInput = new JsonObject();
        // Always include fluid
        if (originalInput.has("fluid")) {
            stepInput.add("fluid", originalInput.get("fluid"));
        } else if (carryForward.has("fluid")) {
            stepInput.add("fluid", carryForward.get("fluid"));
        }
        // Include parameters
        if (originalInput.has("parameters")) {
            JsonObject params = originalInput.getAsJsonObject("parameters");
            for (Map.Entry<String, JsonElement> entry : params.entrySet()) {
                stepInput.add(entry.getKey(), entry.getValue());
            }
        }
        // Include step-specific overrides
        if (originalInput.has(step.name)) {
            JsonObject overrides = originalInput.getAsJsonObject(step.name);
            for (Map.Entry<String, JsonElement> entry : overrides.entrySet()) {
                stepInput.add(entry.getKey(), entry.getValue());
            }
        }
        // Include process definition if available
        if (originalInput.has("process")) {
            stepInput.add("process", originalInput.get("process"));
        }
        // Include previous results for context
        if (step.name.contains("validate")) {
            stepInput = carryForward.deepCopy();
        }
        return GSON.toJson(stepInput);
    }

    /**
     * Executes a single step by routing to the appropriate runner.
     *
     * @param step the plan step
     * @param inputJson the step input JSON
     * @return the runner output JSON
     */
    private static String executeStep(PlanStep step, String inputJson) {
        try {
            switch(step.runner) {
                case "flash":
                    return FlashRunner.run(inputJson);
                case "process":
                    return ProcessRunner.run(inputJson);
                case "pvt":
                    return PVTRunner.run(inputJson);
                case "flow_assurance":
                    return FlowAssuranceRunner.run(inputJson);
                case "pipeline":
                    return PipelineRunner.run(inputJson);
                case "reservoir":
                    return ReservoirRunner.run(inputJson);
                case "economics":
                    return FieldDevelopmentRunner.run(inputJson);
                case "dynamic":
                    return DynamicRunner.run(inputJson);
                case "standards":
                    return StandardsRunner.run(inputJson);
                case "bioprocess":
                    return BioprocessRunner.run(inputJson);
                case "validate":
                    return EngineeringValidator.validate(inputJson, "task");
                default:
                    return errorJson("UNKNOWN_RUNNER", "Unknown runner: " + step.runner);
            }
        } catch (Exception e) {
            return errorJson("STEP_ERROR", "Step '" + step.name + "' failed: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Report building
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Builds the final task report.
     *
     * @param task the original task description
     * @param taskType the classified type
     * @param plan the execution plan
     * @param results the step results
     * @param carryForward the combined data
     * @param validationReport the validation report JSON, or null
     * @param totalTimeMs total execution time
     * @return the complete report JSON
     */
    private static String buildTaskReport(String task, String taskType, List<PlanStep> plan, List<StepResult> results, JsonObject carryForward, String validationReport, long totalTimeMs) {
        JsonObject report = new JsonObject();
        report.addProperty("task", task);
        report.addProperty("taskType", taskType);
        report.addProperty("totalTimeMs", totalTimeMs);
        // Overall success
        boolean allSuccess = true;
        for (StepResult r : results) {
            if (!r.success) {
                allSuccess = false;
                break;
            }
        }
        report.addProperty("success", allSuccess);
        // Plan
        JsonArray planArray = new JsonArray();
        for (PlanStep ps : plan) {
            JsonObject p = new JsonObject();
            p.addProperty("step", ps.name);
            p.addProperty("runner", ps.runner);
            p.addProperty("description", ps.description);
            p.addProperty("optional", ps.optional);
            planArray.add(p);
        }
        report.add("plan", planArray);
        // Step results
        JsonArray stepsArray = new JsonArray();
        for (StepResult sr : results) {
            stepsArray.add(sr.toJson());
        }
        report.add("stepResults", stepsArray);
        // Validation
        if (validationReport != null) {
            try {
                report.add("validation", JsonParser.parseString(validationReport));
            } catch (Exception e) {
                report.addProperty("validationError", e.getMessage());
            }
        }
        // Combined data summary
        report.add("combinedData", carryForward);
        return GSON.toJson(report);
    }

    /**
     * Creates a standard error JSON.
     *
     * @param code the error code
     * @param message the error message
     * @return error JSON string
     */
    private static String errorJson(String code, String message) {
        JsonObject error = new JsonObject();
        error.addProperty("status", "error");
        JsonArray errors = new JsonArray();
        JsonObject err = new JsonObject();
        err.addProperty("code", code);
        err.addProperty("message", message);
        errors.add(err);
        error.add("errors", errors);
        return GSON.toJson(error);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Inner types
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * A step in an execution plan.
     */
    static class PlanStep {

        /**
         * Step name/identifier.
         */
        final String name;

        /**
         * Runner to execute.
         */
        final String runner;

        /**
         * Description of what this step does.
         */
        final String description;

        /**
         * Whether the step is optional (failure doesn't stop the plan).
         */
        final boolean optional;

        /**
         * Creates a plan step.
         *
         * @param name the step name
         * @param runner the runner name
         * @param description the description
         * @param optional whether optional
         */
        PlanStep(String name, String runner, String description, boolean optional) {
            this.name = name;
            this.runner = runner;
            this.description = description;
            this.optional = optional;
        }
    }

    /**
     * Result of executing a step.
     */
    static class StepResult {

        /**
         * Step name.
         */
        final String stepName;

        /**
         * Runner used.
         */
        final String runner;

        /**
         * Raw output JSON.
         */
        final String output;

        /**
         * Execution time in milliseconds.
         */
        final long timeMs;

        /**
         * Whether the step succeeded.
         */
        boolean success = true;

        /**
         * Error message if failed.
         */
        String errorMessage;

        /**
         * Creates a step result.
         *
         * @param stepName the step name
         * @param runner the runner name
         * @param output the raw output
         * @param timeMs the time in ms
         */
        StepResult(String stepName, String runner, String output, long timeMs) {
            this.stepName = stepName;
            this.runner = runner;
            this.output = output;
            this.timeMs = timeMs;
        }

        JsonObject toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
