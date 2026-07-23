package neqsim.physicalproperties.interfaceproperties.solidadsorption;

import neqsim.thermo.system.SystemInterface;

/**
 * Utility class for estimating fluid properties needed by adsorption models.
 *
 * <p>
 * Provides methods for estimating saturation pressure, liquid molar volume, and surface tension using generalized
 * correlations based on critical properties and acentric factor.
 * </p>
 *
 * <p>
 * Correlations used:
 * </p>
 * <ul>
 * <li>Lee-Kesler for vapor pressure</li>
 * <li>Rackett for saturated liquid molar volume</li>
 * <li>Macleod-Sugden for surface tension</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public final class FluidPropertyEstimator {

    /**
     * Private constructor to prevent instantiation.
     */
    private FluidPropertyEstimator() {
        // Utility class
    }

    public static double estimateSaturationPressure(double temperature, double tc, double pc, double omega) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateSaturationPressure(SystemInterface system, int phaseNum, int compNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateLiquidMolarVolume(double temperature, double tc, double vc, double omega) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateLiquidMolarVolume(SystemInterface system, int phaseNum, int compNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateSurfaceTension(double temperature, double tc, double parachor, double liquidMolarVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateSurfaceTension(SystemInterface system, int phaseNum, int compNum, double liquidMolarVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double[] estimateAllProperties(SystemInterface system, int phaseNum, int compNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double[] estimateAllSaturationPressures(SystemInterface system, int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
