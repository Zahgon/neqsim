package neqsim.standards.oilquality;

import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * ASTM D86 - Standard Test Method for Distillation of Petroleum Products and Liquid Fuels at Atmospheric Pressure.
 *
 * <p>
 * The atmospheric distillation curve is generated with a series of Pressure-Vapor-Fraction (PVF) flash calculations at
 * constant atmospheric pressure: pressure is held fixed and temperature is solved for each target recovered fraction.
 * The resulting curve maps percent distilled to boiling temperature.
 * </p>
 *
 * <p>
 * The recovered fraction can be interpreted on three bases (see {@link D86Basis}): molar vapor fraction (default),
 * recovered liquid-volume fraction, or an empirical TBP&rarr;D86 conversion (Riazi&ndash;Daubert / API). The class also
 * derives the standard average boiling points (VABP, MABP, WABP, CABP, MeABP), the Watson (UOP) characterization
 * factor, the D86 slope, and a recovery/loss/residue split, and supports a Sydney Young barometric-pressure correction.
 * </p>
 *
 * <p>
 * This is the primary specification used for characterising crude oil cuts, gasoline, jet fuel, diesel, and fuel oils
 * for refinery planning and product quality.
 * </p>
 *
 * <p>
 * Calculated properties:
 * </p>
 * <ul>
 * <li>IBP (Initial Boiling Point)</li>
 * <li>T5, T10, T50, T90, T95 (temperatures at 5, 10, 50, 90, 95 vol% distilled)</li>
 * <li>FBP (Final Boiling Point)</li>
 * <li>VABP, MABP, WABP, CABP, MeABP (average boiling points)</li>
 * <li>Watson (UOP) characterization factor and D86 slope</li>
 * <li>Recovery, loss and residue percentages</li>
 * </ul>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * Standard_ASTM_D86 standard = new Standard_ASTM_D86(oilFluid);
 * standard.calculate();
 * double ibp = standard.getValue("IBP", "C");
 * double t50 = standard.getValue("T50", "C");
 * double fbp = standard.getValue("FBP", "C");
 * }
 * </pre>
 *
 * @author ESOL
 * @version 2.0
 */
public class Standard_ASTM_D86 extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(Standard_ASTM_D86.class);

    /**
     * Number of distillation points to calculate.
     */
    private int numberOfPoints = 20;

    /**
     * Volume fractions to evaluate (0 to 1).
     */
    private double[] volumeFractions;

    /**
     * Temperatures at each volume fraction in Kelvin.
     */
    private double[] temperatures;

    /**
     * Initial Boiling Point in Kelvin.
     */
    private double IBP = Double.NaN;

    /**
     * Final Boiling Point in Kelvin.
     */
    private double FBP = Double.NaN;

    /**
     * Distillation pressure in bara (standard atmospheric).
     */
    private double distillationPressure = 1.01325;

    /**
     * Residue volume fraction (undistilled).
     */
    private double residueFraction = 0.0;

    /**
     * Loss volume fraction (light ends boiling below the IBP).
     */
    private double lossFraction = 0.0;

    /**
     * Recovered liquid-volume fraction at each evaluated point (for liquid-volume basis).
     */
    private double[] liquidVolumeFractions;

    /**
     * Barometric (ambient) pressure for the Sydney Young correction, in mmHg.
     */
    private double barometricPressureMmHg = 760.0;

    /**
     * Reporting basis for the recovered fraction.
     */
    private D86Basis basis = D86Basis.MOLAR;

    /**
     * Optional product specification limits (point key -&gt; max temperature in Celsius).
     */
    private final Map<String, Double> specLimitsC = new LinkedHashMap<String, Double>();

    /**
     * Volume-percent breakpoints for the Riazi-Daubert ASTM D86 &harr; TBP interconversion.
     */
    private static final double[] CONV_PCT = { 0.0, 10.0, 30.0, 50.0, 70.0, 90.0, 95.0 };

    /**
     * Coefficient a for T_TBP = a (T_D86)^b at each breakpoint (Kelvin).
     */
    private static final double[] CONV_A = { 0.9177, 0.5564, 0.7617, 0.9013, 0.8821, 0.9552, 0.8177 };

    /**
     * Exponent b for T_TBP = a (T_D86)^b at each breakpoint (Kelvin).
     */
    private static final double[] CONV_B = { 1.0019, 1.0900, 1.0425, 1.0176, 1.0226, 1.0110, 1.0355 };

    /**
     * Reporting basis for the recovered (distilled) fraction of an ASTM D86 curve.
     */
    public enum D86Basis {

        /**
         * Recovered fraction interpreted as the molar vapor fraction (default, EOS equilibrium).
         */
        MOLAR,
        /**
         * Recovered fraction interpreted as the condensed liquid-volume fraction.
         */
        LIQUID_VOLUME,
        /**
         * Molar equilibrium (TBP-like) curve converted to ASTM D86 via Riazi-Daubert.
         */
        TBP_CONVERTED
    }

    /**
     * Constructor for Standard_ASTM_D86.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object representing the oil
     */
    public Standard_ASTM_D86(SystemInterface thermoSystem) {
        super("Standard_ASTM_D86", "ASTM D86 - Distillation of Petroleum Products at Atmospheric " + "Pressure", thermoSystem);
        initVolumeFractions();
    }

    /**
     * Initializes the default volume fraction points for the distillation curve.
     */
    private void initVolumeFractions() {
        numberOfPoints = 20;
        volumeFractions = new double[numberOfPoints];
        temperatures = new double[numberOfPoints];
        liquidVolumeFractions = new double[numberOfPoints];
        // IBP(~0.5%), 5%, 10%, 15%, 20%, 25%, 30%, 35%, 40%, 45%, 50%,
        // 55%, 60%, 65%, 70%, 75%, 80%, 85%, 90%, 95%
        double[] fracs = { 0.005, 0.05, 0.10, 0.15, 0.20, 0.25, 0.30, 0.35, 0.40, 0.45, 0.50, 0.55, 0.60, 0.65, 0.70, 0.75, 0.80, 0.85, 0.90, 0.95 };
        for (int i = 0; i < numberOfPoints; i++) {
            volumeFractions[i] = fracs[i];
            temperatures[i] = Double.NaN;
            liquidVolumeFractions[i] = Double.NaN;
        }
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Linear interpolation helper for a monotonically increasing fraction axis.
     *
     * @param fractionAxis the recovered-fraction values (x-axis)
     * @param temps the temperatures in Kelvin (y-axis)
     * @param fraction the recovered fraction to interpolate at (0.0 to 1.0)
     * @return interpolated temperature in Kelvin
     */
    private double interpolateK(double[] fractionAxis, double[] temps, double fraction) {
        if (fraction <= fractionAxis[0]) {
            return temps[0];
        }
        for (int i = 1; i < numberOfPoints; i++) {
            if (Double.isNaN(temps[i]) || Double.isNaN(temps[i - 1]) || Double.isNaN(fractionAxis[i]) || Double.isNaN(fractionAxis[i - 1])) {
                continue;
            }
            if (fraction <= fractionAxis[i]) {
                double dx = fractionAxis[i] - fractionAxis[i - 1];
                if (Math.abs(dx) < 1.0e-12) {
                    return temps[i];
                }
                double x = (fraction - fractionAxis[i - 1]) / dx;
                return temps[i - 1] + x * (temps[i] - temps[i - 1]);
            }
        }
        return temps[numberOfPoints - 1];
    }

    /**
     * Gets the temperature at a given distilled fraction on the molar (simulated) basis by linear interpolation.
     *
     * @param fraction the recovered fraction (0.0 to 1.0)
     * @return temperature in Kelvin at the specified fraction
     */
    private double getTemperatureAtFraction(double fraction) {
        return interpolateK(volumeFractions, temperatures, fraction);
    }

    /**
     * Gets the temperature at a given recovered liquid-volume fraction by interpolation.
     *
     * @param fraction the recovered liquid-volume fraction (0.0 to 1.0)
     * @return temperature in Kelvin at the specified fraction
     */
    private double liquidVolumeTemperatureAtFractionK(double fraction) {
        return interpolateK(liquidVolumeFractions, temperatures, fraction);
    }

    /**
     * Returns the reported temperature at a recovered fraction, honouring the active reporting basis and any
     * barometric-pressure correction.
     *
     * @param fraction the recovered fraction (0.0 to 1.0)
     * @return temperature in Kelvin
     */
    private double reportedTemperatureAtFractionK(double fraction) {
        double tk;
        switch(basis) {
            case LIQUID_VOLUME:
                tk = liquidVolumeTemperatureAtFractionK(fraction);
                break;
            case TBP_CONVERTED:
                tk = tbpToD86K(getTemperatureAtFraction(fraction), fraction * 100.0);
                break;
            default:
                tk = getTemperatureAtFraction(fraction);
                break;
        }
        return applyBarometricCorrectionK(tk);
    }

    /**
     * Reported Initial Boiling Point honouring basis and barometric correction.
     *
     * @return IBP in Celsius
     */
    private double reportedIBP() {
        if (Double.isNaN(IBP)) {
            return Double.NaN;
        }
        double tk = (basis == D86Basis.TBP_CONVERTED) ? tbpToD86K(IBP, 0.0) : IBP;
        return applyBarometricCorrectionK(tk) - 273.15;
    }

    /**
     * Reported Final Boiling Point honouring basis and barometric correction.
     *
     * @return FBP in Celsius
     */
    private double reportedFBP() {
        if (Double.isNaN(FBP)) {
            return Double.NaN;
        }
        double tk = (basis == D86Basis.TBP_CONVERTED) ? tbpToD86K(FBP, 100.0) : FBP;
        return applyBarometricCorrectionK(tk) - 273.15;
    }

    /**
     * Applies the Sydney Young barometric-pressure correction used by ASTM D86 to convert an observed temperature to the
     * equivalent at 760 mmHg.
     *
     * @param temperatureK the observed temperature in Kelvin
     * @return corrected temperature in Kelvin
     */
    private double applyBarometricCorrectionK(double temperatureK) {
        if (Double.isNaN(temperatureK) || Math.abs(barometricPressureMmHg - 760.0) < 1.0e-9) {
            return temperatureK;
        }
        double tC = temperatureK - 273.15;
        double cc = 0.00012 * (760.0 - barometricPressureMmHg) * (273.15 + tC);
        return temperatureK + cc;
    }

    /**
     * Interpolates the Riazi-Daubert interconversion coefficients (a, b) at a given volume percent.
     *
     * @param percent the volume percent distilled (0 to 100)
     * @return a two-element array {a, b}
     */
    private double[] conversionCoefficients(double percent) {
        int last = CONV_PCT.length - 1;
        if (percent <= CONV_PCT[0]) {
            return new double[] { CONV_A[0], CONV_B[0] };
        }
        if (percent >= CONV_PCT[last]) {
            return new double[] { CONV_A[last], CONV_B[last] };
        }
        for (int i = 1; i < CONV_PCT.length; i++) {
            if (percent <= CONV_PCT[i]) {
                double t = (percent - CONV_PCT[i - 1]) / (CONV_PCT[i] - CONV_PCT[i - 1]);
                double a = CONV_A[i - 1] + t * (CONV_A[i] - CONV_A[i - 1]);
                double b = CONV_B[i - 1] + t * (CONV_B[i] - CONV_B[i - 1]);
                return new double[] { a, b };
            }
        }
        return new double[] { CONV_A[last], CONV_B[last] };
    }

    /**
     * Converts a TBP temperature to the equivalent ASTM D86 temperature using the Riazi-Daubert relation T_TBP = a
     * (T_D86)^b (temperatures in Kelvin).
     *
     * @param tbpK TBP temperature in Kelvin
     * @param percent the volume percent distilled (0 to 100)
     * @return ASTM D86 temperature in Kelvin
     */
    private double tbpToD86K(double tbpK, double percent) {
        if (Double.isNaN(tbpK) || tbpK <= 0.0) {
            return tbpK;
        }
        double[] ab = conversionCoefficients(percent);
        return Math.pow(tbpK / ab[0], 1.0 / ab[1]);
    }

    /**
     * Converts an ASTM D86 temperature to the equivalent TBP temperature using the Riazi-Daubert relation T_TBP = a
     * (T_D86)^b (temperatures in Kelvin).
     *
     * @param d86K ASTM D86 temperature in Kelvin
     * @param percent the volume percent distilled (0 to 100)
     * @return TBP temperature in Kelvin
     */
    private double d86ToTbpK(double d86K, double percent) {
        if (Double.isNaN(d86K) || d86K <= 0.0) {
            return d86K;
        }
        double[] ab = conversionCoefficients(percent);
        return ab[0] * Math.pow(d86K, ab[1]);
    }

    /**
     * Computes the cumulative recovered liquid-volume fraction for the vapour formed at a flash point.
     *
     * @param fluid the flashed fluid holding gas and liquid phases
     * @param beta the molar vapor fraction at this point
     * @param vmFeed per-component liquid molar volume proxy (molar mass / liquid density)
     * @param sumVfeed the feed total liquid-volume proxy
     * @param nComp the number of components
     * @return recovered liquid-volume fraction (0.0 to 1.0)
     */
    private double computeRecoveredLiquidVolume(SystemInterface fluid, double beta, double[] vmFeed, double sumVfeed, int nComp) {
        if (sumVfeed <= 0.0) {
            return beta;
        }
        try {
            PhaseInterface gas = fluid.getPhase("gas");
            double sumVgas = 0.0;
            for (int c = 0; c < nComp; c++) {
                sumVgas += gas.getComponent(c).getx() * vmFeed[c];
            }
            double lv = beta * sumVgas / sumVfeed;
            if (lv < 0.0) {
                lv = 0.0;
            }
            if (lv > 1.0) {
                lv = 1.0;
            }
            return lv;
        } catch (Exception e) {
            return beta;
        }
    }

    /**
     * Splits the unrecovered fraction into a light-ends loss (components boiling below the IBP) and a heavy residue, on a
     * liquid-volume basis, so that recovery + loss + residue = 100%.
     *
     * @param zFeed per-component overall mole fractions
     * @param vmFeed per-component liquid molar volume proxy
     * @param sumVfeed the feed total liquid-volume proxy
     * @param nComp the number of components
     */
    private void computeRecoveryLossResidue(double[] zFeed, double[] vmFeed, double sumVfeed, int nComp) {
        double lossVol = 0.0;
        if (sumVfeed > 0.0 && !Double.isNaN(IBP)) {
            for (int c = 0; c < nComp; c++) {
                double tb = thermoSystem.getComponent(c).getNormalBoilingPoint();
                if (tb < IBP) {
                    lossVol += zFeed[c] * vmFeed[c];
                }
            }
            lossVol /= sumVfeed;
        }
        double maxFraction = volumeFractions[numberOfPoints - 1];
        double notRecovered = Math.max(0.0, 1.0 - maxFraction);
        lossFraction = Math.min(Math.max(0.0, lossVol), notRecovered);
        residueFraction = Math.max(0.0, notRecovered - lossFraction);
    }

    /**
     * Computes the component-based average boiling points and specific gravity from the fluid normal boiling points and
     * liquid densities.
     *
     * @return a four-element array {MABP_K, WABP_K, CABP_K, SG}
     */
    private double[] computeABPs() {
        int n = thermoSystem.getNumberOfComponents();
        double sumZ = 0.0;
        for (int i = 0; i < n; i++) {
            sumZ += thermoSystem.getComponent(i).getz();
        }
        if (sumZ <= 0.0) {
            sumZ = 1.0;
        }
        double mabp = 0.0;
        double sumMass = 0.0;
        double wabpNum = 0.0;
        double sumVol = 0.0;
        double cabpNum = 0.0;
        for (int i = 0; i < n; i++) {
            ComponentInterface c = thermoSystem.getComponent(i);
            double z = c.getz() / sumZ;
            double tb = c.getNormalBoilingPoint();
            double mass = z * c.getMolarMass();
            mabp += z * tb;
            sumMass += mass;
            wabpNum += mass * tb;
            double rho = 0.0;
            try {
                rho = c.getNormalLiquidDensity("kg/m3");
            } catch (Exception e) {
                rho = 0.0;
            }
            if (rho > 1.0e-6) {
                double vol = mass / rho;
                sumVol += vol;
                cabpNum += vol * Math.cbrt(tb);
            }
        }
        double wabp = (sumMass > 0.0) ? wabpNum / sumMass : Double.NaN;
        double cabp = (sumVol > 0.0) ? Math.pow(cabpNum / sumVol, 3.0) : Double.NaN;
        double sg = (sumVol > 0.0) ? (sumMass / sumVol) / 999.016 : Double.NaN;
        return new double[] { mabp, wabp, cabp, sg };
    }

    /**
     * Converts a temperature in Celsius to the requested unit.
     *
     * @param valueC the temperature in Celsius
     * @param unit the target unit ("C", "K", "F" or "R")
     * @return the converted temperature
     */
    private double convertTempFromC(double valueC, String unit) {
        if (Double.isNaN(valueC)) {
            return Double.NaN;
        }
        if ("K".equalsIgnoreCase(unit)) {
            return valueC + 273.15;
        } else if ("F".equalsIgnoreCase(unit)) {
            return valueC * 9.0 / 5.0 + 32.0;
        } else if ("R".equalsIgnoreCase(unit)) {
            return (valueC + 273.15) * 9.0 / 5.0;
        }
        return valueC;
    }

    public double[][] getDistillationCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getDistillationCurve(String tempUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getDistillationCurveKelvin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getTBPCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getD86Curve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDistillationPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDistillationPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public D86Basis getBasis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBasis(D86Basis basis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBarometricPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBarometricPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSpecLimit(String pointKey, double maxTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearSpecLimits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVABP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVABP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSlope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMABP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMABP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWABP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWABP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCABP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCABP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeABP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeABP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecificGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWatsonK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPercentRecovered() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPercentLoss() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPercentResidue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
