package neqsim.statistics.parameterfitting;

import neqsim.thermo.system.SystemInterface;

/**
 * Parameter adapter for fitting one binary interaction parameter on a thermodynamic system.
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class BinaryInteractionParameterAdapter implements ParameterUpdateAdapter {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private final transient SystemInterface system;

    private final String component1;

    private final String component2;

    private final FittingParameter parameter;

    /**
     * Creates a binary interaction parameter adapter.
     *
     * @param system thermodynamic system to update
     * @param component1 first component name
     * @param component2 second component name
     * @param parameter fitting parameter definition
     * @throws IllegalArgumentException if any required input is null
     */
    public BinaryInteractionParameterAdapter(SystemInterface system, String component1, String component2, FittingParameter parameter) {
        if (system == null) {
            throw new IllegalArgumentException("system cannot be null");
        }
        if (component1 == null || component2 == null) {
            throw new IllegalArgumentException("component names cannot be null");
        }
        if (parameter == null) {
            throw new IllegalArgumentException("parameter cannot be null");
        }
        this.system = system;
        this.component1 = component1;
        this.component2 = component2;
        this.parameter = parameter;
    }

    @Override
    public FittingParameter[] getParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void applyParameters(double[] parameterValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getComponent1() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getComponent2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
