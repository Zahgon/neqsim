package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.component.ComponentGEUnifac;
import neqsim.thermo.component.ComponentGEUnifacPSRK;
import neqsim.thermo.component.ComponentGEUniquac;
import neqsim.thermo.mixingrule.EosMixingRuleType;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseGEUnifacPSRK class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseGEUnifacPSRK extends PhaseGEUnifac {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseGEUnifacPSRK.class);

    /**
     * Constructor for PhaseGEUnifacPSRK.
     */
    public PhaseGEUnifacPSRK() {
        componentArray = new ComponentGEUnifacPSRK[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];
    }

    /**
     * Constructor for PhaseGEUnifacPSRK.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param alpha an array of type double
     * @param Dij an array of type double
     * @param mixRule an array of {@link java.lang.String} objects
     * @param intparam an array of type double
     */
    public PhaseGEUnifacPSRK(PhaseInterface phase, double[][] alpha, double[][] Dij, String[][] mixRule, double[][] intparam) {
        super(phase, alpha, Dij, mixRule, intparam);
        componentArray = new ComponentGEUnifac[alpha[0].length];
        for (int i = 0; i < alpha[0].length; i++) {
            componentArray[i] = new ComponentGEUnifacPSRK(phase.getComponent(i).getName(), phase.getComponent(i).getNumberOfmoles(), phase.getComponent(i).getNumberOfMolesInPhase(), phase.getComponent(i).getComponentNumber());
        }
        this.setMixingRule(EosMixingRuleType.CLASSIC);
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
    public double getExcessGibbsEnergy(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcbij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calccij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
