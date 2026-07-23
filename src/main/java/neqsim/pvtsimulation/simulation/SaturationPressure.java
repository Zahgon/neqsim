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
public class SaturationPressure extends BasePVTsimulation {

    /**
     * Minimum pressure searched for saturation boundaries, in bara.
     */
    private static final double MINIMUM_SEARCH_PRESSURE_BARA = 1.0;

    /**
     * Maximum pressure searched for saturation boundaries, in bara.
     */
    private static final double MAXIMUM_SEARCH_PRESSURE_BARA = 1000.0;

    /**
     * Coarse pressure step used to bracket saturation boundaries, in bara.
     */
    private static final double SEARCH_PRESSURE_STEP_BARA = 10.0;

    /**
     * Pressure tolerance used when refining the saturation boundary, in bara.
     */
    private static final double PRESSURE_TOLERANCE_BARA = 1.0e-5;

    /**
     * Maximum bisection iterations used when refining the saturation boundary.
     */
    private static final int MAXIMUM_BISECTION_ITERATIONS = 500;

    /**
     * Constructor for SaturationPressure.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SaturationPressure(SystemInterface tempSystem) {
        super(tempSystem);
    }

    public double calcSaturationPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks whether the system is multiphase at a trial pressure.
     *
     * @param trialPressure pressure to test in bara
     * @return true when the TP flash gives more than one phase
     */
    private boolean isTwoPhaseAtPressure(double trialPressure) {
        getThermoSystem().setPressure(trialPressure);
        thermoOps.TPflash();
        return getThermoSystem().getNumberOfPhases() > 1;
    }

    /**
     * Refines the upper saturation pressure between a two-phase and a single-phase point.
     *
     * @param twoPhasePressure lower pressure known to be inside a two-phase region, in bara
     * @param singlePhasePressure higher pressure known to be outside the two-phase region, in bara
     * @return refined upper saturation pressure in bara
     */
    private double refineUpperSaturationPressure(double twoPhasePressure, double singlePhasePressure) {
        double minPres = twoPhasePressure;
        double maxPres = singlePhasePressure;
        int iteration = 0;
        do {
            iteration++;
            double trialPressure = (minPres + maxPres) / 2.0;
            if (isTwoPhaseAtPressure(trialPressure)) {
                minPres = trialPressure;
            } else {
                maxPres = trialPressure;
            }
        } while (Math.abs(maxPres - minPres) > PRESSURE_TOLERANCE_BARA && iteration < MAXIMUM_BISECTION_ITERATIONS);
        getThermoSystem().setPressure(maxPres);
        thermoOps.TPflash();
        return getThermoSystem().getPressure();
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSaturationPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
