package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.component.ComponentGEUnifac;
import neqsim.thermo.component.ComponentGEUnifacUMRPRU;
import neqsim.thermo.component.ComponentGEUniquac;
import neqsim.thermo.mixingrule.EosMixingRuleType;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseGEUnifacUMRPRU class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseGEUnifacUMRPRU extends PhaseGEUnifac {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseGEUnifacUMRPRU.class);

    double[] Qmix = null;

    double[][] QmixdN = null;

    String[] gropuNames = null;

    double VCommontemp = 0.0;

    double FCommontemp = 0.0;

    /**
     * Constructor for PhaseGEUnifacUMRPRU.
     */
    public PhaseGEUnifacUMRPRU() {
        componentArray = new ComponentGEUnifacUMRPRU[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];
    }

    /**
     * Constructor for PhaseGEUnifacUMRPRU.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param alpha an array of type double
     * @param Dij an array of type double
     * @param mixRule an array of {@link java.lang.String} objects
     * @param intparam an array of type double
     */
    public PhaseGEUnifacUMRPRU(PhaseInterface phase, double[][] alpha, double[][] Dij, String[][] mixRule, double[][] intparam) {
        super(phase, alpha, Dij, mixRule, intparam);
        componentArray = new ComponentGEUnifac[alpha[0].length];
        for (int i = 0; i < alpha[0].length; i++) {
            componentArray[i] = new ComponentGEUnifacUMRPRU(phase.getComponent(i).getName(), phase.getComponent(i).getNumberOfmoles(), phase.getComponent(i).getNumberOfMolesInPhase(), phase.getComponent(i).getComponentNumber());
            // For pseudo-components (_PC), copy correct molar mass and reinitialize UNIFAC groups
            if (phase.getComponent(i).getName().contains("_PC")) {
                componentArray[i].setMolarMass(phase.getComponent(i).getMolarMass());
                ((ComponentGEUnifacUMRPRU) componentArray[i]).initPCUNIFACGroups();
            }
            componentArray[i].setAttractiveTerm(phase.getComponent(i).getAttractiveTermNumber());
        }
        this.setMixingRule(EosMixingRuleType.CLASSIC);
    }

    public void calcCommontemp(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVCommontemp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFCommontemp() {
        throw new UnsupportedOperationException("STUB: not implemented");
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

    public void initQmix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initQmixdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQmix(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getQmixdN(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected boolean useMcInteractionParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcaij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcbij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calccij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
