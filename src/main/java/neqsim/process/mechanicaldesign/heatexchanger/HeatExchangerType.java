package neqsim.process.mechanicaldesign.heatexchanger;

import java.util.Objects;
import neqsim.process.equipment.heatexchanger.HeatExchanger;

/**
 * Catalogue of supported heat-exchanger configurations and their typical design data.
 */
public enum HeatExchangerType {

    /**
     * Shell-and-tube exchanger with carbon steel tubes.
     */
    SHELL_AND_TUBE("Shell and tube", 580.0, 5.0, new ShellAndTubeGeometry()),
    /**
     * Plate-and-frame exchanger for clean liquid service.
     */
    PLATE_AND_FRAME("Plate and frame", 1150.0, 2.0, new PlateAndFrameGeometry()),
    /**
     * Air-cooled fin-fan exchanger.
     */
    AIR_COOLER("Air cooled", 90.0, 12.0, new AirCoolerGeometry()),
    /**
     * Double-pipe exchanger suitable for smaller duties.
     */
    DOUBLE_PIPE("Double pipe", 350.0, 8.0, new DoublePipeGeometry()),
    /**
     * Plate-fin / brazed aluminium heat exchanger (BAHX) for cryogenic service.
     */
    PLATE_FIN("Plate-fin (BAHX)", 600.0, 1.5, new PlateFinGeometry());

    private final String displayName;

    private final double typicalOverallHeatTransferCoefficient;

    private final double allowableApproachTemperature;

    private final GeometryModel geometryModel;

    HeatExchangerType(String displayName, double typicalOverallHeatTransferCoefficient, double allowableApproachTemperature, GeometryModel geometryModel) {
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.typicalOverallHeatTransferCoefficient = typicalOverallHeatTransferCoefficient;
        this.allowableApproachTemperature = allowableApproachTemperature;
        this.geometryModel = Objects.requireNonNull(geometryModel, "geometryModel");
    }

    public String getDisplayName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTypicalOverallHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAllowableApproachTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HeatExchangerSizingResult createSizingResult(HeatExchanger exchanger, double requiredArea, double requiredUA, double approachTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    interface GeometryModel {

        HeatExchangerSizingResult size(HeatExchangerType type, HeatExchanger exchanger, double requiredArea, double requiredUA, double approachTemperature);
    }

    private static final class ShellAndTubeGeometry implements GeometryModel {

        // m
        private static final double TUBE_OUTER_DIAMETER = 0.019;

        // m
        private static final double DEFAULT_TUBE_LENGTH = 6.0;

        // pitch relative to OD
        private static final double TUBE_PITCH_FACTOR = 1.25;

        // m
        private static final double SHELL_WALL_THICKNESS = 0.012;

        // kg/m^3
        private static final double STEEL_DENSITY = 7850.0;

        @Override
        public HeatExchangerSizingResult size(HeatExchangerType type, HeatExchanger exchanger, double requiredArea, double requiredUA, double approachTemperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static final class PlateAndFrameGeometry implements GeometryModel {

        // m^2
        private static final double AREA_PER_PLATE_PAIR = 2.2;

        // m
        private static final double CHANNEL_SPACING = 0.003;

        // kg
        private static final double BASE_WEIGHT_PER_PLATE = 12.0;

        @Override
        public HeatExchangerSizingResult size(HeatExchangerType type, HeatExchanger exchanger, double requiredArea, double requiredUA, double approachTemperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static final class AirCoolerGeometry implements GeometryModel {

        private static final double FIN_SURFACE_MULTIPLIER = 2.5;

        // kg per m^2
        private static final double STRUCTURE_WEIGHT_FACTOR = 45.0;

        @Override
        public HeatExchangerSizingResult size(HeatExchangerType type, HeatExchanger exchanger, double requiredArea, double requiredUA, double approachTemperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static final class DoublePipeGeometry implements GeometryModel {

        // m
        private static final double INNER_PIPE_OUTER_DIAMETER = 0.05;

        // m
        private static final double ANNULUS_OUTER_DIAMETER = 0.11;

        // m
        private static final double PIPE_WALL_THICKNESS = 0.005;

        // kg/m^3
        private static final double STEEL_DENSITY = 7850.0;

        @Override
        public HeatExchangerSizingResult size(HeatExchangerType type, HeatExchanger exchanger, double requiredArea, double requiredUA, double approachTemperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Geometry model for plate-fin / brazed aluminium heat exchangers (BAHX).
     *
     * <p>
     * Sizes a BAHX core from required heat transfer area using typical offset-strip fin geometry. Aluminium 3003-H14
     * construction with brazed joints. The aspect ratio follows standard BAHX practice of approximately 6:1:1 (L:W:H).
     * </p>
     */
    private static final class PlateFinGeometry implements GeometryModel {

        // kg/m^3
        private static final double AL_DENSITY = 2730.0;

        private static final double METAL_FRACTION = 0.30;

        // m^2/m^3 typical BAHX
        private static final double SURFACE_AREA_DENSITY = 1000.0;

        // L:W:H ~ 6:1:1
        private static final double ASPECT_RATIO = 6.0;

        // m (1.6 mm parting sheet)
        private static final double PLATE_WALL_THICKNESS = 0.0016;

        @Override
        public HeatExchangerSizingResult size(HeatExchangerType type, HeatExchanger exchanger, double requiredArea, double requiredUA, double approachTemperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
