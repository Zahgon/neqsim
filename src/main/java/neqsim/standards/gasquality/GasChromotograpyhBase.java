package neqsim.standards.gasquality;

import neqsim.thermo.system.SystemInterface;

/**
 * GasChromotograpyhBase class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class GasChromotograpyhBase extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    String unit = "mol%";

    /**
     * Constructor for GasChromotograpyhBase.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public GasChromotograpyhBase(SystemInterface thermoSystem) {
        super("gas chromotography", "Gas composition", thermoSystem);
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String componentName, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
