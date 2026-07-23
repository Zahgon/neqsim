package neqsim.process.logic.action;

import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.logic.LogicAction;

/**
 * Action to fully close a valve (0% opening).
 *
 * @author ESOL
 * @version 1.0
 */
public class CloseValveAction implements LogicAction {

    private final ThrottlingValve valve;

    private boolean executed = false;

    /**
     * Creates a close valve action.
     *
     * @param valve valve to close
     */
    public CloseValveAction(ThrottlingValve valve) {
        this.valve = valve;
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
}
