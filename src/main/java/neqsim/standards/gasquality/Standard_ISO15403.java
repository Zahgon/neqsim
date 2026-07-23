package neqsim.standards.gasquality;

import neqsim.thermo.system.SystemInterface;

/**
 * Standard_ISO15403 class.
 *
 * @author ESOL
 */
public class Standard_ISO15403 extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double NM;

    private double MON;

    /**
     * Constructor for Standard_ISO15403.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public Standard_ISO15403(SystemInterface thermoSystem) {
        super("Standard_ISO15403", "Natural gas — Natural gas for use as a compressed fuel for vehicles", thermoSystem);
    }

    private double getMolefraction(String name) {
        if (thermoSystem.getPhase(0).hasComponent(name)) {
            return thermoSystem.getComponent(name).getz();
        } else {
            return 0.0;
        }
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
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
