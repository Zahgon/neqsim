package neqsim.process.util.fire;

import java.util.Objects;
import neqsim.process.equipment.separator.Separator;

/**
 * Convenience wrapper that wires separator geometry and process conditions into the fire calculators so they can be
 * used directly from NeqSim process simulations.
 */
public final class SeparatorFireExposure {

    private SeparatorFireExposure() {
    }

    /**
     * Fire scenario configuration with sensible defaults so callers only override what they need.
     */
    public static final class FireScenarioConfig {

        private double fireTemperatureK = 1200.0;

        private double environmentalFactor = 1.0;

        private double emissivity = 0.35;

        private double viewFactor = 0.7;

        private double externalFilmCoefficientWPerM2K = 35.0;

        private double wettedInternalFilmCoefficientWPerM2K = 1500.0;

        private double unwettedInternalFilmCoefficientWPerM2K = 50.0;

        private double wallThicknessM = 0.02;

        private double thermalConductivityWPerMPerK = 45.0;

        private double allowableTensileStrengthPa = 2.4e8;

        public double fireTemperatureK() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setFireTemperatureK(double fireTemperatureK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double environmentalFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setEnvironmentalFactor(double environmentalFactor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double emissivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setEmissivity(double emissivity) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double viewFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setViewFactor(double viewFactor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double externalFilmCoefficientWPerM2K() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setExternalFilmCoefficientWPerM2K(double externalFilmCoefficientWPerM2K) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double wettedInternalFilmCoefficientWPerM2K() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setWettedInternalFilmCoefficientWPerM2K(double wettedInternalFilmCoefficientWPerM2K) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double unwettedInternalFilmCoefficientWPerM2K() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setUnwettedInternalFilmCoefficientWPerM2K(double unwettedInternalFilmCoefficientWPerM2K) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double wallThicknessM() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setWallThicknessM(double wallThicknessM) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double thermalConductivityWPerMPerK() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setThermalConductivityWPerMPerK(double thermalConductivityWPerMPerK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double allowableTensileStrengthPa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireScenarioConfig setAllowableTensileStrengthPa(double allowableTensileStrengthPa) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result bundle that exposes all fire-related calculations for a separator timestep.
     */
    public static final class FireExposureResult {

        private final double wettedArea;

        private final double unwettedArea;

        private final double poolFireHeatLoad;

        private final double radiativeHeatFlux;

        private final double unwettedRadiativeHeat;

        private final double flareRadiativeFlux;

        private final double flareRadiativeHeat;

        private final double totalFireHeat;

        private final FireHeatTransferCalculator.SurfaceTemperatureResult wettedWall;

        private final FireHeatTransferCalculator.SurfaceTemperatureResult unwettedWall;

        private final double vonMisesStressPa;

        private final double ruptureMarginPa;

        private final boolean ruptureLikely;

        public FireExposureResult(double wettedArea, double unwettedArea, double poolFireHeatLoad, double radiativeHeatFlux, double unwettedRadiativeHeat, double flareRadiativeFlux, double flareRadiativeHeat, double totalFireHeat, FireHeatTransferCalculator.SurfaceTemperatureResult wettedWall, FireHeatTransferCalculator.SurfaceTemperatureResult unwettedWall, double vonMisesStressPa, double ruptureMarginPa, boolean ruptureLikely) {
            this.wettedArea = wettedArea;
            this.unwettedArea = unwettedArea;
            this.poolFireHeatLoad = poolFireHeatLoad;
            this.radiativeHeatFlux = radiativeHeatFlux;
            this.unwettedRadiativeHeat = unwettedRadiativeHeat;
            this.flareRadiativeFlux = flareRadiativeFlux;
            this.flareRadiativeHeat = flareRadiativeHeat;
            this.totalFireHeat = totalFireHeat;
            this.wettedWall = wettedWall;
            this.unwettedWall = unwettedWall;
            this.vonMisesStressPa = vonMisesStressPa;
            this.ruptureMarginPa = ruptureMarginPa;
            this.ruptureLikely = ruptureLikely;
        }

        public double wettedArea() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double unwettedArea() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double poolFireHeatLoad() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double radiativeHeatFlux() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double unwettedRadiativeHeat() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double flareRadiativeFlux() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double flareRadiativeHeat() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double totalFireHeat() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireHeatTransferCalculator.SurfaceTemperatureResult wettedWall() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public FireHeatTransferCalculator.SurfaceTemperatureResult unwettedWall() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double vonMisesStressPa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double ruptureMarginPa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isRuptureLikely() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public static FireExposureResult evaluate(Separator separator, FireScenarioConfig config) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static FireExposureResult evaluate(Separator separator, FireScenarioConfig config, neqsim.process.equipment.flare.Flare flare, double flareGroundDistanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double applyFireHeating(Separator separator, FireExposureResult fireState, double timeStepSeconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
