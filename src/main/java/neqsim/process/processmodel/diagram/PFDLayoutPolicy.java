package neqsim.process.processmodel.diagram;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.compressor.CompressorInterface;
import neqsim.process.equipment.distillation.DistillationColumn;
import neqsim.process.equipment.expander.Expander;
import neqsim.process.equipment.expander.ExpanderInterface;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.HeatExchanger;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.mixer.MixerInterface;
import neqsim.process.equipment.pump.Pump;
import neqsim.process.equipment.pump.PumpInterface;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.separator.SeparatorInterface;
import neqsim.process.equipment.separator.ThreePhaseSeparator;
import neqsim.process.equipment.splitter.SplitterInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ValveInterface;
import neqsim.process.processmodel.graph.ProcessEdge;
import neqsim.process.processmodel.graph.ProcessGraph;
import neqsim.process.processmodel.graph.ProcessNode;
import neqsim.thermo.system.SystemInterface;

/**
 * Layout intelligence layer for generating professional oil &amp; gas PFDs.
 *
 * <p>
 * This class applies engineering layout rules to produce diagrams that follow industry conventions:
 * </p>
 * <ul>
 * <li><b>Gravity logic</b> - Gas flows upward, liquids flow downward</li>
 * <li><b>Functional zoning</b> - Separation center, gas processing upper, liquid lower</li>
 * <li><b>Equipment semantics</b> - Separator outlets positioned correctly (gas top, liquid bottom)</li>
 * <li><b>Phase-aware routing</b> - Stream colors and paths based on phase</li>
 * <li><b>Stable layout</b> - Same model produces same diagram every time</li>
 * </ul>
 *
 * <p>
 * For three-phase separators, the layout follows gravity-based conventions:
 * </p>
 * <ul>
 * <li>Gas outlet exits from <b>top</b> (lightest phase)</li>
 * <li>Oil outlet exits from <b>middle</b> (intermediate density)</li>
 * <li>Aqueous/water outlet exits from <b>bottom</b> (heaviest phase)</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class PFDLayoutPolicy implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Cache for equipment role classifications.
     */
    private final Map<ProcessEquipmentInterface, EquipmentRole> roleCache = new HashMap<>();

    /**
     * Cache for stream phase classifications.
     */
    private final Map<StreamInterface, StreamPhase> phaseCache = new HashMap<>();

    /**
     * Stream phase classification based on vapor/liquid fraction.
     */
    public enum StreamPhase {

        /**
         * Predominantly gas phase (&gt;90% vapor).
         */
        GAS("#87CEEB", "dashed", "Gas"),
        /**
         * Predominantly liquid phase (&gt;90% liquid).
         */
        LIQUID("#4169E1", "solid", "Liquid"),
        /**
         * Oil phase (hydrocarbon liquid).
         */
        OIL("#8B4513", "solid", "Oil"),
        /**
         * Aqueous/water phase (heaviest liquid).
         */
        AQUEOUS("#1E90FF", "solid", "Aqueous"),
        /**
         * Mixed phase (two-phase flow).
         */
        MIXED("#FFD700", "bold", "Mixed"),
        /**
         * Unknown phase (not calculated).
         */
        UNKNOWN("#808080", "dotted", "Unknown");

        private final String color;

        private final String lineStyle;

        private final String label;

        StreamPhase(String color, String lineStyle, String label) {
            this.color = color;
            this.lineStyle = lineStyle;
            this.label = label;
        }

        public String getColor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getLineStyle() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getLabel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Separator outlet type for proper positioning.
     *
     * <p>
     * For three-phase separators:
     * </p>
     * <ul>
     * <li>Gas exits from top (north)</li>
     * <li>Oil exits from middle (east - between gas and water)</li>
     * <li>Water/Aqueous exits from bottom (south) - heaviest liquid</li>
     * </ul>
     */
    public enum SeparatorOutlet {

        /**
         * Gas outlet - exits from top.
         */
        GAS_TOP("n", 0),
        /**
         * Oil outlet (three-phase separator) - exits from middle/side.
         */
        OIL_MIDDLE("e", 1),
        /**
         * Water/Aqueous outlet (three-phase separator) - exits from bottom (heaviest).
         */
        WATER_BOTTOM("s", 2),
        /**
         * Generic liquid outlet (two-phase separator) - exits from bottom.
         */
        LIQUID_BOTTOM("s", 2),
        /**
         * Feed inlet - enters from side.
         */
        FEED_SIDE("w", 1);

        private final String port;

        private final int rankOffset;

        SeparatorOutlet(String port, int rankOffset) {
            this.port = port;
            this.rankOffset = rankOffset;
        }

        public String getPort() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getRankOffset() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Horizontal process position for left-to-right flow convention.
     *
     * <p>
     * Oil &amp; gas PFDs follow a left-to-right flow convention:
     * </p>
     * <ul>
     * <li>Feed/inlet streams enter from the LEFT</li>
     * <li>Processing equipment in the CENTER</li>
     * <li>Product/outlet streams exit to the RIGHT</li>
     * </ul>
     */
    public enum ProcessPosition {

        /**
         * Feed/inlet position - left side of diagram.
         */
        INLET(0, "left"),
        /**
         * Processing position - center of diagram.
         */
        CENTER(1, "center"),
        /**
         * Product/outlet position - right side of diagram.
         */
        OUTLET(2, "right");

        private final int horizontalRank;

        private final String description;

        ProcessPosition(int horizontalRank, String description) {
            this.horizontalRank = horizontalRank;
            this.description = description;
        }

        public int getHorizontalRank() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Vertical phase zone for gravity-based positioning.
     *
     * <p>
     * Oil &amp; gas PFDs follow gravity conventions for vertical positioning:
     * </p>
     * <ul>
     * <li>Gas processing equipment at TOP (lightest phase)</li>
     * <li>Oil processing equipment in MIDDLE (intermediate density)</li>
     * <li>Water processing equipment at BOTTOM (heaviest phase)</li>
     * </ul>
     */
    public enum PhaseZone {

        /**
         * Gas zone - top of diagram.
         */
        GAS_TOP(0, "#87CEEB", "Gas Processing"),
        /**
         * Oil zone - middle of diagram.
         */
        OIL_MIDDLE(1, "#8B4513", "Oil Processing"),
        /**
         * Water zone - bottom of diagram.
         */
        WATER_BOTTOM(2, "#1E90FF", "Water Processing"),
        /**
         * Mixed/separation zone - center anchor.
         */
        SEPARATION_CENTER(1, "#FFD700", "Separation"),
        /**
         * Unknown zone.
         */
        UNKNOWN(1, "#808080", "Process");

        private final int verticalRank;

        private final String color;

        private final String label;

        PhaseZone(int verticalRank, String color, String label) {
            this.verticalRank = verticalRank;
            this.color = color;
            this.label = label;
        }

        public int getVerticalRank() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getColor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getLabel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Creates a new PFD layout policy with default settings.
     */
    public PFDLayoutPolicy() {
    }

    public EquipmentRole classifyEquipment(ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Determines the role of equipment based on its type and context.
     *
     * @param equipment the equipment
     * @return the determined role
     */
    private EquipmentRole determineRole(ProcessEquipmentInterface equipment) {
        String className = equipment.getClass().getSimpleName().toLowerCase();
        // Control and utility equipment (Recycle, Adjuster, Calculator, Controller, SetPoint)
        if (className.contains("recycle") || className.contains("adjuster") || className.contains("calculator") || className.contains("controller") || className.contains("setpoint") || className.contains("control")) {
            return EquipmentRole.CONTROL;
        }
        // Separators and phase separation equipment
        if (equipment instanceof SeparatorInterface || className.contains("separator") || className.contains("scrubber") || className.contains("flash") || className.contains("knockout")) {
            return EquipmentRole.SEPARATOR;
        }
        // Distillation columns are special separators
        if (equipment instanceof DistillationColumn || className.contains("column") || className.contains("distillation") || className.contains("absorber") || className.contains("stripper")) {
            return EquipmentRole.SEPARATOR;
        }
        // Compressors handle gas
        if (equipment instanceof CompressorInterface || equipment instanceof Compressor || className.contains("compressor")) {
            return EquipmentRole.GAS;
        }
        // Expanders handle gas
        if (equipment instanceof ExpanderInterface || equipment instanceof Expander || className.contains("expander") || className.contains("turbine")) {
            return EquipmentRole.GAS;
        }
        // Pumps handle liquid
        if (equipment instanceof PumpInterface || equipment instanceof Pump || className.contains("pump")) {
            return EquipmentRole.LIQUID;
        }
        // Valves are control equipment
        if (equipment instanceof ValveInterface || className.contains("valve")) {
            return EquipmentRole.CONTROL;
        }
        // Heat exchangers are mixed (handle both phases)
        if (equipment instanceof HeatExchanger || className.contains("exchanger")) {
            return EquipmentRole.MIXED;
        }
        // Coolers may be gas or liquid depending on service
        if (equipment instanceof Cooler || className.contains("cooler") || className.contains("condenser")) {
            return classifyByPhase(equipment);
        }
        // Heaters may be gas or liquid depending on service
        if (equipment instanceof Heater || className.contains("heater") || className.contains("reboiler")) {
            return classifyByPhase(equipment);
        }
        // Mixers and splitters depend on phase
        if (equipment instanceof MixerInterface || equipment instanceof SplitterInterface) {
            return classifyByPhase(equipment);
        }
        // Streams - classify as feed or product based on context
        if (equipment instanceof StreamInterface) {
            return EquipmentRole.MIXED;
        }
        return EquipmentRole.UNKNOWN;
    }

    /**
     * Classifies equipment role based on the phase of its fluid.
     *
     * @param equipment the equipment
     * @return GAS, LIQUID, or MIXED based on phase types
     */
    private EquipmentRole classifyByPhase(ProcessEquipmentInterface equipment) {
        SystemInterface fluid = equipment.getFluid();
        if (fluid == null) {
            return EquipmentRole.MIXED;
        }
        try {
            // Check for phase types directly
            boolean hasGas = fluid.hasPhaseType("gas");
            boolean hasLiquid = fluid.hasPhaseType("liquid") || fluid.hasPhaseType("oil") || fluid.hasPhaseType("aqueous");
            int numPhases = fluid.getNumberOfPhases();
            if (numPhases == 1) {
                if (hasGas) {
                    return EquipmentRole.GAS;
                }
                if (hasLiquid) {
                    return EquipmentRole.LIQUID;
                }
            }
            // Multi-phase: mixed
            return EquipmentRole.MIXED;
        } catch (Exception e) {
            return EquipmentRole.MIXED;
        }
    }

    public StreamPhase classifyStreamPhase(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Determines the phase of a stream based on phase types and composition.
     *
     * <p>
     * For streams leaving three-phase separators, this method distinguishes between oil and aqueous phases using phase
     * type information. For two-phase systems, it uses phase type detection.
     * </p>
     *
     * @param stream the stream
     * @return the determined phase (GAS, LIQUID, OIL, AQUEOUS, MIXED, or UNKNOWN)
     */
    private StreamPhase determineStreamPhase(StreamInterface stream) {
        SystemInterface fluid = stream.getFluid();
        if (fluid == null) {
            return StreamPhase.UNKNOWN;
        }
        try {
            // Check for phase types directly using hasPhaseType
            boolean hasGas = fluid.hasPhaseType("gas");
            boolean hasOil = fluid.hasPhaseType("oil");
            boolean hasAqueous = fluid.hasPhaseType("aqueous");
            boolean hasLiquid = fluid.hasPhaseType("liquid");
            int numPhases = fluid.getNumberOfPhases();
            // Single phase systems
            if (numPhases == 1) {
                if (hasGas) {
                    return StreamPhase.GAS;
                }
                if (hasOil) {
                    return StreamPhase.OIL;
                }
                if (hasAqueous) {
                    return StreamPhase.AQUEOUS;
                }
                if (hasLiquid) {
                    return StreamPhase.LIQUID;
                }
            }
            // Two-phase systems - check which phase dominates
            if (numPhases == 2) {
                if (hasGas && (hasLiquid || hasOil || hasAqueous)) {
                    // Mixed gas-liquid
                    return StreamPhase.MIXED;
                }
                if (hasOil && hasAqueous) {
                    // Oil-water system - could be either based on dominant phase
                    return StreamPhase.LIQUID;
                }
            }
            // Multi-phase - classify as mixed
            if (numPhases > 1) {
                return StreamPhase.MIXED;
            }
            // Fallback to stream name hints
            return classifyByStreamName(stream);
        } catch (Exception e) {
            return StreamPhase.UNKNOWN;
        }
    }

    /**
     * Classifies stream phase based on stream name hints.
     *
     * @param stream the stream
     * @return the phase based on name
     */
    private StreamPhase classifyByStreamName(StreamInterface stream) {
        String streamName = stream.getName().toLowerCase();
        if (streamName.contains("gas") || streamName.contains("vapor")) {
            return StreamPhase.GAS;
        }
        if (streamName.contains("oil")) {
            return StreamPhase.OIL;
        }
        if (streamName.contains("water") || streamName.contains("aqueous")) {
            return StreamPhase.AQUEOUS;
        }
        if (streamName.contains("liquid")) {
            return StreamPhase.LIQUID;
        }
        return StreamPhase.UNKNOWN;
    }

    /**
     * Classifies a liquid-dominated stream as OIL, AQUEOUS, or LIQUID.
     *
     * <p>
     * This method uses phase type information when available, and falls back to stream name hints when phase type cannot
     * be determined.
     * </p>
     *
     * @param fluid the fluid to check
     * @param stream the stream (for name hints)
     * @return OIL, AQUEOUS, or generic LIQUID
     */
    private StreamPhase classifyLiquidPhase(SystemInterface fluid, StreamInterface stream) {
        // Try to determine phase type from the fluid
        try {
            // Check if the fluid has only one liquid phase by type
            boolean hasOil = fluid.hasPhaseType("oil");
            boolean hasAqueous = fluid.hasPhaseType("aqueous");
            // If only oil phase present
            if (hasOil && !hasAqueous) {
                return StreamPhase.OIL;
            }
            // If only aqueous phase present
            if (hasAqueous && !hasOil) {
                return StreamPhase.AQUEOUS;
            }
        } catch (Exception e) {
            // Fall through to name-based classification
        }
        // Fall back to stream name hints
        String streamName = stream.getName().toLowerCase();
        if (streamName.contains("oil")) {
            return StreamPhase.OIL;
        }
        if (streamName.contains("water") || streamName.contains("aqueous")) {
            return StreamPhase.AQUEOUS;
        }
        // Default to generic liquid
        return StreamPhase.LIQUID;
    }

    public StreamPhase classifyEdgePhase(ProcessEdge edge) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SeparatorOutlet classifySeparatorOutlet(ProcessEquipmentInterface separator, StreamInterface outletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Classifies a generic separation-equipment outlet using phase and liquid density.
     *
     * <p>
     * This covers separators, scrubbers, absorbers, distillation columns, strippers, regenerators, tanks, and similar
     * equipment where the model exposes outlet streams but does not provide type-specific gas/oil/water getters. Standard
     * PFD convention is gravity-based: vapour leaves from the top, while liquids leave lower on the equipment. When
     * several liquid outlets are present, the lighter liquid is drawn from the side/middle and the densest liquid is
     * drawn from the bottom.
     * </p>
     *
     * @param equipment the separation equipment
     * @param outletStream the outlet stream to classify
     * @return outlet type for Graphviz port positioning
     */
    private SeparatorOutlet classifySeparationOutletByPhaseAndDensity(ProcessEquipmentInterface equipment, StreamInterface outletStream) {
        StreamPhase phase = classifyStreamPhase(outletStream);
        if (phase == StreamPhase.GAS) {
            return SeparatorOutlet.GAS_TOP;
        }
        if (phase == StreamPhase.AQUEOUS) {
            return SeparatorOutlet.WATER_BOTTOM;
        }
        List<StreamInterface> liquidOutlets = getLiquidOutletStreams(equipment);
        if (liquidOutlets.size() <= 1) {
            return classifySeparatorOutletByNameAndPhase(outletStream);
        }
        List<StreamInterface> densityOrderedLiquids = new ArrayList<StreamInterface>(liquidOutlets);
        Collections.sort(densityOrderedLiquids, new Comparator<StreamInterface>() {

            @Override
            public int compare(StreamInterface stream1, StreamInterface stream2) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        });
        if (outletStream == densityOrderedLiquids.get(densityOrderedLiquids.size() - 1)) {
            return SeparatorOutlet.WATER_BOTTOM;
        }
        if (outletStream == densityOrderedLiquids.get(0)) {
            return SeparatorOutlet.OIL_MIDDLE;
        }
        return SeparatorOutlet.LIQUID_BOTTOM;
    }

    /**
     * Gets liquid outlet streams from equipment.
     *
     * @param equipment the equipment to inspect
     * @return liquid outlet streams, excluding gas and unknown outlets
     */
    private List<StreamInterface> getLiquidOutletStreams(ProcessEquipmentInterface equipment) {
        List<StreamInterface> liquids = new ArrayList<StreamInterface>();
        if (equipment == null) {
            return liquids;
        }
        try {
            List<StreamInterface> outlets = equipment.getOutletStreams();
            if (outlets == null) {
                return liquids;
            }
            for (StreamInterface outlet : outlets) {
                if (outlet == null) {
                    continue;
                }
                StreamPhase phase = classifyStreamPhase(outlet);
                if (phase == StreamPhase.OIL || phase == StreamPhase.AQUEOUS || phase == StreamPhase.LIQUID) {
                    liquids.add(outlet);
                }
            }
        } catch (Exception ex) {
            // Partially configured equipment may not report outlets yet.
        }
        return liquids;
    }

    /**
     * Gets stream density for ordering liquid draw-offs.
     *
     * @param stream the stream to inspect
     * @return density in kg/m3, or positive infinity when unavailable
     */
    private double getStreamDensity(StreamInterface stream) {
        if (stream == null || stream.getFluid() == null) {
            return Double.POSITIVE_INFINITY;
        }
        try {
            return stream.getFluid().getDensity("kg/m3");
        } catch (Exception ex) {
            return Double.POSITIVE_INFINITY;
        }
    }

    /**
     * Classifies the outlet type for a three-phase separator.
     *
     * <p>
     * Three-phase separator outlets by gravity (top to bottom):
     * </p>
     * <ol>
     * <li>Gas - lightest, exits top</li>
     * <li>Oil - intermediate, exits middle</li>
     * <li>Aqueous/Water - heaviest, exits bottom</li>
     * </ol>
     *
     * @param separator the three-phase separator
     * @param outletStream the outlet stream to classify
     * @return the separator outlet type
     */
    private SeparatorOutlet classifyThreePhaseSeparatorOutlet(ThreePhaseSeparator separator, StreamInterface outletStream) {
        // Check by object reference for accurate identification
        if (outletStream == separator.getGasOutStream()) {
            return SeparatorOutlet.GAS_TOP;
        }
        if (outletStream == separator.getOilOutStream()) {
            return SeparatorOutlet.OIL_MIDDLE;
        }
        if (outletStream == separator.getWaterOutStream()) {
            return SeparatorOutlet.WATER_BOTTOM;
        }
        // Fall back to name-based classification
        return classifySeparatorOutletByNameAndPhase(outletStream);
    }

    /**
     * Classifies separator outlet by stream name and phase composition.
     *
     * @param outletStream the outlet stream
     * @return the separator outlet type
     */
    private SeparatorOutlet classifySeparatorOutletByNameAndPhase(StreamInterface outletStream) {
        StreamPhase phase = classifyStreamPhase(outletStream);
        String streamName = outletStream.getName().toLowerCase();
        // Check name hints first
        if (streamName.contains("gas") || streamName.contains("vapor") || streamName.contains("top")) {
            return SeparatorOutlet.GAS_TOP;
        }
        if (streamName.contains("oil")) {
            return SeparatorOutlet.OIL_MIDDLE;
        }
        if (streamName.contains("water") || streamName.contains("aqueous")) {
            return SeparatorOutlet.WATER_BOTTOM;
        }
        if (streamName.contains("liquid") || streamName.contains("bottom")) {
            return SeparatorOutlet.LIQUID_BOTTOM;
        }
        // Fall back to phase classification
        switch(phase) {
            case GAS:
                return SeparatorOutlet.GAS_TOP;
            case LIQUID:
                return SeparatorOutlet.LIQUID_BOTTOM;
            default:
                return SeparatorOutlet.LIQUID_BOTTOM;
        }
    }

    public String getRankConstraint(ProcessNode node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getRankLevel(ProcessNode node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearCache() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessPosition classifyHorizontalPosition(ProcessNode node, ProcessGraph graph) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PhaseZone classifyPhaseZone(ProcessNode node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Classifies a node's phase zone by tracing its upstream connections.
     *
     * <p>
     * This method is used for equipment that could handle any phase (mixers, heaters, coolers, valves etc.) by examining
     * what streams feed into it.
     * </p>
     *
     * @param node the process node
     * @return the phase zone based on upstream connections
     */
    private PhaseZone classifyByUpstreamPhase(ProcessNode node) {
        // Check equipment name for hints first
        String name = node.getName().toLowerCase();
        if (name.contains("gas") || name.contains("vapor")) {
            return PhaseZone.GAS_TOP;
        }
        if (isWaterRelatedName(name)) {
            return PhaseZone.WATER_BOTTOM;
        }
        if (name.contains("oil") || name.contains("crude") || name.contains("condensate")) {
            return PhaseZone.OIL_MIDDLE;
        }
        // Check inlet streams
        List<ProcessEdge> incomingEdges = node.getIncomingEdges();
        for (ProcessEdge edge : incomingEdges) {
            if (edge.getStream() != null) {
                // Check stream name
                String streamName = edge.getStream().getName().toLowerCase();
                if (streamName.contains("gas") || streamName.contains("vapor")) {
                    return PhaseZone.GAS_TOP;
                }
                if (isWaterRelatedName(streamName)) {
                    return PhaseZone.WATER_BOTTOM;
                }
                if (streamName.contains("oil") || streamName.contains("condensate") || streamName.contains("crude")) {
                    return PhaseZone.OIL_MIDDLE;
                }
                // Check stream phase from thermodynamic properties
                StreamPhase phase = classifyStreamPhase(edge.getStream());
                if (phase == StreamPhase.GAS) {
                    return PhaseZone.GAS_TOP;
                }
                if (phase == StreamPhase.AQUEOUS) {
                    return PhaseZone.WATER_BOTTOM;
                }
                if (phase == StreamPhase.OIL) {
                    return PhaseZone.OIL_MIDDLE;
                }
            }
            // Check if upstream is a separator - determine which outlet
            ProcessNode sourceNode = edge.getSource();
            if (sourceNode != null) {
                ProcessEquipmentInterface upstreamEquip = sourceNode.getEquipment();
                if (upstreamEquip != null) {
                    EquipmentRole upstreamRole = classifyEquipment(upstreamEquip);
                    if (upstreamRole == EquipmentRole.SEPARATOR) {
                        // Determine which outlet based on stream phase
                        if (edge.getStream() != null) {
                            StreamPhase phase = classifyStreamPhase(edge.getStream());
                            if (phase == StreamPhase.GAS) {
                                return PhaseZone.GAS_TOP;
                            }
                            if (phase == StreamPhase.AQUEOUS) {
                                return PhaseZone.WATER_BOTTOM;
                            }
                            if (phase == StreamPhase.OIL || phase == StreamPhase.LIQUID) {
                                return PhaseZone.OIL_MIDDLE;
                            }
                        }
                    }
                    // Inherit zone from upstream gas or liquid equipment
                    if (upstreamRole == EquipmentRole.GAS) {
                        return PhaseZone.GAS_TOP;
                    }
                    if (upstreamRole == EquipmentRole.LIQUID) {
                        return classifyLiquidZone(sourceNode);
                    }
                }
            }
        }
        // Default to separation center for truly mixed equipment
        return PhaseZone.SEPARATION_CENTER;
    }

    /**
     * Classifies a liquid processing node as oil or water zone.
     *
     * <p>
     * This method traces the stream back to determine if it originates from a separator's oil or water outlet, ensuring
     * proper vertical positioning in the PFD.
     * </p>
     *
     * @param node the process node
     * @return OIL_MIDDLE or WATER_BOTTOM
     */
    private PhaseZone classifyLiquidZone(ProcessNode node) {
        // Check equipment name for hints
        String name = node.getName().toLowerCase();
        if (isWaterRelatedName(name)) {
            return PhaseZone.WATER_BOTTOM;
        }
        if (name.contains("oil") || name.contains("crude") || name.contains("condensate")) {
            return PhaseZone.OIL_MIDDLE;
        }
        // Check inlet stream phase and trace back to separator outlet
        List<ProcessEdge> incomingEdges = node.getIncomingEdges();
        for (ProcessEdge edge : incomingEdges) {
            // First check the stream name for separator outlet hints
            if (edge.getStream() != null) {
                String streamName = edge.getStream().getName().toLowerCase();
                // Check for water/aqueous outlet naming patterns
                if (isWaterRelatedName(streamName)) {
                    return PhaseZone.WATER_BOTTOM;
                }
                // Check for oil outlet naming patterns
                if (streamName.contains("oil") || streamName.contains("liquid out") || streamName.contains("condensate") || streamName.contains("crude")) {
                    return PhaseZone.OIL_MIDDLE;
                }
                // Check stream phase from thermodynamic properties
                StreamPhase phase = classifyStreamPhase(edge.getStream());
                if (phase == StreamPhase.AQUEOUS) {
                    return PhaseZone.WATER_BOTTOM;
                }
                if (phase == StreamPhase.OIL) {
                    return PhaseZone.OIL_MIDDLE;
                }
            }
            // Check if upstream is a separator - if so, check which outlet we're connected to
            ProcessNode sourceNode = edge.getSource();
            if (sourceNode != null) {
                ProcessEquipmentInterface upstreamEquip = sourceNode.getEquipment();
                if (upstreamEquip != null) {
                    EquipmentRole upstreamRole = classifyEquipment(upstreamEquip);
                    if (upstreamRole == EquipmentRole.SEPARATOR) {
                        // This node is downstream of a separator
                        // Check the stream name or phase to determine oil vs water outlet
                        if (edge.getStream() != null) {
                            StreamPhase phase = classifyStreamPhase(edge.getStream());
                            if (phase == StreamPhase.AQUEOUS) {
                                return PhaseZone.WATER_BOTTOM;
                            }
                            // Non-aqueous liquid from separator = oil
                            if (phase == StreamPhase.OIL || phase == StreamPhase.LIQUID) {
                                return PhaseZone.OIL_MIDDLE;
                            }
                        }
                        // Default: liquid from separator without clear phase = oil
                        return PhaseZone.OIL_MIDDLE;
                    }
                    // If upstream is also liquid processing, inherit its zone
                    if (upstreamRole == EquipmentRole.LIQUID) {
                        PhaseZone upstreamZone = classifyPhaseZone(sourceNode);
                        if (upstreamZone == PhaseZone.WATER_BOTTOM || upstreamZone == PhaseZone.OIL_MIDDLE) {
                            return upstreamZone;
                        }
                    }
                }
            }
        }
        // Default to oil/middle for generic liquid
        return PhaseZone.OIL_MIDDLE;
    }

    /**
     * Checks if a name contains water-related keywords.
     *
     * @param name the name to check (should be lowercase)
     * @return true if the name indicates water/aqueous processing
     */
    private boolean isWaterRelatedName(String name) {
        return name.contains("water") || name.contains("aqueous") || name.contains("brine") || name.contains("produced water") || name.contains("wastewater") || name.contains("waste water") || name.contains("hydrate") || name.contains("dehydrat") || name.contains("glycol") || name.contains("meg") || name.contains("deg") || name.contains("teg");
    }

    public int[] getLayoutCoordinates(ProcessNode node, ProcessGraph graph) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
