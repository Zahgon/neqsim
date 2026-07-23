/*
 * PhaseGENRTL.java
 *
 * Created on 17. juli 2000, 20:51
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentGEInterface;
import neqsim.thermo.component.ComponentGeNRTL;
import neqsim.thermo.mixingrule.EosMixingRuleType;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.util.exception.IsNaNException;
import neqsim.util.exception.TooManyIterationsException;

/**
 * PhaseGENRTL class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseGENRTL extends PhaseGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double[][] alpha;

    String[][] mixRuleString;

    double[][] intparam;

    double[][] Dij;

    double GE = 0.0;

    /**
     * Constructor for PhaseGENRTL.
     */
    public PhaseGENRTL() {
    }

    /**
     * Constructor for PhaseGENRTL.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param alpha an array of type double
     * @param Dij an array of type double
     * @param mixRule an array of {@link java.lang.String} objects
     * @param intparam an array of type double
     */
    public PhaseGENRTL(PhaseInterface phase, double[][] alpha, double[][] Dij, String[][] mixRule, double[][] intparam) {
        componentArray = new ComponentGeNRTL[alpha[0].length];
        this.mixRuleString = mixRule;
        this.alpha = alpha;
        this.Dij = Dij;
        this.intparam = intparam;
        for (int i = 0; i < alpha[0].length; i++) {
            numberOfComponents++;
            componentArray[i] = new ComponentGeNRTL(phase.getComponent(i).getName(), phase.getComponent(i).getNumberOfmoles(), phase.getComponent(i).getNumberOfMolesInPhase(), phase.getComponent(i).getComponentNumber());
        }
        setMixingRule(EosMixingRuleType.CLASSIC);
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAlpha(double[][] alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDij(double[][] Dij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDijT(double[][] DijT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExcessGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExcessGibbsEnergy(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws IsNaNException, TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
