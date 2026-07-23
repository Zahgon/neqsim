package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * bubblePointPressureFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class BubblePointPressureFlash extends ConstantDutyPressureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(BubblePointPressureFlash.class);

    /**
     * Constructor for bubblePointPressureFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public BubblePointPressureFlash(SystemInterface system) {
        super(system);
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
