package neqsim.process.util.scenario;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import neqsim.process.logic.LogicState;
import neqsim.process.safety.ProcessSafetyScenario;
import neqsim.process.util.monitor.ScenarioKPI;

/**
 * Summary of scenario execution results.
 *
 * <p>
 * Captures:
 * <ul>
 * <li>Scenario name and configuration</li>
 * <li>Logic execution results</li>
 * <li>Errors and warnings</li>
 * <li>Performance metrics</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class ScenarioExecutionSummary {

    private final String scenarioName;

    private ProcessSafetyScenario scenario;

    private final List<String> errors = new ArrayList<>();

    private final List<String> warnings = new ArrayList<>();

    private final Map<String, LogicResult> logicResults = new HashMap<>();

    private long executionTimeMs;

    private boolean successful = true;

    private ScenarioKPI kpi;

    /**
     * Creates a new scenario execution summary.
     *
     * @param scenarioName name of the scenario
     */
    public ScenarioExecutionSummary(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public String getScenarioName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setScenario(ProcessSafetyScenario scenario) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyScenario getScenario() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addError(String error) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addWarning(String warning) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getErrors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addLogicResult(String logicName, LogicState finalState, String statusDescription) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, LogicResult> getLogicResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExecutionTime(long executionTimeMs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getExecutionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSuccessful() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKPI(ScenarioKPI kpi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ScenarioKPI getKPI() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Result of a logic sequence execution.
     */
    public static class LogicResult {

        private final LogicState finalState;

        private final String statusDescription;

        /**
         * Creates a logic result.
         *
         * @param finalState final state of the logic
         * @param statusDescription status description
         */
        public LogicResult(LogicState finalState, String statusDescription) {
            this.finalState = finalState;
            this.statusDescription = statusDescription;
        }

        public LogicState getFinalState() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getStatusDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
