package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * PSFlash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class PSFlash extends QfuncFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Absolute entropy tolerance floor in J/K for total-system entropy residuals.
     */
    private static final double MIN_ENTROPY_TOLERANCE = 1.0e-5;

    /**
     * Entropy residual level where repeated non-improving iterations are numerical noise.
     */
    private static final double STAGNANT_ENTROPY_TOLERANCE = 1.0e-4;

    /**
     * Number of low-residual stagnant iterations allowed before accepting the solution.
     */
    private static final int STAGNANT_ITERATION_LIMIT = 5;

    double Sspec = 0;

    Flash tpFlash;

    int type = 0;

    /**
     * Constructor for PSFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Sspec a double
     * @param type a int
     */
    public PSFlash(SystemInterface system, double Sspec, int type) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Sspec = Sspec;
        this.type = type;
    }

    @Override
    public double calcdQdTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcdQdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double solveQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void onPhaseSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
