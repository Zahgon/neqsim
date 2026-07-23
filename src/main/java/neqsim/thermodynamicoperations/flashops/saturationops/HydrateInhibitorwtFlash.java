package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * HydrateInhibitorwtFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class HydrateInhibitorwtFlash extends ConstantDutyTemperatureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(HydrateInhibitorwtFlash.class);

    double wtfrac = 0.5;

    String inhibitor = "MEG";

    /**
     * Constructor for HydrateInhibitorwtFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param inhibitor a {@link java.lang.String} object
     * @param wtfr a double
     */
    public HydrateInhibitorwtFlash(SystemInterface system, String inhibitor, double wtfr) {
        super(system);
        wtfrac = wtfr;
        this.inhibitor = inhibitor;
    }

    public void stop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
