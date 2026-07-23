package neqsim.thermodynamicoperations.flashops.saturationops;

import neqsim.thermo.system.SystemInterface;

/**
 * constantDutyPressureFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class ConstantDutyPressureFlash extends ConstantDutyFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for constantDutyPressureFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ConstantDutyPressureFlash(SystemInterface system) {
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

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
