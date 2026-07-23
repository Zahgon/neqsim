package neqsim.thermo.phase;

import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentBWRS;

/**
 * PhaseBWRSEos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseBWRSEos extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseBWRSEos.class);

    /**
     * Unit conversion factor for MBWR-32 parameters. The database coefficients are calibrated in MPa-based units (density
     * in mol/L, pressure in MPa), using R_MPa = 0.008314 L·MPa/(mol·K). The framework uses R_SI = 8.3144621 J/(mol·K).
     * Since getFpol() divides by R_SI·T, the resulting Helmholtz function is 1000× too small (R_SI / R_MPa = 1000). This
     * factor compensates.
     */
    private static final double MBWR_UNIT_FACTOR = 1e3;

    int OP = 9;

    int OE = 6;

    /**
     * Mole-fraction-weighted polynomial MBWR coefficients for the mixture.
     */
    private double[] mixBP = new double[9];

    /**
     * Mole-fraction-weighted exponential MBWR coefficients for the mixture.
     */
    private double[] mixBE = new double[6];

    /**
     * Mole-fraction-weighted polynomial temperature derivatives for the mixture.
     */
    private double[] mixBPdT = new double[9];

    /**
     * Mole-fraction-weighted exponential temperature derivatives for the mixture.
     */
    private double[] mixBEdT = new double[6];

    /**
     * Mole-fraction-weighted polynomial second temperature derivatives for the mixture.
     */
    private double[] mixBPdTdT = new double[9];

    /**
     * Mole-fraction-weighted exponential second temperature derivatives for the mixture.
     */
    private double[] mixBEdTdT = new double[6];

    /**
     * Mixed gamma parameter = 1/rhoc_mix^2 for one-fluid mixing.
     */
    private double mixGamma;

    /**
     * Constructor for PhaseBWRSEos.
     */
    public PhaseBWRSEos() {
    }

    @Override
    public PhaseBWRSEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Computes mole-fraction-weighted MBWR parameters for the one-fluid mixture. Linear mixing: mixBP[i] = sum_j x_j *
     * BP_j[i], similarly for BE, BPdT, BEdT. For gamma (critical density), rhoc_mix = sum_j x_j * rhoc_j, then mixGamma =
     * 1/rhoc_mix^2.
     */
    private void computeMixedParameters() {
        Arrays.fill(mixBP, 0.0);
        Arrays.fill(mixBE, 0.0);
        Arrays.fill(mixBPdT, 0.0);
        Arrays.fill(mixBEdT, 0.0);
        Arrays.fill(mixBPdTdT, 0.0);
        Arrays.fill(mixBEdTdT, 0.0);
        double rhocMix = 0.0;
        for (int j = 0; j < numberOfComponents; j++) {
            double xj = componentArray[j].getNumberOfMolesInPhase() / numberOfMolesInPhase;
            ComponentBWRS comp = (ComponentBWRS) componentArray[j];
            double rhocJ = 1.0 / Math.sqrt(comp.getGammaBWRS());
            rhocMix += xj * rhocJ;
            for (int k = 0; k < OP; k++) {
                mixBP[k] += xj * comp.getBP(k);
                mixBPdT[k] += xj * comp.getBPdT(k);
                mixBPdTdT[k] += xj * comp.getBPdTdT(k);
            }
            for (int k = 0; k < OE; k++) {
                mixBE[k] += xj * comp.getBE(k);
                mixBEdT[k] += xj * comp.getBEdT(k);
                mixBEdTdT[k] += xj * comp.getBEdTdT(k);
            }
        }
        mixGamma = 1.0 / (rhocMix * rhocMix);
    }

    /**
     * Lightweight recomputation for numerical derivatives. Updates mole fractions and mixed BWRS parameters without
     * triggering a full init/Finit cycle.
     */
    private void recomputeLight() {
        for (int i = 0; i < numberOfComponents; i++) {
            componentArray[i].setx(componentArray[i].getNumberOfMolesInPhase() / numberOfMolesInPhase);
        }
        computeMixedParameters();
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolarDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdRhodV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdRhodVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdRhodVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGammadRho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFpol() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFpoldV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFpoldRho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFpoldVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFpoldVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFpoldT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Cross derivative of the polynomial F-term with respect to temperature and molar density.
     *
     * @return d<sup>2</sup>F<sub>pol</sub>/dT dρ
     */
    private double getFpoldTdRho() {
        double term1 = 0.0;
        double term2 = 0.0;
        double rho = getMolarDensity();
        for (int i = 1; i < OP; i++) {
            term1 += mixBP[i] * Math.pow(rho, i - 1.0);
            term2 += mixBPdT[i] * Math.pow(rho, i - 1.0);
        }
        return numberOfMolesInPhase / R * (-term1 / Math.pow(temperature, 2.0) + term2 / temperature);
    }

    /**
     * Cross derivative of the polynomial F-term with respect to temperature and molar volume.
     *
     * @return d<sup>2</sup>F<sub>pol</sub>/dT dV
     */
    private double getFpoldTdV() {
        return getFpoldTdRho() * getdRhodV();
    }

    /**
     * Second derivative of the polynomial F-term with respect to temperature.
     *
     * @return d<sup>2</sup>F<sub>pol</sub>/dT<sup>2</sup>
     */
    private double getFpoldTdT() {
        double term1 = 0.0;
        double term2 = 0.0;
        double term3 = 0.0;
        double rho = getMolarDensity();
        for (int i = 1; i < OP; i++) {
            double rhoPow = Math.pow(rho, i);
            term1 += mixBP[i] / (i + 0.0) * rhoPow;
            term2 += mixBPdT[i] / (i + 0.0) * rhoPow;
            term3 += mixBPdTdT[i] / (i + 0.0) * rhoPow;
        }
        return numberOfMolesInPhase / R * (2.0 * term1 / Math.pow(temperature, 3.0) - 2.0 * term2 / Math.pow(temperature, 2.0) + term3 / temperature);
    }

    public double getFdRho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getELdRho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getELdRhodedRho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getELdRhodedRhodedRho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFexp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * First derivative of Fexp with respect to molar density.
     *
     * @return dFexp/dρ
     */
    private double getFexpdRho() {
        double gamma = mixGamma;
        double rho = getMolarDensity();
        double oldTemp = -mixBE[0] / (2.0 * gamma) * getELdRho();
        double temp = oldTemp;
        for (int i = 1; i < OE; i++) {
            double prev = oldTemp;
            oldTemp = -mixBE[i] / (2.0 * gamma) * (getELdRho() * Math.pow(rho, 2 * i) + getEL() * (2.0 * i) * Math.pow(rho, 2 * i - 1) - (2.0 * i) / mixBE[i - 1] * prev);
            temp += oldTemp;
        }
        return numberOfMolesInPhase / (R * temperature) * temp;
    }

    /**
     * Second derivative of Fexp with respect to molar density.
     *
     * @return d<sup>2</sup>Fexp/dρ<sup>2</sup>
     */
    private double getFexpdRhodRho() {
        double gamma = mixGamma;
        double rho = getMolarDensity();
        double oldTemp = -mixBE[0] / (2.0 * gamma) * getELdRhodedRho();
        double temp = oldTemp;
        for (int i = 1; i < OE; i++) {
            double prev = oldTemp;
            oldTemp = -mixBE[i] / (2.0 * gamma) * (getELdRhodedRho() * Math.pow(rho, 2 * i) + 2.0 * getELdRho() * (2.0 * i) * Math.pow(rho, 2 * i - 1) + getEL() * (2.0 * i) * (2.0 * i - 1) * Math.pow(rho, 2 * i - 2) - (2.0 * i) / mixBE[i - 1] * prev);
            temp += oldTemp;
        }
        return numberOfMolesInPhase / (R * temperature) * temp;
    }

    /**
     * Third derivative of Fexp with respect to molar density.
     *
     * @return d<sup>3</sup>Fexp/dρ<sup>3</sup>
     */
    private double getFexpdRhodRhodRho() {
        double gamma = mixGamma;
        double rho = getMolarDensity();
        double oldTemp = -mixBE[0] / (2.0 * gamma) * getELdRhodedRhodedRho();
        double temp = oldTemp;
        for (int i = 1; i < OE; i++) {
            double prev = oldTemp;
            oldTemp = -mixBE[i] / (2.0 * gamma) * (getELdRhodedRhodedRho() * Math.pow(rho, 2 * i) + 3.0 * getELdRhodedRho() * (2.0 * i) * Math.pow(rho, 2 * i - 1) + 3.0 * getELdRho() * (2.0 * i) * (2.0 * i - 1) * Math.pow(rho, 2 * i - 2) + getEL() * (2.0 * i) * (2.0 * i - 1) * (2.0 * i - 2) * Math.pow(rho, 2 * i - 3) - (2.0 * i) / mixBE[i - 1] * prev);
            temp += oldTemp;
        }
        return numberOfMolesInPhase / (R * temperature) * temp;
    }

    public double getFexpdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFexpdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFexpdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Cross derivative of Fexp with respect to temperature and molar density.
     *
     * @return d<sup>2</sup>Fexp/dT dρ
     */
    private double getFexpdTdRho() {
        double gamma = mixGamma;
        double rho = getMolarDensity();
        double oldTemp = -mixBE[0] / (2.0 * gamma) * getELdRho();
        double doldTemp = -mixBEdT[0] / (2.0 * gamma) * getELdRho();
        double temp = oldTemp;
        double dtemp = doldTemp;
        for (int i = 1; i < OE; i++) {
            double prev = oldTemp;
            double dprev = doldTemp;
            oldTemp = -mixBE[i] / (2.0 * gamma) * (getELdRho() * Math.pow(rho, 2 * i) + getEL() * (2.0 * i) * Math.pow(rho, 2 * i - 1) - (2.0 * i) / mixBE[i - 1] * prev);
            doldTemp = -mixBEdT[i] / (2.0 * gamma) * (getELdRho() * Math.pow(rho, 2 * i) + getEL() * (2.0 * i) * Math.pow(rho, 2 * i - 1) - (2.0 * i) / mixBE[i - 1] * prev) - mixBE[i] / (2.0 * gamma) * (-(2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * mixBEdT[i - 1] * prev - (2.0 * i) / mixBE[i - 1] * dprev);
            temp += oldTemp;
            dtemp += doldTemp;
        }
        return numberOfMolesInPhase / R * (-temp / Math.pow(temperature, 2.0) + dtemp / temperature);
    }

    /**
     * Cross derivative of Fexp with respect to temperature and molar volume.
     *
     * @return d<sup>2</sup>Fexp/dT dV
     */
    private double getFexpdTdV() {
        return getFexpdTdRho() * getdRhodV();
    }

    public double getFexpdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Second derivative of Fexp with respect to temperature.
     *
     * @return d<sup>2</sup>Fexp/dT<sup>2</sup>
     */
    private double getFexpdTdT() {
        double gamma = mixGamma;
        double rho = getMolarDensity();
        double elMinus1 = getEL() - 1.0;
        double oldTemp = -mixBEdT[0] / (2.0 * gamma) * elMinus1;
        double oldTemp2 = -mixBE[0] / (2.0 * gamma) * elMinus1;
        double doldTemp = -mixBEdTdT[0] / (2.0 * gamma) * elMinus1;
        double doldTemp2 = -mixBEdT[0] / (2.0 * gamma) * elMinus1;
        double temp = oldTemp;
        double dtemp = doldTemp;
        for (int i = 1; i < OE; i++) {
            double term1 = -mixBEdT[i] / (2.0 * gamma) * (getEL() * Math.pow(rho, 2.0 * i) - (2.0 * i) / mixBE[i - 1] * oldTemp2);
            double term2 = -mixBE[i] / (2.0 * gamma) * ((2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * oldTemp2) * mixBEdT[i - 1];
            double term3 = mixBE[i] / (2.0 * gamma) * ((2.0 * i) / mixBE[i - 1] * oldTemp);
            oldTemp = term1 + term2 + term3;
            double dterm1 = -mixBEdTdT[i] / (2.0 * gamma) * (getEL() * Math.pow(rho, 2.0 * i) - (2.0 * i) / mixBE[i - 1] * oldTemp2) - mixBEdT[i] / (2.0 * gamma) * (-(2.0 * i) / mixBE[i - 1] * doldTemp2 + (2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * mixBEdT[i - 1] * oldTemp2);
            double dterm2 = -(mixBEdT[i] / (2.0 * gamma)) * ((2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * oldTemp2 * mixBEdT[i - 1]) - (mixBE[i] / (2.0 * gamma)) * ((2.0 * i) * (-2.0) / Math.pow(mixBE[i - 1], 3.0) * mixBEdT[i - 1] * oldTemp2 * mixBEdT[i - 1] + (2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * doldTemp2 * mixBEdT[i - 1] + (2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * oldTemp2 * mixBEdTdT[i - 1]);
            double dterm3 = (mixBEdT[i] / (2.0 * gamma)) * ((2.0 * i) / mixBE[i - 1] * oldTemp) + (mixBE[i] / (2.0 * gamma)) * ((2.0 * i) / mixBE[i - 1] * doldTemp - (2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * mixBEdT[i - 1] * oldTemp);
            doldTemp = dterm1 + dterm2 + dterm3;
            double termBase = -mixBE[i] / (2.0 * gamma) * (getEL() * Math.pow(rho, 2.0 * i) - (2.0 * i) / mixBE[i - 1] * oldTemp2);
            double dtermBase = -(mixBEdT[i] / (2.0 * gamma)) * (getEL() * Math.pow(rho, 2.0 * i) - (2.0 * i) / mixBE[i - 1] * oldTemp2) - (mixBE[i] / (2.0 * gamma)) * (-(2.0 * i) / mixBE[i - 1] * doldTemp2 + (2.0 * i) / Math.pow(mixBE[i - 1], 2.0) * mixBEdT[i - 1] * oldTemp2);
            oldTemp2 = termBase;
            doldTemp2 = dtermBase;
            temp += oldTemp;
            dtemp += doldTemp;
        }
        double Fexp = getFexp();
        double FexpdT = -Fexp / temperature + numberOfMolesInPhase / (R * temperature) * temp;
        return -FexpdT / temperature + Fexp / Math.pow(temperature, 2.0) + numberOfMolesInPhase / R * (-temp / Math.pow(temperature, 2.0) + dtemp / temperature);
    }

    public double calcPressure2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPVT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdFdN(int compNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdFdNdV(int compNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdFdNdT(int compNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdFdNdN(int compI, int compJ) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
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
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume2(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
