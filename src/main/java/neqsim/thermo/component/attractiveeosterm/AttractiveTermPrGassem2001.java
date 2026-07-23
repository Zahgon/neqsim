package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermPrGassem2001 class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermPrGassem2001 extends AttractiveTermPr {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected double A = 2.0;

    protected double B = 0.836;

    protected double C = 0.134;

    protected double D = 0.508;

    protected double E = -0.0467;

    /**
     * Constructor for AttractiveTermPrGassem2001.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermPrGassem2001(ComponentEosInterface component) {
        super(component);
    }

    @Override
    public AttractiveTermPrGassem2001 clone() {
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
