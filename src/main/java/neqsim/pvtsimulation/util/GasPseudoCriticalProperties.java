package neqsim.pvtsimulation.util;

/**
 * Gas pseudocritical property correlations for natural gas mixtures.
 *
 * <p>
 * Provides correlations to estimate pseudocritical temperature (Kelvin) and pressure (bara) of natural gas mixtures
 * from gas specific gravity. These are essential inputs for corresponding-states correlations (Z-factor, viscosity,
 * compressibility) when detailed composition is unavailable.
 *
 * <p>
 * <b>Default units:</b> All public methods use Kelvin and bara. Internal correlation coefficients use Rankine and psia
 * as published, with conversion at the API boundary.
 *
 * <p>
 * <b>Supported correlations:</b>
 * <ul>
 * <li><b>Standing (1981)</b> - simple correlation from gas specific gravity</li>
 * <li><b>Sutton (1985)</b> - improved accuracy for wider range of gas gravities</li>
 * <li><b>Piper-McCain-Corredor (2012)</b> - uses non-hydrocarbon mole fractions</li>
 * </ul>
 *
 * <p>
 * <b>Acid gas correction:</b>
 * <ul>
 * <li><b>Wichert-Aziz (1972)</b> - correction for H2S and CO2 content</li>
 * </ul>
 *
 * @author ESOL
 * @version 2.0
 */
public final class GasPseudoCriticalProperties {

    /**
     * Conversion factor: Rankine to Kelvin.
     */
    private static final double R_TO_K = 5.0 / 9.0;

    /**
     * Conversion factor: Kelvin to Rankine.
     */
    private static final double K_TO_R = 9.0 / 5.0;

    /**
     * Conversion factor: psia per bara.
     */
    private static final double PSIA_PER_BARA = 14.5038;

    private GasPseudoCriticalProperties() {
        // Utility class
    }

    // ==================== STANDING (1981) ====================
    public static double pseudoCriticalTemperatureStanding(double gammaG) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double pseudoCriticalPressureStanding(double gammaG) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== SUTTON (1985) ====================
    public static double pseudoCriticalTemperatureSutton(double gammaG) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double pseudoCriticalPressureSutton(double gammaG) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== PIPER-McCAIN-CORREDOR (2012) ====================
    public static double pseudoCriticalTemperaturePiper(double gammaG, double yH2S, double yCO2, double yN2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double pseudoCriticalPressurePiper(double gammaG, double yH2S, double yCO2, double yN2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Critical properties of non-hydrocarbon components (Rankine/psia for correlation)
    /**
     * H2S critical temperature (Rankine).
     */
    private static final double TC_H2S = 672.35;

    /**
     * H2S critical pressure (psia).
     */
    private static final double PC_H2S = 1306.0;

    /**
     * CO2 critical temperature (Rankine).
     */
    private static final double TC_CO2 = 547.58;

    /**
     * CO2 critical pressure (psia).
     */
    private static final double PC_CO2 = 1071.0;

    /**
     * N2 critical temperature (Rankine).
     */
    private static final double TC_N2 = 227.16;

    /**
     * N2 critical pressure (psia).
     */
    private static final double PC_N2 = 493.1;

    /**
     * Compute J and K Stewart-Burkhardt-Voo parameters using Piper-McCain-Corredor regression coefficients. All internal
     * calculations in Rankine/psia.
     *
     * @param gammaG Total gas specific gravity (air = 1.0)
     * @param yH2S Mole fraction of H2S
     * @param yCO2 Mole fraction of CO2
     * @param yN2 Mole fraction of N2
     * @return double array [J, K]
     */
    private static double[] piperJK(double gammaG, double yH2S, double yCO2, double yN2) {
        double yHC = 1.0 - yH2S - yCO2 - yN2;
        if (yHC <= 0.0) {
            yHC = 1.0;
        }
        double gammaGHC = (gammaG - 0.9672 * yN2 - 1.1765 * yCO2 - 1.5196 * yH2S) / yHC;
        if (gammaGHC < 0.55) {
            gammaGHC = 0.55;
        }
        double fH2SJ = yH2S * (TC_H2S / PC_H2S);
        double fCO2J = yCO2 * (TC_CO2 / PC_CO2);
        double fN2J = yN2 * (TC_N2 / PC_N2);
        double j = 0.11582 - 0.45820 * fH2SJ - 0.90348 * fCO2J - 0.66026 * fN2J + 0.70729 * gammaGHC - 0.099397 * gammaGHC * gammaGHC;
        double fH2SK = yH2S * Math.sqrt(TC_H2S / PC_H2S);
        double fCO2K = yCO2 * Math.sqrt(TC_CO2 / PC_CO2);
        double fN2K = yN2 * Math.sqrt(TC_N2 / PC_N2);
        double k = 3.8216 - 0.06534 * fH2SK - 0.42113 * fCO2K - 0.91249 * fN2K + 17.438 * gammaGHC - 3.2191 * gammaGHC * gammaGHC;
        return new double[] { j, k };
    }

    // ==================== WICHERT-AZIZ CORRECTION (1972) ====================
    public static double[] wichertAzizCorrection(double tpcKelvin, double ppcBara, double yH2S, double yCO2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== REDUCED PROPERTY CALCULATORS ====================
    public static double pseudoReducedTemperature(double temperatureK, double tpcKelvin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double pseudoReducedPressure(double pressureBara, double ppcBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
