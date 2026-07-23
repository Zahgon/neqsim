package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.component.ComponentElectrolyteCPA;
import neqsim.thermo.component.ComponentEosInterface;
import neqsim.thermo.mixingrule.CPAMixingRuleHandler;
import neqsim.thermo.mixingrule.CPAMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * PhaseElectrolyteCPAOld class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseElectrolyteCPAOld extends PhaseModifiedFurstElectrolyteEos implements PhaseCPAInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseElectrolyteCPAOld.class);

    public CPAMixingRuleHandler cpaSelect = new CPAMixingRuleHandler();

    int totalNumberOfAccociationSites = 0;

    public CPAMixingRulesInterface cpamix;

    double hcpatot = 1.0;

    double hcpatotdT = 0.0;

    double hcpatotdTdT = 0.0;

    double gcpav = 0.0;

    double lngcpa = 0.0;

    double lngcpav = 0.0;

    double gcpavv = 1.0;

    double gcpavvv = 0.0;

    double gcpa = 0.0;

    int cpaon = 1;

    int[][][] selfAccociationScheme = null;

    int[][][][] crossAccociationScheme = null;

    double dFdVdXdXdVtotal = 0.0;

    double dFCPAdXdXdTtotal = 0.0;

    double dFCPAdTdT = 0.0;

    /**
     * Constructor for PhaseElectrolyteCPAOld.
     */
    public PhaseElectrolyteCPAOld() {
    }

    @Override
    public PhaseElectrolyteCPAOld clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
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

    public void setXsiteOld() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXsitedV(double dV) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcXsitedT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdFdVdXdXdVtotal() {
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

    public double molarVolume3(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume2(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGcpav() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGcpav(double gcpav) {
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
