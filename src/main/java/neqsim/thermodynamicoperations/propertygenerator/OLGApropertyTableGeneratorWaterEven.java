package neqsim.thermodynamicoperations.propertygenerator;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * OLGApropertyTableGeneratorWaterEven class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class OLGApropertyTableGeneratorWaterEven extends neqsim.thermodynamicoperations.BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(OLGApropertyTableGeneratorWaterEven.class);

    SystemInterface thermoSystem = null;

    ThermodynamicOperations thermoOps = null;

    double[] pressures;

    double[] temperatureLOG;

    double[] temperatures;

    double[] pressureLOG = null;

    double[] bubP;

    double[] bubT;

    double[] dewP;

    double[] bubPLOG;

    double[] dewPLOG;

    double[][] ROG = null;

    double TC;

    double PC;

    double RSWTOB;

    double[][][] props;

    int nProps;

    String[] names;

    String[] units;

    int temperatureSteps;

    int pressureSteps;

    boolean continuousDerivativesExtrapolation = true;

    boolean hasGasValues = false;

    boolean hasOilValues = false;

    boolean hasWaterValues = false;

    boolean[][][] hasValue;

    String fileName = "c:/temp/OLGAneqsim.tab";

    /**
     * Constructor for OLGApropertyTableGeneratorWaterEven.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public OLGApropertyTableGeneratorWaterEven(SystemInterface system) {
        this.thermoSystem = system;
        thermoOps = new ThermodynamicOperations(thermoSystem);
    }

    public void setFileName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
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

    public double[] calcBubP(double[] temperatures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcDewP(double[] temperatures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcBubT(double[] pressures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcRSWTOB() {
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

    public void writeOLGAinpFile2(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void writeOLGAinpFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void extrapolateTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
