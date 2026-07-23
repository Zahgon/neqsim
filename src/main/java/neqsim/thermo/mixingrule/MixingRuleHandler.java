package neqsim.thermo.mixingrule;

import neqsim.thermo.ThermodynamicConstantsInterface;

/**
 * Abstract MixingRuleHandler class.
 *
 * @author ASMF
 */
public abstract class MixingRuleHandler implements ThermodynamicConstantsInterface, Cloneable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected String mixingRuleName;

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
