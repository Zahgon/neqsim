package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermGERG class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermGERG extends AttractiveTermPr {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected double[] parametersGERG = { 0.905436, -0.213781, 0.26005 };

    protected double[] parametersSolidGERG = { 0.106025, 2.683845, -4.75638 };

    /**
     * Constructor for AttractiveTermGERG.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermGERG(ComponentEosInterface component) {
        super(component);
        if (component.getName().equals("water")) {
            System.arraycopy(component.getMatiascopemanParams(), 0, this.parameters, 0, component.getMatiascopemanParams().length);
            System.arraycopy(component.getMatiascopemanSolidParams(), 0, this.parametersSolid, 0, component.getMatiascopemanSolidParams().length);
        }
    }

    public Object AttractiveTermGERG() {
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

    public double diffalphaTGERG(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double diffdiffalphaTGERG(double temperature) {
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
