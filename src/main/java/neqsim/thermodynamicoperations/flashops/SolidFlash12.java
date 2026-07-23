/*
 * SolidFlash12.java
 *
 * Created on 2. oktober 2000, 22:26
 */
package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * SolidFlash12 class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SolidFlash12 extends TPflash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SolidFlash12.class);

    // SystemInterface clonedSystem;
    boolean multiPhaseTest = false;

    double[] dQdbeta;

    double[][] Qmatrix;

    double[] E;

    double Q = 0;

    int solidsNumber = 0;

    int solidIndex = 0;

    /**
     * Constructor for SolidFlash12.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SolidFlash12(SystemInterface system) {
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

    public void solveBeta() {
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

    public int checkAndAddSolidPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solvebeta1() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
