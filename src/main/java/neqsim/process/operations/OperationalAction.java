package neqsim.process.operations;

import java.io.Serializable;

/**
 * Describes one plant-agnostic operation to apply to a NeqSim process model.
 *
 * <p>
 * Actions are intentionally small and map to existing NeqSim capabilities: automation writes, valve-opening logic
 * actions, steady-state runs, field-input application, and transient steps.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class OperationalAction implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Supported operational action types.
     */
    public enum ActionType {

        /**
         * Write a value through ProcessAutomation.
         */
        SET_VARIABLE,
        /**
         * Set a throttling valve opening percentage.
         */
        SET_VALVE_OPENING,
        /**
         * Apply field-input measurement values to the process.
         */
        APPLY_FIELD_INPUTS,
        /**
         * Run a steady-state process calculation.
         */
        RUN_STEADY_STATE,
        /**
         * Run one or more transient process time steps.
         */
        RUN_TRANSIENT
    }

    private final ActionType type;

    private final String target;

    private final double value;

    private final String unit;

    private final double durationSeconds;

    private final double timeStepSeconds;

    private final String description;

    /**
     * Creates an action.
     *
     * @param type action type
     * @param target action target such as an automation address or valve name
     * @param value action value
     * @param unit engineering unit for the value
     * @param durationSeconds transient duration in seconds
     * @param timeStepSeconds transient time step in seconds
     * @param description human-readable description
     */
    private OperationalAction(ActionType type, String target, double value, String unit, double durationSeconds, double timeStepSeconds, String description) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        this.type = type;
        this.target = clean(target);
        this.value = value;
        this.unit = clean(unit);
        this.durationSeconds = durationSeconds;
        this.timeStepSeconds = timeStepSeconds;
        this.description = clean(description);
    }

    public static OperationalAction setVariable(String address, double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static OperationalAction setValveOpening(String valveName, double percentOpen) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static OperationalAction applyFieldInputs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static OperationalAction runSteadyState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static OperationalAction runTransient(double durationSeconds, double timeStepSeconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ActionType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTarget() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDurationSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTimeStepSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Cleans nullable text to a trimmed non-null value.
     *
     * @param text text to clean
     * @return trimmed text or empty string
     */
    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }
}
