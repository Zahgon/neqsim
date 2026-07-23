package neqsim.process.processmodel.graph;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Represents a process flowsheet as an explicit directed graph (DAG with potential cycles).
 *
 * <p>
 * This class provides comprehensive graph analysis capabilities:
 * <ul>
 * <li>Explicit DAG of equipment (nodes) and streams (edges)</li>
 * <li>Topological sorting with cycle detection</li>
 * <li>Strongly connected component (SCC) detection for recycle handling</li>
 * <li>Calculation order derivation (not assumed from insertion order)</li>
 * <li>Partitioning for parallel execution</li>
 * <li>Graph neural network compatible representation</li>
 * <li>AI agent compatibility for flowsheet reasoning</li>
 * </ul>
 *
 * <p>
 * <strong>Why this matters:</strong> Without explicit graph representation:
 * <ul>
 * <li>Execution order = insertion order (fragile)</li>
 * <li>Rearranging units or adding recycles late causes wrong results</li>
 * <li>Parallel execution risks silent convergence failures</li>
 * </ul>
 * With a graph:
 * <ul>
 * <li>Execution order is derived, not assumed</li>
 * <li>Recycles and feedback loops are explicit objects</li>
 * <li>AI agents can reason about flowsheet structure</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class ProcessGraph implements Serializable {

    private static final long serialVersionUID = 1000L;

    private static final Logger logger = LogManager.getLogger(ProcessGraph.class);

    /**
     * Result of cycle detection analysis.
     */
    public static class CycleAnalysisResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final boolean hasCycles;

        private final List<List<ProcessNode>> cycles;

        private final List<ProcessEdge> backEdges;

        CycleAnalysisResult(boolean hasCycles, List<List<ProcessNode>> cycles, List<ProcessEdge> backEdges) {
            this.hasCycles = hasCycles;
            this.cycles = Collections.unmodifiableList(cycles);
            this.backEdges = Collections.unmodifiableList(backEdges);
        }

        public boolean hasCycles() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<List<ProcessNode>> getCycles() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ProcessEdge> getBackEdges() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getCycleCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result of strongly connected component analysis.
     */
    public static class SCCResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final List<List<ProcessNode>> components;

        private final Map<ProcessNode, Integer> nodeToComponent;

        SCCResult(List<List<ProcessNode>> components, Map<ProcessNode, Integer> nodeToComponent) {
            this.components = Collections.unmodifiableList(components);
            this.nodeToComponent = Collections.unmodifiableMap(nodeToComponent);
        }

        public List<List<ProcessNode>> getComponents() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<ProcessNode, Integer> getNodeToComponent() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getComponentCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<List<ProcessNode>> getRecycleLoops() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result of parallel execution partitioning.
     */
    public static class ParallelPartition implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final List<List<ProcessNode>> levels;

        private final Map<ProcessNode, Integer> nodeToLevel;

        ParallelPartition(List<List<ProcessNode>> levels, Map<ProcessNode, Integer> nodeToLevel) {
            this.levels = Collections.unmodifiableList(levels);
            this.nodeToLevel = Collections.unmodifiableMap(nodeToLevel);
        }

        public List<List<ProcessNode>> getLevels() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<ProcessNode, Integer> getNodeToLevel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getLevelCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMaxParallelism() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * All nodes in the graph, indexed by their index.
     */
    private final List<ProcessNode> nodes = new ArrayList<>();

    /**
     * All edges in the graph.
     */
    private final List<ProcessEdge> edges = new ArrayList<>();

    /**
     * Map from equipment to its node.
     */
    private final Map<Object, ProcessNode> equipmentToNode = new IdentityHashMap<>();

    /**
     * Map from equipment name to node.
     */
    private final Map<String, ProcessNode> nameToNode = new LinkedHashMap<>();

    /**
     * Equipment type to index mapping for feature vectors.
     */
    private final Map<String, Integer> equipmentTypeMapping = new LinkedHashMap<>();

    /**
     * Cached topological order (null if not computed or invalidated).
     */
    private transient List<ProcessNode> cachedTopologicalOrder;

    /**
     * Cached cycle analysis (null if not computed or invalidated).
     */
    private transient CycleAnalysisResult cachedCycleAnalysis;

    /**
     * Cached SCC result (null if not computed or invalidated).
     */
    private transient SCCResult cachedSCCResult;

    /**
     * Cached parallel partition (null if not computed or invalidated).
     */
    private transient ParallelPartition cachedPartition;

    /**
     * Whether the graph structure has changed since last analysis.
     */
    private transient boolean structureChanged = true;

    /**
     * Creates an empty process graph.
     */
    public ProcessGraph() {
    }

    public ProcessNode addNode(neqsim.process.equipment.ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEdge addEdge(ProcessNode source, ProcessNode target, neqsim.process.equipment.stream.StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEdge addSignalEdge(ProcessNode source, ProcessNode target, String name, ProcessEdge.EdgeType edgeType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEdge addEdge(neqsim.process.equipment.ProcessEquipmentInterface sourceEquipment, neqsim.process.equipment.ProcessEquipmentInterface targetEquipment, neqsim.process.equipment.stream.StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessNode getNode(neqsim.process.equipment.ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessNode getNode(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessNode getNode(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessNode> getNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessEdge> getEdges() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNodeCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getEdgeCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Invalidates cached analysis results.
     */
    private void invalidateCache() {
        structureChanged = true;
        cachedTopologicalOrder = null;
        cachedCycleAnalysis = null;
        cachedSCCResult = null;
        cachedPartition = null;
    }

    /**
     * Resets all nodes' traversal state.
     */
    private void resetTraversalState() {
        for (ProcessNode node : nodes) {
            node.resetTraversalState();
        }
        for (ProcessEdge edge : edges) {
            edge.setBackEdge(false);
        }
    }

    // ============ CYCLE DETECTION ============
    public CycleAnalysisResult analyzeCycles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void detectCyclesDFS(ProcessNode node, Deque<ProcessNode> currentPath, List<List<ProcessNode>> cycles, List<ProcessEdge> backEdges) {
        node.setVisited(true);
        node.setOnStack(true);
        currentPath.push(node);
        for (ProcessEdge edge : node.getOutgoingEdges()) {
            ProcessNode successor = edge.getTarget();
            if (!successor.isVisited()) {
                detectCyclesDFS(successor, currentPath, cycles, backEdges);
            } else if (successor.isOnStack()) {
                // Found a cycle - extract it
                edge.setBackEdge(true);
                backEdges.add(edge);
                List<ProcessNode> cycle = new ArrayList<>();
                boolean inCycle = false;
                for (ProcessNode pathNode : currentPath) {
                    if (pathNode == successor) {
                        inCycle = true;
                    }
                    if (inCycle) {
                        cycle.add(pathNode);
                    }
                }
                Collections.reverse(cycle);
                cycles.add(cycle);
            }
        }
        node.setOnStack(false);
        currentPath.pop();
    }

    public boolean hasCycles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ TOPOLOGICAL SORTING ============
    public List<ProcessNode> getTopologicalOrder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void topologicalSortDFS(ProcessNode node, Deque<ProcessNode> stack) {
        node.setVisited(true);
        for (ProcessEdge edge : node.getOutgoingEdges()) {
            // Skip back edges to avoid infinite loops
            if (!edge.isBackEdge()) {
                ProcessNode successor = edge.getTarget();
                if (!successor.isVisited()) {
                    topologicalSortDFS(successor, stack);
                }
            }
        }
        stack.push(node);
    }

    public List<neqsim.process.equipment.ProcessEquipmentInterface> getCalculationOrder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ STRONGLY CONNECTED COMPONENTS (TARJAN'S) ============
    public SCCResult findStronglyConnectedComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void tarjanDFS(ProcessNode node, int[] ids, int[] low, boolean[] onStack, Deque<ProcessNode> stack, List<List<ProcessNode>> components, int[] idCounter) {
        int idx = node.getIndex();
        ids[idx] = low[idx] = idCounter[0]++;
        onStack[idx] = true;
        stack.push(node);
        for (ProcessEdge edge : node.getOutgoingEdges()) {
            ProcessNode successor = edge.getTarget();
            int succIdx = successor.getIndex();
            if (ids[succIdx] == -1) {
                tarjanDFS(successor, ids, low, onStack, stack, components, idCounter);
                low[idx] = Math.min(low[idx], low[succIdx]);
            } else if (onStack[succIdx]) {
                low[idx] = Math.min(low[idx], ids[succIdx]);
            }
        }
        // Root of SCC
        if (ids[idx] == low[idx]) {
            List<ProcessNode> component = new ArrayList<>();
            ProcessNode w;
            do {
                w = stack.pop();
                onStack[w.getIndex()] = false;
                component.add(w);
            } while (w != node);
            components.add(component);
        }
    }

    // ============ PARALLEL PARTITIONING ============
    public ParallelPartition partitionForParallelExecution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ GNN COMPATIBLE REPRESENTATION ============
    public double[][] getNodeFeatureMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int[][] getEdgeIndexTensor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getEdgeFeatureMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, List<Integer>> getAdjacencyList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean[][] getAdjacencyMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ UTILITY METHODS ============
    public List<ProcessNode> getSourceNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessNode> getSinkNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessEdge> getRecycleEdges() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Set<ProcessNode> getNodesInRecycleLoops() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> validate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ TEAR STREAM SELECTION ============
    /**
     * Result of tear stream selection analysis.
     */
    public static class TearStreamResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final List<ProcessEdge> tearStreams;

        private final Map<List<ProcessNode>, ProcessEdge> sccToTearStream;

        private final int totalCyclesBroken;

        TearStreamResult(List<ProcessEdge> tearStreams, Map<List<ProcessNode>, ProcessEdge> sccToTearStream, int totalCyclesBroken) {
            this.tearStreams = Collections.unmodifiableList(tearStreams);
            this.sccToTearStream = Collections.unmodifiableMap(sccToTearStream);
            this.totalCyclesBroken = totalCyclesBroken;
        }

        public List<ProcessEdge> getTearStreams() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<List<ProcessNode>, ProcessEdge> getSccToTearStreamMap() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getTotalCyclesBroken() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getTearStreamCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public TearStreamResult selectTearStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Selects the best tear stream for a single SCC using heuristics.
     *
     * @param scc the strongly connected component
     * @param sccEdges edges within the SCC
     * @return the best tear stream edge
     */
    private ProcessEdge selectBestTearStreamForSCC(List<ProcessNode> scc, List<ProcessEdge> sccEdges) {
        if (sccEdges.isEmpty()) {
            return null;
        }
        ProcessEdge bestEdge = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (ProcessEdge edge : sccEdges) {
            double score = computeTearStreamScore(edge, scc);
            if (score > bestScore) {
                bestScore = score;
                bestEdge = edge;
            }
        }
        return bestEdge;
    }

    /**
     * Computes a heuristic score for a potential tear stream. Higher scores indicate better tear stream candidates.
     *
     * @param edge the candidate edge
     * @param scc the SCC containing the edge
     * @return heuristic score
     */
    private double computeTearStreamScore(ProcessEdge edge, List<ProcessNode> scc) {
        double score = 0.0;
        // Preference 1: Already marked as recycle (user intent)
        if (edge.isRecycle()) {
            score += 100.0;
        }
        // Preference 2: Already identified as back edge (natural tear point)
        if (edge.isBackEdge()) {
            score += 50.0;
        }
        // Preference 3: Fewer outgoing edges from target = fewer downstream propagations
        int targetOutDegree = edge.getTarget().getOutgoingEdges().size();
        score += 20.0 / (1.0 + targetOutDegree);
        // Preference 4: Edges that break more cycles (approximated by target's in-degree)
        int targetInDegree = edge.getTarget().getIncomingEdges().size();
        score += 10.0 * targetInDegree;
        // Preference 5: Higher source out-degree (indicates flow splitting, good tear point)
        int sourceOutDegree = edge.getSource().getOutgoingEdges().size();
        score += 5.0 * sourceOutDegree;
        // Preference 6: Target appearing later in SCC (proxy for natural iteration point)
        int targetIdx = scc.indexOf(edge.getTarget());
        int sourceIdx = scc.indexOf(edge.getSource());
        if (targetIdx >= 0 && sourceIdx >= 0 && sourceIdx > targetIdx) {
            // This edge goes backward in the SCC list (good tear candidate)
            score += 30.0;
        }
        return score;
    }

    public TearStreamResult selectTearStreamsForFastConvergence() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ SENSITIVITY-BASED TEAR STREAM SELECTION ============
    /**
     * Result of sensitivity analysis for tear stream selection.
     */
    public static class SensitivityAnalysisResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final Map<ProcessEdge, Double> edgeSensitivities;

        private final List<ProcessEdge> rankedTearCandidates;

        private final double totalSensitivity;

        SensitivityAnalysisResult(Map<ProcessEdge, Double> edgeSensitivities, List<ProcessEdge> rankedTearCandidates, double totalSensitivity) {
            this.edgeSensitivities = Collections.unmodifiableMap(edgeSensitivities);
            this.rankedTearCandidates = Collections.unmodifiableList(rankedTearCandidates);
            this.totalSensitivity = totalSensitivity;
        }

        public Map<ProcessEdge, Double> getEdgeSensitivities() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ProcessEdge> getRankedTearCandidates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalSensitivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessEdge getBestTearStream() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public SensitivityAnalysisResult analyzeTearStreamSensitivity(List<ProcessNode> scc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Computes sensitivity score for a potential tear stream.
     *
     * <p>
     * Lower sensitivity indicates a better tear stream candidate.
     *
     * @param edge the candidate tear stream
     * @param scc the SCC containing the edge
     * @param sccNodes set of nodes in the SCC for fast lookup
     * @return sensitivity score
     */
    private double computeEdgeSensitivity(ProcessEdge edge, List<ProcessNode> scc, Set<ProcessNode> sccNodes) {
        double sensitivity = 1.0;
        ProcessNode tearTarget = edge.getTarget();
        ProcessNode tearSource = edge.getSource();
        // Factor 1: Path length through SCC (longer paths = more damping = lower sensitivity)
        int pathLength = computePathLengthInSCC(tearTarget, tearSource, sccNodes);
        if (pathLength > 0) {
            sensitivity *= (1.0 / Math.sqrt(pathLength));
        }
        // Factor 2: Equipment type sensitivity weights
        double typeWeight = computeEquipmentTypeSensitivity(scc);
        sensitivity *= typeWeight;
        // Factor 3: Branching factor (more branches = more averaging = lower sensitivity)
        double branchingFactor = computeBranchingFactor(scc, sccNodes);
        sensitivity *= (1.0 / Math.max(1.0, branchingFactor));
        // Factor 4: In-degree of tear target (higher in-degree = more mixing = lower sensitivity)
        int inDegree = tearTarget.getIncomingEdges().size();
        sensitivity *= (1.0 / Math.sqrt(1.0 + inDegree));
        // Factor 5: Flow rate if available (lower flow = lower sensitivity)
        if (edge.getStream() != null) {
            try {
                double flowRate = edge.getStream().getFlowRate("kg/hr");
                // Normalize by a typical flow rate (1000 kg/hr)
                sensitivity *= Math.sqrt(flowRate / 1000.0);
            } catch (Exception e) {
                // Flow rate not available, skip this factor
            }
        }
        // Bonus: Prefer edges already marked as recycle
        if (edge.isRecycle() || edge.isBackEdge()) {
            // Lower sensitivity for user-indicated tears
            sensitivity *= 0.5;
        }
        // Ensure positive
        return Math.max(0.01, sensitivity);
    }

    /**
     * Computes the path length from source to target within an SCC.
     *
     * @param source starting node
     * @param target ending node
     * @param sccNodes nodes in the SCC
     * @return path length, or -1 if no path exists
     */
    private int computePathLengthInSCC(ProcessNode source, ProcessNode target, Set<ProcessNode> sccNodes) {
        if (source == target) {
            return 0;
        }
        // BFS to find shortest path
        Map<ProcessNode, Integer> distances = new HashMap<>();
        Deque<ProcessNode> queue = new LinkedList<>();
        distances.put(source, 0);
        queue.add(source);
        while (!queue.isEmpty()) {
            ProcessNode current = queue.poll();
            int currentDist = distances.get(current);
            for (ProcessEdge edge : current.getOutgoingEdges()) {
                ProcessNode next = edge.getTarget();
                if (sccNodes.contains(next) && !distances.containsKey(next)) {
                    distances.put(next, currentDist + 1);
                    if (next == target) {
                        return currentDist + 1;
                    }
                    queue.add(next);
                }
            }
        }
        // No path found
        return -1;
    }

    /**
     * Computes average equipment type sensitivity for nodes in SCC.
     *
     * @param scc the SCC nodes
     * @return average sensitivity weight
     */
    private double computeEquipmentTypeSensitivity(List<ProcessNode> scc) {
        double totalWeight = 0.0;
        int count = 0;
        for (ProcessNode node : scc) {
            String type = node.getEquipmentType().toLowerCase();
            double weight = 1.0;
            // Assign sensitivity weights based on equipment type
            if (type.contains("separator") || type.contains("flash")) {
                // High sensitivity - phase equilibrium
                weight = 2.0;
            } else if (type.contains("column") || type.contains("distillation")) {
                // Very high sensitivity - many stages
                weight = 3.0;
            } else if (type.contains("reactor")) {
                // High sensitivity - reaction kinetics
                weight = 2.5;
            } else if (type.contains("compressor") || type.contains("expander")) {
                // Medium sensitivity - thermodynamic calculations
                weight = 1.5;
            } else if (type.contains("heater") || type.contains("cooler") || type.contains("heat")) {
                // Lower sensitivity - mostly energy balance
                weight = 1.2;
            } else if (type.contains("mixer") || type.contains("splitter")) {
                // Low sensitivity - simple mixing/splitting
                weight = 0.8;
            } else if (type.contains("valve") || type.contains("pump")) {
                // Low sensitivity - pressure change only
                weight = 0.9;
            } else if (type.contains("stream")) {
                // Very low sensitivity - just passes values
                weight = 0.5;
            }
            totalWeight += weight;
            count++;
        }
        return count > 0 ? totalWeight / count : 1.0;
    }

    /**
     * Computes the average branching factor in an SCC.
     *
     * @param scc the SCC nodes
     * @param sccNodes set of SCC nodes for lookup
     * @return average branching factor
     */
    private double computeBranchingFactor(List<ProcessNode> scc, Set<ProcessNode> sccNodes) {
        int totalBranches = 0;
        int nodesWithBranches = 0;
        for (ProcessNode node : scc) {
            int outDegreeInSCC = 0;
            for (ProcessEdge edge : node.getOutgoingEdges()) {
                if (sccNodes.contains(edge.getTarget())) {
                    outDegreeInSCC++;
                }
            }
            if (outDegreeInSCC > 1) {
                totalBranches += outDegreeInSCC;
                nodesWithBranches++;
            }
        }
        return nodesWithBranches > 0 ? (double) totalBranches / nodesWithBranches : 1.0;
    }

    public TearStreamResult selectTearStreamsWithSensitivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSensitivityAnalysisReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean validateTearStreams(List<ProcessEdge> tearStreams) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * DFS helper to detect cycles ignoring specified tear streams.
     *
     * @param node the current node to check
     * @param visited set of already visited nodes
     * @param inStack set of nodes currently in the recursion stack
     * @param tearSet set of tear edges to ignore
     * @return true if a cycle is detected, false otherwise
     */
    private boolean hasCycleWithoutTears(ProcessNode node, Set<ProcessNode> visited, Set<ProcessNode> inStack, Set<ProcessEdge> tearSet) {
        visited.add(node);
        inStack.add(node);
        for (ProcessEdge edge : node.getOutgoingEdges()) {
            if (tearSet.contains(edge)) {
                // Skip tear streams
                continue;
            }
            ProcessNode target = edge.getTarget();
            if (inStack.contains(target)) {
                // Cycle found
                return true;
            }
            if (!visited.contains(target)) {
                if (hasCycleWithoutTears(target, visited, inStack, tearSet)) {
                    return true;
                }
            }
        }
        inStack.remove(node);
        return false;
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
