package neqsim.process.safety.dispersion;

import java.io.Serializable;

/**
 * Britter–McQuaid empirical correlation for continuous dense-gas (heavy) releases.
 *
 * <p>
 * Provides the maximum downwind distance at which the centerline concentration drops to a target dilution ratio C/Co
 * for steady, ground-level continuous releases of denser-than-air gases. Derived from the workbook charts in CCPS
 * Yellow Book / Britter &amp; McQuaid (1988).
 *
 * <p>
 * Use for neutrally buoyant or dense releases (e.g. LPG, propane, CO₂, chlorine) in flat terrain.
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>Britter R.E., McQuaid J. (1988) — Workbook on the dispersion of dense gases. HSE 17/1988</li>
 * <li>CCPS — Guidelines for Vapor Cloud Dispersion Models, 2nd Ed.</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class HeavyGasDispersion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double volumetricRateM3PerS;

    private final double sourceDensityKgPerM3;

    private final double airDensityKgPerM3;

    private final double windSpeedMperS;

    /**
     * Construct a Britter–McQuaid heavy-gas dispersion calculator.
     *
     * @param volumetricRateM3PerS continuous release volumetric flow at source conditions, m³/s
     * @param sourceDensityKgPerM3 source gas density at release conditions, kg/m³
     * @param airDensityKgPerM3 ambient air density, kg/m³ (≈1.20 at 20°C, sea level)
     * @param windSpeedMperS reference wind speed at 10 m, m/s
     */
    public HeavyGasDispersion(double volumetricRateM3PerS, double sourceDensityKgPerM3, double airDensityKgPerM3, double windSpeedMperS) {
        if (volumetricRateM3PerS <= 0.0 || sourceDensityKgPerM3 <= 0.0 || airDensityKgPerM3 <= 0.0 || windSpeedMperS <= 0.0) {
            throw new IllegalArgumentException("All inputs to HeavyGasDispersion must be positive");
        }
        this.volumetricRateM3PerS = volumetricRateM3PerS;
        this.sourceDensityKgPerM3 = sourceDensityKgPerM3;
        this.airDensityKgPerM3 = airDensityKgPerM3;
        this.windSpeedMperS = windSpeedMperS;
    }

    public double reducedGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double britterParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double distanceToConcentrationRatio(double concRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
