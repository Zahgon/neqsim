package neqsim.thermodynamicoperations.propertygenerator;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * OLGApropertyTableGenerator class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class OLGApropertyTableGenerator extends neqsim.thermodynamicoperations.BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(OLGApropertyTableGenerator.class);

    SystemInterface thermoSystem = null;

    ThermodynamicOperations thermoOps = null;

    double[] pressures;

    double[] temperatureLOG;

    double[] temperatures;

    double[] pressureLOG = null;

    double[][] ROG = null;

    double[][] DROGDP;

    double[][] DROHLDP;

    double[][] DROGDT;

    double[][] DROHLDT;

    double[][] ROL;

    double[][] CPG;

    double[][] CPHL;

    double[][] HG;

    double[][] HHL;

    double[][] TCG;

    double[][] TCHL;

    double[][] VISG;

    double[][] VISHL;

    double[][] SIGGHL;

    double[][] SEG;

    double[][] SEHL;

    double[][] RS;

    double TC;

    double PC;

    /**
     * Constructor for OLGApropertyTableGenerator.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public OLGApropertyTableGenerator(SystemInterface system) {
        this.thermoSystem = system;
        thermoOps = new ThermodynamicOperations(thermoSystem);
    }

    public void setPressureRange(double minPressure, double maxPressure, int numberOfSteps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureRange(double minTemperature, double maxTemperature, int numberOfSteps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPhaseEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeOLGAinpFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
