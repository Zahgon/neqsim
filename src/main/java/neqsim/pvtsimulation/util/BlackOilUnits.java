package neqsim.pvtsimulation.util;

/**
 * Unit system enumeration for Black Oil correlations.
 *
 * <p>
 * Supports conversion between field units (US oilfield) and SI/metric units commonly used in NeqSim.
 *
 * @author ESOL
 */
public enum BlackOilUnits {

    /**
     * Field units (US oilfield standard).
     *
     * <ul>
     * <li>Pressure: psia</li>
     * <li>Temperature: °F</li>
     * <li>GOR: scf/STB</li>
     * <li>FVF: bbl/STB or ft³/scf</li>
     * <li>Viscosity: cP</li>
     * <li>Density: lb/ft³</li>
     * </ul>
     */
    FIELD,
    /**
     * SI/Metric units.
     *
     * <ul>
     * <li>Pressure: bara</li>
     * <li>Temperature: °C</li>
     * <li>GOR: Sm³/Sm³</li>
     * <li>FVF: m³/Sm³</li>
     * <li>Viscosity: Pa·s (1 Pa·s = 1000 cP)</li>
     * <li>Density: kg/m³</li>
     * </ul>
     */
    SI,
    /**
     * NeqSim internal units.
     *
     * <ul>
     * <li>Pressure: bara</li>
     * <li>Temperature: K</li>
     * <li>GOR: Sm³/Sm³</li>
     * <li>FVF: m³/Sm³</li>
     * <li>Viscosity: Pa·s</li>
     * <li>Density: kg/m³</li>
     * </ul>
     */
    NEQSIM;

    // ==================== PRESSURE CONVERSIONS ====================
    public static double toPsia(double pressure, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fromPsia(double psia, BlackOilUnits toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== TEMPERATURE CONVERSIONS ====================
    public static double toFahrenheit(double temperature, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fromFahrenheit(double fahrenheit, BlackOilUnits toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double toRankine(double temperature, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== GOR CONVERSIONS ====================
    /**
     * Conversion factor: scf/STB to Sm³/Sm³.
     */
    private static final double SCF_STB_TO_SM3_SM3 = 0.178108;

    public static double toScfPerStb(double gor, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fromScfPerStb(double scfPerStb, BlackOilUnits toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== VISCOSITY CONVERSIONS ====================
    public static double toCentipoise(double viscosity, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fromCentipoise(double centipoise, BlackOilUnits toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== DENSITY CONVERSIONS ====================
    /**
     * Conversion factor: lb/ft³ to kg/m³.
     */
    private static final double LB_FT3_TO_KG_M3 = 16.01846;

    public static double toLbPerFt3(double density, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fromLbPerFt3(double lbPerFt3, BlackOilUnits toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== FVF CONVERSIONS ====================
    public static double convertBo(double bo, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Conversion factor: rcf/scf to rm³/Sm³.
     */
    private static final double RCF_SCF_TO_RM3_SM3 = 1.0;

    public static double convertBg(double bg, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== COMPRESSIBILITY CONVERSIONS ====================
    public static double toPerPsi(double compressibility, BlackOilUnits fromUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fromPerPsi(double perPsi, BlackOilUnits toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
