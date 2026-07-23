package neqsim.thermo.phase;

import java.util.ArrayList;
import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.atomelement.UNIFACgroup;
import neqsim.thermo.component.ComponentGEUnifac;
import neqsim.thermo.component.ComponentGEUniquac;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseGEUnifac class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseGEUnifac extends PhaseGEUniquac {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseGEUnifac.class);

    double[][] aij = new double[1][1];

    double[][] bij = new double[1][1];

    double[][] cij = new double[1][1];

    boolean checkedGroups = false;

    /**
     * Constructor for PhaseGEUnifac.
     */
    public PhaseGEUnifac() {
        componentArray = new ComponentGEUnifac[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];
    }

    /**
     * Constructor for PhaseGEUnifac.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     * @param alpha an array of type double
     * @param Dij an array of type double
     * @param mixRule an array of {@link java.lang.String} objects
     * @param intparam an array of type double
     */
    public PhaseGEUnifac(PhaseInterface phase, double[][] alpha, double[][] Dij, String[][] mixRule, double[][] intparam) {
        super(phase, alpha, Dij, mixRule, intparam);
        componentArray = new ComponentGEUnifac[alpha[0].length];
        for (int i = 0; i < alpha[0].length; i++) {
            componentArray[i] = new ComponentGEUnifac(phase.getComponent(i).getName(), phase.getComponent(i).getNumberOfmoles(), phase.getComponent(i).getNumberOfMolesInPhase(), phase.getComponent(i).getComponentNumber());
            // For pseudo-components (_PC), copy correct molar mass and reinitialize UNIFAC groups
            if (phase.getComponent(i).getName().contains("_PC")) {
                componentArray[i].setMolarMass(phase.getComponent(i).getMolarMass());
                ((ComponentGEUnifac) componentArray[i]).initPCUNIFACGroups();
            }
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
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcaij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkGroups() {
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

    public double getAij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAij(int i, int j, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBij(int i, int j, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCij(int i, int j, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
