package neqsim.pvtsimulation.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Water and brine property correlations for reservoir engineering.
 *
 * <p>
 * Provides empirical correlations for water/brine thermodynamic and transport properties commonly needed in reservoir
 * simulation and production engineering. All public methods use Kelvin for temperature and bara for pressure by
 * default.
 *
 * <p>
 * <b>Default units:</b> temperature in Kelvin (K), pressure in bara, salinity in ppm (mg/L) unless otherwise noted.
 * Correlations are computed internally in their published unit systems (typically Fahrenheit / psia) and converted at
 * the API boundary.
 *
 * <p>
 * <b>Correlations included:</b>
 * <ul>
 * <li><b>Water FVF</b> - McCain (1991) and Osif (1988)</li>
 * <li><b>Water Viscosity</b> - McCain and Meehan (1980) dead + live water</li>
 * <li><b>Water Compressibility</b> - McCain (1991) with salinity correction</li>
 * <li><b>Brine Density</b> - Batzle and Wang (1992)</li>
 * <li><b>Solution Gas-Water Ratio</b> - Culberson and McKetta (1951)</li>
 * <li><b>Water-Gas Surface Tension</b> - Jennings and Newman (1971)</li>
 * </ul>
 *
 * @author ESOL
 * @version 2.0
 */
public final class WaterPropertyCorrelations {

    /**
     * Conversion: Kelvin to Fahrenheit.
     */
    private static final double K_TO_F_SCALE = 9.0 / 5.0;

    /**
     * Conversion offset: Kelvin to Fahrenheit.
     */
    private static final double K_TO_F_OFFSET = -459.67;

    /**
     * Conversion: bara to psia.
     */
    private static final double BARA_TO_PSIA = 14.5038;

    /**
     * Conversion: bara to MPa.
     */
    private static final double BARA_TO_MPA = 0.1;

    /**
     * Conversion: 1/psi to 1/bara.
     */
    private static final double INV_PSI_TO_INV_BARA = 14.5038;

    private WaterPropertyCorrelations() {
        // Utility class
    }

    /**
     * Convert Kelvin to Fahrenheit.
     *
     * @param tempK Temperature in Kelvin
     * @return Temperature in Fahrenheit
     */
    private static double toF(double tempK) {
        return tempK * K_TO_F_SCALE + K_TO_F_OFFSET;
    }

    /**
     * Convert bara to psia.
     *
     * @param pBara Pressure in bara
     * @return Pressure in psia
     */
    private static double toPsia(double pBara) {
        return pBara * BARA_TO_PSIA;
    }

    // ==================== WATER FORMATION VOLUME FACTOR ====================
    public static double waterFVFMcCain(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double waterFVFOsif(double temperatureK, double pressureBara, double salinityPpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== WATER VISCOSITY ====================
    public static double deadWaterViscosityMcCain(double temperatureK, double salinityPpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double waterViscosityMcCain(double temperatureK, double pressureBara, double salinityPpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== WATER COMPRESSIBILITY ====================
    public static double waterCompressibilityMcCain(double temperatureK, double pressureBara, double salinityPpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== BRINE DENSITY ====================
    public static double brineDensityBatzleWang(double temperatureK, double pressureBara, double salinityWtFrac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double waterDensity(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== SOLUTION GAS-WATER RATIO ====================
    public static double solutionGasWaterRatioCulberson(double temperatureK, double pressureBara, double salinityPpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== SURFACE TENSION ====================
    public static double waterGasSurfaceTension(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== SUMMARY METHOD ====================
    public static Map<String, Double> waterPropertiesSummary(double temperatureK, double pressureBara, double salinityPpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
