package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * PSFlashGERG2008 class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class PSFlashGERG2008 extends QfuncFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PSFlashGERG2008.class);

    double Sspec = 0;

    Flash tpFlash;

    double entropy_GERG2008 = 0.0;

    double cP_GERG2008 = 0.0;

    /**
     * Constructor for PSFlashGERG2008.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Sspec a double
     */
    public PSFlashGERG2008(SystemInterface system, double Sspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Sspec = Sspec;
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

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
