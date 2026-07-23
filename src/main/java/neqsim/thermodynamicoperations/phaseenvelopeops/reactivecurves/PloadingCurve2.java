package neqsim.thermodynamicoperations.phaseenvelopeops.reactivecurves;

import java.awt.FlowLayout;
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
 * pLoadingCurve2 class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PloadingCurve2 extends BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PloadingCurve2.class);

    SystemInterface system;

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

    double[] lnOldOldK;

    double[] lnK;

    double[] lnOldK;

    double[] oldDeltalnK;

    double[] deltalnK;

    double[] tm = { 1, 1 };

    double beta = 1e-5;

    // lowestGibbsEnergyPhase
    int lowestGibbsEnergyPhase = 0;

    JProgressBar monitor;

    JFrame mainFrame;

    JPanel mainPanel;

    double temp = 0;

    double pres = 0;

    double startPres = 0;

    double[][] points = new double[35][];

    boolean moreLines = false;

    int np = 0;

    // points[2] = new double[1000];
    int speceq = 0;

    /**
     * Constructor for pLoadingCurve2.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public PloadingCurve2(SystemInterface system) {
        this.system = system;
        lnOldOldK = new double[system.getPhases()[0].getNumberOfComponents()];
        lnOldK = new double[system.getPhases()[0].getNumberOfComponents()];
        lnK = new double[system.getPhases()[0].getNumberOfComponents()];
        oldDeltalnK = new double[system.getPhases()[0].getNumberOfComponents()];
        deltalnK = new double[system.getPhases()[0].getNumberOfComponents()];
        mainFrame = new JFrame("Progress Bar");
        mainPanel = new JPanel();
        mainPanel.setSize(200, 100);
        mainFrame.getContentPane().setLayout(new FlowLayout());
        mainPanel.setLayout(new FlowLayout());
        mainFrame.setSize(200, 100);
        monitor = new JProgressBar(0, 1000);
        monitor.setSize(200, 100);
        monitor.setStringPainted(true);
        mainPanel.add(monitor);
        mainFrame.getContentPane().add(mainPanel);
        mainFrame.setVisible(true);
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

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public void createNetCdfFile(String name) { NetCdf2D file = new NetCdf2D(); file.setOutputFileName(name);
   * file.setXvalues(points[0], "loading", ""); file.setYvalues(points[1], "total pressure", "");
   * file.setYvalues(points[2], " CO2 pressure", ""); for (int k = 0; k < system.getPhases()[1].getNumberOfComponents();
   * k++) { file.setYvalues(points[k + 3], "mol frac " + system.getPhases()[1].getComponent(k).getComponentName(), "");
   * file.setYvalues(points[k + 3 + system.getPhases()[1].getNumberOfComponents()], ("activity " +
   * system.getPhases()[1].getComponent(k).getComponentName()), ""); } file.createFile(); }
   */
    @Override
    public double[] get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
