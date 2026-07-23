package neqsim.thermo.util.humidair;

/**
 * Utility class for common humid air calculations.
 *
 * <p>
 * The methods are adapted from the ASHRAE Handbook Fundamentals (2017) and the
 * <a href="https://github.com/CoolProp/CoolProp">CoolProp</a> implementation {@code HumidAirProp.cpp}. Saturation
 * vapour pressures are calculated from the IAPWS formulation of Wagner and Pruss (2002).
 * </p>
 *
 * @author esol
 */
public final class HumidAir {

    /**
     * Ratio of molar masses M_w/M_da.
     */
    private static final double EPSILON = 0.621945;

    private HumidAir() {
    }

    public static double saturationPressureWater(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double humidityRatioFromRH(double temperature, double pressure, double relativeHumidity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double relativeHumidity(double temperature, double pressure, double humidityRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double dewPointTemperature(double humidityRatio, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double enthalpy(double temperature, double humidityRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double cairSat(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
