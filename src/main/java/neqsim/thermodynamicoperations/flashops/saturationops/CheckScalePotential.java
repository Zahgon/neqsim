package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * checkScalePotential class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class CheckScalePotential extends ConstantDutyTemperatureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CheckScalePotential.class);

    String saltName;

    int phaseNumber = 1;

    String[][] resultTable = null;

    /**
     * Constructor for checkScalePotential.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param phaseNumber a int
     */
    public CheckScalePotential(SystemInterface system, int phaseNumber) {
        super(system);
        this.phaseNumber = phaseNumber;
        logger.info("ok ");
    }

    /**
     * Maximum absolute value for ln(SR) to prevent overflow. exp(LN_SR_CLAMP) is approx 1e30.
     */
    private static final double LN_SR_CLAMP = 69.0;

    /**
     * Minimum meaningful molality (mol/kg). Below this, IAP is effectively zero.
     */
    private static final double MIN_MOLALITY = 1e-30;

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute the saturation ratio (SR = IAP/Ksp) in log-space to avoid numerical underflow/overflow when ion molalities
     * or activity coefficients are very small or large.
     *
     * @param m1 molality of ion 1 (mol/kg water)
     * @param m2 molality of ion 2 (mol/kg water)
     * @param compNumb1 component number of ion 1
     * @param compNumb2 component number of ion 2
     * @param waterCompNumb component number of water
     * @param stoc1 stoichiometric coefficient of ion 1
     * @param stoc2 stoichiometric coefficient of ion 2
     * @param ksp solubility product constant
     * @return saturation ratio (SR), clamped to [0, exp(LN_SR_CLAMP)]
     */
    private double computeSRLogSpace(double m1, double m2, int compNumb1, int compNumb2, int waterCompNumb, double stoc1, double stoc2, double ksp) {
        if (m1 < MIN_MOLALITY || m2 < MIN_MOLALITY) {
            return 0.0;
        }
        double gamma1 = system.getPhase(phaseNumber).getActivityCoefficient(compNumb1, waterCompNumb);
        double gamma2 = system.getPhase(phaseNumber).getActivityCoefficient(compNumb2, waterCompNumb);
        if (gamma1 <= 0.0 || gamma2 <= 0.0 || Double.isNaN(gamma1) || Double.isNaN(gamma2) || Double.isInfinite(gamma1) || Double.isInfinite(gamma2)) {
            logger.warn("Invalid activity coefficient: gamma1=" + gamma1 + ", gamma2=" + gamma2);
            return 0.0;
        }
        // Compute ln(IAP) = stoc1*ln(gamma1*m1) + stoc2*ln(gamma2*m2)
        double lnIAP = stoc1 * Math.log(gamma1 * m1) + stoc2 * Math.log(gamma2 * m2);
        double lnKsp = Math.log(ksp);
        double lnSR = lnIAP - lnKsp;
        // Clamp to prevent extreme values
        if (lnSR < -LN_SR_CLAMP) {
            return 0.0;
        } else if (lnSR > LN_SR_CLAMP) {
            return Math.exp(LN_SR_CLAMP);
        }
        return Math.exp(lnSR);
    }

    /**
     * Compute the saturation ratio for hydromagnesite in log-space. Hydromagnesite (3MgCO3-Mg(OH)2-3H2O) has a complex
     * IAP involving four ion terms.
     *
     * @param m1 molality of Mg++ (mol/kg water)
     * @param m2 molality of CO3-- (mol/kg water)
     * @param compNumb1 component number of Mg++
     * @param compNumb2 component number of CO3--
     * @param waterCompNumb component number of water
     * @param waterDenom denominator for molality conversion (xWater * MWwater)
     * @param stoc1 stoichiometric coefficient of Mg++ (4)
     * @param stoc2 stoichiometric coefficient of CO3-- (3)
     * @param ksp solubility product constant
     * @return saturation ratio (SR), clamped to [0, exp(LN_SR_CLAMP)]
     */
    private double computeHydromagnesiteSR(double m1, double m2, int compNumb1, int compNumb2, int waterCompNumb, double waterDenom, double stoc1, double stoc2, double ksp) {
        if (m1 < MIN_MOLALITY || m2 < MIN_MOLALITY) {
            return 0.0;
        }
        // Water molality (always ~55.5 mol/kg)
        double m3 = system.getPhase(phaseNumber).getComponent(waterCompNumb).getx() / waterDenom;
        if (!system.getPhase(phaseNumber).hasComponent("OH-")) {
            return 0.0;
        }
        double m4 = system.getPhase(phaseNumber).getComponent("OH-").getx() / waterDenom;
        if (m3 < MIN_MOLALITY || m4 < MIN_MOLALITY) {
            return 0.0;
        }
        double gamma1 = system.getPhase(phaseNumber).getActivityCoefficient(compNumb1, waterCompNumb);
        double gamma2 = system.getPhase(phaseNumber).getActivityCoefficient(compNumb2, waterCompNumb);
        double gamma3 = system.getPhase(phaseNumber).getActivityCoefficient(waterCompNumb, waterCompNumb);
        int ohCompNumb = system.getPhase(phaseNumber).getComponent("OH-").getComponentNumber();
        double gamma4 = system.getPhase(phaseNumber).getActivityCoefficient(ohCompNumb, waterCompNumb);
        if (gamma1 <= 0.0 || gamma2 <= 0.0 || gamma3 <= 0.0 || gamma4 <= 0.0) {
            return 0.0;
        }
        // ln(IAP) = stoc1*ln(g1*m1) + stoc2*ln(g2*m2) + 3*ln(g3*m3) + 2*ln(g4*m4)
        double lnIAP = stoc1 * Math.log(gamma1 * m1) + stoc2 * Math.log(gamma2 * m2) + 3.0 * Math.log(gamma3 * m3) + 2.0 * Math.log(gamma4 * m4);
        double lnKsp = Math.log(ksp);
        double lnSR = lnIAP - lnKsp;
        if (lnSR < -LN_SR_CLAMP) {
            return 0.0;
        } else if (lnSR > LN_SR_CLAMP) {
            return Math.exp(LN_SR_CLAMP);
        }
        return Math.exp(lnSR);
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
