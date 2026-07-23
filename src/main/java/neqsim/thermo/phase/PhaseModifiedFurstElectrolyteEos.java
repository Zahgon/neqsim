/*
 * PhaseModifiedFurstElectrolyteEos.java
 *
 * Created on 26. februar 2001, 17:54
 */
package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentModifiedFurstElectrolyteEos;

/**
 * PhaseModifiedFurstElectrolyteEos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseModifiedFurstElectrolyteEos extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseModifiedFurstElectrolyteEos.class);

    /**
     * Enum for selecting dielectric constant mixing rules for mixed solvents.
     *
     * <p>
     * <b>Warning:</b> Only MOLAR_AVERAGE is fully thermodynamically consistent. VOLUME_AVERAGE and LOOYENGA provide
     * correct dielectric constant values but have incomplete composition derivatives (dε/dn), which may cause issues with
     * fugacity coefficient calculations and phase equilibrium. Use MOLAR_AVERAGE (default) for rigorous thermodynamic
     * calculations.
     * </p>
     */
    public enum DielectricMixingRule {

        /**
         * Molar average: eps_mix = sum(x_i * eps_i). Standard NeqSim approach. Fully consistent.
         */
        MOLAR_AVERAGE,
        /**
         * Volume average: eps_mix = sum(phi_i * eps_i). Better for water-glycol mixtures (2.4% avg error vs 4.2% for
         * molar). <b>Warning:</b> Composition derivatives not implemented - use for property estimation only, not phase
         * equilibrium.
         */
        VOLUME_AVERAGE,
        /**
         * Looyenga: eps_mix^(1/3) = sum(phi_i * eps_i^(1/3)). Theoretical basis for polar mixtures. <b>Warning:</b>
         * Composition derivatives not implemented - use for property estimation only, not phase equilibrium.
         */
        LOOYENGA
    }

    /**
     * The dielectric constant mixing rule to use for mixed solvents.
     */
    private DielectricMixingRule dielectricMixingRule = DielectricMixingRule.MOLAR_AVERAGE;

    double gammaold = 0;

    double alphaLRdTdV = 0;

    double W = 0;

    double WT = 0;

    double WTT = 0;

    double eps = 0;

    double epsdV = 0;

    double epsdVdV = 0;

    double epsIonic = 0;

    double bornX = 0;

    double epsIonicdV = 0;

    double epsIonicdVdV = 0;

    double alphaLR2 = 0;

    double alphaLRdT = 0.0;

    double alphaLRdTdT = 0.0;

    double alphaLRdV = 0.0;

    double XLR = 0;

    double XLRdT = 0;

    double shieldingParameterdT = 0;

    double solventDiElectricConstant = 0;

    double solventDiElectricConstantdT = 0.0;

    double solventDiElectricConstantdTdT = 0;

    double shieldingParameter = 0;

    double gamma = 0;

    double diElectricConstantdV = 0;

    double diElectricConstantdVdV = 0;

    double alphaLRdVdV = 0;

    double diElectricConstantdT = 0;

    double diElectricConstantdTdT = 0.0;

    double diElectricConstantdTdV = 0;

    neqsim.thermo.mixingrule.ElectrolyteMixingRulesInterface electrolyteMixingRule;

    double sr2On = 1.0;

    double lrOn = 1.0;

    double bornOn = 1.0;

    // double gammLRdV=0.0;
    // PhaseInterface[] refPhase; // = new PhaseInterface[10];
    /**
     * Constructor for PhaseModifiedFurstElectrolyteEos.
     */
    public PhaseModifiedFurstElectrolyteEos() {
        electrolyteMixingRule = mixSelect.getElectrolyteMixingRule(this);
    }

    public neqsim.thermo.mixingrule.ElectrolyteMixingRulesInterface getElectrolyteMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reInitFurstParam() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseModifiedFurstElectrolyteEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void volInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventDiElectricConstant(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate solvent dielectric constant using molar average mixing rule. This is the original NeqSim approach:
     * eps_mix = sum(x_i * eps_i)
     *
     * @param temperature Temperature in K
     * @return Molar-average dielectric constant
     */
    private double calcSolventDiElectricConstantMolarAvg(double temperature) {
        double ans1 = 0.0;
        double ans2 = 1e-50;
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                ans1 += componentArray[i].getNumberOfMolesInPhase() * componentArray[i].getDielectricConstant(temperature);
                ans2 += componentArray[i].getNumberOfMolesInPhase();
            }
        }
        return ans1 / ans2;
    }

    /**
     * Calculate solvent dielectric constant using volume average mixing rule. eps_mix = sum(phi_i * eps_i) where phi_i =
     * x_i*V_i/sum(x_j*V_j)
     *
     * <p>
     * This gives better accuracy for water-glycol mixtures (2.4% vs 4.2% for molar average).
     * </p>
     *
     * @param temperature Temperature in K
     * @return Volume-average dielectric constant
     */
    private double calcSolventDiElectricConstantVolumeAvg(double temperature) {
        double totalVolume = 1e-50;
        double weightedSum = 0.0;
        // First pass: calculate total molar volume
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                // Use critical volume as approximation for molar volume (Vc in L/mol)
                double molarVolume = componentArray[i].getCriticalVolume();
                totalVolume += moles * molarVolume;
            }
        }
        // Second pass: calculate volume-weighted average
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                double volumeFraction = (moles * molarVolume) / totalVolume;
                weightedSum += volumeFraction * componentArray[i].getDielectricConstant(temperature);
            }
        }
        return weightedSum;
    }

    /**
     * Calculate solvent dielectric constant using Looyenga mixing rule. eps_mix^(1/3) = sum(phi_i * eps_i^(1/3))
     *
     * <p>
     * This has theoretical basis for polar molecule mixtures.
     * </p>
     *
     * @param temperature Temperature in K
     * @return Looyenga-rule dielectric constant
     */
    private double calcSolventDiElectricConstantLooyenga(double temperature) {
        double totalVolume = 1e-50;
        double looyengaSum = 0.0;
        // First pass: calculate total molar volume
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                totalVolume += moles * molarVolume;
            }
        }
        // Second pass: calculate Looyenga sum
        for (int i = 0; i < numberOfComponents; i++) {
            if (componentArray[i].getIonicCharge() == 0) {
                double moles = componentArray[i].getNumberOfMolesInPhase();
                double molarVolume = componentArray[i].getCriticalVolume();
                double volumeFraction = (moles * molarVolume) / totalVolume;
                double eps_i = componentArray[i].getDielectricConstant(temperature);
                looyengaSum += volumeFraction * Math.pow(eps_i, 1.0 / 3.0);
            }
        }
        return Math.pow(looyengaSum, 3.0);
    }

    public void setDielectricMixingRule(DielectricMixingRule rule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DielectricMixingRule getDielectricMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventDiElectricConstantdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcSolventDiElectricConstantdTdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcEps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcEpsV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcEpsVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcEpsIonic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcEpsIonicdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcEpsIonicdVdV() {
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

    public double calcXLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcXLRdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcShieldingParameterdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcGammaLRdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcShieldingParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public double calcShieldingParameter2(){
    // if(pt==1) return 0.0;
    // double df=0, f=0;
    // int ions=0;
    // int iterations=0;
    // gamma=1e10;
    // do{
    // iterations++;
    // gammaold = gamma;
    // ions=0;
    // f = 4.0*Math.pow(gamma,2)/avagadroNumber;
    // df = 8.0*gamma/avagadroNumber;
    // for(int i=0;i<numberOfComponents;i++){
    // if(componentArray[i].getIonicCharge()!=0){
    // ions++;
    // f += -
    // getAlphaLR2()*componentArray[i].getNumberOfMolesInPhase()/(molarVolume*numberOfMolesInPhase*1e-5)*Math.pow(componentArray[i].getIonicCharge(),2.0)/Math.pow((1.0+gamma*componentArray[i].getLennardJonesMolecularDiameter()*1e-10),3.0);
    // df +=
    // getAlphaLR2()*componentArray[i].getNumberOfMolesInPhase()/(molarVolume*numberOfMolesInPhase*1e-5)*Math.pow(componentArray[i].getIonicCharge(),2.0)*(componentArray[i].getLennardJonesMolecularDiameter()*1e-10)/Math.pow(1.0+gamma*componentArray[i].getLennardJonesMolecularDiameter()*1e-10,4.0);
    // }
    // }
    // gamma = ions>0 ? gammaold - 0.8*f/df : 0;
    // }
    // while((Math.abs(f)>1e-10 && iterations<1000) || iterations<5);
    // //System.out.println("gama " + gamma*1e-10);
    // return gamma;
    // }
    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcW(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcDiElectricConstant(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcDiElectricConstantdV(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcDiElectricConstantdVdV(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcDiElectricConstantdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcDiElectricConstantdTdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcDiElectricConstantdTdV(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBornX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Long Range term equations and derivatives
    public double FLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFLRdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // first order derivatives
    public double FLRXLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FLRGammaLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFdAlphaLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFdAlphaLRdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFdAlphaLRdX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFdAlphaLRdGamma() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FLRV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FLRVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second order derivatives
    public double dFdAlphaLRdAlphaLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double XLRdndn(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double XLRdGammaLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double XBorndndn(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Short Range term equations and derivatives
    public double FSR2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFSR2dVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // first order derivatives
    public double FSR2W() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2V() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2T() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2n() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2eps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second order derivatives
    public double FSR2nn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2nT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2nV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2neps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2nW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2Tn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2TT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2TV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2Teps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2TW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2VV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epsV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epsW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2WW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2VW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epseps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2VVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // third order derivatives
    public double FSR2epsepsV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2VVeps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FSR2epsepseps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Born term equations and derivatives
    public double FBorn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFBorndTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // first order derivatives
    public double FBornT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second order derivatives
    public double FBornTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornTD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornTX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornDD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornDX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FBornXX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEpsIonic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEpsIonicdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEpsdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEpsdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventDiElectricConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventDiElectricConstantdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventDiElectricConstantdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAlphaLR2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDielectricConstantdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDielectricConstantdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getXLR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShieldingParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAlphaLRT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAlphaLRV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDielectricT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDielectricV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFurstIonicCoefficient(double[] params) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEpsIonicdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
