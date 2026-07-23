package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.mixingrule.EosMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseDefault class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseDefault extends Phase {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected ComponentInterface defComponent = null;

    /**
     * Constructor for PhaseDefault.
     */
    public PhaseDefault() {
    }

    /**
     * Constructor for PhaseDefault.
     *
     * @param comp a {@link neqsim.thermo.component.ComponentInterface} object
     */
    public PhaseDefault(ComponentInterface comp) {
        defComponent = comp;
    }

    public void setComponentType(ComponentInterface comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EosMixingRulesInterface getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRuleGEModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
