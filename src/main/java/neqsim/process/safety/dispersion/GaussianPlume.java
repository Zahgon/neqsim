package neqsim.process.safety.dispersion;

import java.io.Serializable;

/**
 * Pasquill–Gifford Gaussian plume dispersion model for neutral / passive gas releases.
 *
 * <p>
 * Implements the steady-state Gaussian plume centerline and ground-level concentration formulae (Briggs urban / rural
 * sigma coefficients) for the six Pasquill atmospheric stability classes (A–F).
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>EPA-454/R-99-005 — Industrial Source Complex (ISC) Dispersion Models, Vol II</li>
 * <li>Briggs G.A. (1973) — Diffusion estimation for small emissions</li>
 * <li>CCPS — Guidelines for Consequence Analysis of Chemical Releases</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class GaussianPlume implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Pasquill atmospheric stability classes.
     */
    public enum Stability {

        /**
         * Extremely unstable.
         */
        A,
        /**
         * Moderately unstable.
         */
        B,
        /**
         * Slightly unstable.
         */
        C,
        /**
         * Neutral.
         */
        D,
        /**
         * Slightly stable.
         */
        E,
        /**
         * Moderately stable.
         */
        F
    }

    /**
     * Terrain category for sigma correlation selection.
     */
    public enum Terrain {

        /**
         * Open / rural terrain.
         */
        RURAL,
        /**
         * Built-up / urban terrain.
         */
        URBAN
    }

    private final double emissionRateKgPerS;

    private final double effectiveStackHeightM;

    private final double windSpeedMperS;

    private final Stability stability;

    private final Terrain terrain;

    /**
     * Construct a Gaussian plume model.
     *
     * @param emissionRateKgPerS continuous source strength in kg/s
     * @param effectiveStackHeightM effective release height (stack + buoyancy rise) in m
     * @param windSpeedAtRefM10m wind speed at 10 m reference in m/s
     * @param stability Pasquill atmospheric stability class
     * @param terrain rural or urban terrain
     */
    public GaussianPlume(double emissionRateKgPerS, double effectiveStackHeightM, double windSpeedAtRefM10m, Stability stability, Terrain terrain) {
        if (emissionRateKgPerS < 0.0 || windSpeedAtRefM10m <= 0.0) {
            throw new IllegalArgumentException("emissionRate must be >=0 and windSpeed must be >0");
        }
        this.emissionRateKgPerS = emissionRateKgPerS;
        this.effectiveStackHeightM = effectiveStackHeightM;
        this.windSpeedMperS = windSpeedAtRefM10m;
        this.stability = stability;
        this.terrain = terrain;
    }

    public double sigmaY(double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double sigmaZ(double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double[] briggsY() {
        boolean rural = terrain == Terrain.RURAL;
        switch(stability) {
            case A:
                return rural ? new double[] { 0.22, 0.0001 } : new double[] { 0.32, 0.0004 };
            case B:
                return rural ? new double[] { 0.16, 0.0001 } : new double[] { 0.32, 0.0004 };
            case C:
                return rural ? new double[] { 0.11, 0.0001 } : new double[] { 0.22, 0.0004 };
            case D:
                return rural ? new double[] { 0.08, 0.0001 } : new double[] { 0.16, 0.0004 };
            case E:
                return rural ? new double[] { 0.06, 0.0001 } : new double[] { 0.11, 0.0004 };
            case F:
            default:
                return rural ? new double[] { 0.04, 0.0001 } : new double[] { 0.11, 0.0004 };
        }
    }

    private double[] briggsZ() {
        boolean rural = terrain == Terrain.RURAL;
        // {a, b, exponent}
        switch(stability) {
            case A:
                return rural ? new double[] { 0.20, 0.0, 1.0 } : new double[] { 0.24, 0.001, 0.5 };
            case B:
                return rural ? new double[] { 0.12, 0.0, 1.0 } : new double[] { 0.24, 0.001, 0.5 };
            case C:
                return rural ? new double[] { 0.08, 0.0002, 0.5 } : new double[] { 0.20, 0.0, 1.0 };
            case D:
                return rural ? new double[] { 0.06, 0.0015, 0.5 } : new double[] { 0.14, 0.0003, 0.5 };
            case E:
                return rural ? new double[] { 0.03, 0.0003, 1.0 } : new double[] { 0.08, 0.00015, 0.5 };
            case F:
            default:
                return rural ? new double[] { 0.016, 0.0003, 1.0 } : new double[] { 0.08, 0.00015, 0.5 };
        }
    }

    public double concentration(double x, double y, double z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double centerlineGroundConcentration(double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double distanceToConcentration(double thresholdKgPerM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
