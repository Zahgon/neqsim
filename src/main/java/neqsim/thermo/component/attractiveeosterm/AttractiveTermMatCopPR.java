package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermMatCopPR class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermMatCopPR extends AttractiveTermPr {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double orgpar = 0.0;

    boolean useStandardAlphaForSupercritical = true;

    /**
     * Constructor for AttractiveTermMatCopPR.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermMatCopPR(ComponentEosInterface component) {
        super(component);
        m = (0.37464 + 1.54226 * component.getAcentricFactor() - 0.26992 * component.getAcentricFactor() * component.getAcentricFactor());
        if (component.getName().equals("water")) {
            parameters[0] = 0.91256735118818810000000000;
            parameters[1] = -0.2872243639795234400000000;
            parameters[2] = 0.239526763058374250000000000;
        }
        if (component.getName().equals("TEG")) {
            parameters[0] = 1.051E0;
            parameters[1] = 2.945E0;
            parameters[2] = -5.982E0;
        }
    }

    /**
     * Constructor for AttractiveTermMatCopPR.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     * @param params an array of type double
     */
    public AttractiveTermMatCopPR(ComponentEosInterface component, double[] params) {
        this(component);
        System.arraycopy(params, 0, this.parameters, 0, params.length);
        orgpar = parameters[0];
        if (Math.abs(parameters[0]) < 1e-12) {
            parameters[0] = m;
        }
        if (component.getName().equals("water")) {
            parameters[0] = 0.91256735118818810000000000;
            parameters[1] = -0.2872243639795234400000000;
            parameters[2] = 0.239526763058374250000000000;
        }
        if (component.getName().equals("TEG")) {
            parameters[0] = 1.05E+00;
            parameters[1] = 2.95E+00;
            parameters[2] = -5.98E+00;
        }
    }

    @Override
    public AttractiveTermMatCopPR clone() {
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
