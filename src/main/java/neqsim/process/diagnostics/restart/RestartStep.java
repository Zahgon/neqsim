package neqsim.process.diagnostics.restart;

import java.io.Serializable;

/**
 * A single step in a restart sequence.
 *
 * <p>
 * Each step describes one action to take during restart, including the target equipment, the action to perform, any
 * preconditions that must be satisfied, and the recommended timing.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class RestartStep implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Priority level for restart steps.
     */
    public enum Priority {

        /**
         * Must be done first — safety-critical precondition.
         */
        CRITICAL,
        /**
         * High priority — required for process flow to resume.
         */
        HIGH,
        /**
         * Normal priority — standard restart action.
         */
        NORMAL,
        /**
         * Low priority — can be deferred after initial restart.
         */
        LOW
    }

    private final int sequenceNumber;

    private final String equipmentName;

    private final String action;

    private final String precondition;

    private final double recommendedDelaySeconds;

    private final Priority priority;

    private final String notes;

    /**
     * Creates a restart step.
     *
     * @param sequenceNumber order in the restart sequence (1-based)
     * @param equipmentName target equipment name
     * @param action description of the action to take
     * @param precondition precondition that must be met before this step (may be null)
     * @param recommendedDelaySeconds recommended delay after the previous step completes
     * @param priority priority level
     * @param notes additional notes or warnings (may be null)
     */
    public RestartStep(int sequenceNumber, String equipmentName, String action, String precondition, double recommendedDelaySeconds, Priority priority, String notes) {
        this.sequenceNumber = sequenceNumber;
        this.equipmentName = equipmentName;
        this.action = action;
        this.precondition = precondition;
        this.recommendedDelaySeconds = recommendedDelaySeconds;
        this.priority = priority;
        this.notes = notes;
    }

    public int getSequenceNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipmentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getAction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPrecondition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecommendedDelaySeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Priority getPriority() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getNotes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
