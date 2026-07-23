/*
 * PhaseGENRTLmodifiedHV.java
 *
 * Created on 18. juli 2000, 18:32
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentGEInterface;
import neqsim.thermo.component.ComponentGENRTLmodifiedHV;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseGENRTLmodifiedHV class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseGENRTLmodifiedHV extends PhaseGENRTL {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double[][] DijT;

    int type = 0;

    /**
     * Constructor for PhaseGENRTLmodifiedHV.
     */
    public PhaseGENRTLmodifiedHV() {
        mixRule = mixSelect.getMixingRule(1);
    }

    /**
     * Constructor for PhaseGENRTLmodifiedHV.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param alpha an array of type double
     * @param Dij an array of type double
     * @param mixRule an array of {@link java.lang.String} objects
     * @param intparam an array of type double
     */
    public PhaseGENRTLmodifiedHV(PhaseInterface phase, double[][] alpha, double[][] Dij, String[][] mixRule, double[][] intparam) {
        super(phase, alpha, Dij, mixRule, intparam);
        componentArray = new ComponentGENRTLmodifiedHV[alpha[0].length];
        type = 0;
        for (int i = 0; i < alpha[0].length; i++) {
            componentArray[i] = new ComponentGENRTLmodifiedHV(phase.getComponent(i).getName(), phase.getComponent(i).getNumberOfmoles(), phase.getComponent(i).getNumberOfMolesInPhase(), phase.getComponent(i).getComponentNumber());
        }
    }

    /**
     * Constructor for PhaseGENRTLmodifiedHV.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param alpha an array of type double
     * @param Dij an array of type double
     * @param DijT an array of type double
     * @param mixRule an array of {@link java.lang.String} objects
     * @param intparam an array of type double
     */
    public PhaseGENRTLmodifiedHV(PhaseInterface phase, double[][] alpha, double[][] Dij, double[][] DijT, String[][] mixRule, double[][] intparam) {
        super(phase, alpha, Dij, mixRule, intparam);
        componentArray = new ComponentGENRTLmodifiedHV[alpha[0].length];
        type = 1;
        this.DijT = DijT;
        for (int i = 0; i < alpha[0].length; i++) {
            componentArray[i] = new ComponentGENRTLmodifiedHV(phase.getComponent(i).getName(), phase.getComponent(i).getNumberOfmoles(), phase.getComponent(i).getNumberOfMolesInPhase(), phase.getComponent(i).getComponentNumber());
        }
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
    public void setParams(PhaseInterface phase, double[][] alpha, double[][] Dij, double[][] DijT, String[][] mixRule, double[][] intparam) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDijT(double[][] DijT) {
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
    public double getHresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
