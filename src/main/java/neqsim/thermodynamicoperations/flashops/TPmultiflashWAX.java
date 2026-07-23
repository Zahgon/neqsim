package neqsim.thermodynamicoperations.flashops;

import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * TPmultiflashWAX class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class TPmultiflashWAX extends TPflash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(TPmultiflashWAX.class);

    // SystemInterface clonedSystem;
    boolean multiPhaseTest = false;

    double[] dQdbeta;

    double[][] Qmatrix;

    double[] E;

    double Q = 0;

    boolean doStabilityAnalysis = true;

    /**
     * Constructor for TPmultiflashWAX.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public TPmultiflashWAX(SystemInterface system) {
        super(system);
    }

    /**
     * Constructor for TPmultiflashWAX.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public TPmultiflashWAX(SystemInterface system, boolean checkForSolids) {
        super(system, checkForSolids);
    }

    public void calcMultiPhaseBeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXY() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcE() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solveBeta(boolean updateFugacities) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void stabilityAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
