package neqsim.thermodynamicoperations.propertygenerator;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkCPAstatoil;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * OLGApropertyTableGeneratorWaterStudents class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class OLGApropertyTableGeneratorWaterStudents extends neqsim.thermodynamicoperations.BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(OLGApropertyTableGeneratorWaterStudents.class);

    SystemInterface thermoSystem = null;

    SystemInterface gasSystem = null;

    SystemInterface oilSystem = null;

    SystemInterface waterSystem = null;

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

    Matrix XMatrixgas;

    Matrix XMatrixoil;

    Matrix XMatrixwater;

    double[][] ROG = null;

    double maxPressure;

    double minPressure;

    double maxTemperature;

    double TLC;

    double GLW;

    double GL;

    double GW;

    double minTemperature;

    double VLS;

    double VWS;

    double LWS;

    double TC;

    double PC;

    double RSWTOB;

    double[][][] props;

    int nProps;

    String[] names;

    Matrix[] xcoef = new Matrix[9];

    String[] units;

    int temperatureSteps;

    int pressureSteps;

    boolean continuousDerivativesExtrapolation = true;

    boolean hasGasValues = false;

    boolean hasOilValues = false;

    boolean hasWaterValues = false;

    boolean[][][] hasValue;

    Matrix aMatrix = new Matrix(4, 4);

    Matrix s = new Matrix(1, 4);

    String fileName = "c:/Appl/OLGAneqsim.tab";

    /**
     * Constructor for OLGApropertyTableGeneratorWaterStudents.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public OLGApropertyTableGeneratorWaterStudents(SystemInterface system) {
        this.thermoSystem = system;
        thermoOps = new ThermodynamicOperations(thermoSystem);
        XMatrixgas = new Matrix(9, 4);
        XMatrixoil = new Matrix(9, 4);
        XMatrixwater = new Matrix(9, 4);
        gasSystem = new SystemSrkEos(298, 10);
        gasSystem.addComponent("methane", 1);
        // gasSystem.createDatabase(true);
        gasSystem.init(0);
        gasSystem.setNumberOfPhases(1);
        waterSystem = new SystemSrkCPAstatoil(298, 10);
        waterSystem.addComponent("water", 1);
        // waterSystem.createDatabase(true);
        waterSystem.init(0);
        waterSystem.setNumberOfPhases(1);
        oilSystem = new SystemSrkEos(298, 10);
        oilSystem.addComponent("nC10", 1);
        // oilSystem.createDatabase(true);
        oilSystem.init(0);
        oilSystem.setNumberOfPhases(1);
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
