package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermMollerup class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermMollerup extends AttractiveTermBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for AttractiveTermMollerup.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermMollerup(ComponentEosInterface component) {
        super(component);
    }

    /**
     * Constructor for AttractiveTermMollerup.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     * @param params an array of type double
     */
    public AttractiveTermMollerup(ComponentEosInterface component, double[] params) {
        this(component);
        System.arraycopy(params, 0, this.parameters, 0, params.length);
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AttractiveTermMollerup clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double alpha(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double aT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffalphaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffdiffalphaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffdiffaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
