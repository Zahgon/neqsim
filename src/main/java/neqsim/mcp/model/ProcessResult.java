package neqsim.mcp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import neqsim.process.processmodel.ProcessModel;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Typed result model for process simulations.
 *
 * <p>
 * Contains the simulation report JSON, either a process system or process model reference (for further Java-side
 * inspection), and the process/model names. This is the typed counterpart for the JSON returned by
 * {@code ProcessRunner.run(String)}.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ProcessResult {

    private final String processSystemName;

    private final transient ProcessSystem processSystem;

    private final String processModelName;

    private final transient ProcessModel processModel;

    private final List<String> areaNames;

    private final String reportJson;

    /**
     * Creates a process result.
     *
     * @param processSystemName the process system name
     * @param processSystem the process system reference (transient - not serialized)
     * @param reportJson the simulation report as JSON string
     */
    public ProcessResult(String processSystemName, ProcessSystem processSystem, String reportJson) {
        this.processSystemName = processSystemName;
        this.processSystem = processSystem;
        this.processModelName = null;
        this.processModel = null;
        this.areaNames = Collections.emptyList();
        this.reportJson = reportJson;
    }

    /**
     * Creates a process-model result.
     *
     * @param processModelName the process model name
     * @param processModel the process model reference (transient - not serialized)
     * @param reportJson the simulation report as JSON string
     * @param areaNames area names included in the model
     */
    public ProcessResult(String processModelName, ProcessModel processModel, String reportJson, List<String> areaNames) {
        this.processSystemName = null;
        this.processSystem = null;
        this.processModelName = processModelName;
        this.processModel = processModel;
        this.areaNames = areaNames != null ? new ArrayList<String>(areaNames) : Collections.<String>emptyList();
        this.reportJson = reportJson;
    }

    public String getProcessSystemName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem getProcessSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getProcessModelName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessModel getProcessModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAreaNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProcessModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getReportJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
