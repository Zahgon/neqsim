/*
 * PhaseGE.java
 *
 * Created on 11. juli 2000, 21:00
 */
package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.component.ComponentGEInterface;
import neqsim.thermo.mixingrule.EosMixingRuleHandler;
import neqsim.thermo.mixingrule.EosMixingRuleType;
import neqsim.thermo.mixingrule.EosMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * Abstract class PhaseGE.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public abstract class PhaseGE extends Phase implements PhaseGEInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseGE.class);

    EosMixingRuleHandler mixSelect = new EosMixingRuleHandler();

    EosMixingRulesInterface mixRule;

    /**
     * Constructor for PhaseGE.
     */
    public PhaseGE() {
        setType(PhaseType.LIQUID);
        componentArray = new ComponentGEInterface[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];
        useVolumeCorrection = false;
    }

    public void init(double temperature, double pressure, double totalNumberOfMoles, double beta, int numberOfComponents, PhaseType pt, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRuleGEModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EosMixingRulesInterface getMixingRule() {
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
    public double getActivityCoefficientSymetric(int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getActivityCoefficient(int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActivityCoefficientInfDilWater(int k, int p) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActivityCoefficientInfDil(int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getZ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // return speed of sound in water constant 1470.0 m/sec
    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
