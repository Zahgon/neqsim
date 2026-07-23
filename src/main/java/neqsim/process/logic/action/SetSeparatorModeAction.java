package neqsim.process.logic.action;

import neqsim.process.equipment.separator.Separator;
import neqsim.process.logic.LogicAction;

/**
 * Action to set separator calculation mode (steady-state vs transient).
 *
 * @author ESOL
 * @version 1.0
 */
public class SetSeparatorModeAction implements LogicAction {

    private final Separator separator;

    private final boolean steadyState;

    private boolean executed = false;

    /**
     * Creates a set separator mode action.
     *
     * @param separator separator to configure
     * @param steadyState true for steady-state, false for transient
     */
    public SetSeparatorModeAction(Separator separator, boolean steadyState) {
        this.separator = separator;
        this.steadyState = steadyState;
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

    public boolean isSteadyState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
