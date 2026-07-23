package neqsim.mcp.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Provenance metadata for every MCP calculation result.
 *
 * <p>
 * Provides trust-relevant context that agents and humans need to assess the credibility of a calculation result. Every
 * MCP response envelope should include a provenance block answering:
 * </p>
 * <ul>
 * <li>Which thermodynamic model (EOS) was used?</li>
 * <li>What mixing rule was applied?</li>
 * <li>What key assumptions were made?</li>
 * <li>Was the result directly computed or interpreted?</li>
 * <li>Did the calculation converge? What quality checks passed?</li>
 * <li>What are the known limitations of this calculation?</li>
 * </ul>
 *
 * <p>
 * This addresses the need for a formal trust model in agentic engineering workflows. An agent consuming NeqSim results
 * can inspect provenance to decide whether to present results as-is, add caveats, or request a more rigorous
 * calculation.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ResultProvenance {

    /**
     * The computation engine and version.
     */
    private String engine = "NeqSim";

    /**
     * The equation of state or thermodynamic model used.
     */
    private String thermodynamicModel;

    /**
     * Contract-friendly model alias for agent consumers.
     */
    private String model;

    /**
     * The mixing rule applied (e.g., "classic", "HV", "WS").
     */
    private String mixingRule;

    /**
     * The type of calculation performed (e.g., "TP flash", "process simulation").
     */
    private String calculationType;

    /**
     * Whether the result is a direct computation or derived/interpreted.
     */
    private String resultOrigin = "direct_computation";

    /**
     * Whether the calculation converged successfully.
     */
    private boolean converged = true;

    /**
     * Structured convergence details for agent consumers.
     */
    private Convergence convergence;

    /**
     * Benchmark trust level declared for the producing MCP tool.
     */
    private String benchmarkTrustLevel = "TESTED";

    /**
     * Validation checks that were applied and their results.
     */
    private List<String> validationsPassed;

    /**
     * Key assumptions made during the calculation.
     */
    private List<String> assumptions;

    /**
     * Known limitations that apply to this result.
     */
    private List<String> limitations;

    /**
     * Applicability warnings that should travel with the result.
     */
    private List<String> applicabilityWarnings;

    /**
     * Timestamp of the calculation (ISO-8601).
     */
    private String timestamp;

    /**
     * Computation time in milliseconds.
     */
    private long computationTimeMs;

    /**
     * Creates a new provenance instance with default values.
     */
    public ResultProvenance() {
        this.validationsPassed = new ArrayList<String>();
        this.assumptions = new ArrayList<String>();
        this.limitations = new ArrayList<String>();
        this.applicabilityWarnings = new ArrayList<String>();
        this.convergence = new Convergence(true, "Calculation converged or did not require iteration");
        this.timestamp = Instant.now().toString();
    }

    /**
     * Structured convergence metadata.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public static class Convergence {

        private final boolean converged;

        private final String message;

        /**
         * Creates convergence metadata.
         *
         * @param converged true if the calculation converged
         * @param message human-readable convergence summary
         */
        public Convergence(boolean converged, String message) {
            this.converged = converged;
            this.message = message;
        }

        public boolean isConverged() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getMessage() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public static ResultProvenance forFlash(String model, String flashType, String mixingRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ResultProvenance forProcess(String model, String mixingRule, int equipmentCount) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ResultProvenance forPropertyTable(String model, String sweepVariable, int pointCount) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ResultProvenance forPhaseEnvelope(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ResultProvenance forBatch(String model, int totalCases, int succeededCases) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addAssumption(String assumption) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addLimitation(String limitation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addValidationPassed(String validation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addApplicabilityWarning(String warning) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConverged(boolean converged) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComputationTimeMs(long ms) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setResultOrigin(String origin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermodynamicModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBenchmarkTrustLevel(String benchmarkTrustLevel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingRule(String rule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalculationType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEngine() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getThermodynamicModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCalculationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Convergence getConvergence() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAssumptions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getLimitations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getApplicabilityWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getBenchmarkTrustLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getResultOrigin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getValidationsPassed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTimestamp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getComputationTimeMs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
