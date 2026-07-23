package neqsim.process.safety.dispersion;

import java.io.Serializable;

/**
 * Probit (probability unit) consequence model for fatality / injury fraction from a hazard dose.
 *
 * <p>
 * Computes Y = a + b · ln(D), then converts the probit Y to a fatality fraction via the standard normal CDF: P = 0.5 ·
 * (1 + erf((Y − 5) / √2)). The dose D depends on the hazard:
 * <ul>
 * <li><b>Toxic:</b> D = ∫ C^n dt with C in ppm, t in min (varies by chemical)</li>
 * <li><b>Thermal:</b> D = ∫ I^(4/3) dt with I in W/m², t in s</li>
 * <li><b>Overpressure:</b> D = ΔP in Pa (or with impulse for structural damage)</li>
 * </ul>
 *
 * <p>
 * <b>References:</b> CCPS Yellow Book / Eisenberg, Lynch &amp; Breeding (1975) / TNO Green Book.
 *
 * @author ESOL
 * @version 1.0
 */
public class ProbitModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double a;

    private final double b;

    private final double n;

    /**
     * Construct a probit model with constants Y = a + b · ln(D^n) ≡ a + b·n·ln(D). Many sources publish (a, b) with n
     * already absorbed; in that case set n = 1.
     *
     * @param a probit intercept
     * @param b probit slope
     * @param n dose exponent (use 1 if (a,b) already include it)
     */
    public ProbitModel(double a, double b, double n) {
        this.a = a;
        this.b = b;
        this.n = n;
    }

    public double probit(double dose) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double probability(double Y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double probabilityFromDose(double dose) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Abramowitz & Stegun 7.1.26 erf approximation
    private static double erf(double x) {
        double sign = x < 0.0 ? -1.0 : 1.0;
        x = Math.abs(x);
        double t = 1.0 / (1.0 + 0.3275911 * x);
        double y = 1.0 - (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t - 0.284496736) * t + 0.254829592) * t * Math.exp(-x * x);
        return sign * y;
    }

    // ------------------------------------------------------------------
    // Library of common probit constants (CCPS Yellow Book, Table 5.16)
    // ------------------------------------------------------------------
    public static ProbitModel h2sFatality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProbitModel chlorineFatality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProbitModel ammoniaFatality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProbitModel thermalFatality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProbitModel blastLungFatality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
