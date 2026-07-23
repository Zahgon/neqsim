/*
 * HPTphaseEnvelope.java
 *
 * Created on 14. oktober 2000, 21:59
 */
package neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops;

import java.awt.FlowLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.BaseOperation;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * HPTphaseEnvelope class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class HPTphaseEnvelope extends BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(HPTphaseEnvelope.class);

    double[][] points = new double[10][10];

    SystemInterface system;

    ThermodynamicOperations testOps;

    JProgressBar monitor;

    JFrame mainFrame;

    JPanel mainPanel;

    double startPressure = 1;

    double endPressure = 0;

    double startTemperature = 160;

    double endTemperature = 0;

    /**
     * Constructor for HPTphaseEnvelope.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public HPTphaseEnvelope(SystemInterface system) {
        testOps = new ThermodynamicOperations(system);
        this.system = system;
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

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
