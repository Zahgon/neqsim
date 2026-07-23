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
 * OLGApropertyTableGeneratorWaterKeywordFormat class.
 *
 * @author Kjetil Raul
 * @version $Id: $Id
 */
public class OLGApropertyTableGeneratorWaterKeywordFormat extends neqsim.thermodynamicoperations.BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(OLGApropertyTableGeneratorWaterKeywordFormat.class);

    SystemInterface thermoSystem = null;

    ThermodynamicOperations thermoOps = null;

    double stdPres = ThermodynamicConstantsInterface.referencePressure;

    double stdPresATM = 1;

    double stdTemp = 288.15;

    double[] molfracs;

    double[] MW;

    double[] dens;

    String[] components;

    double GOR;

    double GLR;

    double stdGasDens;

    double stdLiqDens;

    double stdWatDens;

    double[] pressures;

    double[] temperatureLOG;

    double[] temperatures;

    double[] pressureLOG = null;

    // DROGDP, DROHLDP, DROGDT, DROHLDT;
    double[][] ROG = null;

    double[] bubP;

    double[] bubT;

    double[] dewP;

    double[] bubPLOG;

    double[] dewPLOG;

    double[] bubTLOG;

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

    double TCLOG;

    double PCLOG;

    double RSWTOB;

    double[][][] props;

    int nProps;

    String[] names;

    String[] units;

    String[] namesKeyword;

    /**
     * Constructor for OLGApropertyTableGeneratorWaterKeywordFormat.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public OLGApropertyTableGeneratorWaterKeywordFormat(SystemInterface system) {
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

    public void writeOLGAinpFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
