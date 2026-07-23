package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentBNS;
import neqsim.thermo.mixingrule.EosMixingRuleHandler;
import neqsim.thermo.mixingrule.EosMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * Phase implementation using the Burgoyne–Nielsen–Stanko PR correlation.
 *
 * @author esol
 */
public class PhaseBNS extends PhasePrEos {

    private static final long serialVersionUID = 1L;

    private final double[] tcs;

    private final double[] pcs;

    private final double[] mws;

    private final double[] acfs;

    private final double[] omegaA;

    private final double[] omegaB;

    private final double[] vshift;

    /**
     * Constructor for PhaseBNS.
     *
     * @param tcs an array of double objects
     * @param pcs an array of double objects
     * @param mws an array of double objects
     * @param acfs an array of double objects
     * @param omegaA an array of double objects
     * @param omegaB an array of double objects
     * @param vshift an array of double objects
     */
    public PhaseBNS(double[] tcs, double[] pcs, double[] mws, double[] acfs, double[] omegaA, double[] omegaB, double[] vshift) {
        this.tcs = tcs;
        this.pcs = pcs;
        this.mws = mws;
        this.acfs = acfs;
        this.omegaA = omegaA;
        this.omegaB = omegaB;
        this.vshift = vshift;
    }

    private static double degRToK(double degR) {
        return degR * 5.0 / 9.0;
    }

    public void setBnsBips(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseBNS clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
