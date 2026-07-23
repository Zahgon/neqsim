/*
 * ComponentEos.java
 *
 * Created on 14. mai 2000, 21:27
 */
package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.component.attractiveeosterm.AtractiveTermMatCopPRUMRNew;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermCPAstatoil;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermGERG;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermInterface;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermMatCop;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermMatCop5PRUMR;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermMatCopPR;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermMatCopPRUMR;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermMollerup;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermPr;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermPr1978;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermPrDanesh;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermPrDelft1998;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermPrGassem2001;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermPrLeeKesler;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermRk;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermSchwartzentruber;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermSoreideWhitson;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermSrk;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermTwu;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermTwuCoon;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermTwuCoonParam;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermTwuCoonStatoil;
import neqsim.thermo.component.attractiveeosterm.AttractiveTermUMRPRU;
import neqsim.thermo.phase.PhaseInterface;

/**
 * Abstract ComponentEos class.
 *
 * @author Even Solbraa
 */
public abstract class ComponentEos extends Component implements ComponentEosInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    public double a = 1;

    public double b = 1;

    /**
     * Per-component OmegaA override. NaN means use the EOS default.
     */
    protected double omegaAOverride = Double.NaN;

    public double m = 0;

    public double alpha = 0;

    public double aT = 1;

    /**
     * Cached {@code Math.sqrt(aT)} for use by mixing-rule inner loops. Kept in sync with aT by init().
     */
    public double sqrtAT = 1;

    public double aDiffT = 0;

    public double Bi = 0;

    public double Ai = 0;

    public double AiT = 0;

    public double aDiffDiffT = 0;

    public double[] Aij = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    public double[] Bij = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    protected double delta1 = 0;

    protected double delta2 = 0;

    protected double aDern = 0;

    protected double aDerT = 0;

    protected double aDerTT = 0;

    protected double aDerTn = 0;

    protected double bDern = 0;

    protected double bDerTn = 0;

    protected double[] dAdndn = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    protected double[] dBdndn = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    private AttractiveTermInterface attractiveParameter;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentEos.class);

    /**
     * Constructor for ComponentEos.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentEos(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    /**
     * Constructor for ComponentEos.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentEos(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double temp, double pres, double totMoles, double beta, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void Finit(PhaseInterface phase, double temp, double pres, double totMoles, double beta, int numberOfComponents, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAttractiveTerm(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AttractiveTermInterface getAttractiveTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double geta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAiT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getBi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getBij(int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAij(int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getaDiffT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getaDiffDiffT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getaT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdP(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdT(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] logfugcoefdN(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Method added by Neeraj
    /*
   * public double getdfugdn(int i){ double[] dfugdnv = this.logfugcoefdN(phase); //return 0.0001; return dfugdnv[i]; }
   */
    // Added By Neeraj
    @Override
    public double logfugcoefdNi(PhaseInterface phase, int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAder(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdAdndn(int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdAdndn(int jComp, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdAdT(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdAdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdAdTdn(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdAdTdn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdAdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdAdTdT(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getBder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBder(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdBdndn(int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdBdndn(int jComp, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdBdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdBdTdT(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdBdndT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdBdndT(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double alpha(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double aT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double diffalphaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double diffdiffalphaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffdiffaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getDeltaEosParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void seta(double a) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOmegaA(double omegaA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasOmegaAOverride() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOmegaAOverride() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setb(double b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public abstract double calca();

    /**
     * {@inheritDoc}
     */
    @Override
    public abstract double calcb();

    @Override
    public double getSurfaceTenisionInfluenceParameter(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAresnTV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getChemicalPotential(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdnSV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdSdnV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdVdnS(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdndnSV(PhaseInterface phase, int compNumb1, int compNumb2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AttractiveTermInterface getAttractiveParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAttractiveParameter(AttractiveTermInterface attractiveParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
