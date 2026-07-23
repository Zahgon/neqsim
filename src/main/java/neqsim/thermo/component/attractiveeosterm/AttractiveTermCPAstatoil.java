package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermCPAstatoil class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermCPAstatoil extends AttractiveTermSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double orgpar = 0.0;

    /**
     * Constructor for AttractiveTermCPAstatoil.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermCPAstatoil(ComponentEosInterface component) {
        super(component);
        m = (0.48 + 1.574 * component.getAcentricFactor() - 0.176 * component.getAcentricFactor() * component.getAcentricFactor());
        if (component.getName().equals("waterG")) {
            parameters[0] = 0.7892765953;
            parameters[1] = -1.0606510837;
            parameters[2] = 2.2071936510;
        } else if (component.getName().equals("MEG2")) {
            parameters[0] = 0.8581331725;
            parameters[1] = -1.0053180150;
            parameters[2] = 1.2736063639;
        } else if (component.getName().equals("TEG2")) {
            parameters[0] = 1.0008858863;
            parameters[1] = 1.8649645470;
            parameters[2] = -4.6720397496;
        } else if (component.getName().equals("TEG")) {
            parameters[0] = 0.903477158616734;
            parameters[1] = 1.514853438;
            parameters[2] = -1.86430399826;
        } else {
            parameters[0] = m;
            parameters[1] = 0;
            parameters[2] = 0;
        }
    }

    @Override
    public AttractiveTermCPAstatoil clone() {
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
