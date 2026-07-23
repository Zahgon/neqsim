package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AtractiveTermMatCopPRUMRNew class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AtractiveTermMatCopPRUMRNew extends AttractiveTermMatCopPRUMR {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double orgpar = 0.0;

    boolean useStandardAlphaForSupercritical = false;

    /**
     * Constructor for AtractiveTermMatCopPRUMRNew.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AtractiveTermMatCopPRUMRNew(ComponentEosInterface component) {
        super(component);
        m = (0.384401 + 1.52276 * component.getAcentricFactor() - 0.213808 * component.getAcentricFactor() * component.getAcentricFactor() + 0.034616 * Math.pow(component.getAcentricFactor(), 3.0) - 0.001976 * Math.pow(component.getAcentricFactor(), 4.0));
    }

    /**
     * Constructor for AtractiveTermMatCopPRUMRNew.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     * @param params an array of type double
     */
    public AtractiveTermMatCopPRUMRNew(ComponentEosInterface component, double[] params) {
        this(component);
        parameters = new double[params.length];
        System.arraycopy(params, 0, this.parameters, 0, params.length);
        orgpar = parameters[0];
        if (Math.abs(parameters[0]) < 1e-12) {
            parameters[0] = m;
        }
        // add MC parameters manually
        if (component.getName().equals("ethane")) {
            parameters[0] = 0.498809;
            parameters[1] = 0.115568;
            parameters[2] = -0.040775;
            parameters[3] = -0.057788;
            parameters[4] = 0.017702;
        }
        // if (component.getName().equals("water")) {
        // parameters[0] = 0.91256735118818810000000000;
        // parameters[1] = -0.2872243639795234400000000;
        // parameters[2] = 0.239526763058374250000000000;
        // parameters[3] = 0.0;
        // parameters[4] = 0.0;
        // }
        if (component.getName().equals("water")) {
            parameters[0] = 0.9130000000000;
            parameters[1] = -0.2870000000;
            parameters[2] = 0.239500000000;
            parameters[3] = -4.0;
            parameters[4] = 7.0;
        }
        if (component.getName().equals("nitrogen")) {
            parameters[0] = 0.43635;
            parameters[1] = 0;
            parameters[2] = 0;
            parameters[3] = 0.0;
            parameters[4] = 0.0;
        }
        if (component.getName().equals("methane")) {
            parameters[0] = 0.386575;
            parameters[1] = 0.016011;
            parameters[2] = -0.017371;
            parameters[3] = 0.011761;
            parameters[4] = 0.020786;
        }
    }

    @Override
    public AtractiveTermMatCopPRUMRNew clone() {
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
