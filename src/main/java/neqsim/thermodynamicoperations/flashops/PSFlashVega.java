package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * PSFlashVega class.
 *
 * @author victorigi99
 * @version $Id: $Id
 */
public class PSFlashVega extends QfuncFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PSFlashVega.class);

    double Sspec = 0;

    Flash tpFlash;

    double entropy_Vega = 0.0;

    double cP_Vega = 0.0;

    /**
     * Constructor for PSFlashVega.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Sspec a double
     */
    public PSFlashVega(SystemInterface system, double Sspec) {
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
