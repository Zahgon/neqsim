package neqsim.process.util.report;

import java.util.HashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.processmodel.ProcessModel;
import neqsim.process.processmodel.ProcessModule;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.thermo.system.SystemInterface;

/**
 * Report class.
 *
 * @author even
 * @version $Id: $Id
 */
public class Report {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Report.class);

    ProcessSystem process = null;

    ProcessModel processmodel = null;

    ProcessEquipmentBaseClass processEquipment = null;

    SystemInterface fluid = null;

    /**
     * Constructor for Report.
     *
     * @param process a {@link neqsim.process.processmodel.ProcessSystem} object
     */
    public Report(ProcessSystem process) {
        this.process = process;
    }

    /**
     * Constructor for Report.
     *
     * @param processmodel a {@link neqsim.process.processmodel.ProcessModel} object
     */
    public Report(ProcessModel processmodel) {
        this.processmodel = processmodel;
    }

    /**
     * Constructor for Report.
     *
     * @param fluid a {@link neqsim.thermo.system.SystemInterface} object
     */
    public Report(SystemInterface fluid) {
        this.fluid = fluid;
    }

    /**
     * Constructor for Report.
     *
     * @param processEquipmentBaseClass a {@link neqsim.process.equipment.ProcessEquipmentBaseClass} object
     */
    public Report(ProcessEquipmentBaseClass processEquipmentBaseClass) {
        processEquipment = processEquipmentBaseClass;
    }

    /**
     * Constructor for Report.
     *
     * @param processModule a {@link neqsim.process.processmodel.ProcessModule} object
     */
    public Report(ProcessModule processModule) {
        // TODO Auto-generated constructor stub
    }

    /**
     * Constructor for Report.
     *
     * @param processModuleBaseClass a {@link neqsim.process.processmodel.ProcessModuleBaseClass} object
     */
    public Report(ProcessModuleBaseClass processModuleBaseClass) {
        // TODO Auto-generated constructor stub
    }

    public String generateJsonReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateJsonReport(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
