package neqsim.thermodynamicoperations.flashops;

import static neqsim.thermo.ThermodynamicModelSettings.phaseFractionMinimumLimit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * SolidFlash class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SolidFlash extends TPflash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SolidFlash.class);

    // SystemInterface clonedSystem;
    boolean multiPhaseTest = false;

    double[] dQdbeta;

    double[][] Qmatrix;

    double[] E;

    double Q = 0;

    int solidComponent = 0;

    boolean hasRemovedPhase = false;

    boolean secondTime = false;

    /**
     * Constructor for SolidFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SolidFlash(SystemInterface system) {
        super(system);
    }

    public void setSolidComponent(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for SolidFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SolidFlash(SystemInterface system, boolean checkForSolids) {
        super(system, checkForSolids);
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

    public void solveBeta(boolean ideal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkGibbs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcSolidBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
