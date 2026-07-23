package neqsim.process.logic.action;

import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.logic.LogicAction;

/**
 * Action to fully open a valve (100% opening).
 *
 * @author ESOL
 * @version 1.0
 */
public class OpenValveAction implements LogicAction {

    private final ThrottlingValve valve;

    private boolean executed = false;

    /**
     * Creates an open valve action.
     *
     * @param valve valve to open
     */
    public OpenValveAction(ThrottlingValve valve) {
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
