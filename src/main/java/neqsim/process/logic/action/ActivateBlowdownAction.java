package neqsim.process.logic.action;

import neqsim.process.equipment.valve.BlowdownValve;
import neqsim.process.logic.LogicAction;

/**
 * Action to activate a blowdown valve.
 *
 * @author ESOL
 * @version 1.0
 */
public class ActivateBlowdownAction implements LogicAction {

    private final BlowdownValve valve;

    private boolean executed = false;

    /**
     * Creates an activate blowdown action.
     *
     * @param valve blowdown valve to activate
     */
    public ActivateBlowdownAction(BlowdownValve valve) {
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
