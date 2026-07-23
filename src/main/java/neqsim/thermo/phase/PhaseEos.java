/*
 * PhaseEos.java
 *
 * Created on 3. juni 2000, 14:38
 */
package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.component.ComponentEosInterface;
import neqsim.thermo.mixingrule.EosMixingRuleHandler;
import neqsim.thermo.mixingrule.EosMixingRuleType;
import neqsim.thermo.mixingrule.EosMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Abstract class PhaseEos.
 *
 * @author Even Solbraa
 */
public abstract class PhaseEos extends Phase implements PhaseEosInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseEos.class);

    private double loc_A;

    private double loc_AT;

    private double loc_ATT;

    private double loc_B;

    private double f_loc = 0;

    private double g = 0;

    public double delta1 = 0;

    public double delta2 = 0;

    protected EosMixingRuleHandler mixSelect = new EosMixingRuleHandler();

    protected EosMixingRulesInterface mixRule = null;

    double uEOS = 0;

    double wEOS = 0;

    // Class methods
    @Override
    public PhaseEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for PhaseEos.
     */
    public PhaseEos() {
        componentArray = new ComponentEosInterface[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];
        mixRule = mixSelect.getMixingRule(1);
        // solver = new newtonRhapson();
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayInteractionCoefficients(String intType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EosMixingRulesInterface getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EosMixingRulesInterface getEosMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRuleGEModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double molarVolume2(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Analytic molar volume solver for cubic equations of state. Used as a fallback when the numerical solver does not
     * converge.
     *
     * @param pressure system pressure
     * @param temperature system temperature
     * @param pt phase type (gas or liquid)
     * @return molar volume [m3/mol * 1e5]
     * @throws neqsim.util.exception.IsNaNException if no real roots are found
     */
    private double molarVolumeAnalytical(double pressure, double temperature, PhaseType pt) throws neqsim.util.exception.IsNaNException {
        double a = geta();
        double b = getb();
        double A = a * pressure / (R * R * temperature * temperature);
        double B = b * pressure / (R * temperature);
        double e = delta1 + delta2;
        double f = delta1 * delta2;
        // Coefficients for Z^3 + c2*Z^2 + c1*Z + c0 = 0
        double c2 = (e - 1.0) * B - 1.0;
        double c1 = A + f * B * B - e * B - e * B * B;
        double c0 = -f * B * B * (1.0 + B) - A * B;
        double[] roots = solveCubic(c2, c1, c0);
        double z = Double.NaN;
        for (double r : roots) {
            if (!Double.isNaN(r) && r > 0) {
                if (Double.isNaN(z)) {
                    z = r;
                } else if (pt == PhaseType.GAS && r > z) {
                    z = r;
                } else if (pt != PhaseType.GAS && r < z) {
                    z = r;
                }
            }
        }
        if (Double.isNaN(z)) {
            throw new neqsim.util.exception.IsNaNException(this, "molarVolumeAnalytical", "compressibility factor");
        }
        setMolarVolume(z * R * temperature / pressure);
        Z = z;
        return getMolarVolume();
    }

    /**
     * Solve cubic equation z^3 + c2*z^2 + c1*z + c0 = 0 using Cardano's method.
     *
     * @param c2 coefficient for z^2
     * @param c1 coefficient for z
     * @param c0 constant term
     * @return array containing real roots (non-real roots returned as NaN)
     */
    private double[] solveCubic(double c2, double c1, double c0) {
        double a = 1.0;
        double b = c2;
        double c = c1;
        double d = c0;
        // Convert to depressed cubic t^3 + pt + q = 0
        double p = (3.0 * a * c - b * b) / (3.0 * a * a);
        double q = (2.0 * b * b * b - 9.0 * a * b * c + 27.0 * a * a * d) / (27.0 * a * a * a);
        double disc = q * q / 4.0 + p * p * p / 27.0;
        double[] roots = new double[3];
        if (disc >= 0) {
            double sqrtDisc = Math.sqrt(disc);
            double u = Math.cbrt(-q / 2.0 + sqrtDisc);
            double v = Math.cbrt(-q / 2.0 - sqrtDisc);
            roots[0] = u + v - b / (3.0 * a);
            roots[1] = Double.NaN;
            roots[2] = Double.NaN;
        } else {
            double r = Math.sqrt(-p * p * p / 27.0);
            double acosArg = -q / (2.0 * r);
            // Clamp to [-1, 1] to guard against floating-point overshoot near disc=0
            acosArg = Math.max(-1.0, Math.min(1.0, acosArg));
            double phi = Math.acos(acosArg);
            double m = 2.0 * Math.cbrt(r);
            roots[0] = m * Math.cos(phi / 3.0) - b / (3.0 * a);
            roots[1] = m * Math.cos((phi + 2.0 * Math.PI) / 3.0) - b / (3.0 * a);
            roots[2] = m * Math.cos((phi + 4.0 * Math.PI) / 3.0) - b / (3.0 * a);
        }
        return roots;
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressureRepulsive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressureAttractive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getMixingRuleName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcB(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcAT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcATT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcAij(int compNumb, int j, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcBij(int compNumb, int j, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcBi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double geta(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double geta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double getb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getb(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getATT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAresTV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSresTV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresdP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCvres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getKappa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdPdTVn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdPdVTn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdPdrho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdrhodP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdrhodT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdrhodN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdVdrho() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getf_loc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcf() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double F() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double Fn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // NYE metoder fredag 25.08.public double dFdN(PhaseInterface phase, int
    // numberOfComponents, double temperature, double pressure, PhaseType pt){
    @Override
    public double FnV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FnB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FBT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FDT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FBV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FBB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FDV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FBD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FTV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double FVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double FVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double gVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gBV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double gBB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fBV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fBB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcPressuredV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdSVn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdVSn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdSdSVn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdVdVSn(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdUdSdVn(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // getdTVndSVn() needs to be implemented
    public double[][] getdTVndSVnJaobiMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGradientVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // getdTVndSVn() needs to be implemented
    // symetrisk matrise
    public double[][] getUSVHessianMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] dFdxMatrixSimple() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] dFdxMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] dFdxdxMatrixSimple() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] dFdxdxMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
