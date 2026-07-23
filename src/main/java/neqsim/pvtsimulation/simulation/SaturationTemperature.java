package neqsim.pvtsimulation.simulation;

import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SaturationPressure class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SaturationTemperature extends BasePVTsimulation {

    /**
     * Minimum temperature searched for saturation boundaries, in kelvin.
     */
    private static final double MINIMUM_SEARCH_TEMPERATURE_K = 30.0;

    /**
     * Maximum temperature searched for saturation boundaries, in kelvin.
     */
    private static final double MAXIMUM_SEARCH_TEMPERATURE_K = 1200.0;

    /**
     * Coarse temperature step used to bracket saturation boundaries, in kelvin.
     */
    private static final double SEARCH_TEMPERATURE_STEP_K = 10.0;

    /**
     * Temperature tolerance used when refining the saturation boundary, in kelvin.
     */
    private static final double TEMPERATURE_TOLERANCE_K = 1.0e-5;

    /**
     * Maximum bisection iterations used when refining the saturation boundary.
     */
    private static final int MAXIMUM_BISECTION_ITERATIONS = 500;

    /**
     * Constructor for SaturationPressure.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SaturationTemperature(SystemInterface tempSystem) {
        super(tempSystem);
    }

    public double calcSaturationTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks whether the system is multiphase at a trial temperature.
     *
     * @param trialTemperature temperature to test in kelvin
     * @return true when the TP flash gives more than one phase
     */
    private boolean isTwoPhaseAtTemperature(double trialTemperature) {
        getThermoSystem().setTemperature(trialTemperature);
        thermoOps.TPflash();
        return getThermoSystem().getNumberOfPhases() > 1;
    }

    /**
     * Refines the upper saturation temperature between a two-phase and a single-phase point.
     *
     * @param twoPhaseTemperature lower temperature known to be inside a two-phase region, in kelvin
     * @param singlePhaseTemperature higher temperature known to be outside the two-phase region, in kelvin
     * @return refined upper saturation temperature in kelvin
     */
    private double refineUpperSaturationTemperature(double twoPhaseTemperature, double singlePhaseTemperature) {
        double minTemp = twoPhaseTemperature;
        double maxTemp = singlePhaseTemperature;
        int iteration = 0;
        do {
            iteration++;
            double trialTemperature = (minTemp + maxTemp) / 2.0;
            if (isTwoPhaseAtTemperature(trialTemperature)) {
                minTemp = trialTemperature;
            } else {
                maxTemp = trialTemperature;
            }
        } while (Math.abs(maxTemp - minTemp) > TEMPERATURE_TOLERANCE_K && iteration < MAXIMUM_BISECTION_ITERATIONS);
        getThermoSystem().setTemperature(maxTemp);
        thermoOps.TPflash();
        return getThermoSystem().getTemperature();
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
