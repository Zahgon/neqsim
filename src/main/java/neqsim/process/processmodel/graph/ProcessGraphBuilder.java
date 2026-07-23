package neqsim.process.processmodel.graph;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.TwoPortInterface;
import neqsim.process.equipment.ejector.Ejector;
import neqsim.process.equipment.expander.TurboExpanderCompressor;
import neqsim.process.equipment.flare.FlareStack;
import neqsim.process.equipment.heatexchanger.HeatExchanger;
import neqsim.process.equipment.heatexchanger.MultiStreamHeatExchangerInterface;
import neqsim.process.equipment.manifold.Manifold;
import neqsim.process.equipment.mixer.MixerInterface;
import neqsim.process.equipment.reactor.FurnaceBurner;
import neqsim.process.equipment.splitter.SplitterInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.Adjuster;
import neqsim.process.equipment.util.Calculator;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Builder class for constructing a {@link ProcessGraph} from a {@link ProcessSystem}.
 *
 * <p>
 * This class discovers stream connections between equipment units and produces an explicit graph structure that enables
 * topology-based calculation order derivation.
 * </p>
 *
 * <p>
 * Usage:
 * </p>
 *
 * <pre>
 * ProcessSystem system = ...;
 * ProcessGraph graph = ProcessGraphBuilder.buildGraph(system);
 *
 * // Get calculation order derived from topology
 * List&lt;ProcessEquipmentInterface&gt; order = graph.getCalculationOrder();
 *
 * // Partition for parallel execution
 * ProcessGraph.ParallelPartition partition = graph.partitionForParallelExecution();
 * </pre>
 *
 * @author NeqSim
 * @version 1.0
 */
public final class ProcessGraphBuilder {

    private static final Logger logger = LogManager.getLogger(ProcessGraphBuilder.class);

    // ---------------------------------------------------------------------
    // Per-class reflection caches
    //
    // Building a ProcessGraph requires classifying every zero-arg getter and
    // every field on every equipment class as "producer" / "consumer" / "other"
    // based on substring matches against the method or field name. Doing this
    // with String.toLowerCase() + many .contains() calls on every buildGraph()
    // invocation shows up as ~7% of wall-clock time on medium flowsheets
    // (JFR profile, 2026-04-22). The classification is a pure function of the
    // equipment Class, so we cache it.
    //
    // Thread-safety: ConcurrentHashMap + computeIfAbsent. Value arrays are
    // immutable (written once, then only read), so no additional sync needed.
    // ---------------------------------------------------------------------
    private static final Map<Class<?>, Method[]> PRODUCER_METHODS = new ConcurrentHashMap<>();

    private static final Map<Class<?>, Method[]> CONSUMER_METHODS = new ConcurrentHashMap<>();

    private static final Map<Class<?>, Field[]> INLET_FIELDS = new ConcurrentHashMap<>();

    private ProcessGraphBuilder() {
        // Static utility class
    }

    public static ProcessGraph buildGraph(ProcessSystem system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Collects split streams from a Splitter via reflection. Uses the splitStream field or getSplitStream(int) method.
     *
     * @param unit the splitter unit to collect streams from
     * @param streamToProducer map to store stream to producer associations
     */
    private static void collectSplitStreams(ProcessEquipmentInterface unit, Map<Object, ProcessEquipmentInterface> streamToProducer) {
        // Try to access splitStream field directly
        try {
            Field splitStreamField = findField(unit.getClass(), "splitStream");
            if (splitStreamField != null) {
                splitStreamField.setAccessible(true);
                Object value = splitStreamField.get(unit);
                if (value != null && value.getClass().isArray()) {
                    int length = Array.getLength(value);
                    for (int i = 0; i < length; i++) {
                        Object element = Array.get(value, i);
                        if (element instanceof StreamInterface) {
                            streamToProducer.put(element, unit);
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Ignore and try getSplitStream(int) method
        }
        // Fallback: try getSplitStream(int) for indexed access
        SplitterInterface splitter = (SplitterInterface) unit;
        for (int i = 0; i < 20; i++) {
            // Reasonable upper limit
            try {
                StreamInterface stream = splitter.getSplitStream(i);
                if (stream != null) {
                    streamToProducer.put(stream, unit);
                }
            } catch (Exception e) {
                // No more split streams
                break;
            }
        }
    }

    /**
     * Collects input streams from a Mixer and creates edges. Uses reflection since getStream(int) is not in
     * MixerInterface.
     *
     * @param unit the mixer unit to collect streams from
     * @param graph the process graph to add edges to
     * @param streamToProducer map of stream to producer associations
     */
    private static void collectMixerInputStreamsAndCreateEdges(ProcessEquipmentInterface unit, ProcessGraph graph, Map<Object, ProcessEquipmentInterface> streamToProducer) {
        // Try to access streams ArrayList directly
        try {
            Field streamsField = findField(unit.getClass(), "streams");
            if (streamsField != null) {
                streamsField.setAccessible(true);
                Object value = streamsField.get(unit);
                if (value instanceof java.util.List) {
                    @SuppressWarnings("unchecked")
                    java.util.List<StreamInterface> streams = (java.util.List<StreamInterface>) value;
                    for (StreamInterface stream : streams) {
                        if (stream != null) {
                            createEdgeFromProducer(graph, streamToProducer, stream, unit);
                        }
                    }
                    return;
                }
            }
        } catch (Exception e) {
            // Try method-based approach
        }
        // Fallback: try getStream(int) method via reflection
        try {
            Method getNumberMethod = unit.getClass().getMethod("getNumberOfInputStreams");
            Method getStreamMethod = unit.getClass().getMethod("getStream", int.class);
            int numStreams = (Integer) getNumberMethod.invoke(unit);
            for (int i = 0; i < numStreams; i++) {
                StreamInterface stream = (StreamInterface) getStreamMethod.invoke(unit, i);
                if (stream != null) {
                    createEdgeFromProducer(graph, streamToProducer, stream, unit);
                }
            }
        } catch (Exception e) {
            // Ignore - methods may not exist
        }
    }

    /**
     * Finds a field in the class hierarchy.
     *
     * @param clazz the class to search in (including superclasses)
     * @param fieldName the name of the field to find
     * @return the Field object, or null if not found
     */
    private static Field findField(Class<?> clazz, String fieldName) {
        Class<?> type = clazz;
        while (type != null && type != Object.class) {
            try {
                return type.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Creates edges from producers to a unit for any streams listed in the unit's {@code pendingStreams} field. Used by
     * multi-stream heat exchangers (e.g., LNGHeatExchanger) that defer registering input streams until {@code run()}.
     *
     * @param unit the process equipment unit holding the pendingStreams list
     * @param graph the process graph to add edges to
     * @param streamToProducer map of stream-to-producer relationships
     */
    private static void collectPendingStreamsAndCreateEdges(ProcessEquipmentInterface unit, ProcessGraph graph, Map<Object, ProcessEquipmentInterface> streamToProducer) {
        try {
            Field pendingField = findField(unit.getClass(), "pendingStreams");
            if (pendingField == null) {
                return;
            }
            pendingField.setAccessible(true);
            Object value = pendingField.get(unit);
            if (value instanceof java.util.List) {
                for (Object s : (java.util.List<?>) value) {
                    if (s instanceof StreamInterface) {
                        createEdgeFromProducer(graph, streamToProducer, s, unit);
                    }
                }
            }
        } catch (Exception ex) {
            logger.debug("Could not access pendingStreams for {}: {}", unit.getName(), ex.getMessage());
        }
    }

    /**
     * Creates edges from producers to a DistillationColumn for every feed stream attached to any tray (via
     * {@code getTray(n).addStream(..)} or {@code addFeedStream(..)}). Each tray extends Mixer and holds its feeds in a
     * {@code streams} ArrayList; we walk the column's {@code trays} list and read each tray's {@code streams} field via
     * reflection.
     *
     * @param unit the DistillationColumn unit
     * @param graph the process graph to add edges to
     * @param streamToProducer map of stream-to-producer relationships
     */
    private static void collectDistillationFeedsAndCreateEdges(ProcessEquipmentInterface unit, ProcessGraph graph, Map<Object, ProcessEquipmentInterface> streamToProducer) {
        try {
            Field traysField = findField(unit.getClass(), "trays");
            if (traysField == null) {
                return;
            }
            traysField.setAccessible(true);
            Object traysValue = traysField.get(unit);
            if (!(traysValue instanceof java.util.List)) {
                return;
            }
            for (Object tray : (java.util.List<?>) traysValue) {
                if (tray == null) {
                    continue;
                }
                Field streamsField = findField(tray.getClass(), "streams");
                if (streamsField == null) {
                    continue;
                }
                streamsField.setAccessible(true);
                Object streamsValue = streamsField.get(tray);
                if (streamsValue instanceof java.util.List) {
                    for (Object s : (java.util.List<?>) streamsValue) {
                        if (s instanceof StreamInterface) {
                            createEdgeFromProducer(graph, streamToProducer, s, unit);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            logger.debug("Could not walk distillation trays for {}: {}", unit.getName(), ex.getMessage());
        }
    }

    /**
     * Collects streams produced by a unit via common getter methods.
     *
     * @param unit the process equipment unit to analyze
     * @param streamToProducer map to store stream-to-producer relationships
     */
    private static void collectProducedStreams(ProcessEquipmentInterface unit, Map<Object, ProcessEquipmentInterface> streamToProducer) {
        for (Method method : getProducerMethods(unit.getClass())) {
            Class<?> returnType = method.getReturnType();
            if (StreamInterface.class.isAssignableFrom(returnType)) {
                Object result = invokeMethod(unit, method);
                if (result instanceof StreamInterface) {
                    streamToProducer.putIfAbsent(result, unit);
                }
            } else if (returnType.isArray() && StreamInterface.class.isAssignableFrom(returnType.getComponentType())) {
                Object result = invokeMethod(unit, method);
                if (result != null) {
                    int length = Array.getLength(result);
                    for (int i = 0; i < length; i++) {
                        Object element = Array.get(result, i);
                        if (element instanceof StreamInterface) {
                            streamToProducer.putIfAbsent(element, unit);
                        }
                    }
                }
            }
        }
    }

    /**
     * Returns the cached list of zero-argument methods on {@code cls} whose name classifies as a producer (outlet) and
     * that return a StreamInterface (or array of StreamInterface). Computed once per Class.
     *
     * @param cls equipment class to inspect
     * @return filtered producer methods for {@code cls}
     */
    private static Method[] getProducerMethods(Class<?> cls) {
        Method[] cached = PRODUCER_METHODS.get(cls);
        if (cached != null) {
            return cached;
        }
        List<Method> out = new ArrayList<>();
        for (Method method : cls.getMethods()) {
            if (method.getDeclaringClass() == Object.class || method.getParameterCount() != 0) {
                continue;
            }
            String methodName = method.getName().toLowerCase();
            boolean isOutlet = methodName.contains("outlet") || methodName.contains("outstream") || methodName.contains("product") || methodName.contains("split") || methodName.contains("mixed") || methodName.contains("discharge") || methodName.contains("bottom") || methodName.contains("top") || methodName.contains("gasout") || methodName.contains("liquidout") || methodName.contains("vaporout") || methodName.contains("waterout");
            boolean isInlet = methodName.contains("inlet") || methodName.contains("instream") || methodName.contains("feed");
            if (!isOutlet || isInlet) {
                continue;
            }
            Class<?> returnType = method.getReturnType();
            if (StreamInterface.class.isAssignableFrom(returnType)) {
                out.add(method);
            } else if (returnType.isArray() && StreamInterface.class.isAssignableFrom(returnType.getComponentType())) {
                out.add(method);
            }
        }
        Method[] arr = out.toArray(new Method[0]);
        PRODUCER_METHODS.putIfAbsent(cls, arr);
        return arr;
    }

    /**
     * Collects streams consumed by a unit and creates edges.
     *
     * @param unit the process equipment unit to analyze
     * @param graph the process graph to add edges to
     * @param streamToProducer map of stream-to-producer relationships
     */
    private static void collectConsumedStreamsAndCreateEdges(ProcessEquipmentInterface unit, ProcessGraph graph, Map<Object, ProcessEquipmentInterface> streamToProducer) {
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Method method : getConsumerMethods(unit.getClass())) {
            Object result = invokeMethod(unit, method);
            if (result instanceof StreamInterface && !visited.contains(result)) {
                visited.add(result);
                createEdgeFromProducer(graph, streamToProducer, result, unit);
            }
        }
        // Also scan fields for streams named as inlets
        scanFieldsForInletStreams(unit, graph, streamToProducer, visited);
    }

    /**
     * Returns the cached list of zero-argument methods on {@code cls} whose name classifies as a consumer (inlet) and
     * that return a StreamInterface. Computed once per Class.
     *
     * @param cls equipment class to inspect
     * @return filtered consumer methods for {@code cls}
     */
    private static Method[] getConsumerMethods(Class<?> cls) {
        Method[] cached = CONSUMER_METHODS.get(cls);
        if (cached != null) {
            return cached;
        }
        List<Method> out = new ArrayList<>();
        for (Method method : cls.getMethods()) {
            if (method.getDeclaringClass() == Object.class || method.getParameterCount() != 0) {
                continue;
            }
            String methodName = method.getName().toLowerCase();
            boolean isInlet = methodName.contains("inlet") || methodName.contains("instream") || methodName.contains("feed") || methodName.contains("input") || methodName.contains("suction");
            boolean isOutlet = methodName.contains("outlet") || methodName.contains("outstream") || methodName.contains("product") || methodName.contains("split") || methodName.contains("mixed") || methodName.contains("discharge");
            if (!isInlet || isOutlet) {
                continue;
            }
            if (StreamInterface.class.isAssignableFrom(method.getReturnType())) {
                out.add(method);
            }
        }
        Method[] arr = out.toArray(new Method[0]);
        CONSUMER_METHODS.putIfAbsent(cls, arr);
        return arr;
    }

    /**
     * Scans fields for inlet streams.
     *
     * @param unit the process equipment unit to scan
     * @param graph the process graph to add edges to
     * @param streamToProducer map of stream-to-producer relationships
     * @param visited set of already visited streams to avoid duplicates
     */
    private static void scanFieldsForInletStreams(ProcessEquipmentInterface unit, ProcessGraph graph, Map<Object, ProcessEquipmentInterface> streamToProducer, Set<Object> visited) {
        for (Field field : getInletFields(unit.getClass())) {
            try {
                Class<?> fieldType = field.getType();
                if (StreamInterface.class.isAssignableFrom(fieldType)) {
                    Object value = field.get(unit);
                    if (value instanceof StreamInterface && !visited.contains(value)) {
                        visited.add(value);
                        createEdgeFromProducer(graph, streamToProducer, value, unit);
                    }
                } else if (MixerInterface.class.isAssignableFrom(fieldType)) {
                    Object mixer = field.get(unit);
                    if (mixer instanceof MixerInterface) {
                        Field streamsField = findField(mixer.getClass(), "streams");
                        if (streamsField != null) {
                            streamsField.setAccessible(true);
                            Object streamsValue = streamsField.get(mixer);
                            if (streamsValue instanceof java.util.List) {
                                @SuppressWarnings("unchecked")
                                java.util.List<StreamInterface> streams = (java.util.List<StreamInterface>) streamsValue;
                                for (StreamInterface inletStream : streams) {
                                    if (inletStream != null && !visited.contains(inletStream)) {
                                        visited.add(inletStream);
                                        createEdgeFromProducer(graph, streamToProducer, inletStream, unit);
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // Ignore inaccessible fields
            }
        }
    }

    /**
     * Returns the cached list of non-static declared fields (walking the class hierarchy up to {@code Object}) on
     * {@code cls} whose name classifies as an inlet and whose type is either a {@link StreamInterface} or a
     * {@link MixerInterface}. Fields are returned already made accessible. Computed once per Class.
     *
     * @param cls equipment class to inspect
     * @return filtered inlet fields for {@code cls}
     */
    private static Field[] getInletFields(Class<?> cls) {
        Field[] cached = INLET_FIELDS.get(cls);
        if (cached != null) {
            return cached;
        }
        List<Field> out = new ArrayList<>();
        Class<?> type = cls;
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                String fieldName = field.getName().toLowerCase();
                boolean isInlet = fieldName.equals("instream") || fieldName.contains("inlet") || fieldName.contains("feed") || fieldName.contains("inletstream");
                boolean isOutlet = fieldName.contains("outlet") || fieldName.equals("outstream") || fieldName.contains("product") || fieldName.contains("mixed");
                if (!isInlet || isOutlet) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (!StreamInterface.class.isAssignableFrom(fieldType) && !MixerInterface.class.isAssignableFrom(fieldType)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                } catch (Exception ignored) {
                    // Field may not be accessible; skip rather than cache an unusable entry.
                    continue;
                }
                out.add(field);
            }
            type = type.getSuperclass();
        }
        Field[] arr = out.toArray(new Field[0]);
        INLET_FIELDS.putIfAbsent(cls, arr);
        return arr;
    }

    /**
     * Creates an edge from the producer of a stream to the consumer.
     *
     * @param graph the process graph to add the edge to
     * @param streamToProducer map of stream-to-producer relationships
     * @param stream the stream object connecting producer to consumer
     * @param consumer the consuming process equipment unit
     */
    private static void createEdgeFromProducer(ProcessGraph graph, Map<Object, ProcessEquipmentInterface> streamToProducer, Object stream, ProcessEquipmentInterface consumer) {
        ProcessEquipmentInterface producer = streamToProducer.get(stream);
        if (producer != null && producer != consumer) {
            ProcessNode sourceNode = graph.getNode(producer);
            ProcessNode targetNode = graph.getNode(consumer);
            if (sourceNode != null && targetNode != null) {
                // Avoid duplicate edges
                boolean edgeExists = false;
                for (ProcessEdge edge : sourceNode.getOutgoingEdges()) {
                    if (edge.getTarget() == targetNode) {
                        edgeExists = true;
                        break;
                    }
                }
                if (!edgeExists) {
                    StreamInterface streamIface = stream instanceof StreamInterface ? (StreamInterface) stream : null;
                    graph.addEdge(sourceNode, targetNode, streamIface);
                }
            }
        }
    }

    /**
     * Adds a signal edge between two equipment units when it does not already exist.
     *
     * @param graph the process graph
     * @param sourceEquipment source equipment for the signal
     * @param targetEquipment target equipment for the signal
     * @param name descriptive signal edge name
     */
    private static void addSignalEdgeIfAbsent(ProcessGraph graph, ProcessEquipmentInterface sourceEquipment, ProcessEquipmentInterface targetEquipment, String name) {
        if (sourceEquipment == null || targetEquipment == null || sourceEquipment == targetEquipment) {
            return;
        }
        ProcessNode sourceNode = graph.getNode(sourceEquipment);
        ProcessNode targetNode = graph.getNode(targetEquipment);
        if (sourceNode == null || targetNode == null) {
            return;
        }
        for (ProcessEdge edge : sourceNode.getOutgoingEdges()) {
            if (edge.getTarget() == targetNode && edge.getEdgeType() == ProcessEdge.EdgeType.SIGNAL) {
                return;
            }
        }
        graph.addSignalEdge(sourceNode, targetNode, name, ProcessEdge.EdgeType.SIGNAL);
    }

    /**
     * Gets a safe equipment name for signal edge labels.
     *
     * @param equipment the equipment to name
     * @return the equipment name, or "null" for missing equipment
     */
    private static String safeName(ProcessEquipmentInterface equipment) {
        return equipment == null ? "null" : equipment.getName();
    }

    /**
     * Safely invokes a method on a process equipment unit.
     *
     * @param unit the process equipment instance to invoke the method on
     * @param method the method to invoke
     * @return the result of the method invocation, or null if an exception occurs
     */
    private static Object invokeMethod(ProcessEquipmentInterface unit, Method method) {
        try {
            return method.invoke(unit);
        } catch (Exception e) {
            return null;
        }
    }
}
