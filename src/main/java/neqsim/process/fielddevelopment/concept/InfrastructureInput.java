package neqsim.process.fielddevelopment.concept;

import java.io.Serializable;

/**
 * Infrastructure and distances input for field concept definition.
 *
 * <p>
 * Captures the key infrastructure parameters needed for concept screening:
 * <ul>
 * <li>Tieback distance to host</li>
 * <li>Water depth</li>
 * <li>Export pipeline length</li>
 * <li>Power supply options</li>
 * <li>Processing location</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public final class InfrastructureInput implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Processing location type.
     */
    public enum ProcessingLocation {

        /**
         * All processing at host platform.
         */
        HOST_PLATFORM,
        /**
         * Processing on new dedicated platform.
         */
        NEW_PLATFORM,
        /**
         * Platform (alias for NEW_PLATFORM).
         */
        PLATFORM,
        /**
         * Subsea processing (separation, boosting).
         */
        SUBSEA,
        /**
         * Onshore processing.
         */
        ONSHORE,
        /**
         * FPSO.
         */
        FPSO
    }

    /**
     * Power supply option.
     */
    public enum PowerSupply {

        /**
         * Local gas turbine generation.
         */
        GAS_TURBINE,
        /**
         * Power from shore (electrification).
         */
        POWER_FROM_SHORE,
        /**
         * Power from host facility.
         */
        POWER_FROM_HOST,
        /**
         * Hybrid (partial electrification).
         */
        HYBRID,
        /**
         * Combined cycle gas turbine.
         */
        COMBINED_CYCLE,
        /**
         * Diesel generators.
         */
        DIESEL
    }

    /**
     * Export type.
     */
    public enum ExportType {

        /**
         * Wet gas export (multiphase).
         */
        WET_GAS,
        /**
         * Dry gas export (processed).
         */
        DRY_GAS,
        /**
         * Stabilized oil.
         */
        STABILIZED_OIL,
        /**
         * Rich gas + condensate.
         */
        RICH_GAS_CONDENSATE,
        /**
         * LNG.
         */
        LNG
    }

    // km
    private final double tiebackLength;

    // m
    private final double waterDepth;

    // km
    private final double exportPipelineLength;

    // inches
    private final double exportPipelineDiameter;

    // degC
    private final double ambientSeaTemperature;

    // degC
    private final double ambientAirTemperature;

    private final ProcessingLocation processingLocation;

    private final PowerSupply powerSupply;

    private final ExportType exportType;

    // fraction 0-1
    private final double hostCapacityAvailable;

    private final boolean insulatedFlowline;

    private final boolean electricHeating;

    private InfrastructureInput(Builder builder) {
        this.tiebackLength = builder.tiebackLength;
        this.waterDepth = builder.waterDepth;
        this.exportPipelineLength = builder.exportPipelineLength;
        this.exportPipelineDiameter = builder.exportPipelineDiameter;
        this.ambientSeaTemperature = builder.ambientSeaTemperature;
        this.ambientAirTemperature = builder.ambientAirTemperature;
        this.processingLocation = builder.processingLocation;
        this.powerSupply = builder.powerSupply;
        this.exportType = builder.exportType;
        this.hostCapacityAvailable = builder.hostCapacityAvailable;
        this.insulatedFlowline = builder.insulatedFlowline;
        this.electricHeating = builder.electricHeating;
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder subseaTieback() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Getters
    public double getTiebackLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExportPipelineLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExportPipelineDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientSeaTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientAirTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessingLocation getProcessingLocation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PowerSupply getPowerSupply() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ExportType getExportType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHostCapacityAvailable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInsulatedFlowline() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasElectricHeating() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isLongTieback() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDeepWater() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isElectrified() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTiebackLengthKm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterDepthM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExportPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedSeabedTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for InfrastructureInput.
     */
    public static final class Builder {

        private double tiebackLength = 10.0;

        private double waterDepth = 300.0;

        private double exportPipelineLength = 100.0;

        private double exportPipelineDiameter = 20.0;

        private double ambientSeaTemperature = 8.0;

        private double ambientAirTemperature = 10.0;

        private ProcessingLocation processingLocation = ProcessingLocation.HOST_PLATFORM;

        private PowerSupply powerSupply = PowerSupply.POWER_FROM_HOST;

        private ExportType exportType = ExportType.DRY_GAS;

        private double hostCapacityAvailable = 0.2;

        private boolean insulatedFlowline = false;

        private boolean electricHeating = false;

        private Builder() {
        }

        public Builder tiebackLength(double km) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waterDepth(double m) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder exportPipeline(double lengthKm, double diameterInches) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder ambientTemperatures(double seaDegC, double airDegC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder processingLocation(ProcessingLocation location) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder powerSupply(PowerSupply supply) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder exportType(ExportType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder hostCapacityAvailable(double fraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder insulatedFlowline(boolean insulated) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder electricHeating(boolean heated) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder exportPressure(double bara) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public InfrastructureInput build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
