package neqsim.process.logic.action;

import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.logic.LogicAction;

/**
 * Action to set valve opening percentage.
 *
 * @author ESOL
 * @version 1.0
 */
public class SetValveOpeningAction implements LogicAction {

    private final ThrottlingValve valve;

    private final double targetOpening;

    private boolean executed = false;

    /**
     * Creates a set valve opening action.
     *
     * @param valve valve to control
     * @param targetOpening target opening percentage (0-100)
     */
    public SetValveOpeningAction(ThrottlingValve valve, double targetOpening) {
        this.valve = valve;
        this.targetOpening = Math.max(0.0, Math.min(100.0, targetOpening));
    }

    @Override
    public void execute() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isComplete() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getTargetName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTargetOpening() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
