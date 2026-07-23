package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermPrDelft1998 class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermPrDelft1998 extends AttractiveTermPr1978 {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    boolean isMethane = false;

    /**
     * Constructor for AttractiveTermPrDelft1998.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermPrDelft1998(ComponentEosInterface component) {
        super(component);
        if (component.getName().equals("methane")) {
            isMethane = true;
        }
    }

    @Override
    public AttractiveTermPrDelft1998 clone() {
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
