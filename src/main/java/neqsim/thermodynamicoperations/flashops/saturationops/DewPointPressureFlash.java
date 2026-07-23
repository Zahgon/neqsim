package neqsim.thermodynamicoperations.flashops.saturationops;

import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * dewPointPressureFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class DewPointPressureFlash extends ConstantDutyTemperatureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for dewPointPressureFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public DewPointPressureFlash(SystemInterface system) {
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
