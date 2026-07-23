/*
 * pTphaseEnvelope.java
 *
 * Created on 14. oktober 2000, 21:59 Updated on May 2019, by Nefeli
 */
package neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops;

import java.text.DecimalFormat;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.datapresentation.jfreechart.Graph2b;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.BaseOperation;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * pTphaseEnvelope class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class PTphaseEnvelope extends BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PTphaseEnvelope.class);

    /**
     * Maximum number of phase envelope points.
     */
    private static final int MAX_NUMBER_OF_POINTS = 10000;

    /**
     * Maximum number of attempts when estimating the first point.
     */
    private static final int FIRST_POINT_ATTEMPTS = 5;

    /**
     * Temperature step (K) used when searching for the first point.
     */
    private static final double FIRST_POINT_STEP = 2.0;

    /**
     * Constant in the Wilson K-value correlation.
     */
    private static final double WILSON_CONST = 5.373;

    /**
     * Maximum iterations used when solving Wilson temperature estimate.
     */
    private static final int MAX_WILSON_ITERATIONS = 1000;

    /**
     * Maximum index for envelope iteration.
     */
    private static final int MAX_ENVELOPE_ITERATIONS = MAX_NUMBER_OF_POINTS - 20;

    double maxPressure = 1000.0;

    double minPressure = 1.0;

    double[][] copiedPoints = null;

    Graph2b graph2 = null;

    SystemInterface system;

    boolean bubblePointFirst = true;

    boolean hascopiedPoints = false;

    double[] cricondenTherm = new double[3];

    double[] cricondenBar = new double[3];

    double[] cricondenThermX = new double[100];

    double[] cricondenThermY = new double[100];

    double[] cricondenBarX = new double[100];

    double[] cricondenBarY = new double[100];

    double phaseFraction = 1e-10;

    int i;

    int j = 0;

    int nummer = 0;

    int iterations = 0;

    int maxNumberOfIterations = 10000;

    double gibbsEnergy = 0;

    double gibbsEnergyOld = 0;

    double Kold;

    double deviation = 0;

    double g0 = 0;

    double g1 = 0;

    double lowPres = 1.0;

    double[] lnOldOldK;

    double[] lnK;

    boolean outputToFile = false;

    double[] lnOldK;

    double[] lnKwil;

    double[] oldDeltalnK;

    double[] deltalnK;

    double[] tm = { 1, 1 };

    double beta = 1e-5;

    // lowestGibbsEnergyPhase
    int lowestGibbsEnergyPhase = 0;

    JProgressBar monitor;

    JFrame mainFrame;

    String fileName = "c:/file";

    JPanel mainPanel;

    double temp = 0;

    double pres = 0;

    double startPres = 0;

    double[][] points = new double[2][];

    double[] pointsH;

    double[][] pointsH2 = new double[4][];

    double[] pointsV;

    double[][] pointsV2 = new double[4][];

    double[] pointsS;

    double[][] pointsS2 = new double[4][];

    public double[][] points2 = new double[4][];

    double[][] points3 = new double[8][];

    boolean moreLines = false;

    boolean restart = true;

    int np = 0;

    // points[2] = new double[1000];
    int speceq = 0;

    String[] navn = { "bubble point", "dew point", "bubble point", "dew point", "dew points" };

    int npfirst;

    int ncrfirst;

    double Tcfirst;

    double Pcfirst;

    double Tmin = 0.0;

    double[] cricondenThermfirst = new double[3];

    double[] cricondenBarfirst = new double[3];

    double[] cricondenThermXfirst = new double[100];

    double[] cricondenThermYfirst = new double[100];

    double[] cricondenBarXfirst = new double[100];

    double[] cricondenBarYfirst = new double[100];

    /**
     * Constructor for pTphaseEnvelope.
     */
    public PTphaseEnvelope() {
    }

    /**
     * Constructor for pTphaseEnvelope.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param name a {@link java.lang.String} object
     * @param phaseFraction a double
     * @param lowPres a double
     * @param bubfirst a boolean
     */
    public PTphaseEnvelope(SystemInterface system, String name, double phaseFraction, double lowPres, boolean bubfirst) {
        this.bubblePointFirst = bubfirst;
        if (name != null) {
            outputToFile = true;
            fileName = name;
        }
        this.system = system;
        this.phaseFraction = phaseFraction;
        lnOldOldK = new double[system.getPhase(0).getNumberOfComponents()];
        lnOldK = new double[system.getPhase(0).getNumberOfComponents()];
        lnK = new double[system.getPhase(0).getNumberOfComponents()];
        this.lowPres = lowPres;
        oldDeltalnK = new double[system.getPhase(0).getNumberOfComponents()];
        deltalnK = new double[system.getPhase(0).getNumberOfComponents()];
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double[] removeZeroValues(double[] values) {
        if (values == null) {
            return new double[0];
        }
        int count = 0;
        for (double val : values) {
            if (val != 0.0) {
                count++;
            }
        }
        double[] result = new double[count];
        int idx = 0;
        for (double val : values) {
            if (val != 0.0) {
                result[idx++] = val;
            }
        }
        return result;
    }

    public void calcHydrateLine() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addData(String name, double[][] data) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isBubblePointFirst() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBubblePointFirst(boolean bubblePointFirst) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double tempKWilson(double beta, double P) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
