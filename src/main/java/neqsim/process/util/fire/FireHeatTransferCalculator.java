package neqsim.process.util.fire;

/**
 * Calculates metal wall temperatures for wetted and unwetted zones during fire exposure.
 *
 * <p>
 * The model treats the vessel wall as a one-dimensional thermal resistance network and solves for wall temperatures
 * using the imposed fire temperature and process fluid temperature. It can be combined with
 * {@link FireHeatLoadCalculator} to evaluate transient blowdown cases where external heat input varies over time.
 */
public final class FireHeatTransferCalculator {

    private FireHeatTransferCalculator() {
    }

    /**
     * Result container for surface temperature calculations.
     */
    public static final class SurfaceTemperatureResult {

        private final double heatFlux;

        private final double innerWallTemperatureK;

        private final double outerWallTemperatureK;

        /**
         * Creates a result container.
         *
         * @param heatFlux Heat flux through the wall [W/m2]
         * @param innerWallTemperatureK Inner wall temperature [K]
         * @param outerWallTemperatureK Outer wall temperature [K]
         */
        public SurfaceTemperatureResult(double heatFlux, double innerWallTemperatureK, double outerWallTemperatureK) {
            this.heatFlux = heatFlux;
            this.innerWallTemperatureK = innerWallTemperatureK;
            this.outerWallTemperatureK = outerWallTemperatureK;
        }

        public double heatFlux() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double innerWallTemperatureK() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double outerWallTemperatureK() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public static SurfaceTemperatureResult calculateWallTemperatures(double processFluidTemperatureK, double fireTemperatureK, double wallThicknessM, double thermalConductivityWPerMPerK, double internalFilmCoefficientWPerM2K, double externalFilmCoefficientWPerM2K) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
