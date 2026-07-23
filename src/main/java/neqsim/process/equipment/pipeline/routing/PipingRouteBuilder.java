package neqsim.process.equipment.pipeline.routing;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.pipeline.PipeBeggsAndBrills;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessConnection;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Builds a serial route-level piping hydraulics model from structured line-list data.
 *
 * <p>
 * The builder stores route segments with from/to nodes, hydraulic diameter, straight length, optional wall thickness,
 * roughness, elevation change, and K-value minor losses. Calling {@link #build(StreamInterface)} creates a
 * {@link ProcessSystem} containing the inlet stream and one {@link PipeBeggsAndBrills} unit per segment, wired in the
 * same order as the line-list rows.
 * </p>
 *
 * <p>
 * Minor losses are converted from resistance coefficient K to equivalent length ratio L/D using a configurable Darcy
 * friction factor assumption. The default assumption is 0.02, a typical turbulent screening value.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PipingRouteBuilder implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Default Darcy friction factor used for converting K values to L/D values.
     */
    private static final double DEFAULT_MINOR_LOSS_FRICTION_FACTOR = 0.02;

    private final List<RouteSegment> segments = new ArrayList<RouteSegment>();

    private double defaultPipeWallRoughnessMeters = 1.0e-5;

    private int defaultNumberOfIncrements = 5;

    private double minorLossFrictionFactor = DEFAULT_MINOR_LOSS_FRICTION_FACTOR;

    private PipeBeggsAndBrills.HeatTransferMode defaultHeatTransferMode = PipeBeggsAndBrills.HeatTransferMode.ISOTHERMAL;

    /**
     * Creates an empty piping route builder.
     */
    public PipingRouteBuilder() {
    }

    public PipingRouteBuilder addSegment(String fromNode, String toNode, double length, String lengthUnit, double nominalDiameter, String diameterUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder addSegment(String segmentId, String fromNode, String toNode, double length, String lengthUnit, double nominalDiameter, String diameterUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder setSegmentWallThickness(String segmentId, double wallThickness, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder setSegmentElevationChange(String segmentId, double elevationChange, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder setSegmentPipeWallRoughness(String segmentId, double roughness, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder addMinorLoss(String segmentId, String fittingType, double kValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder setDefaultPipeWallRoughness(double roughness, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder setMinorLossFrictionFactor(double frictionFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder setDefaultNumberOfIncrements(int numberOfIncrements) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingRouteBuilder setDefaultHeatTransferMode(PipeBeggsAndBrills.HeatTransferMode heatTransferMode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem build(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface addToProcessSystem(ProcessSystem process, StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface addToProcessSystem(ProcessSystem process, StreamInterface inletStream, String sourceEquipmentName, String sourcePortName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<RouteSegment> getSegments() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RouteSegment getSegment(String segmentId) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates and configures one Beggs-and-Brill pipe for a route segment.
     *
     * @param segment route segment definition
     * @param inletStream inlet stream connected to the pipe
     * @return configured pipe unit
     */
    private PipeBeggsAndBrills createPipe(RouteSegment segment, StreamInterface inletStream) {
        PipeBeggsAndBrills pipe = new PipeBeggsAndBrills(segment.getPipeName(), inletStream);
        pipe.setLength(segment.lengthMeters);
        pipe.setDiameter(segment.nominalDiameterMeters);
        pipe.setElevation(segment.elevationChangeMeters);
        pipe.setPipeWallRoughness(segment.getPipeWallRoughness(defaultPipeWallRoughnessMeters));
        pipe.setNumberOfIncrements(defaultNumberOfIncrements);
        pipe.setHeatTransferMode(defaultHeatTransferMode);
        if (!Double.isNaN(segment.wallThicknessMeters)) {
            pipe.setWallThickness(segment.wallThicknessMeters);
            pipe.setThickness(segment.wallThicknessMeters);
        }
        for (MinorLoss minorLoss : segment.minorLosses) {
            pipe.addFitting(minorLoss.fittingType, minorLoss.equivalentLengthRatio);
        }
        return pipe;
    }

    /**
     * Recalculates stored equivalent length ratios after the friction factor assumption changes.
     */
    private void recalculateMinorLossEquivalentLengths() {
        for (RouteSegment segment : segments) {
            for (MinorLoss minorLoss : segment.minorLosses) {
                minorLoss.equivalentLengthRatio = minorLoss.kValue / minorLossFrictionFactor;
            }
        }
    }

    /**
     * Finds a segment or throws an exception.
     *
     * @param segmentId segment id or route reference
     * @return matching route segment
     * @throws IllegalArgumentException if no segment matches
     */
    private RouteSegment findSegmentOrThrow(String segmentId) {
        RouteSegment segment = findSegment(segmentId);
        if (segment == null) {
            throw new IllegalArgumentException("Unknown route segment: " + segmentId);
        }
        return segment;
    }

    /**
     * Finds a segment by id or by route reference.
     *
     * @param segmentId segment id or route reference
     * @return matching route segment, or null if none matches
     */
    private RouteSegment findSegment(String segmentId) {
        if (segmentId == null) {
            return null;
        }
        String reference = segmentId.trim();
        for (RouteSegment segment : segments) {
            if (segment.segmentId.equals(reference) || segment.getArrowReference().equals(reference) || segment.getTextReference().equals(reference)) {
                return segment;
            }
        }
        return null;
    }

    /**
     * Converts the builder state to a JSON-friendly map.
     *
     * @return map representation of the route
     */
    private Map<String, Object> toMap() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("type", "PipingRouteBuilder");
        result.put("pipeModel", PipeBeggsAndBrills.class.getSimpleName());
        result.put("defaultPipeWallRoughness_m", defaultPipeWallRoughnessMeters);
        result.put("defaultNumberOfIncrements", defaultNumberOfIncrements);
        result.put("defaultHeatTransferMode", defaultHeatTransferMode.toString());
        result.put("minorLossFrictionFactor", minorLossFrictionFactor);
        result.put("minorLossMethod", "K values converted to L/D using K divided by Darcy f");
        List<Map<String, Object>> segmentMaps = new ArrayList<Map<String, Object>>();
        for (RouteSegment segment : segments) {
            segmentMaps.add(segment.toMap(defaultPipeWallRoughnessMeters));
        }
        result.put("segments", segmentMaps);
        return result;
    }

    /**
     * Requires a non-empty text value.
     *
     * @param value text value to validate
     * @param fieldName field name used in error messages
     * @return trimmed text value
     * @throws IllegalArgumentException if the value is null or blank
     */
    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    /**
     * Requires a finite positive value.
     *
     * @param value numeric value to validate
     * @param fieldName field name used in error messages
     * @return validated value
     * @throws IllegalArgumentException if the value is not finite and positive
     */
    private static double requirePositive(double value, String fieldName) {
        requireFinite(value, fieldName);
        if (value <= 0.0) {
            throw new IllegalArgumentException(fieldName + " must be positive, got: " + value);
        }
        return value;
    }

    /**
     * Requires a finite non-negative value.
     *
     * @param value numeric value to validate
     * @param fieldName field name used in error messages
     * @return validated value
     * @throws IllegalArgumentException if the value is not finite or is negative
     */
    private static double requireNonNegative(double value, String fieldName) {
        requireFinite(value, fieldName);
        if (value < 0.0) {
            throw new IllegalArgumentException(fieldName + " must be non-negative, got: " + value);
        }
        return value;
    }

    /**
     * Requires a finite value.
     *
     * @param value numeric value to validate
     * @param fieldName field name used in error messages
     * @return validated value
     * @throws IllegalArgumentException if the value is NaN or infinite
     */
    private static double requireFinite(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(fieldName + " must be finite, got: " + value);
        }
        return value;
    }

    /**
     * Converts a length-like value to meters.
     *
     * @param value value to convert
     * @param unit source unit, for example {@code m}, {@code km}, {@code mm}, {@code inch}, {@code ft}, or
     * {@code micrometer}
     * @return value converted to meters
     * @throws IllegalArgumentException if the unit is blank or unsupported
     */
    private static double convertLengthToMeters(double value, String unit) {
        String cleanUnit = requireText(unit, "unit").toLowerCase(Locale.ROOT);
        if ("m".equals(cleanUnit) || "meter".equals(cleanUnit) || "meters".equals(cleanUnit) || "metre".equals(cleanUnit) || "metres".equals(cleanUnit)) {
            return value;
        } else if ("km".equals(cleanUnit) || "kilometer".equals(cleanUnit) || "kilometers".equals(cleanUnit) || "kilometre".equals(cleanUnit) || "kilometres".equals(cleanUnit)) {
            return value * 1000.0;
        } else if ("cm".equals(cleanUnit) || "centimeter".equals(cleanUnit) || "centimeters".equals(cleanUnit) || "centimetre".equals(cleanUnit) || "centimetres".equals(cleanUnit)) {
            return value * 0.01;
        } else if ("mm".equals(cleanUnit) || "millimeter".equals(cleanUnit) || "millimeters".equals(cleanUnit) || "millimetre".equals(cleanUnit) || "millimetres".equals(cleanUnit)) {
            return value * 1.0e-3;
        } else if ("um".equals(cleanUnit) || "micrometer".equals(cleanUnit) || "micrometers".equals(cleanUnit) || "micrometre".equals(cleanUnit) || "micrometres".equals(cleanUnit) || "micron".equals(cleanUnit) || "microns".equals(cleanUnit)) {
            return value * 1.0e-6;
        } else if ("in".equals(cleanUnit) || "inch".equals(cleanUnit) || "inches".equals(cleanUnit)) {
            return value * 0.0254;
        } else if ("ft".equals(cleanUnit) || "foot".equals(cleanUnit) || "feet".equals(cleanUnit)) {
            return value * 0.3048;
        }
        throw new IllegalArgumentException("Unsupported length unit: " + unit);
    }

    /**
     * One route segment from a line-list table.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public static class RouteSegment implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000L;

        private final String segmentId;

        private final String fromNode;

        private final String toNode;

        private final double sourceLength;

        private final double lengthMeters;

        private final double sourceNominalDiameter;

        private final double nominalDiameterMeters;

        private double pipeWallRoughnessMeters = Double.NaN;

        private double wallThicknessMeters = Double.NaN;

        private double elevationChangeMeters = 0.0;

        private final List<MinorLoss> minorLosses = new ArrayList<MinorLoss>();

        /**
         * Creates one route segment.
         *
         * @param segmentId unique segment id
         * @param fromNode upstream node name
         * @param toNode downstream node name
         * @param sourceLength original length value before unit conversion
         * @param lengthMeters converted length in meters
         * @param sourceNominalDiameter original diameter value before unit conversion
         * @param nominalDiameterMeters converted hydraulic diameter in meters
         */
        private RouteSegment(String segmentId, String fromNode, String toNode, double sourceLength, double lengthMeters, double sourceNominalDiameter, double nominalDiameterMeters) {
            this.segmentId = segmentId;
            this.fromNode = fromNode;
            this.toNode = toNode;
            this.sourceLength = sourceLength;
            this.lengthMeters = lengthMeters;
            this.sourceNominalDiameter = sourceNominalDiameter;
            this.nominalDiameterMeters = nominalDiameterMeters;
        }

        public String getSegmentId() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFromNode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getToNode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLengthMeters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNominalDiameterMeters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getElevationChangeMeters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWallThicknessMeters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPipeWallRoughnessMeters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<MinorLoss> getMinorLosses() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalKValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalEquivalentLengthRatio() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPipeName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Returns the route reference using an arrow separator.
         *
         * @return route reference string
         */
        private String getArrowReference() {
            return fromNode + "->" + toNode;
        }

        /**
         * Returns the route reference using a text separator.
         *
         * @return route reference string
         */
        private String getTextReference() {
            return fromNode + " to " + toNode;
        }

        /**
         * Returns the segment roughness or the builder default roughness.
         *
         * @param defaultRoughnessMeters builder default roughness in meters
         * @return roughness in meters
         */
        private double getPipeWallRoughness(double defaultRoughnessMeters) {
            return Double.isNaN(pipeWallRoughnessMeters) ? defaultRoughnessMeters : pipeWallRoughnessMeters;
        }

        /**
         * Converts the segment to a JSON-friendly map.
         *
         * @param defaultRoughnessMeters builder default roughness in meters
         * @return map representation of the segment
         */
        private Map<String, Object> toMap(double defaultRoughnessMeters) {
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("segmentId", segmentId);
            map.put("fromNode", fromNode);
            map.put("toNode", toNode);
            map.put("pipeName", getPipeName());
            map.put("sourceLength", sourceLength);
            map.put("length_m", lengthMeters);
            map.put("sourceNominalDiameter", sourceNominalDiameter);
            map.put("nominalDiameter_m", nominalDiameterMeters);
            map.put("wallThickness_m", wallThicknessMeters);
            map.put("elevationChange_m", elevationChangeMeters);
            map.put("pipeWallRoughness_m", getPipeWallRoughness(defaultRoughnessMeters));
            map.put("totalKValue", getTotalKValue());
            map.put("totalEquivalentLengthRatio", getTotalEquivalentLengthRatio());
            List<Map<String, Object>> lossMaps = new ArrayList<Map<String, Object>>();
            for (MinorLoss minorLoss : minorLosses) {
                lossMaps.add(minorLoss.toMap());
            }
            map.put("minorLosses", lossMaps);
            return map;
        }
    }

    /**
     * One K-value minor loss attached to a route segment.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public static class MinorLoss implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000L;

        private final String fittingType;

        private final double kValue;

        private double equivalentLengthRatio;

        /**
         * Creates one minor loss.
         *
         * @param fittingType fitting or valve description
         * @param kValue resistance coefficient K
         * @param equivalentLengthRatio equivalent length ratio L/D
         */
        private MinorLoss(String fittingType, double kValue, double equivalentLengthRatio) {
            this.fittingType = fittingType;
            this.kValue = kValue;
            this.equivalentLengthRatio = equivalentLengthRatio;
        }

        public String getFittingType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getKValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEquivalentLengthRatio() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Converts the minor loss to a JSON-friendly map.
         *
         * @return map representation of the minor loss
         */
        private Map<String, Object> toMap() {
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            map.put("fittingType", fittingType);
            map.put("kValue", kValue);
            map.put("equivalentLengthRatio", equivalentLengthRatio);
            return map;
        }
    }
}
