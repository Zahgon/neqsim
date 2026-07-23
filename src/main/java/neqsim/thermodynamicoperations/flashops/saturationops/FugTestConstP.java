package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.datapresentation.jfreechart.Graph2b;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkSchwartzentruberEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * FugTestConstP class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FugTestConstP extends ConstantDutyTemperatureFlash implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FugTestConstP.class);

    public double temp = 0.0;

    public double pres = 0.0;

    public SystemInterface testSystem;

    public SystemInterface testSystem2;

    public ThermodynamicOperations testOps;

    public ThermodynamicOperations testOps2;

    public int compNumber = 0;

    public String compName;

    public boolean compNameGiven = false;

    /**
     * Constructor for FugTestConstP.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public FugTestConstP(SystemInterface system) {
        this.testSystem = system;
        this.testOps = new ThermodynamicOperations(testSystem);
        this.pres = testSystem.getPressure();
    }

    /**
     * Constructor for FugTestConstP.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pres a double
     */
    public FugTestConstP(SystemInterface system, double pres) {
        this.testSystem = system;
        this.testOps = new ThermodynamicOperations(testSystem);
        this.pres = pres;
    }

    // initializing reference system for pure vapor fugacity
    public void initTestSystem2(int K) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // end run
    @Override
    public void printToFile(String FileName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
