package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermPr1978 class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermPr1978 extends AttractiveTermPr {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for AttractiveTermPr1978.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermPr1978(ComponentEosInterface component) {
        super(component);
        if (component.getAcentricFactor() > 0.49) {
            m = (0.379642 + 1.48503 * component.getAcentricFactor() - 0.164423 * component.getAcentricFactor() * component.getAcentricFactor() + 0.01666 * Math.pow(component.getAcentricFactor(), 3.0));
        } else {
            m = (0.37464 + 1.54226 * component.getAcentricFactor() - 0.26992 * component.getAcentricFactor() * component.getAcentricFactor());
        }
    }

    @Override
    public void setm(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AttractiveTermPr1978 clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
