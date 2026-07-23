package neqsim.process.util.fire;

/**
 * Utility methods for estimating fire heat loads for blowdown and relief calculations.
 *
 * <p>
 * The calculator supports the legacy API 521 pool fire correlation as well as a generalized Stefan-Boltzmann
 * formulation that can account for configuration factors. The values are expressed in SI units to make them easy to
 * integrate with the rest of the NeqSim process equipment model.
 */
public final class FireHeatLoadCalculator {

    private FireHeatLoadCalculator() {
    }

    /**
     * Stefan-Boltzmann constant in W/(m^2*K^4).
     */
    public static final double STEFAN_BOLTZMANN = 5.670374419e-8;

    public static double api521PoolFireHeatLoad(double wettedArea, double environmentalFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double generalizedStefanBoltzmannHeatFlux(double emissivity, double viewFactor, double flameTemperatureK, double surfaceTemperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
