package neqsim.mcp.runners;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import neqsim.mcp.model.ApiEnvelope;

/**
 * Industrial deployment profiles for the NeqSim MCP server.
 *
 * <p>
 * Provides opinionated deployment modes that control which tools are exposed, whether human-approval gates are required
 * for execution tools, and which validation level is enforced. Each profile is designed for a specific industry use
 * case:
 * </p>
 *
 * <ul>
 * <li><b>DESKTOP_ENGINEER</b> — Full access for a single engineer working on studies.</li>
 * <li><b>STUDY_TEAM</b> — Collaborative mode with session isolation and audit logging.</li>
 * <li><b>DIGITAL_TWIN</b> — Read-heavy advisory mode for plant operations support.</li>
 * <li><b>ENTERPRISE</b> — Restricted mode with approval gates, rate limiting, and minimal execution tools.</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public final class IndustrialProfile {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Deployment mode for the MCP server.
     */
    public enum DeploymentMode {

        /**
         * Full access for a single engineer. All tools available.
         */
        DESKTOP_ENGINEER,
        /**
         * Collaborative mode with session isolation and audit logging.
         */
        STUDY_TEAM,
        /**
         * Read-heavy advisory mode for plant operations support.
         */
        DIGITAL_TWIN,
        /**
         * Restricted enterprise mode with approval gates and rate limiting.
         */
        ENTERPRISE
    }

    /**
     * Tool classification by risk level.
     */
    public enum ToolCategory {

        /**
         * Read-only tools that retrieve data or compute results without side effects.
         */
        ADVISORY,
        /**
         * Tools that run calculations — side-effect-free but computationally significant.
         */
        CALCULATION,
        /**
         * Tools that modify simulation state (sessions, variables, parameters).
         */
        EXECUTION,
        /**
         * Platform tools for security, plugins, multi-server — high governance needs.
         */
        PLATFORM
    }

    /**
     * Explicit trust tier for each tool. This separation is enforced in code, not just documented.
     */
    public enum ToolTier {

        /**
         * Tier 1 — Trusted core. Validated against NIST/experimental data, documented accuracy bounds, clear error
         * behavior. Available in all deployment modes including ENTERPRISE.
         */
        TRUSTED_CORE,
        /**
         * Tier 2 — Engineering advanced. Tested against literature/industry cases, suitable for screening studies.
         * Available in DESKTOP_ENGINEER and STUDY_TEAM.
         */
        ENGINEERING_ADVANCED,
        /**
         * Tier 3 — Experimental/research. Functional but limited validation, or high-autonomy tools that are hard to
         * validate. Available in DESKTOP_ENGINEER only.
         */
        EXPERIMENTAL
    }

    /**
     * System property for the initial MCP deployment profile.
     */
    private static final String MODE_PROPERTY = "neqsim.mcp.profile";

    /**
     * Environment variable for the initial MCP deployment profile.
     */
    private static final String MODE_ENV = "NEQSIM_MCP_PROFILE";

    /**
     * System property containing the admin token for governed runtime changes.
     */
    private static final String ADMIN_TOKEN_PROPERTY = "neqsim.mcp.adminToken";

    /**
     * Environment variable containing the admin token for governed runtime changes.
     */
    private static final String ADMIN_TOKEN_ENV = "NEQSIM_MCP_ADMIN_TOKEN";

    /**
     * One-shot approvals keyed by MCP tool name.
     */
    private static final Set<String> APPROVED_ONCE = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    /**
     * Active deployment mode.
     */
    private static volatile DeploymentMode activeMode = initialDeploymentMode();

    /**
     * Whether auto-validation is enforced on all calculation/execution tools.
     */
    private static volatile boolean autoValidationEnabled = true;

    /**
     * Whether human approval is required for execution tools.
     */
    private static volatile boolean approvalGateEnabled = false;

    /**
     * Private constructor — utility class.
     */
    private IndustrialProfile() {
    }

    /**
     * Determines the initial deployment mode from system property or environment.
     *
     * @return configured deployment mode, or {@link DeploymentMode#DESKTOP_ENGINEER} by default
     */
    private static DeploymentMode initialDeploymentMode() {
        String configured = System.getProperty(MODE_PROPERTY);
        if (configured == null || configured.trim().isEmpty()) {
            configured = System.getenv(MODE_ENV);
        }
        if (configured == null || configured.trim().isEmpty()) {
            return DeploymentMode.DESKTOP_ENGINEER;
        }
        try {
            return DeploymentMode.valueOf(configured.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return DeploymentMode.DESKTOP_ENGINEER;
        }
    }

    /**
     * Tool-to-category classification for all MCP tools.
     */
    private static final Map<String, ToolCategory> TOOL_CATEGORIES = buildToolCategories();

    /**
     * Tier 1 — Trusted core. Validated against NIST/experimental data, documented accuracy bounds, clear error behavior.
     * This is the smallest credible surface for enterprise adoption.
     */
    private static final Set<String> INDUSTRIAL_CORE = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("runFlash", "runProcess", "validateInput", "validateResults", "calculateStandard", "searchComponents", "getCapabilities", "getExample", "getSchema", "getPropertyTable", "getPhaseEnvelope", "getBenchmarkTrust", "checkToolAccess", "manageIndustrialProfile", "listSimulationUnits", "listUnitVariables", "getSimulationVariable", "compareSimulationStates", "diagnoseAutomation", "getAutomationLearningReport", "getProgress", "getAdjustableParameters")));

    /**
     * Tier 2 — Engineering advanced. Tested against literature/industry cases, suitable for screening studies and
     * engineering workflows. Available in DESKTOP_ENGINEER and STUDY_TEAM.
     */
    private static final Set<String> ENGINEERING_ADVANCED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("runPVT", "runPipeline", "runWaterHammer", "runRootCauseAnalysis", "runFlowAssurance", "runChemistry", "crossValidateModels", "runParametricStudy", "runBatch", "sizeEquipment", "compareProcesses", "generateReport", "generateVisualization", "queryDataCatalog", "setSimulationVariable", "saveSimulationState", "runMaterialsReview", "runOpenDrainReview", "runNorsokS001Clause10Review", "runOperationalStudy", "runRelief", "runLOPA", "runSIL", "runRiskMatrix", "runFlareNetwork", "runHAZOP", "runHazopScenario", "runBarrierRegister", "runSafetySystemPerformance", "runAgenticEngineering", "runProcessLoop", "designUtilities")));

    /**
     * Tier 3 — Experimental/research. Functional but limited validation, or high-autonomy tools that are difficult to
     * validate for industrial use. Available in DESKTOP_ENGINEER only.
     */
    private static final Set<String> EXPERIMENTAL_TOOLS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("runReservoir", "runFieldEconomics", "runDynamic", "runBioprocess", "solveTask", "composeWorkflow", "manageSession", "streamSimulation", "composeMultiServerWorkflow", "manageSecurity", "manageState", "manageValidationProfile", "runPlugin", "bridgeTaskWorkflow")));

    /**
     * Builds the tool-to-category mapping.
     *
     * @return unmodifiable map of tool name to category
     */
    private static Map<String, ToolCategory> buildToolCategories() {
        Map<String, ToolCategory> map = new LinkedHashMap<String, ToolCategory>();
        // Advisory tools — read-only, no side effects
        map.put("searchComponents", ToolCategory.ADVISORY);
        map.put("getCapabilities", ToolCategory.ADVISORY);
        map.put("getExample", ToolCategory.ADVISORY);
        map.put("getSchema", ToolCategory.ADVISORY);
        map.put("validateInput", ToolCategory.ADVISORY);
        map.put("validateResults", ToolCategory.ADVISORY);
        map.put("listSimulationUnits", ToolCategory.ADVISORY);
        map.put("listUnitVariables", ToolCategory.ADVISORY);
        map.put("getSimulationVariable", ToolCategory.ADVISORY);
        map.put("getAutomationLearningReport", ToolCategory.ADVISORY);
        map.put("diagnoseAutomation", ToolCategory.ADVISORY);
        map.put("getProgress", ToolCategory.ADVISORY);
        map.put("getBenchmarkTrust", ToolCategory.ADVISORY);
        map.put("checkToolAccess", ToolCategory.ADVISORY);
        map.put("manageIndustrialProfile", ToolCategory.ADVISORY);
        map.put("queryDataCatalog", ToolCategory.ADVISORY);
        map.put("generateReport", ToolCategory.ADVISORY);
        map.put("bridgeTaskWorkflow", ToolCategory.ADVISORY);
        map.put("getAdjustableParameters", ToolCategory.ADVISORY);
        // Calculation tools — compute results, no persistent state changes
        map.put("runFlash", ToolCategory.CALCULATION);
        map.put("runBatch", ToolCategory.CALCULATION);
        map.put("getPropertyTable", ToolCategory.CALCULATION);
        map.put("getPhaseEnvelope", ToolCategory.CALCULATION);
        map.put("runProcess", ToolCategory.CALCULATION);
        map.put("runPVT", ToolCategory.CALCULATION);
        map.put("runFlowAssurance", ToolCategory.CALCULATION);
        map.put("runChemistry", ToolCategory.CALCULATION);
        map.put("calculateStandard", ToolCategory.CALCULATION);
        map.put("runPipeline", ToolCategory.CALCULATION);
        map.put("runWaterHammer", ToolCategory.CALCULATION);
        map.put("runRootCauseAnalysis", ToolCategory.CALCULATION);
        map.put("runMaterialsReview", ToolCategory.CALCULATION);
        map.put("runOpenDrainReview", ToolCategory.CALCULATION);
        map.put("runNorsokS001Clause10Review", ToolCategory.CALCULATION);
        map.put("runReservoir", ToolCategory.CALCULATION);
        map.put("runFieldEconomics", ToolCategory.CALCULATION);
        map.put("runDynamic", ToolCategory.CALCULATION);
        map.put("runBioprocess", ToolCategory.CALCULATION);
        map.put("crossValidateModels", ToolCategory.CALCULATION);
        map.put("runParametricStudy", ToolCategory.CALCULATION);
        map.put("runProcessLoop", ToolCategory.CALCULATION);
        map.put("runAgenticEngineering", ToolCategory.CALCULATION);
        map.put("sizeEquipment", ToolCategory.CALCULATION);
        map.put("compareProcesses", ToolCategory.CALCULATION);
        map.put("designUtilities", ToolCategory.CALCULATION);
        map.put("generateVisualization", ToolCategory.CALCULATION);
        // Process safety tools (API 520/521, IEC 61508/61511, ISO 31000)
        map.put("runRelief", ToolCategory.CALCULATION);
        map.put("runLOPA", ToolCategory.CALCULATION);
        map.put("runSIL", ToolCategory.CALCULATION);
        map.put("runRiskMatrix", ToolCategory.CALCULATION);
        map.put("runFlareNetwork", ToolCategory.CALCULATION);
        map.put("runHAZOP", ToolCategory.CALCULATION);
        map.put("runHazopScenario", ToolCategory.CALCULATION);
        map.put("runBarrierRegister", ToolCategory.CALCULATION);
        map.put("runSafetySystemPerformance", ToolCategory.CALCULATION);
        // Execution tools — modify state, write data
        map.put("setSimulationVariable", ToolCategory.EXECUTION);
        map.put("saveSimulationState", ToolCategory.EXECUTION);
        map.put("compareSimulationStates", ToolCategory.EXECUTION);
        map.put("runOperationalStudy", ToolCategory.EXECUTION);
        map.put("manageSession", ToolCategory.EXECUTION);
        map.put("solveTask", ToolCategory.EXECUTION);
        map.put("composeWorkflow", ToolCategory.EXECUTION);
        // Platform tools — security, persistence, multi-server
        map.put("streamSimulation", ToolCategory.PLATFORM);
        map.put("composeMultiServerWorkflow", ToolCategory.PLATFORM);
        map.put("manageSecurity", ToolCategory.PLATFORM);
        map.put("manageState", ToolCategory.PLATFORM);
        map.put("manageValidationProfile", ToolCategory.PLATFORM);
        map.put("runPlugin", ToolCategory.PLATFORM);
        return Collections.unmodifiableMap(map);
    }

    public static DeploymentMode getActiveMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setActiveMode(DeploymentMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isToolAllowed(String toolName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks whether a tool is accessible in a specific deployment mode.
     *
     * @param toolName the MCP tool name
     * @param mode the deployment mode to evaluate
     * @return true if the tool is allowed in the supplied mode
     */
    private static boolean isToolAllowedInMode(String toolName, DeploymentMode mode) {
        switch(mode) {
            case DESKTOP_ENGINEER:
                // all tiers available — engineer chooses risk
                return true;
            case STUDY_TEAM:
                // Tier 1 + Tier 2 only; experimental and platform tools blocked
                return INDUSTRIAL_CORE.contains(toolName) || ENGINEERING_ADVANCED.contains(toolName);
            case DIGITAL_TWIN:
                // Advisory + Calculation from Tier 1 only — no write, no experimental
                ToolCategory cat = TOOL_CATEGORIES.get(toolName);
                return INDUSTRIAL_CORE.contains(toolName) && (cat == ToolCategory.ADVISORY || cat == ToolCategory.CALCULATION);
            case ENTERPRISE:
                // Tier 1 only
                return INDUSTRIAL_CORE.contains(toolName);
            default:
                return true;
        }
    }

    public static String enforceAccess(String toolName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String approveNextInvocation(String toolName, String adminToken) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isAdminAuthorized(String adminToken) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isAdminConfigured() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reads the configured administrator token.
     *
     * @return admin token from system property or environment, or null if absent
     */
    private static String getConfiguredAdminToken() {
        String token = System.getProperty(ADMIN_TOKEN_PROPERTY);
        if (token == null || token.isEmpty()) {
            token = System.getenv(ADMIN_TOKEN_ENV);
        }
        return token;
    }

    /**
     * Consumes a pending one-shot approval.
     *
     * @param toolName the tool being invoked
     * @return true if an approval was available and consumed
     */
    private static boolean consumeApproval(String toolName) {
        return APPROVED_ONCE.remove(toolName);
    }

    /**
     * Builds a standardized policy error response.
     *
     * @param status policy status string
     * @param toolName the MCP tool name
     * @param code policy reason code or tier name
     * @param reason human-readable reason
     * @param remediation recommended remediation
     * @return JSON policy response
     */
    private static String policyErrorJson(String status, String toolName, String code, String reason, String remediation) {
        JsonObject error = new JsonObject();
        error.addProperty("apiVersion", ApiEnvelope.API_VERSION);
        error.addProperty("status", status);
        error.addProperty("tool", toolName);
        error.addProperty("mode", activeMode.name());
        ToolTier tier = getToolTier(toolName);
        error.addProperty("tier", tier != null ? tier.name() : code);
        error.addProperty("reason", reason);
        error.addProperty("remediation", remediation);
        JsonObject data = new JsonObject();
        data.addProperty("mode", activeMode.name());
        data.addProperty("policyCode", code);
        data.addProperty("approvalRequired", "approval_required".equals(status));
        error.add("data", data);
        error.add("validation", ApiEnvelope.validationStatus(false, "policy", reason));
        error.add("qualityGate", ApiEnvelope.qualityGate("blocked", reason, true));
        error.add("warnings", new JsonArray());
        return GSON.toJson(error);
    }

    public static ToolTier getToolTier(String toolName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean requiresApproval(String toolName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isAutoValidationEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ToolCategory getToolCategory(String toolName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Set<String> getIndustrialCore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Set<String> getEngineeringAdvanced() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Set<String> getExperimentalTools() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String describeProfiles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns a human-readable description of a deployment mode.
     *
     * @param mode the deployment mode
     * @return description string
     */
    private static String getProfileDescription(DeploymentMode mode) {
        switch(mode) {
            case DESKTOP_ENGINEER:
                return "Full access for a single engineer. Core, advanced, and experimental " + "tools available with clear tier labeling. Auto-validation on. " + "No approval gates. Ideal for study work and exploration.";
            case STUDY_TEAM:
                return "Collaborative mode for engineering teams. Core and advanced tools " + "available. Session isolation and audit logging enabled. " + "Auto-validation enforced on all calculations.";
            case DIGITAL_TWIN:
                return "Advisory-only mode for plant operations support. Advisory and " + "calculation tools only — no direct plant control, no write-back to " + "operational systems, no autonomous action execution without separate " + "approval architecture. Ideal for operator decision support and " + "what-if analysis.";
            case ENTERPRISE:
                return "Restricted mode for governed deployments. Approved industrial core " + "tools only. Approval gates on all state-modifying operations. " + "Rate limiting and full audit logging. Recommended for enterprise integration.";
            default:
                return "Unknown mode";
        }
    }

    /**
     * Counts the number of tools allowed in a given mode.
     *
     * @param mode the deployment mode
     * @return count of allowed tools
     */
    private static int countAllowedTools(DeploymentMode mode) {
        int count = 0;
        for (String tool : TOOL_CATEGORIES.keySet()) {
            if (isToolAllowedInMode(tool, mode)) {
                count++;
            }
        }
        return count;
    }
}
