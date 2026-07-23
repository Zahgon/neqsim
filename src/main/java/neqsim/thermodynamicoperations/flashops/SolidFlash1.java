package neqsim.thermodynamicoperations.flashops;

import static neqsim.thermo.ThermodynamicModelSettings.phaseFractionMinimumLimit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * SolidFlash1 class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SolidFlash1 extends TPflash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SolidFlash1.class);

    // SystemInterface clonedSystem;
    boolean multiPhaseTest = false;

    double[] dQdbeta;

    double[][] Qmatrix;

    double[] E;

    double Q = 0;

    int solidsNumber = 0;

    int solidIndex = 0;

    double totalSolidFrac = 0.0;

    // 1 = active; 0 = inactive
    int[] FluidPhaseActiveDescriptors;

    /**
     * Constructor for SolidFlash1.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SolidFlash1(SystemInterface system) {
        super(system);
    }

    public void calcMultiPhaseBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXY() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcE() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcQbeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcGradientAndHesian() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solveBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkGibbs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolidBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int checkAndAddSolidPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solvebeta1() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
