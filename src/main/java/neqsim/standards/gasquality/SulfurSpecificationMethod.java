package neqsim.standards.gasquality;

import neqsim.thermo.system.SystemInterface;

/**
 * SulfurSpecificationMethod class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class SulfurSpecificationMethod extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    String unit = "ppm";

    double H2Scontent = 0.0;

    /**
     * Constructor for SulfurSpecificationMethod.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SulfurSpecificationMethod(SystemInterface thermoSystem) {
        super("SulfurSpecificationMethod", "Sulfur Specification Method", thermoSystem);
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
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
