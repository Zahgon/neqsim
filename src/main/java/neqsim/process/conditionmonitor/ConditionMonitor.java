package neqsim.process.conditionmonitor;

import java.util.ArrayList;
import neqsim.process.processmodel.ProcessSystem;

/**
 * ConditionMonitor class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class ConditionMonitor implements java.io.Serializable, Runnable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    ProcessSystem refprocess = null;

    ProcessSystem process = null;

    String report;

    /**
     * Constructor for ConditionMonitor.
     */
    public ConditionMonitor() {
    }

    /**
     * Constructor for ConditionMonitor.
     *
     * @param refprocess a {@link neqsim.process.processmodel.ProcessSystem} object
     */
    public ConditionMonitor(ProcessSystem refprocess) {
        this.refprocess = refprocess;
        process = refprocess.copy();
    }

    public void conditionAnalysis(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void conditionAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem getProcess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
