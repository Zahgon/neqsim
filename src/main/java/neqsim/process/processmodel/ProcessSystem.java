package neqsim.process.processmodel;

// Reorganized imports into proper groups and order
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.ProcessElementInterface;
import neqsim.process.SimulationBaseClass;
import neqsim.process.alarm.ProcessAlarmManager;
import neqsim.process.conditionmonitor.ConditionMonitor;
import neqsim.process.controllerdevice.ControllerDeviceInterface;
import neqsim.process.dynamics.EventScheduler;
import neqsim.process.dynamics.ExplicitEulerIntegrator;
import neqsim.process.dynamics.IntegratorStrategy;
import neqsim.process.equipment.EquipmentEnum;
import neqsim.process.equipment.EquipmentFactory;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.distillation.DistillationColumn;
import neqsim.process.equipment.ejector.Ejector;
import neqsim.process.equipment.expander.TurboExpanderCompressor;
import neqsim.process.equipment.flare.FlareStack;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.HeatExchanger;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.heatexchanger.MultiStreamHeatExchangerInterface;
import neqsim.process.equipment.manifold.Manifold;
import neqsim.process.equipment.mixer.MixerInterface;
import neqsim.process.equipment.pump.Pump;
import neqsim.process.equipment.reactor.FurnaceBurner;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.Adjuster;
import neqsim.process.equipment.util.Calculator;
import neqsim.process.equipment.util.MultiVariableAdjuster;
import neqsim.process.equipment.util.Recycle;
import neqsim.process.equipment.util.RecycleController;
import neqsim.process.equipment.util.Setter;
import neqsim.process.measurementdevice.MeasurementDeviceInterface;
import neqsim.process.processmodel.graph.ProcessEdge;
import neqsim.process.processmodel.graph.ProcessGraph;
import neqsim.process.processmodel.graph.ProcessGraphBuilder;
import neqsim.process.processmodel.graph.ProcessNode;
import neqsim.process.util.event.ProcessEvent;
import neqsim.process.util.event.ProcessEventBus;
import neqsim.process.util.optimizer.FlowRateOptimizer;
import neqsim.process.util.optimizer.ProcessOptimizationEngine;
import neqsim.process.util.report.Report;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Represents a process system containing unit operations.
 *
 * @author esol
 */
public class ProcessSystem extends SimulationBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ProcessSystem.class);

    transient Thread thisThread;

    private MeasurementHistory measurementHistory = new MeasurementHistory();

    private double surroundingTemperature = 288.15;

    private int timeStepNumber = 0;

    /**
     * List of unit operations in the process system.
     */
    private List<ProcessEquipmentInterface> unitOperations = new ArrayList<>();

    List<MeasurementDeviceInterface> measurementDevices = new ArrayList<MeasurementDeviceInterface>(0);

    List<ControllerDeviceInterface> controllerDevices = new ArrayList<ControllerDeviceInterface>(0);

    private List<ProcessConnection> connections = new ArrayList<ProcessConnection>(0);

    private ProcessAlarmManager alarmManager = new ProcessAlarmManager();

    RecycleController recycleController = new RecycleController();

    private double timeStep = 1.0;

    private boolean runStep = false;

    private boolean solveFullyInModelStep = false;

    private final Map<String, Integer> equipmentCounter = new HashMap<>();

    private ProcessEquipmentInterface lastAddedUnit = null;

    private transient ProcessSystem initialStateSnapshot;

    // Default 0.1% error threshold
    private double massBalanceErrorThreshold = 0.1;

    // Default 1e-6 kg/sec
    private double minimumFlowForMassBalanceError = 1e-6;

    // Transient simulation settings
    // Number of iterations within each time step
    private int maxTransientIterations = 3;

    private boolean enableMassBalanceTracking = false;

    private double previousTotalMass = 0.0;

    private double massBalanceError = 0.0;

    /**
     * Consecutive non-improving recycle iterations that mark a stalled recycle solve.
     */
    private static final int RECYCLE_NO_PROGRESS_WINDOW = 15;

    /**
     * Minimum recycle-loop iterations before the stagnation guard may trigger.
     */
    private static final int RECYCLE_MIN_STALL_ITERATIONS = 8;

    /**
     * Minimum relative improvement in the worst recycle error to count as progress.
     */
    private static final double RECYCLE_STALL_IMPROVEMENT_FRACTION = 1.0e-3;

    // ============ Advanced Transient Simulation Settings ============
    /**
     * Available integration methods for transient simulation.
     */
    public enum IntegrationMethod {

        /**
         * Explicit (forward) Euler — simple single-pass.
         */
        EXPLICIT_EULER,
        /**
         * Semi-implicit — runs equipment twice per step for improved stability.
         */
        SEMI_IMPLICIT
    }

    /**
     * Integration method used in runTransient. Default is explicit Euler.
     */
    private IntegrationMethod integrationMethod = IntegrationMethod.EXPLICIT_EULER;

    /**
     * Whether adaptive timestep control is enabled.
     */
    private boolean adaptiveTimestepEnabled = false;

    /**
     * Minimum allowed timestep in seconds for adaptive control.
     */
    private double minTimestep = 0.001;

    /**
     * Maximum allowed timestep in seconds for adaptive control.
     */
    private double maxTimestep = 10.0;

    /**
     * Relative tolerance for adaptive timestep error control.
     */
    private double adaptiveTimestepTolerance = 0.01;

    /**
     * Whether multi-threaded equipment execution is enabled for transient steps.
     */
    private boolean parallelTransientEnabled = false;

    /**
     * Thread pool size for parallel transient execution.
     */
    private int transientThreadPoolSize = Runtime.getRuntime().availableProcessors();

    /**
     * Pluggable integration strategy advertised to equipment during {@code runTransient}. Defaults to
     * {@link ExplicitEulerIntegrator} so equipment that opt into the new {@link IntegratorStrategy} API get
     * backwards-compatible explicit-Euler behaviour. Equipment that still embed their own hand-rolled integration are
     * unaffected — they ignore this field. See {@code neqsim-dynamic-simulation} skill for the migration pattern.
     */
    private IntegratorStrategy integratorStrategy = new ExplicitEulerIntegrator();

    /**
     * Optional event scheduler. When set, all events with {@code time <= currentTime} are fired at the top of every
     * {@link #runTransient(double, UUID)} step, before equipment is run. This is the integration point for
     * ESD/IOA/setpoint-change events in dynamic studies.
     *
     * <p>
     * Declared {@code transient} because scheduled event payloads ({@link Runnable}) are typically not serializable
     * (lambdas, anonymous inner classes capturing non-serializable references). A deserialized {@code ProcessSystem}
     * starts with no scheduler attached; the caller must re-install one if event-driven behaviour is needed after
     * restore.
     * </p>
     */
    private transient EventScheduler eventScheduler = null;

    // Graph-based execution fields
    /**
     * Cached process graph for topology analysis.
     */
    private transient ProcessGraph cachedGraph = null;

    /**
     * Flag indicating if the cached graph needs to be rebuilt.
     */
    private boolean graphDirty = true;

    /**
     * Monotonic version for topology-derived cache invalidation in parent ProcessModels.
     */
    private transient long structureVersion = 0;

    /**
     * Cached parallel execution plan: grouped nodes per level for runParallel().
     */
    private transient List<List<List<ProcessNode>>> cachedParallelPlan = null;

    /**
     * Cached dataflow execution plan derived from {@link #cachedParallelPlan}.
     */
    private transient DataflowExecutionPlan cachedDataflowPlan = null;

    /**
     * Cached hybrid execution plan for recycle-containing optimized runs.
     */
    private transient HybridExecutionPlan cachedHybridPlan = null;

    /**
     * Cached result of hasAdjusters() - null means not yet computed.
     */
    private transient Boolean cachedHasAdjusters = null;

    /**
     * Cached result of hasRecycles() - null means not yet computed.
     */
    private transient Boolean cachedHasRecycles = null;

    /**
     * Cached result of hasCalculators() - null means not yet computed.
     */
    private transient Boolean cachedHasCalculators = null;

    /**
     * Cached result of hasMultiInputEquipment() - null means not yet computed.
     */
    private transient Boolean cachedHasMultiInput = null;

    /**
     * Minimum number of units required for dataflow scheduling (vs level-based parallel) in {@link #runOptimized(UUID)}.
     * Below this threshold the {@link java.util.concurrent.CompletableFuture} overhead outweighs the
     * straggler-elimination benefit.
     */
    private static final int DATAFLOW_UNIT_THRESHOLD = 8;

    /**
     * Whether to use graph-based execution order instead of insertion order.
     */
    private boolean useGraphBasedExecution = false;

    /**
     * Whether to use optimized execution (parallel/hybrid) by default when run() is called. When true, run() delegates to
     * runOptimized() which automatically selects the best strategy. When false, run() uses sequential execution in
     * insertion order (legacy behavior). Default is true for optimal performance - runOptimized() automatically falls
     * back to sequential execution for processes with multi-input equipment (mixers, heat exchangers, etc.) to preserve
     * correct mass balance.
     */
    private boolean useOptimizedExecution = true;

    /**
     * Cached task graph used by dataflow execution.
     */
    private static final class DataflowExecutionPlan {

        private final List<List<ProcessNode>> tasks;

        private final List<java.util.Set<Integer>> taskPredecessors;

        private DataflowExecutionPlan(List<List<ProcessNode>> tasks, List<java.util.Set<Integer>> taskPredecessors) {
            this.tasks = tasks;
            this.taskPredecessors = taskPredecessors;
        }
    }

    /**
     * Cached partitioning used by hybrid recycle execution.
     */
    private static final class HybridExecutionPlan {

        private final List<List<List<ProcessNode>>> feedForwardLevelGroups;

        private final List<ProcessEquipmentInterface> iterativeSection;

        private HybridExecutionPlan(List<List<List<ProcessNode>>> feedForwardLevelGroups, List<ProcessEquipmentInterface> iterativeSection) {
            this.feedForwardLevelGroups = feedForwardLevelGroups;
            this.iterativeSection = iterativeSection;
        }
    }

    /**
     * Transient listener for simulation progress callbacks. Used for real-time visualization in Jupyter notebooks and
     * digital twin dashboards. Marked transient to avoid serialization issues.
     */
    private transient SimulationProgressListener progressListener = null;

    /**
     * When true, lifecycle events are published to the ProcessEventBus singleton during simulation. Default is false for
     * zero overhead when not needed. Enable via setPublishEvents(true).
     */
    private boolean publishEvents = false;

    /**
     * When true, validateSetup() is auto-invoked on each equipment unit before the first iteration. Validation warnings
     * are logged but do not abort execution. Enable via setAutoValidate(true).
     */
    private boolean autoValidate = false;

    /**
     * When true, the iterative TPflash inside every fluid evaluation re-uses the previously converged K-values as a warm
     * start instead of seeding from Wilson on every call. This is applied via
     * {@code ThermodynamicModelSettings.setUseWarmStartKValues(true)} for the duration of {@link #run(java.util.UUID)}
     * and restored afterwards (try/finally), so flowsheet-level usage does not leak into other code on the same thread.
     * Default is {@code false} (historical behaviour) — recycle-heavy flowsheets are sensitive to flash trajectory and
     * warm-start can shift the converged fixed point. Opt in via {@link #setUseFlashWarmStart(boolean)} for 10–20%
     * wall-time reduction on flowsheets that re-flash near-identical conditions.
     */
    private boolean useFlashWarmStart = false;

    /**
     * When true, per-unit execution timing is recorded during simulation. After run() completes, call
     * {@link #getExecutionProfile()} to retrieve a map from equipment name to cumulative execution time in milliseconds.
     * Enable via {@link #setProfilingEnabled(boolean)}.
     */
    private transient boolean profilingEnabled = false;

    /**
     * Stores cumulative execution time per equipment unit in nanoseconds. Keyed by equipment name. Populated during
     * simulation when {@link #profilingEnabled} is true.
     */
    private transient Map<String, long[]> executionTimingNanos = null;

    /**
     * Stores the total elapsed wall-clock time of the last run() call in nanoseconds.
     */
    private transient long lastRunElapsedNanos = 0;

    /**
     * Structured per-unit outcome of the most recent {@link #run(UUID)} call. Populated during the run and queryable via
     * {@link #getRunStatus()} and {@link #getRunStatusJson()}.
     */
    private transient RunStatus lastRunStatus = new RunStatus();

    /**
     * Interface for monitoring simulation progress during execution. Implementations receive callbacks after each unit
     * operation completes, enabling real-time visualization, progress tracking, and early termination detection.
     *
     * <p>
     * This interface is designed for integration with:
     * <ul>
     * <li>Jupyter notebooks for live plotting</li>
     * <li>Digital twin dashboards for production monitoring</li>
     * <li>Debugging tools for convergence analysis</li>
     * <li>Training/educational applications</li>
     * </ul>
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public interface SimulationProgressListener {

        /**
         * Called after each unit operation completes successfully.
         *
         * @param unit the completed unit operation
         * @param unitIndex zero-based index of current unit in execution order
         * @param totalUnits total number of unit operations in the system
         * @param iterationNumber current iteration number (for recycle loops, starts at 1)
         */
        void onUnitComplete(ProcessEquipmentInterface unit, int unitIndex, int totalUnits, int iterationNumber);

        default void onIterationComplete(int iterationNumber, boolean converged, double recycleError) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default boolean onUnitError(ProcessEquipmentInterface unit, Exception exception) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onBeforeUnit(ProcessEquipmentInterface unit, int unitIndex, int totalUnits, int iterationNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onBeforeIteration(int iterationNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onSimulationStart(int totalUnits) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onSimulationComplete(int totalIterations, boolean converged) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Constructor for ProcessSystem.
     */
    public ProcessSystem() {
        this("Process system");
    }

    /**
     * Constructor for ProcessSystem.
     *
     * @param name name of process
     */
    public ProcessSystem(String name) {
        super(name);
    }

    public synchronized void add(ProcessEquipmentInterface operation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void add(int position, ProcessEquipmentInterface operation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void add(MeasurementDeviceInterface measurementDevice) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void add(ControllerDeviceInterface controllerDevice) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessElementInterface> getAllElements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<MeasurementDeviceInterface> getMeasurementDevices() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ControllerDeviceInterface> getControllerDevices() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void connect(String sourceEquipment, String sourcePort, String targetEquipment, String targetPort, ProcessConnection.ConnectionType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void connect(String sourceEquipment, String targetEquipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessConnection> getConnections() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void add(ProcessEquipmentInterface[] operations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean replaceUnit(String name, ProcessEquipmentInterface newObject) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface getUnit(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface getUnitByReferenceDesignation(String refDesignation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.iec81346.ReferenceDesignationGenerator generateReferenceDesignations(String functionPrefix, String locationPrefix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasUnitName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MeasurementDeviceInterface getMeasurementDevice(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MeasurementDeviceInterface getMeasurementDeviceByTag(String tag) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<MeasurementDeviceInterface> getMeasurementDevicesByRole(neqsim.process.measurementdevice.InstrumentTagRole role) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFieldData(Map<String, Double> fieldData) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void applyFieldInputs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getBenchmarkDeviations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getUnitNumber(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void replaceObject(String unitName, ProcessEquipmentBaseClass operation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<String> getAllUnitNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessEquipmentInterface> getUnitOperations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.util.validation.ValidationResult validateSetup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.Map<String, neqsim.util.validation.ValidationResult> validateAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isReadyToRun() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationResult validateAndReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationResult runAndReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void removeUnit(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void clearAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void clear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFluid(SystemInterface fluid1, SystemInterface fluid2, boolean addNewComponents) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFluid(SystemInterface fluid1, SystemInterface fluid2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.concurrent.Future<?> runAsTask() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runOptimized() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runOptimized(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a runtime exception for a failed unit operation run and logs the failure with unit context.
     *
     * @param unit the unit operation that failed
     * @param cause the exception thrown by the unit operation
     * @return runtime exception containing the unit name and original cause
     */
    private RuntimeException createUnitRunException(ProcessEquipmentInterface unit, Exception cause) {
        String unitName = unit == null ? "<unknown>" : unit.getName();
        String unitType = unit == null ? null : unit.getClass().getSimpleName();
        if (lastRunStatus != null) {
            lastRunStatus.recordFailure(unitName, unitType, cause.getMessage());
        }
        logger.error("equipment: " + unitName + " error: " + cause.getMessage(), cause);
        publishEvent(new ProcessEvent(ProcessEvent.generateId(), ProcessEvent.EventType.ERROR, unitName, "Unit error: " + cause.getMessage(), ProcessEvent.Severity.ERROR));
        return new RuntimeException("Failed to run unit operation " + unitName, cause);
    }

    /**
     * Converts an execution exception from a worker thread into the original runtime failure when possible.
     *
     * @param mode the execution mode that failed
     * @param exception the execution exception returned by the worker future
     * @return runtime exception to propagate to the process caller
     */
    private RuntimeException createWorkerExecutionException(String mode, java.util.concurrent.ExecutionException exception) {
        Throwable cause = exception.getCause();
        if (cause instanceof java.util.concurrent.CompletionException && cause.getCause() != null) {
            cause = cause.getCause();
        }
        if (cause instanceof RuntimeException) {
            return (RuntimeException) cause;
        }
        return new RuntimeException(mode + " execution failed", cause == null ? exception : cause);
    }

    public boolean hasAdjusters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasCalculators() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasRecycles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMultiInputEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns true if the given graph node represents multi-input equipment. Used by
     * {@link #groupNodesBySharedInputStreams(List)} to decide whether shared-stream consumers need to be serialised
     * within a group.
     *
     * @param node the graph node
     * @return {@code true} if the underlying equipment has 2+ inlet streams or is one of the class-based multi-input
     * types
     */
    private boolean isMultiInputNode(ProcessNode node) {
        ProcessEquipmentInterface unit = node.getEquipment();
        if (unit == null) {
            return false;
        }
        if (unit instanceof MixerInterface || unit instanceof Manifold || unit instanceof TurboExpanderCompressor || unit instanceof Ejector || unit instanceof HeatExchanger || unit instanceof MultiStreamHeatExchangerInterface || unit instanceof FurnaceBurner || unit instanceof FlareStack) {
            return true;
        }
        if (unit instanceof neqsim.process.equipment.separator.Separator) {
            if (((neqsim.process.equipment.separator.Separator) unit).numberOfInputStreams > 1) {
                return true;
            }
        }
        try {
            java.util.List<neqsim.process.equipment.stream.StreamInterface> inlets = unit.getInletStreams();
            if (inlets != null && inlets.size() > 1) {
                return true;
            }
        } catch (Exception e) {
            // Fall through - conservative default is false
        }
        return false;
    }

    /**
     * Returns the cached grouped level plan used by parallel and dataflow execution.
     *
     * @return grouped process-node levels
     */
    private List<List<List<ProcessNode>>> getCachedParallelPlan() {
        if (cachedParallelPlan == null) {
            ProcessGraph graph = buildGraph();
            ProcessGraph.ParallelPartition partition = graph.partitionForParallelExecution();
            List<List<List<ProcessNode>>> plan = new ArrayList<>();
            for (List<ProcessNode> level : partition.getLevels()) {
                if (level.size() <= 1) {
                    List<List<ProcessNode>> singleGroup = new ArrayList<>();
                    singleGroup.add(level);
                    plan.add(singleGroup);
                } else {
                    plan.add(groupNodesBySharedInputStreams(level));
                }
            }
            cachedParallelPlan = plan;
        }
        return cachedParallelPlan;
    }

    /**
     * Returns the cached dataflow task graph for topology-stable repeated runs.
     *
     * @return dataflow execution plan
     */
    private DataflowExecutionPlan getCachedDataflowPlan() {
        if (cachedDataflowPlan != null) {
            return cachedDataflowPlan;
        }
        List<List<ProcessNode>> tasks = new ArrayList<>();
        for (List<List<ProcessNode>> level : getCachedParallelPlan()) {
            tasks.addAll(level);
        }
        Map<ProcessNode, Integer> nodeToTaskIndex = new IdentityHashMap<>();
        for (int i = 0; i < tasks.size(); i++) {
            for (ProcessNode node : tasks.get(i)) {
                nodeToTaskIndex.put(node, i);
            }
        }
        List<java.util.Set<Integer>> taskPredecessors = new ArrayList<>(tasks.size());
        for (int i = 0; i < tasks.size(); i++) {
            java.util.Set<Integer> predSet = new java.util.HashSet<>();
            for (ProcessNode node : tasks.get(i)) {
                for (ProcessEdge edge : node.getIncomingEdges()) {
                    if (edge.isBackEdge()) {
                        continue;
                    }
                    Integer srcTask = nodeToTaskIndex.get(edge.getSource());
                    if (srcTask != null && srcTask != i) {
                        predSet.add(srcTask);
                    }
                }
            }
            taskPredecessors.add(predSet);
        }
        cachedDataflowPlan = new DataflowExecutionPlan(tasks, taskPredecessors);
        return cachedDataflowPlan;
    }

    /**
     * Returns the cached split between feed-forward and iterative recycle execution.
     *
     * @return hybrid execution plan
     */
    private HybridExecutionPlan getCachedHybridPlan() {
        if (cachedHybridPlan != null) {
            return cachedHybridPlan;
        }
        ProcessGraph graph = buildGraph();
        ProcessGraph.ParallelPartition partition = graph.partitionForParallelExecution();
        java.util.Set<ProcessNode> recycleNodes = graph.getNodesInRecycleLoops();
        List<List<ProcessNode>> levels = partition.getLevels();
        int firstRecycleLevel = -1;
        int firstAdjusterLevel = -1;
        List<List<List<ProcessNode>>> feedForwardLevelGroups = new ArrayList<>();
        for (int levelIdx = 0; levelIdx < levels.size(); levelIdx++) {
            List<ProcessNode> level = levels.get(levelIdx);
            boolean hasRecycleUnit = false;
            boolean hasAdjusterUnit = false;
            for (ProcessNode node : level) {
                if (recycleNodes.contains(node)) {
                    hasRecycleUnit = true;
                }
                if (node.getEquipment() instanceof Adjuster) {
                    hasAdjusterUnit = true;
                }
            }
            if (hasRecycleUnit && firstRecycleLevel < 0) {
                firstRecycleLevel = levelIdx;
            }
            if (hasAdjusterUnit && firstAdjusterLevel < 0) {
                firstAdjusterLevel = levelIdx;
            }
            if (hasRecycleUnit || hasAdjusterUnit) {
                break;
            }
            if (level.size() <= 1) {
                feedForwardLevelGroups.add(Collections.singletonList(level));
            } else {
                feedForwardLevelGroups.add(groupNodesBySharedInputStreams(level));
            }
        }
        int firstIterativeLevel = -1;
        if (firstRecycleLevel >= 0 && firstAdjusterLevel >= 0) {
            firstIterativeLevel = Math.min(firstRecycleLevel, firstAdjusterLevel);
        } else if (firstRecycleLevel >= 0) {
            firstIterativeLevel = firstRecycleLevel;
        } else if (firstAdjusterLevel >= 0) {
            firstIterativeLevel = firstAdjusterLevel;
        }
        List<ProcessEquipmentInterface> iterativeSection = new ArrayList<>();
        if (firstIterativeLevel >= 0) {
            java.util.Set<ProcessEquipmentInterface> iterativeSet = new java.util.HashSet<>();
            for (int levelIdx = firstIterativeLevel; levelIdx < levels.size(); levelIdx++) {
                for (ProcessNode node : levels.get(levelIdx)) {
                    iterativeSet.add(node.getEquipment());
                }
            }
            for (ProcessEquipmentInterface unit : unitOperations) {
                if (iterativeSet.contains(unit)) {
                    iterativeSection.add(unit);
                }
            }
            iterativeSection = reorderRecyclesWithinSCCs(iterativeSection);
        }
        cachedHybridPlan = new HybridExecutionPlan(feedForwardLevelGroups, iterativeSection);
        return cachedHybridPlan;
    }

    /**
     * Executes grouped process nodes in one feed-forward level.
     *
     * @param levelGroups independent groups in a level
     * @param id calculation identifier
     * @throws InterruptedException if the executing thread is interrupted while running units
     */
    private void runLevelGroups(List<List<ProcessNode>> levelGroups, UUID id) throws InterruptedException {
        if (levelGroups.size() == 1) {
            for (ProcessNode node : levelGroups.get(0)) {
                ProcessEquipmentInterface unit = node.getEquipment();
                if (!(unit instanceof Setter)) {
                    try {
                        runUnitProfiled(unit, id);
                    } catch (Exception ex) {
                        throw createUnitRunException(unit, ex);
                    }
                }
            }
            return;
        }
        List<java.util.concurrent.Future<?>> futures = new ArrayList<>();
        for (List<ProcessNode> group : levelGroups) {
            final List<ProcessNode> groupToRun = group;
            final UUID calcId = id;
            futures.add(neqsim.util.NeqSimThreadPool.submit(() -> {
                for (ProcessNode node : groupToRun) {
                    ProcessEquipmentInterface unit = node.getEquipment();
                    if (!(unit instanceof Setter)) {
                        try {
                            runUnitProfiled(unit, calcId);
                        } catch (Exception ex) {
                            throw createUnitRunException(unit, ex);
                        }
                    }
                }
            }));
        }
        for (java.util.concurrent.Future<?> future : futures) {
            try {
                future.get();
            } catch (java.util.concurrent.ExecutionException ex) {
                throw createWorkerExecutionException("Parallel", ex);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw ex;
            }
        }
    }

    /**
     * Checks whether any non-setter unit needs recalculation after setters have been applied.
     *
     * @return true if any regular unit reports dirty state
     */
    private boolean hasUnitsNeedingRecalculation() {
        for (ProcessEquipmentInterface unit : unitOperations) {
            if (!(unit instanceof Setter) && unit.needRecalculation()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Marks every unit and this process system with the current calculation id.
     *
     * @param id calculation identifier
     */
    private void updateCalculationIdentifiers(UUID id) {
        for (ProcessEquipmentInterface unit : unitOperations) {
            unit.setCalculationIdentifier(id);
        }
        setCalculationIdentifier(id);
    }

    public synchronized void runHybrid(UUID id) throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getExecutionStrategyExplanation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Appends a labelled unit list to a builder if non-empty.
     *
     * @param sb target builder
     * @param label label prefix
     * @param names unit names
     */
    private void appendUnitList(StringBuilder sb, String label, List<String> names) {
        if (names.isEmpty()) {
            return;
        }
        sb.append(label).append(" (").append(names.size()).append("): ");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(names.get(i));
        }
        sb.append("\n");
    }

    /**
     * Class-based or inlet-count-based multi-input check for a single unit.
     *
     * @param unit equipment instance
     * @return {@code true} if the unit is multi-input
     */
    private boolean isMultiInputUnit(ProcessEquipmentInterface unit) {
        if (unit == null) {
            return false;
        }
        if (unit instanceof MixerInterface || unit instanceof Manifold || unit instanceof TurboExpanderCompressor || unit instanceof Ejector || unit instanceof HeatExchanger || unit instanceof MultiStreamHeatExchangerInterface || unit instanceof FurnaceBurner || unit instanceof FlareStack) {
            return true;
        }
        if (unit instanceof neqsim.process.equipment.separator.Separator && ((neqsim.process.equipment.separator.Separator) unit).numberOfInputStreams > 1) {
            return true;
        }
        try {
            java.util.List<neqsim.process.equipment.stream.StreamInterface> inlets = unit.getInletStreams();
            return inlets != null && inlets.size() > 1;
        } catch (Exception e) {
            return false;
        }
    }

    public String getExecutionPartitionInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runParallel() throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void runParallel(UUID id) throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void runDataflow(UUID id) throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Groups nodes by shared input streams for parallel execution safety.
     *
     * <p>
     * Units that share the same input stream cannot safely run in parallel because they would concurrently read from the
     * same thermo system. This method uses Union-Find to group nodes that share any input stream, so they can be run
     * sequentially within their group while different groups run in parallel.
     * </p>
     *
     * @param nodes list of nodes at the same execution level
     * @return list of groups, where each group contains nodes that share input streams
     */
    private List<List<ProcessNode>> groupNodesBySharedInputStreams(List<ProcessNode> nodes) {
        // Use Union-Find to group nodes that share input streams
        // Map each node to its group representative
        Map<ProcessNode, ProcessNode> parent = new IdentityHashMap<>();
        for (ProcessNode node : nodes) {
            parent.put(node, node);
        }
        // Find with path compression
        java.util.function.Function<ProcessNode, ProcessNode> find = new java.util.function.Function<ProcessNode, ProcessNode>() {

            @Override
            public ProcessNode apply(ProcessNode node) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        };
        // Union operation
        java.util.function.BiConsumer<ProcessNode, ProcessNode> union = (a, b) -> {
            ProcessNode rootA = find.apply(a);
            ProcessNode rootB = find.apply(b);
            if (rootA != rootB) {
                parent.put(rootA, rootB);
            }
        };
        // Build a map from input stream to nodes that use it
        Map<StreamInterface, List<ProcessNode>> streamToNodes = new IdentityHashMap<>();
        for (ProcessNode node : nodes) {
            for (ProcessEdge edge : node.getIncomingEdges()) {
                StreamInterface stream = edge.getStream();
                if (stream != null) {
                    if (!streamToNodes.containsKey(stream)) {
                        streamToNodes.put(stream, new ArrayList<>());
                    }
                    streamToNodes.get(stream).add(node);
                }
            }
        }
        // Union nodes that share the same input stream.
        //
        // Optimisation: only union when at least one of the nodes sharing the
        // stream is multi-input equipment (Mixer, HeatExchanger, Separator with
        // >1 inlets, etc.). Two single-input consumers reading the same upstream
        // stream can run in parallel safely because the thermo clone() path is
        // thread-safe for concurrent reads (shared read-only invariant on
        // mixing-rule matrices). Forcing them into the same group was a legacy
        // over-conservative grouping that limits parallelism unnecessarily.
        for (List<ProcessNode> nodesWithSameStream : streamToNodes.values()) {
            if (nodesWithSameStream.size() > 1) {
                boolean anyMultiInput = false;
                for (ProcessNode n : nodesWithSameStream) {
                    if (isMultiInputNode(n)) {
                        anyMultiInput = true;
                        break;
                    }
                }
                if (!anyMultiInput) {
                    // Pure single-input readers - safe to run in parallel.
                    continue;
                }
                ProcessNode first = nodesWithSameStream.get(0);
                for (int i = 1; i < nodesWithSameStream.size(); i++) {
                    union.accept(first, nodesWithSameStream.get(i));
                }
            }
        }
        // Group nodes by their root representative
        Map<ProcessNode, List<ProcessNode>> groups = new IdentityHashMap<>();
        for (ProcessNode node : nodes) {
            ProcessNode root = find.apply(node);
            if (!groups.containsKey(root)) {
                groups.put(root, new ArrayList<>());
            }
            groups.get(root).add(node);
        }
        return new ArrayList<>(groups.values());
    }

    public ProcessGraph.ParallelPartition getParallelPartition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isParallelExecutionBeneficial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runOptimal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runOptimal(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * runAsThread.
     *
     * @return a {@link java.lang.Thread} object
     * @deprecated Use {@link #runAsTask()} instead for better resource management. This method creates a new unmanaged
     * thread directly.
     */
    @Deprecated
    public Thread runAsThread() {
        Thread processThread = new Thread(this);
        processThread.start();
        return processThread;
    }

    @Override
    public synchronized void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finalizes the {@link #lastRunStatus} after a run completes. On a clean run, records a success entry for every unit
     * operation that has no prior failure entry; on a thrown run, marks the overall status as failed (the failed unit was
     * already captured by {@link #createUnitRunException(ProcessEquipmentInterface, Exception)}).
     *
     * @param runThrew true if the run propagated a {@link RuntimeException}
     */
    private void finalizeRunStatus(boolean runThrew) {
        if (lastRunStatus == null) {
            return;
        }
        if (!runThrew) {
            java.util.Set<String> failedNames = new java.util.HashSet<String>();
            for (UnitRunStatus u : lastRunStatus.getUnits()) {
                if (!u.isSuccess()) {
                    failedNames.add(u.getUnitName());
                }
            }
            for (ProcessEquipmentInterface unit : unitOperations) {
                if (unit == null) {
                    continue;
                }
                if (!failedNames.contains(unit.getName())) {
                    lastRunStatus.recordSuccess(unit.getName(), unit.getClass().getSimpleName());
                }
            }
        }
        lastRunStatus.markComplete(!runThrew);
    }

    public RunStatus getRunStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRunStatusJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized void runSequential(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run_step(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProgressListener(SimulationProgressListener listener) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationProgressListener getProgressListener() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPublishEvents(boolean publish) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPublishEvents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAutoValidate(boolean validate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAutoValidate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProfilingEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProfilingEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> getExecutionProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastRunElapsedMs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printExecutionProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Records execution time for a unit operation when profiling is enabled.
     *
     * <p>
     * Uses a {@link java.util.concurrent.ConcurrentHashMap} and {@link java.util.concurrent.atomic.AtomicLong} fields on
     * the per-unit timing record to avoid lock contention when multiple units run in parallel. Previously this method
     * used a global {@code synchronized(map)} block which serialized all concurrent unit runs and hid real parallel
     * speedup when profiling was enabled.
     * </p>
     *
     * @param unitName the name of the equipment unit
     * @param elapsedNanos the elapsed time in nanoseconds
     */
    private void recordUnitTiming(String unitName, long elapsedNanos) {
        if (!profilingEnabled || executionTimingNanos == null) {
            return;
        }
        long[] timing = executionTimingNanos.get(unitName);
        if (timing == null) {
            long[] fresh = new long[] { 0L, 0L };
            long[] existing = ((java.util.concurrent.ConcurrentHashMap<String, long[]>) executionTimingNanos).putIfAbsent(unitName, fresh);
            timing = (existing != null) ? existing : fresh;
        }
        // Fine-grained synchronization only on the per-unit record (no cross-unit
        // contention).
        synchronized (timing) {
            timing[0] += elapsedNanos;
            timing[1]++;
        }
    }

    /**
     * Resets the execution profile data. Called at the start of each run.
     */
    private void resetExecutionProfile() {
        if (profilingEnabled) {
            if (executionTimingNanos == null) {
                executionTimingNanos = new java.util.concurrent.ConcurrentHashMap<>();
            } else {
                executionTimingNanos.clear();
            }
        }
    }

    /**
     * Runs a single equipment unit with optional profiling.
     *
     * @param unit the equipment unit to run
     * @param id the calculation identifier
     */
    private void runUnitProfiled(ProcessEquipmentInterface unit, UUID id) {
        if (unit.isLockedInactive() || !unit.isActive()) {
            // Equipment is manually bypassed or auto-deactivated by a previous run() call in this
            // solve pass (low-flow). Mark it as "executed" for the scheduler so downstream units
            // see consistent calculation identifiers, then skip.
            unit.setCalculationIdentifier(id);
            return;
        }
        if (profilingEnabled) {
            long t0 = System.nanoTime();
            unit.run(id);
            recordUnitTiming(unit.getName(), System.nanoTime() - t0);
        } else {
            unit.run(id);
        }
    }

    /**
     * Skip-aware wrapper used by the dynamic ({@code runTransient}) stepping loops. Mirrors the gate in
     * {@link #runUnitProfiled} so units that are manually locked via
     * {@link neqsim.process.equipment.ProcessEquipmentBaseClass#setLockedInactive(boolean)} or auto-deactivated by
     * low-flow bypass keep their current state during the timestep instead of being re-integrated. See
     * docs/process/processmodel/low_flow_bypass.md.
     *
     * @param unit the equipment unit to step
     * @param dt time step in seconds
     * @param id the calculation identifier for this timestep
     */
    private void runUnitTransientSkippingInactive(ProcessEquipmentInterface unit, double dt, UUID id) {
        // Honor only the explicit user lock during dynamic stepping. Units that were
        // auto-bypassed by the low-flow heuristic on a previous (possibly steady-state)
        // pass must be given a chance to re-evaluate each timestep: they may hold dynamic
        // inventory (separators, accumulators), have just had their mode switched from
        // steady→dynamic, or have had inlet flow restored by upstream changes (e.g. a
        // splitter re-routing to a previously-zero outlet during an ESD). Each unit's
        // run()/runTransient() is self-protecting via checkAndHandleLowFlow, so it will
        // simply re-bypass itself on the next call if the inlet is still empty.
        if (unit.isLockedInactive()) {
            unit.setCalculationIdentifier(id);
            return;
        }
        if (!unit.isActive()) {
            unit.isActive(true);
        }
        unit.runTransient(dt, id);
    }

    /**
     * Resets the transient {@code isActive} flag to {@code true} for every unit operation that has not been explicitly
     * locked inactive via {@link neqsim.process.equipment.ProcessEquipmentBaseClass#setLockedInactive(boolean)}.
     *
     * <p>
     * Called automatically at the start of each public {@code run()} entry point so that units which auto-deactivated
     * themselves on a previous solve (via
     * {@link neqsim.process.equipment.ProcessEquipmentBaseClass#checkAndHandleLowFlow}) are given a chance to re-evaluate
     * when feed conditions change.
     * </p>
     */
    private void resetActiveStates() {
        // Only clear transient (auto-bypass) inactive state on the OUTERMOST run() invocation,
        // and only for units whose inputs have actually changed since the last solve. Inner
        // overload chaining (e.g. run() -> runOptimized() -> runParallel()) must NOT clobber a
        // bypass that the unit's own run() just set, otherwise the recalculation-cache may skip
        // the unit and leave a stale isActive=true. Likewise, on a second outer run() with
        // unchanged feed, the unit would be skipped by needRecalculation() and would not get a
        // chance to re-bypass itself, so we must leave its sticky bypass state alone.
        boolean outermost = getRunDepth().get().intValue() <= 1;
        for (ProcessEquipmentInterface unit : unitOperations) {
            if (unit.isLockedInactive()) {
                // Manually locked-off equipment must stay inactive across runs.
                unit.isActive(false);
            } else if (outermost && unit.needRecalculation()) {
                // Fresh user-invoked solve AND inputs have changed: give the unit a chance to
                // re-evaluate its low-flow status. Its run() will be invoked and any auto-bypass
                // unit (Splitter/Separator/Heater/Compressor) will re-check flow via
                // checkAndHandleLowFlow at the top of run().
                unit.isActive(true);
            }
            // Otherwise (inner reset OR no input change): preserve sticky bypass state.
        }
    }

    /**
     * Thread-local re-entrancy counter for {@link #resetActiveStates()}. Incremented on entry to any public
     * {@code run(...)} overload and decremented on exit; used to distinguish the outermost (user-invoked) solve from
     * nested inner-overload calls so transient low-flow bypass state is not clobbered mid-solve.
     */
    private transient ThreadLocal<Integer> runDepth;

    /**
     * Lazily returns the re-entrancy counter ThreadLocal, initializing it if needed. Required because {@link ThreadLocal}
     * is not {@link java.io.Serializable}; the {@code transient} field is {@code null} after deserialization (e.g. via
     * {@link #copy()}).
     *
     * @return non-null ThreadLocal whose initial value is 0
     */
    private synchronized ThreadLocal<Integer> getRunDepth() {
        if (runDepth == null) {
            runDepth = new ThreadLocal<Integer>() {

                @Override
                protected Integer initialValue() {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }
            };
        }
        return runDepth;
    }

    /**
     * Increments the re-entrancy counter used by {@link #resetActiveStates()}. Must be paired with
     * {@link #exitRunScope()} in a try/finally.
     */
    private void enterRunScope() {
        ThreadLocal<Integer> d = getRunDepth();
        d.set(Integer.valueOf(d.get().intValue() + 1));
    }

    /**
     * Decrements the re-entrancy counter used by {@link #resetActiveStates()}. See {@link #enterRunScope()}.
     */
    private void exitRunScope() {
        ThreadLocal<Integer> d = getRunDepth();
        int next = d.get().intValue() - 1;
        if (next <= 0) {
            d.remove();
        } else {
            d.set(Integer.valueOf(next));
        }
    }

    public void setSectionLowFlowThreshold(double thresholdKgPerHour) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSectionLowFlowThreshold(String unitName, double thresholdKgPerHour) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int setSectionLowFlowThresholdFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<String> getBypassedUnits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int deactivateSection(String startUnitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Detects whether a mixer/recycle node still has at least one active feed coming from a unit that is not already part
     * of the deactivated set, using stream wiring (an inlet stream of the node is an outlet stream of some other
     * still-active unit). Complements the {@link ProcessConnection} based check so the guard also protects flowsheets
     * built with {@code getOutletStream()} wiring.
     *
     * @param node the mixer or recycle unit being evaluated
     * @param visited the set of units already scheduled for deactivation
     * @return {@code true} if another active feed reaches the node, {@code false} otherwise
     */
    private boolean hasOtherActiveFeedViaStreams(ProcessEquipmentInterface node, java.util.Set<ProcessEquipmentInterface> visited) {
        java.util.List<neqsim.process.equipment.stream.StreamInterface> nodeInlets;
        try {
            nodeInlets = node.getInletStreams();
        } catch (Exception ex) {
            return false;
        }
        if (nodeInlets == null || nodeInlets.isEmpty()) {
            return false;
        }
        for (neqsim.process.equipment.stream.StreamInterface inlet : nodeInlets) {
            if (inlet == null) {
                continue;
            }
            // An inlet stream that is itself a still-active registered unit (e.g. a feed Stream, which
            // is both a StreamInterface and a ProcessEquipmentInterface) counts as a live feed. Feed
            // streams report no outlet streams, so they are not found by the source-outlet scan below.
            if (inlet instanceof ProcessEquipmentInterface && unitOperations.contains(inlet) && !visited.contains(inlet) && !((ProcessEquipmentInterface) inlet).isLockedInactive()) {
                return true;
            }
            for (ProcessEquipmentInterface source : unitOperations) {
                if (source == node || visited.contains(source) || source.isLockedInactive()) {
                    continue;
                }
                java.util.List<neqsim.process.equipment.stream.StreamInterface> sourceOutlets;
                try {
                    sourceOutlets = source.getOutletStreams();
                } catch (Exception ex) {
                    continue;
                }
                if (sourceOutlets == null) {
                    continue;
                }
                for (neqsim.process.equipment.stream.StreamInterface outlet : sourceOutlets) {
                    if (outlet == inlet) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Pushes onto the stack every unit operation in this process whose inlet stream list contains an outlet stream of the
     * given source unit. Used as a fallback traversal in {@link #deactivateSection(String)} and
     * {@link #activateSection(String)} so the feature works even when {@link ProcessConnection} edges were never
     * registered with {@link #connect(String, String)}.
     *
     * @param source the unit whose outlet streams should be followed downstream
     * @param stack DFS stack to push discovered downstream units onto
     */
    private void pushDownstreamViaStreams(ProcessEquipmentInterface source, java.util.Deque<ProcessEquipmentInterface> stack) {
        java.util.List<neqsim.process.equipment.stream.StreamInterface> outlets;
        try {
            outlets = source.getOutletStreams();
        } catch (Exception ex) {
            return;
        }
        if (outlets == null || outlets.isEmpty()) {
            return;
        }
        for (ProcessEquipmentInterface v : unitOperations) {
            if (v == source) {
                continue;
            }
            java.util.List<neqsim.process.equipment.stream.StreamInterface> vInlets;
            try {
                vInlets = v.getInletStreams();
            } catch (Exception ex) {
                continue;
            }
            if (vInlets == null) {
                continue;
            }
            for (neqsim.process.equipment.stream.StreamInterface outlet : outlets) {
                if (outlet == null) {
                    continue;
                }
                for (neqsim.process.equipment.stream.StreamInterface inlet : vInlets) {
                    if (inlet == outlet) {
                        stack.push(v);
                        break;
                    }
                }
            }
        }
    }

    public int activateSection(String startUnitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int activateAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runWithCallback(java.util.function.Consumer<ProcessEquipmentInterface> callback) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runWithCallback(java.util.function.Consumer<ProcessEquipmentInterface> callback, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runWithProgress(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Notify the progress listener that a unit operation has completed.
     *
     * @param unit the completed unit
     * @param unitIndex index of the unit
     * @param totalUnits total number of units
     * @param iterationNumber current iteration
     */
    private void notifyUnitComplete(ProcessEquipmentInterface unit, int unitIndex, int totalUnits, int iterationNumber) {
        if (progressListener != null) {
            try {
                progressListener.onUnitComplete(unit, unitIndex, totalUnits, iterationNumber);
            } catch (Exception ex) {
                logger.warn("Progress listener threw exception in onUnitComplete: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the progress listener that an iteration has completed.
     *
     * @param iterationNumber the completed iteration
     * @param converged whether the system has converged
     * @param recycleError maximum recycle error
     */
    private void notifyIterationComplete(int iterationNumber, boolean converged, double recycleError) {
        if (progressListener != null) {
            try {
                progressListener.onIterationComplete(iterationNumber, converged, recycleError);
            } catch (Exception ex) {
                logger.warn("Progress listener threw exception in onIterationComplete: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the progress listener that a unit operation encountered an error.
     *
     * @param unit the unit that failed
     * @param exception the exception
     * @return true to continue, false to abort
     */
    private boolean notifyUnitError(ProcessEquipmentInterface unit, Exception exception) {
        if (progressListener != null) {
            try {
                return progressListener.onUnitError(unit, exception);
            } catch (Exception ex) {
                logger.warn("Progress listener threw exception in onUnitError: " + ex.getMessage());
            }
        }
        // Default: abort on error
        return false;
    }

    /**
     * Notify the progress listener that a unit operation is about to start.
     *
     * @param unit the unit about to run
     * @param unitIndex index of the unit
     * @param totalUnits total number of units
     * @param iterationNumber current iteration
     */
    private void notifyBeforeUnit(ProcessEquipmentInterface unit, int unitIndex, int totalUnits, int iterationNumber) {
        if (progressListener != null) {
            try {
                progressListener.onBeforeUnit(unit, unitIndex, totalUnits, iterationNumber);
            } catch (Exception ex) {
                logger.warn("Progress listener threw exception in onBeforeUnit: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the progress listener that an iteration is about to start.
     *
     * @param iterationNumber the iteration about to start
     */
    private void notifyBeforeIteration(int iterationNumber) {
        if (progressListener != null) {
            try {
                progressListener.onBeforeIteration(iterationNumber);
            } catch (Exception ex) {
                logger.warn("Progress listener threw exception in onBeforeIteration: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the progress listener that the simulation is starting.
     *
     * @param totalUnits total number of unit operations
     */
    private void notifySimulationStart(int totalUnits) {
        if (progressListener != null) {
            try {
                progressListener.onSimulationStart(totalUnits);
            } catch (Exception ex) {
                logger.warn("Progress listener threw exception in onSimulationStart: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the progress listener that the simulation has completed.
     *
     * @param totalIterations total number of iterations executed
     * @param converged whether the simulation converged
     */
    private void notifySimulationComplete(int totalIterations, boolean converged) {
        if (progressListener != null) {
            try {
                progressListener.onSimulationComplete(totalIterations, converged);
            } catch (Exception ex) {
                logger.warn("Progress listener threw exception in onSimulationComplete: " + ex.getMessage());
            }
        }
    }

    /**
     * Publish a process event to the event bus if event publishing is enabled.
     *
     * @param event the event to publish
     */
    private void publishEvent(ProcessEvent event) {
        if (publishEvents && event != null) {
            try {
                ProcessEventBus.getInstance().publish(event);
            } catch (Exception ex) {
                logger.warn("Failed to publish process event: " + ex.getMessage());
            }
        }
    }

    /**
     * Run auto-validation on all equipment units. Called once before the first iteration when autoValidate is enabled.
     *
     * @param executionOrder the list of units to validate
     */
    private void runAutoValidation(List<ProcessEquipmentInterface> executionOrder) {
        for (int i = 0; i < executionOrder.size(); i++) {
            ProcessEquipmentInterface unit = executionOrder.get(i);
            try {
                neqsim.util.validation.ValidationResult result = unit.validateSetup();
                if (result != null && !result.isValid()) {
                    logger.warn("Validation warning for " + unit.getName() + ": " + result);
                    if (publishEvents) {
                        publishEvent(ProcessEvent.warning(unit.getName(), "Setup validation failed: " + result.toString()));
                    }
                }
            } catch (Exception ex) {
                logger.debug("Could not validate " + unit.getName() + ": " + ex.getMessage());
            }
        }
    }

    /*
   * signalDB = new String[1000][1 + 3 * measurementDevices.size()];
   *
   * signalDB[timeStepNumber] = new String[1 + 3 * measurementDevices.size()]; for (int i = 0; i <
   * measurementDevices.size(); i++) { signalDB[timeStepNumber][0] = Double.toString(time); signalDB[timeStepNumber][3 *
   * i + 1] = ((MeasurementDeviceInterface) measurementDevices.get(i)) .getName(); signalDB[timeStepNumber][3 * i + 2] =
   * Double .toString(((MeasurementDeviceInterface) measurementDevices.get(i)).getMeasuredValue());
   * signalDB[timeStepNumber][3 * i + 3] = ((MeasurementDeviceInterface) measurementDevices.get(i)) .getUnit(); }
   */
    public void runTransient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public synchronized void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs all equipment transient calculations in parallel using an ExecutorService. Each equipment unit is submitted as
     * an independent task. This is suitable when equipment units are loosely coupled (no data dependencies within a
     * single timestep).
     *
     * @param dt time step in seconds
     * @param id calculation identifier
     */
    private void runEquipmentTransientParallel(double dt, UUID id) {
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(transientThreadPoolSize);
        List<java.util.concurrent.Future<?>> futures = new ArrayList<java.util.concurrent.Future<?>>(unitOperations.size());
        for (int i = 0; i < unitOperations.size(); i++) {
            final ProcessEquipmentInterface unit = unitOperations.get(i);
            final double stepSize = dt;
            final UUID calcId = id;
            futures.add(executor.submit(new Runnable() {

                @Override
                public void run() {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }
            }));
        }
        for (java.util.concurrent.Future<?> f : futures) {
            try {
                f.get();
            } catch (Exception ex) {
                logger.error("Parallel transient execution failed: " + ex.getMessage(), ex);
            }
        }
        executor.shutdown();
    }

    public double runTransientAdaptive(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean solved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConvergenceDiagnostics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Append a multi-line diagnostic block using a fixed indentation prefix.
     *
     * @param diagnostics destination report builder
     * @param block diagnostic block to append
     * @param indent prefix added before every line of {@code block}
     */
    private void appendIndentedDiagnostics(StringBuilder diagnostics, String block, String indent) {
        String[] lines = block.split("\\R");
        for (String line : lines) {
            diagnostics.append(indent).append(line).append("\n");
        }
    }

    @Override
    public double getTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTime(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate total system mass across all equipment and streams.
     *
     * @return Total mass in kg
     */
    private double calculateTotalSystemMass() {
        double totalMass = 0.0;
        for (ProcessEquipmentInterface unit : unitOperations) {
            try {
                SystemInterface system = unit.getThermoSystem();
                if (system != null && system.getTotalNumberOfMoles() > 0) {
                    totalMass += system.getTotalNumberOfMoles() * system.getMolarMass();
                }
            } catch (Exception e) {
                // Some units may not have a thermo system
            }
        }
        return totalMass;
    }

    public void setEnableMassBalanceTracking(boolean enable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassBalanceError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTransientIterations(int iterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxTransientIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ Advanced Transient Simulation Configuration ============
    public void setIntegrationMethod(IntegrationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public IntegrationMethod getIntegrationMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public IntegratorStrategy getIntegratorStrategy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIntegratorStrategy(IntegratorStrategy strategy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EventScheduler getEventScheduler() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEventScheduler(EventScheduler scheduler) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdaptiveTimestepEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAdaptiveTimestepEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinTimestep(double minDt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinTimestep() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTimestep(double maxDt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTimestep() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdaptiveTimestepTolerance(double tol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAdaptiveTimestepTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setParallelTransientEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isParallelTransientEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTransientThreadPoolSize(int poolSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTransientThreadPoolSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int size() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void view() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reportMeasuredValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void save(String filePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessSystem open(String filePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] reportResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStreamSummaryTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStreamSummaryJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<StreamInterface> getAllStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printLogFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getHistorySize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessAlarmManager getAlarmManager() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] getHistorySnapshot() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHistoryCapacity(int maxEntries) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getHistoryCapacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void storeInitialState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void reset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void ensureInitialStateSnapshot() {
        captureInitialState(false);
    }

    private void captureInitialState(boolean force) {
        if (!force && initialStateSnapshot != null) {
            return;
        }
        ProcessSystem previousSnapshot = initialStateSnapshot;
        try {
            initialStateSnapshot = null;
            ProcessSystem snapshot = deepCopy();
            initialStateSnapshot = snapshot;
        } catch (RuntimeException ex) {
            initialStateSnapshot = previousSnapshot;
            throw ex;
        }
    }

    private void applyState(ProcessSystem source) {
        setName(source.getName());
        String tagName = source.getTagName();
        if (tagName != null) {
            setTagName(tagName);
        }
        setCalculateSteadyState(source.getCalculateSteadyState());
        setRunInSteps(source.isRunInSteps());
        setTime(source.getTime());
        surroundingTemperature = source.surroundingTemperature;
        timeStepNumber = source.timeStepNumber;
        unitOperations = new ArrayList<>(source.unitOperations);
        measurementDevices = new ArrayList<>(source.measurementDevices);
        if (source.alarmManager != null) {
            alarmManager.applyFrom(source.alarmManager, measurementDevices);
        } else {
            alarmManager = new ProcessAlarmManager();
            alarmManager.registerAll(measurementDevices);
        }
        recycleController = source.recycleController;
        timeStep = source.timeStep;
        runStep = source.runStep;
        solveFullyInModelStep = source.solveFullyInModelStep;
        equipmentCounter.clear();
        equipmentCounter.putAll(source.equipmentCounter);
        lastAddedUnit = source.lastAddedUnit;
        measurementHistory = source.measurementHistory.copy();
        thisThread = null;
        setCalculationIdentifier(source.getCalculationIdentifier());
    }

    public double getTimeStep() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTimeStep(double timeStep) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRunStep(boolean runStep) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRunStep() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolveFullyInModelStep(boolean solveFullyInModelStep) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSolveFullyInModelStep() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyChange(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyChange(String unit, double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyDestruction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyDestruction(String unit, double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.util.exergy.ExergyAnalysisReport getExergyAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.util.exergy.ExergyAnalysisReport getExergyAnalysis(double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void populateExergyAnalysis(neqsim.process.util.exergy.ExergyAnalysisReport report, double surroundingTemperature, String areaName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Convert a value in Joules to the requested unit.
     *
     * @param valueJ value in Joules (or watts, treated identically)
     * @param unit target unit: J, kJ, MJ, W, kW, MW (unknown falls back to J)
     * @return converted value
     */
    private static double convertEnergy(double valueJ, String unit) {
        if (unit == null) {
            return valueJ;
        }
        if ("J".equals(unit) || "W".equals(unit)) {
            return valueJ;
        }
        if ("kJ".equals(unit) || "kW".equals(unit)) {
            return valueJ / 1.0e3;
        }
        if ("MJ".equals(unit) || "MW".equals(unit)) {
            return valueJ / 1.0e6;
        }
        return valueJ;
    }

    public double getPower(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoolerDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeaterDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSurroundingTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurroundingTemperature(double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized ProcessSystem copy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private ProcessSystem deepCopy() {
        try {
            ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(byteOut)) {
                out.writeObject(this);
            }
            ByteArrayInputStream byteIn = new ByteArrayInputStream(byteOut.toByteArray());
            try (ObjectInputStream in = new ObjectInputStream(byteIn)) {
                return (ProcessSystem) in.readObject();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to copy ProcessSystem", e);
        }
    }

    public ConditionMonitor getConditionMonitor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, MassBalanceResult> checkMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, MassBalanceResult> checkMassBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, MassBalanceResult> getFailedMassBalance(String unit, double percentThreshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, MassBalanceResult> getFailedMassBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, MassBalanceResult> getFailedMassBalance(double percentThreshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMassBalanceReport(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMassBalanceReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFailedMassBalanceReport(String unit, double percentThreshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFailedMassBalanceReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFailedMassBalanceReport(double percentThreshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMassBalanceErrorThreshold(double percentThreshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassBalanceErrorThreshold() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinimumFlowForMassBalanceError(double minimumFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumFlowForMassBalanceError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates total inlet flow for a unit from its reported inlet streams.
     *
     * @param unitOp unit operation to inspect
     * @param unit flow-rate unit
     * @return total inlet flow in the requested unit, or fallback flow for source units
     */
    private double calculateInletFlow(ProcessEquipmentInterface unitOp, String unit) {
        try {
            List<StreamInterface> inletStreams = getReportedInletStreams(unitOp);
            if (inletStreams != null && !inletStreams.isEmpty()) {
                return sumStreamFlows(inletStreams, unit);
            }
        } catch (Exception e) {
            logger.debug("Could not read inlet streams for unit {}: {}", unitOp.getName(), e.getMessage());
        }
        if (unitOp instanceof StreamInterface) {
            try {
                return ((StreamInterface) unitOp).getFlowRate(unit);
            } catch (Exception e) {
                logger.debug("Could not read stream flow for unit {}: {}", unitOp.getName(), e.getMessage());
            }
        }
        try {
            if (unitOp.getThermoSystem() != null) {
                return unitOp.getThermoSystem().getFlowRate(unit);
            }
        } catch (Exception e) {
            logger.debug("Could not read thermo-system flow for unit {}: {}", unitOp.getName(), e.getMessage());
        }
        return 0.0;
    }

    /**
     * Gets inlet streams reported by equipment-specific getter methods.
     *
     * @param unitOp unit operation to inspect
     * @return list of inlet streams reported by the unit operation
     */
    private List<StreamInterface> getReportedInletStreams(ProcessEquipmentInterface unitOp) {
        List<StreamInterface> inletStreams = new ArrayList<>();
        addUniqueStreams(unitOp.getInletStreams(), inletStreams);
        if (!inletStreams.isEmpty()) {
            return inletStreams;
        }
        addStreamsFromGetter(unitOp, "getInputStreams", inletStreams);
        if (!inletStreams.isEmpty()) {
            return inletStreams;
        }
        addStreamsFromGetter(unitOp, "getInletStream", inletStreams);
        return inletStreams;
    }

    /**
     * Adds stream entries to a destination list while preserving identity uniqueness.
     *
     * @param sourceStreams source stream entries
     * @param destination destination stream list
     */
    private void addUniqueStreams(Iterable<StreamInterface> sourceStreams, List<StreamInterface> destination) {
        if (sourceStreams == null) {
            return;
        }
        for (StreamInterface stream : sourceStreams) {
            addUniqueStream(stream, destination);
        }
    }

    /**
     * Adds a stream if the same stream object is not already present.
     *
     * @param stream stream to add
     * @param streams destination stream list
     */
    private void addUniqueStream(StreamInterface stream, List<StreamInterface> streams) {
        if (stream == null) {
            return;
        }
        for (StreamInterface existing : streams) {
            if (existing == stream) {
                return;
            }
        }
        streams.add(stream);
    }

    /**
     * Adds streams returned by a no-argument getter if the unit exposes it.
     *
     * @param unitOp unit operation to inspect
     * @param getterName name of the getter method
     * @param streams destination stream list
     */
    private void addStreamsFromGetter(ProcessEquipmentInterface unitOp, String getterName, List<StreamInterface> streams) {
        try {
            java.lang.reflect.Method getter = unitOp.getClass().getMethod(getterName);
            getter.setAccessible(true);
            Object value = getter.invoke(unitOp);
            if (value instanceof StreamInterface) {
                addUniqueStream((StreamInterface) value, streams);
            } else if (value instanceof Iterable<?>) {
                for (Object stream : (Iterable<?>) value) {
                    if (stream instanceof StreamInterface) {
                        addUniqueStream((StreamInterface) stream, streams);
                    }
                }
            } else if (value instanceof StreamInterface[]) {
                for (StreamInterface stream : (StreamInterface[]) value) {
                    addUniqueStream(stream, streams);
                }
            }
        } catch (NoSuchMethodException e) {
            logger.trace("Unit {} has no {} method", unitOp.getName(), getterName);
        } catch (Exception e) {
            logger.debug("Could not invoke {} on unit {}: {}", getterName, unitOp.getName(), e.getMessage());
        }
    }

    /**
     * Sums flow rates for reported streams.
     *
     * @param streams streams to sum
     * @param unit flow-rate unit
     * @return total flow rate in the requested unit
     */
    private double sumStreamFlows(List<StreamInterface> streams, String unit) {
        double totalFlow = 0.0;
        for (StreamInterface stream : streams) {
            if (stream != null) {
                totalFlow += stream.getFlowRate(unit);
            }
        }
        return totalFlow;
    }

    private double calculatePercentError(double massBalanceError, double inletFlow) {
        if (inletFlow == 0.0 || Double.isNaN(inletFlow) || Double.isNaN(massBalanceError)) {
            return Double.NaN;
        }
        return 100.0 * Math.abs(massBalanceError) / Math.abs(inletFlow);
    }

    /**
     * Inner class to hold mass balance results.
     */
    public static class MassBalanceResult {

        private final double absoluteError;

        private final double percentError;

        private final String unit;

        /**
         * Constructor for MassBalanceResult.
         *
         * @param absoluteError absolute mass balance error (outlet - inlet)
         * @param percentError percentage error
         * @param unit unit of measurement
         */
        public MassBalanceResult(double absoluteError, double percentError, String unit) {
            this.absoluteError = absoluteError;
            this.percentError = percentError;
            this.unit = unit;
        }

        public double getAbsoluteError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPercentError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getReport_json() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unchecked")
    public <T extends ProcessEquipmentInterface> T addUnit(String name, String equipmentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unchecked")
    public <T extends ProcessEquipmentInterface> T addUnit(String name, EquipmentEnum equipmentEnum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // New overload: addUnit only with equipmentType String
    @SuppressWarnings("unchecked")
    public <T extends ProcessEquipmentInterface> T addUnit(String equipmentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // New overload: addUnit only with EquipmentEnum
    @SuppressWarnings("unchecked")
    public <T extends ProcessEquipmentInterface> T addUnit(EquipmentEnum equipmentEnum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public <T extends ProcessEquipmentInterface> T addUnit(String name, String equipmentType, neqsim.process.equipment.stream.StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface addUnit(String name, ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface addUnit(ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private String generateUniqueName(String equipmentType) {
        int count = equipmentCounter.getOrDefault(equipmentType, 0) + 1;
        equipmentCounter.put(equipmentType, count);
        String formatted = equipmentType.substring(0, 1).toLowerCase() + equipmentType.substring(1);
        return formatted + "_" + count;
    }

    // --- Auto Connection (Outlet -> Inlet) ---
    private void autoConnect(ProcessEquipmentInterface fromUnit, ProcessEquipmentInterface toUnit) {
        if (fromUnit == null) {
            return;
        }
        fromUnit.run();
        try {
            java.lang.reflect.Method getOutlet = fromUnit.getClass().getMethod("getOutletStream");
            Object outletStream = getOutlet.invoke(fromUnit);
            if (outletStream != null) {
                java.lang.reflect.Method setInlet = toUnit.getClass().getMethod("setInletStream", neqsim.process.equipment.stream.StreamInterface.class);
                setInlet.invoke(toUnit, outletStream);
            }
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            logger.error("Error in autoConnect: " + e.getMessage(), e);
        }
    }

    private static final class MeasurementHistory implements java.io.Serializable {

        private static final long serialVersionUID = 1L;

        private int maxSize;

        private Deque<String[]> entries = new LinkedList<>();

        void add(String[] entry) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void clear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        int size() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        int getMaxSize() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void setMaxSize(int maxSize) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        MeasurementHistory copy() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        String[][] toArray() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public void exportToGraphviz(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void exportToGraphviz(String filename, ProcessSystemGraphvizExporter.GraphvizExportOptions options) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void loadProcessFromYaml(File yamlFile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SimulationResult fromJson(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessJsonValidator.ValidationReport validateJson(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SimulationResult fromJsonAndRun(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SimulationResult fromJsonAndRun(String json, SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface resolveStreamReference(String ref) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean wireStream(String targetUnitName, String sourceRef) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface getBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBottleneckUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ GRAPH-BASED PROCESS REPRESENTATION ============
    public ProcessGraph buildGraph() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void invalidateGraph() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Invalidates all structure-derived caches in a single call. Equivalent to {@link #invalidateGraph()} but named to
     * reflect the general contract: any mutation of {@code unitOperations} (add/remove/replace/clear) MUST call this
     * method. Keeping the invalidation in one place prevents the common bug of adding a new cache field and forgetting to
     * clear it at one of the mutation sites.
     */
    private void invalidateStructureCaches() {
        invalidateGraph();
    }

    public long getStructureVersion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseCoordinatedRecycleAcceleration(boolean useCoordinatedAcceleration) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseCoordinatedRecycleAcceleration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int setRecycleAccelerationMethod(neqsim.process.equipment.util.AccelerationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reorder the iterative section so that within each non-trivial SCC the {@link Recycle} units appear <em>after</em>
     * their SCC peers. Relative order of non-Recycle units is preserved exactly (stable), and the position of each SCC
     * block relative to units outside the SCC is preserved (anchored at the first member in insertion order).
     *
     * <p>
     * This is a safe, conservative refinement of the insertion-order iterative section used by {@link #runHybrid(UUID)}.
     * It only moves {@code Recycle} units within their own SCC block, never across SCC boundaries or across non-SCC
     * units, so it cannot change the fixed point of successive substitution. For flowsheets that already follow the
     * common convention of adding {@code Recycle} units last, this method is a no-op.
     * </p>
     *
     * @param iterativeSection insertion-ordered iterative section
     * @return refined list with recycles moved to end of their SCC block
     */
    private List<ProcessEquipmentInterface> reorderRecyclesWithinSCCs(List<ProcessEquipmentInterface> iterativeSection) {
        if (iterativeSection.size() < 2) {
            return iterativeSection;
        }
        neqsim.process.processmodel.graph.ProcessGraph graph = buildGraph();
        if (graph == null) {
            return iterativeSection;
        }
        neqsim.process.processmodel.graph.ProcessGraph.SCCResult sccRes;
        try {
            sccRes = graph.findStronglyConnectedComponents();
        } catch (Exception e) {
            return iterativeSection;
        }
        if (sccRes == null) {
            return iterativeSection;
        }
        // Map equipment -> SCC index (only for non-trivial SCCs, size > 1).
        java.util.Map<ProcessEquipmentInterface, Integer> eqToScc = new java.util.IdentityHashMap<>();
        java.util.List<java.util.List<neqsim.process.processmodel.graph.ProcessNode>> comps = sccRes.getComponents();
        for (int i = 0; i < comps.size(); i++) {
            java.util.List<neqsim.process.processmodel.graph.ProcessNode> scc = comps.get(i);
            if (scc.size() < 2) {
                continue;
            }
            for (neqsim.process.processmodel.graph.ProcessNode n : scc) {
                eqToScc.put(n.getEquipment(), i);
            }
        }
        if (eqToScc.isEmpty()) {
            return iterativeSection;
        }
        // Single pass: for each non-trivial SCC, collect members in insertion
        // order, split into (non-recycles) and (recycles), then re-emit.
        List<ProcessEquipmentInterface> result = new ArrayList<>(iterativeSection.size());
        java.util.Set<Integer> emittedSccs = new java.util.HashSet<>();
        for (int idx = 0; idx < iterativeSection.size(); idx++) {
            ProcessEquipmentInterface unit = iterativeSection.get(idx);
            Integer sccIdx = eqToScc.get(unit);
            if (sccIdx == null) {
                result.add(unit);
                continue;
            }
            if (emittedSccs.contains(sccIdx)) {
                // Already flushed this SCC block when we hit its first member.
                continue;
            }
            emittedSccs.add(sccIdx);
            // Gather all remaining members of this SCC in insertion order.
            List<ProcessEquipmentInterface> nonRecycles = new ArrayList<>();
            List<ProcessEquipmentInterface> recycles = new ArrayList<>();
            for (int j = idx; j < iterativeSection.size(); j++) {
                ProcessEquipmentInterface u = iterativeSection.get(j);
                Integer s = eqToScc.get(u);
                if (s != null && s.equals(sccIdx)) {
                    if (u instanceof Recycle) {
                        recycles.add(u);
                    } else {
                        nonRecycles.add(u);
                    }
                }
            }
            result.addAll(nonRecycles);
            result.addAll(recycles);
        }
        return result;
    }

    public void setUseGraphBasedExecution(boolean useGraphBased) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseGraphBasedExecution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseOptimizedExecution(boolean useOptimized) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseOptimizedExecution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseFlashWarmStart(boolean useWarmStart) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseFlashWarmStart() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProcessEquipmentInterface> getTopologicalOrder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasRecycleLoops() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getParallelLevelCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxParallelism() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> validateStructure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getGraphSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<List<ProcessEquipmentInterface>> getRecycleBlocks() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getRecycleBlockCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInRecycleLoop(ProcessEquipmentInterface unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecycleBlockReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ DIGITAL TWIN LIFECYCLE & SUSTAINABILITY ============
    public neqsim.process.processmodel.lifecycle.ProcessSystemState exportState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void exportStateToFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void loadStateFromFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ NEQSIM FILE SERIALIZATION ============
    public boolean saveToNeqsim(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessSystem loadFromNeqsim(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean saveAuto(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessSystem loadAuto(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.sustainability.EmissionsTracker.EmissionsReport getEmissions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.sustainability.EmissionsTracker.EmissionsReport getEmissions(double gridEmissionFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCO2Emissions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ BATCH STUDY & OPTIMIZATION ============
    public neqsim.process.util.optimizer.BatchStudy.Builder createBatchStudy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ SAFETY SCENARIO GENERATION ============
    public List<neqsim.process.safety.ProcessSafetyScenario> generateSafetyScenarios() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<neqsim.process.safety.ProcessSafetyScenario> generateCombinationScenarios(int maxSimultaneousFailures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ DIAGRAM EXPORT ============
    public String toDOT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toDOT(neqsim.process.processmodel.diagram.DiagramDetailLevel detailLevel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toSVG() throws java.io.IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.processmodel.diagram.ProcessDiagramExporter createDiagramExporter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void exportDiagramSVG(java.nio.file.Path path) throws java.io.IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void exportDiagramPNG(java.nio.file.Path path) throws java.io.IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Capacity Constraint Methods ====================
    public int setCapacityAnalysisEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<neqsim.process.equipment.capacity.CapacityConstrainedEquipment> getConstrainedEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.capacity.BottleneckResult findBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAnyEquipmentOverloaded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAnyHardLimitExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.Map<String, Double> getCapacityUtilizationSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<String> getEquipmentNearCapacityLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int disableAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int enableAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    com.google.gson.JsonArray buildUtilizationUnitsJson(String areaLabel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reads the shaft power of a unit in kW without throwing, returning {@code null} when the unit has no meaningful
     * power reading.
     *
     * @param unit the equipment to read power from
     * @return power in kW, or {@code null} if not applicable / unavailable
     */
    private Double readPowerKwSafe(ProcessEquipmentInterface unit) {
        try {
            if (unit instanceof neqsim.process.equipment.compressor.Compressor) {
                return Double.valueOf(((neqsim.process.equipment.compressor.Compressor) unit).getPower("kW"));
            }
            if (unit instanceof neqsim.process.equipment.pump.Pump) {
                return Double.valueOf(((neqsim.process.equipment.pump.Pump) unit).getPower("kW"));
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public String getUtilizationSnapshotJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // AUTO-SIZING METHODS
    // ==========================================================================
    public int autoSizeEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int autoSizeEquipment(double safetyFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int autoSizeEquipment(String companyStandard, String trDocument) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int applyMechanicalDesignCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDesignReportJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDesignReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // OPTIMIZATION METHODS
    // ==========================================================================
    public ProcessOptimizationEngine createOptimizer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowRateOptimizer createFlowRateOptimizer(String inletStreamName, String outletStreamName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double findMaxThroughput(double inletPressure, double outletPressure, double minFlow, double maxFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double findMaxThroughput(double inletPressure, double outletPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOptimizationEngine.OptimizationResult optimizeThroughput(double inletPressure, double outletPressure, double minFlow, double maxFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOptimizationEngine.ConstraintReport evaluateConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOptimizationEngine.LiftCurveData generateLiftCurve(double[] pressures, double[] temperatures, double[] waterCuts, double[] GORs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOptimizationEngine.SensitivityResult analyzeSensitivity(double optimalFlow, double inletPressure, double outletPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationBuilder optimize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Fluent builder for process optimization.
     *
     * <p>
     * Provides a convenient API for configuring and running process optimizations.
     * </p>
     */
    public static class OptimizationBuilder {

        private final ProcessSystem process;

        private double inletPressure = 50.0;

        private double outletPressure = 10.0;

        private double minFlow = 100.0;

        private double maxFlow = 1000000.0;

        private ProcessOptimizationEngine.SearchAlgorithm algorithm = ProcessOptimizationEngine.SearchAlgorithm.GOLDEN_SECTION;

        private int maxIterations = 50;

        private double tolerance = 1e-4;

        /**
         * Creates a new optimization builder for the given process.
         *
         * @param process the process to optimize
         */
        public OptimizationBuilder(ProcessSystem process) {
            this.process = process;
        }

        public OptimizationBuilder withPressures(double inlet, double outlet) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationBuilder withFlowBounds(double min, double max) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationBuilder usingAlgorithm(ProcessOptimizationEngine.SearchAlgorithm algorithm) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationBuilder withMaxIterations(int iterations) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationBuilder withTolerance(double tol) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double findMaxThroughput() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOptimizationEngine.OptimizationResult optimize() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOptimizationEngine.LiftCurveData generateLiftCurve(double[] pressures, double[] temperatures, double[] waterCuts, double[] GORs) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /*
   * @XmlRootElement private class Report extends Object{ public Double name; public ArrayList<ReportInterface>
   * unitOperationsReports = new ArrayList<ReportInterface>();
   *
   * Report(){ name= getName();
   *
   * for (int i = 0; i < unitOperations.size(); i++) { unitOperationsReports.add(unitOperations.getReport()); } } }
   *
   * public Report getReport(){ return this.new Report(); }
   */
    // ============================================================================
    // Mechanical Design and Cost Estimation API
    // ============================================================================
    /**
     * System-level mechanical design (lazy initialized).
     */
    private transient neqsim.process.mechanicaldesign.SystemMechanicalDesign systemMechanicalDesign;

    /**
     * Process-level cost estimate (lazy initialized).
     */
    private transient neqsim.process.costestimation.ProcessCostEstimate processCostEstimate;

    public void initAllMechanicalDesigns() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runAllMechanicalDesigns() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.mechanicaldesign.SystemMechanicalDesign getSystemMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.costestimation.ProcessCostEstimate getCostEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runMechanicalDesignAndCostEstimation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMechanicalDesignAndCostEstimateJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.costestimation.UnitCostEstimateBaseClass getEquipmentCostEstimate(String equipmentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.mechanicaldesign.MechanicalDesign getEquipmentMechanicalDesign(String equipmentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Electrical Design API
    // ============================================================================
    public void initAllElectricalDesigns() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runAllElectricalDesigns() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.electricaldesign.loadanalysis.ElectricalLoadList getElectricalLoadList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.electricaldesign.ElectricalDesign getEquipmentElectricalDesign(String equipmentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.electricaldesign.system.SystemElectricalDesign getSystemElectricalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.instrumentdesign.system.SystemInstrumentDesign getSystemInstrumentDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========================== Automation API ==========================
    /**
     * Cached automation facade for this process system. Lazily initialized on first call to {@link #getAutomation()} so
     * that diagnostic state (learned corrections, operation history, dirty flag) accumulates across calls instead of
     * being thrown away.
     */
    private transient neqsim.process.automation.ProcessAutomation cachedAutomation;

    public neqsim.process.automation.ProcessAutomation getAutomation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getUnitNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<neqsim.process.automation.SimulationVariable> getVariableList(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVariableValue(String address, String unitOfMeasure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVariableValue(String address, double value, String unitOfMeasure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.fastsimulation.KValueProcessSimulator createKValueProcessSimulator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.fastsimulation.KValueProcessResult runFastKValueSimulation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
