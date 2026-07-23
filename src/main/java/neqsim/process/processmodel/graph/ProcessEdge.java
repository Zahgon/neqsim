package neqsim.process.processmodel.graph;

import java.io.Serializable;
import java.util.Objects;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Represents a directed edge in the process flowsheet graph. Each edge corresponds to a stream connection between two
 * equipment units.
 *
 * <p>
 * This class provides:
 * <ul>
 * <li>Source and target node references</li>
 * <li>Optional reference to the underlying StreamInterface</li>
 * <li>Edge type classification (material, energy, signal)</li>
 * <li>Graph-neural-network compatible edge features</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class ProcessEdge implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Edge types representing different connection types in process flowsheets.
     */
    public enum EdgeType {

        /**
         * Material stream (fluid flow).
         */
        MATERIAL,
        /**
         * Energy stream (heat, work).
         */
        ENERGY,
        /**
         * Signal/control connection.
         */
        SIGNAL,
        /**
         * Recycle stream (creates cycle in graph).
         */
        RECYCLE,
        /**
         * Unknown connection type.
         */
        UNKNOWN
    }

    /**
     * The source node (upstream equipment).
     */
    private final ProcessNode source;

    /**
     * The target node (downstream equipment).
     */
    private final ProcessNode target;

    /**
     * The stream this edge represents (may be null for control signals).
     */
    private final StreamInterface stream;

    /**
     * Name of this edge/stream.
     */
    private final String name;

    /**
     * Type of this edge.
     */
    private final EdgeType edgeType;

    /**
     * Unique index of this edge in the graph.
     */
    private final int index;

    /**
     * Whether this edge is part of a cycle (back edge in DFS).
     */
    private transient boolean isBackEdge = false;

    /**
     * Creates a new process edge.
     *
     * @param index unique index of this edge
     * @param source source node
     * @param target target node
     * @param stream the stream this edge represents (may be null)
     * @param name edge name
     * @param edgeType type of edge
     */
    public ProcessEdge(int index, ProcessNode source, ProcessNode target, StreamInterface stream, String name, EdgeType edgeType) {
        this.index = index;
        this.source = Objects.requireNonNull(source, "source cannot be null");
        this.target = Objects.requireNonNull(target, "target cannot be null");
        this.stream = stream;
        this.name = name != null ? name : generateName();
        this.edgeType = edgeType != null ? edgeType : EdgeType.UNKNOWN;
    }

    /**
     * Creates a material edge with automatic type detection.
     *
     * @param index unique index
     * @param source source node
     * @param target target node
     * @param stream the stream
     */
    public ProcessEdge(int index, ProcessNode source, ProcessNode target, StreamInterface stream) {
        this(index, source, target, stream, stream != null ? stream.getName() : null, detectEdgeType(stream, source, target));
    }

    /**
     * Creates an edge without a stream (e.g., control signal).
     *
     * @param index unique index
     * @param source source node
     * @param target target node
     * @param name edge name
     * @param edgeType type of edge
     */
    public ProcessEdge(int index, ProcessNode source, ProcessNode target, String name, EdgeType edgeType) {
        this(index, source, target, null, name, edgeType);
    }

    private String generateName() {
        return source.getName() + " -> " + target.getName();
    }

    private static EdgeType detectEdgeType(StreamInterface stream, ProcessNode source, ProcessNode target) {
        if (stream == null) {
            return EdgeType.UNKNOWN;
        }
        // Check if this is a recycle stream based on equipment type
        String sourceType = source.getEquipmentType().toLowerCase();
        String targetType = target.getEquipmentType().toLowerCase();
        if (sourceType.contains("recycle") || targetType.contains("recycle")) {
            return EdgeType.RECYCLE;
        }
        // Check if it's an energy stream
        if (stream.getClass().getSimpleName().toLowerCase().contains("energy")) {
            return EdgeType.ENERGY;
        }
        return EdgeType.MATERIAL;
    }

    public int getIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessNode getSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessNode getTarget() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EdgeType getEdgeType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRecycle() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isBackEdge() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setBackEdge(boolean isBackEdge) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSourceIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTargetIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getFeatureVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int[] getIndexPair() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
