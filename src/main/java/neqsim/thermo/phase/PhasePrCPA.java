package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.component.ComponentSrkCPA;
import neqsim.thermo.mixingrule.CPAMixingRuleHandler;
import neqsim.thermo.mixingrule.CPAMixingRulesInterface;

/**
 * PhasePrCPA class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhasePrCPA extends PhasePrEos implements PhaseCPAInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int totalNumberOfAccociationSites = 0;

    public CPAMixingRuleHandler cpaSelect = new CPAMixingRuleHandler();

    public CPAMixingRulesInterface cpamix;

    double hcpatot = 1.0;

    double hcpatotdT = 0.0;

    double hcpatotdTdT = 0.0;

    double gcpav = 1.0;

    double lngcpa = 0.0;

    double lngcpav = 1.0;

    double gcpavv = 1.0;

    double gcpavvv = 1.0;

    double gcpa = 1.0;

    int cpaon = 1;

    int[][][] selfAccociationScheme = null;

    int[][][][] crossAccociationScheme = null;

    /**
     * Constructor for PhasePrCPA.
     */
    public PhasePrCPA() {
        cpamix = cpaSelect.getMixingRule(1);
    }

    @Override
    public PhasePrCPA clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FCPA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_hCPA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_hCPAdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_hCPAdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_g() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngni(int comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solveX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHcpatot() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHcpatot(double hcpatot) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGcpa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGcpav() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public CPAMixingRulesInterface getCpaMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getCrossAssosiationScheme(int comp1, int comp2, int site1, int site2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getTotalNumberOfAccociationSites() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTotalNumberOfAccociationSites(int totalNumberOfAccociationSites) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
