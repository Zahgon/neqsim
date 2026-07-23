package neqsim.thermo.component;

import neqsim.thermo.component.attractiveeosterm.AttractiveTermSoreideWhitson;

/**
 * ComponentSoreideWhitson for Søreide-Whitson Peng-Robinson EoS with modified alpha.
 *
 * @author sviat
 */
public class ComponentSoreideWhitson extends ComponentPR {

    private static final long serialVersionUID = 1L;

    /**
     * Constructor for ComponentSoreideWhitson.
     *
     * @param name a {@link java.lang.String} object
     * @param moles a double
     * @param molesInPhase a double
     * @param compIndex a int
     */
    public ComponentSoreideWhitson(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        setAttractiveParameter(new AttractiveTermSoreideWhitson(this));
    }

    @Override
    public ComponentSoreideWhitson clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
