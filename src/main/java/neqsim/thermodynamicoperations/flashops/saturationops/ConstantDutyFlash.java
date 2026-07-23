package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Abstract constantDutyFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public abstract class ConstantDutyFlash implements ConstantDutyFlashInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ConstantDutyFlash.class);

    SystemInterface system;

    protected boolean superCritical = false;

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

    // lowestGibbsEnergyPhase
    int lowestGibbsEnergyPhase = 0;

    /**
     * Constructor for constantDutyFlash.
     */
    public ConstantDutyFlash() {
    }

    /**
     * Constructor for constantDutyFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ConstantDutyFlash(SystemInterface system) {
        this.system = system;
        lnOldOldK = new double[system.getPhases()[0].getNumberOfComponents()];
        lnOldK = new double[system.getPhases()[0].getNumberOfComponents()];
        lnK = new double[system.getPhases()[0].getNumberOfComponents()];
        oldDeltalnK = new double[system.getPhases()[0].getNumberOfComponents()];
        deltalnK = new double[system.getPhases()[0].getNumberOfComponents()];
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isSuperCritical() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSuperCritical(boolean superCritical) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addData(String name, double[][] data) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
