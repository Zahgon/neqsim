package neqsim.process.operations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;

/**
 * Result from executing an {@link OperationalScenario}.
 *
 * <p>
 * The result records action-level log messages, errors, warnings, and before/after values for manipulated variables so
 * reports can trace what changed in the process model.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class OperationalScenarioResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String scenarioName;

    private final List<String> actionLog = new ArrayList<String>();

    private final List<String> warnings = new ArrayList<String>();

    private final List<String> errors = new ArrayList<String>();

    private final Map<String, Double> beforeValues = new LinkedHashMap<String, Double>();

    private final Map<String, Double> afterValues = new LinkedHashMap<String, Double>();

    /**
     * Creates a scenario result.
     *
     * @param scenarioName scenario name
     */
    public OperationalScenarioResult(String scenarioName) {
        this.scenarioName = scenarioName == null ? "" : scenarioName;
    }

    public void addActionLog(String message) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addWarning(String warning) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addError(String error) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void putBeforeValue(String address, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void putAfterValue(String address, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getScenarioName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getActionLog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getErrors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getBeforeValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getAfterValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSuccessful() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
