package neqsim.process.safety.overpressure;

/**
 * Package-private helper providing compressible nozzle/orifice mass-flow relations used by the TR3001 overpressure
 * relief-load calculators.
 *
 * <p>
 * The relations are the standard isentropic nozzle (API 520 critical-flow) equations. When the downstream/upstream
 * pressure ratio falls at or below the critical ratio the flow is choked (sonic); otherwise a sub-critical relation is
 * used. These are screening relations: real valve trim geometry, friction and two-phase flashing are not modelled.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
final class NozzleFlow {

    /**
     * Universal gas constant in J/(mol K).
     */
    static final double R_GAS = 8.314462618;

    /**
     * Private constructor to prevent instantiation of this static-only helper.
     */
    private NozzleFlow() {
    }

    static double criticalPressureRatio(double k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double gasMassRateKgPerS(double dischargeCoefficient, double areaM2, double upstreamPressurePa, double downstreamPressurePa, double upstreamTemperatureK, double molarMassKgPerMol, double specificHeatRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static boolean isChoked(double upstreamPressurePa, double downstreamPressurePa, double specificHeatRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double liquidMassRateKgPerS(double dischargeCoefficient, double areaM2, double upstreamPressurePa, double downstreamPressurePa, double liquidDensityKgPerM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
