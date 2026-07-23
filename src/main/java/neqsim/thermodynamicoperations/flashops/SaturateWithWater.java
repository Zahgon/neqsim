package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkCPAstatoil;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SaturateWithWater class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class SaturateWithWater extends QfuncFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SaturateWithWater.class);

    Flash tpFlash;

    /**
     * Constructor for SaturateWithWater.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SaturateWithWater(SystemInterface system) {
        this.system = system;
        this.tpFlash = new TPflash(system);
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the index of the (first) aqueous phase in the system, or {@code -1} if no aqueous phase is present.
     *
     * @param sys the thermodynamic system to inspect
     * @return the phase index of the aqueous phase, or {@code -1} if none is present
     */
    private static int indexOfAqueousPhase(SystemInterface sys) {
        for (int p = 0; p < sys.getNumberOfPhases(); p++) {
            if (sys.getPhase(p).getType() == PhaseType.AQUEOUS) {
                return p;
            }
        }
        return -1;
    }

    /**
     * Runs the TP flash and recovers from a divergence near the water saturation point.
     *
     * <p>
     * On a {@link RuntimeException} the system is restored to the supplied last converged composition and a single
     * recovery flash is attempted, so that water saturation never propagates a flash failure up to the calling unit
     * operation. The point of divergence is JVM-dependent (JDK 8 transcendental math differs from newer JDKs).
     * </p>
     *
     * @param lastConvergedMoles absolute component mole numbers of the last converged state, as produced by
     * {@link #captureMoles(SystemInterface)}
     * @return {@code true} if the flash converged, {@code false} if it diverged and the last converged state was restored
     */
    private boolean runFlashSafely(double[] lastConvergedMoles) {
        try {
            tpFlash.run();
            return true;
        } catch (RuntimeException ex) {
            logger.warn("water saturation flash diverged near the saturation point; " + "restoring last converged state: " + ex.getMessage());
            restoreMoles(system, lastConvergedMoles);
            try {
                tpFlash.run();
            } catch (RuntimeException ex2) {
                logger.warn("recovery flash after water saturation divergence failed: " + ex2.getMessage());
            }
            return false;
        }
    }

    /**
     * Captures the current overall composition of a system as absolute component mole numbers.
     *
     * @param sys the thermodynamic system to snapshot
     * @return array of component mole numbers in component order
     */
    private static double[] captureMoles(SystemInterface sys) {
        double[] composition = sys.getMolarComposition();
        double totalMoles = sys.getNumberOfMoles();
        double[] moles = new double[composition.length];
        for (int k = 0; k < composition.length; k++) {
            moles[k] = composition[k] * totalMoles;
        }
        return moles;
    }

    /**
     * Restores a system to a previously captured set of absolute component mole numbers.
     *
     * @param sys the thermodynamic system to restore
     * @param moles array of component mole numbers in component order, as produced by
     * {@link #captureMoles(SystemInterface)}
     */
    private static void restoreMoles(SystemInterface sys, double[] moles) {
        sys.setMolarFlowRates(moles);
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
