package neqsim.process.logic.action;

import neqsim.process.equipment.splitter.Splitter;
import neqsim.process.logic.LogicAction;

/**
 * Action to set splitter split factors.
 *
 * @author ESOL
 * @version 1.0
 */
public class SetSplitterAction implements LogicAction {

    private final Splitter splitter;

    private final double[] splitFactors;

    private boolean executed = false;

    /**
     * Creates a set splitter action.
     *
     * @param splitter splitter to configure
     * @param splitFactors new split factors
     */
    public SetSplitterAction(Splitter splitter, double[] splitFactors) {
        this.splitter = splitter;
        this.splitFactors = splitFactors.clone();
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
