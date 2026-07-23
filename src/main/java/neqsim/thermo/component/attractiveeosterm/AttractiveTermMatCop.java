package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermMatCop class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermMatCop extends AttractiveTermSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double orgpar = 0.0;

    /**
     * Constructor for AttractiveTermMatCop.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermMatCop(ComponentEosInterface component) {
        super(component);
        m = (0.48 + 1.574 * component.getAcentricFactor() - 0.175 * component.getAcentricFactor() * component.getAcentricFactor());
    }

    /**
     * Constructor for AttractiveTermMatCop.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     * @param params an array of type double
     */
    public AttractiveTermMatCop(ComponentEosInterface component, double[] params) {
        this(component);
        System.arraycopy(params, 0, this.parameters, 0, params.length);
        orgpar = parameters[0];
        if (Math.abs(parameters[0]) < 1e-12) {
            parameters[0] = m;
        }
    }

    @Override
    public AttractiveTermMatCop clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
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
