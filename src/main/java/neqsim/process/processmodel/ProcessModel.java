package neqsim.process.processmodel;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import neqsim.process.dynamics.EventScheduler;
import neqsim.process.dynamics.IntegratorStrategy;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.heatexchanger.HeatExchanger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.AccelerationMethod;
import neqsim.process.util.event.ProcessEvent;
import neqsim.process.util.event.ProcessEventBus;
import neqsim.process.util.report.Report;
import neqsim.util.validation.ValidationResult;

/**
 * ProcessModel class. Manages a collection of processes that can be run in steps or continuously.
 *
 * <p>
 * This class supports serialization via {@link #saveToNeqsim(String)} and {@link #loadFromNeqsim(String)} for full
 * model persistence.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class ProcessModel implements Runnable, Serializable {

    private static final long serialVersionUID = 1001L;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ProcessModel.class);

    private Map<String, ProcessSystem> processes = new LinkedHashMap<>();

    /**
     * Metadata key used for JSON round-trip inter-area stream rewiring.
     */
    private static final String INTER_AREA_LINKS_KEY = "interAreaLinks";

    /**
     * Internal JSON reference to a stream produced inside one process area.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    private static final class AreaStreamReference {

        /**
         * Name of the process area that produces the stream.
         */
        private final String areaName;

        /**
         * Stream reference within the producing area's JSON schema.
         */
        private final String streamReference;

        /**
         * Creates a stream reference descriptor.
         *
         * @param areaName name of the producing process area
         * @param streamReference stream reference inside the producing area
         */
        private AreaStreamReference(String areaName, String streamReference) {
            this.areaName = areaName;
            this.streamReference = streamReference;
        }
    }

    /**
     * Cached inter-area topology used during model execution.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    private static final class AreaExecutionPlan {

        /**
         * Ordered execution levels; areas in the same level may run concurrently.
         */
        private final List<List<ProcessSystem>> levels;

        /**
         * Downstream area adjacency map, keyed by process identity.
         */
        private final Map<ProcessSystem, java.util.Set<ProcessSystem>> successors;

        /**
         * Boundary streams keyed by object identity.
         */
        private final java.util.Set<Object> boundaryStreams;

        /**
         * Areas that consume each boundary stream, keyed by stream identity.
         */
        private final Map<Object, java.util.Set<ProcessSystem>> boundaryConsumers;

        /**
         * Structure versions observed when this plan was built.
         */
        private final Map<ProcessSystem, Long> structureVersions;

        /**
         * Creates an immutable execution-plan holder.
         *
         * @param levels ordered inter-area execution levels
         * @param successors downstream area adjacency map
         * @param boundaryStreams streams crossing process-area boundaries
         * @param boundaryConsumers consumer areas for each boundary stream
         * @param structureVersions process structure versions observed while building the plan
         */
        private AreaExecutionPlan(List<List<ProcessSystem>> levels, Map<ProcessSystem, java.util.Set<ProcessSystem>> successors, java.util.Set<Object> boundaryStreams, Map<Object, java.util.Set<ProcessSystem>> boundaryConsumers, Map<ProcessSystem, Long> structureVersions) {
            this.levels = levels;
            this.successors = successors;
            this.boundaryStreams = boundaryStreams;
            this.boundaryConsumers = boundaryConsumers;
            this.structureVersions = structureVersions;
        }
    }

    private boolean runStep = false;

    private int maxIterations = 50;

    private boolean useOptimizedExecution = true;

    /**
     * Cached inter-area execution plan for the current model topology.
     */
    private transient AreaExecutionPlan cachedAreaExecutionPlan;

    /**
     * True when the cached inter-area execution plan must be rebuilt.
     */
    private transient boolean areaExecutionPlanDirty = true;

    /**
     * When true, model-level parallel area execution temporarily disables inner ProcessSystem parallelism for areas
     * running in the same level. This avoids nested work submitted to the same fixed-size shared thread pool.
     */
    private boolean preventNestedParallelExecution = true;

    /**
     * When true, ProcessModel chooses per execution level whether outer area parallelism or inner ProcessSystem
     * parallelism is expected to give better throughput.
     */
    private boolean useAdaptiveModelParallelism = true;

    /**
     * When true, clean process areas may be skipped on later outer iterations when their boundary streams did not change
     * beyond convergence tolerances.
     */
    private boolean useIncrementalAreaExecution = true;

    /**
     * Whether fast recycle convergence options have been requested for large models.
     */
    private boolean useFastRecycleConvergence = false;

    /**
     * Whether coordinated acceleration should be enabled for recycle-heavy child areas.
     */
    private boolean useCoordinatedRecycleAcceleration = false;

    /**
     * Transient listener for model-level progress callbacks. Marked transient to avoid serialization issues.
     */
    private transient ModelProgressListener progressListener = null;

    /**
     * When true, lifecycle events are published to the ProcessEventBus singleton during model execution. Default is false
     * for zero overhead when not needed.
     */
    private boolean publishEvents = false;

    /**
     * When true, validateSetup() is called on each ProcessSystem before the first iteration. Validation warnings are
     * logged but do not abort execution.
     */
    private boolean autoValidate = false;

    /**
     * When true, every ProcessSystem registered with this model has flash warm-start enabled for the duration of its run
     * (via {@link ProcessSystem#setUseFlashWarmStart(boolean)}). Default is {@code false}. Setting this flag updates all
     * currently registered ProcessSystems and applies to any ProcessSystem added afterwards.
     */
    private boolean useFlashWarmStart = false;

    /**
     * Whether automatic checkpointing is enabled during model execution.
     */
    private boolean checkpointEnabled = false;

    /**
     * Number of iterations between automatic checkpoints.
     */
    private int checkpointInterval = 10;

    /**
     * File path for saving checkpoint files.
     */
    private String checkpointPath = null;

    /**
     * Interface for monitoring ProcessModel execution progress. Implementations receive callbacks at the model level:
     * before/after each process area runs, before/after each outer iteration, and when the model starts/completes.
     *
     * <p>
     * Designed for integration with:
     * <ul>
     * <li>Jupyter notebooks for monitoring multi-area convergence</li>
     * <li>Digital twin dashboards for plant-wide status</li>
     * <li>Debugging tools for inter-process convergence analysis</li>
     * </ul>
     *
     * @author Even Solbraa
     * @version 1.0
     */
    public interface ModelProgressListener {

        /**
         * Called after a process area completes a single execution pass.
         *
         * @param areaName the name of the process area
         * @param process the ProcessSystem that completed
         * @param areaIndex zero-based index of the area in execution order
         * @param totalAreas total number of process areas
         * @param iterationNumber current outer iteration number (starts at 1)
         */
        void onProcessAreaComplete(String areaName, ProcessSystem process, int areaIndex, int totalAreas, int iterationNumber);

        default void onBeforeProcessArea(String areaName, ProcessSystem process, int areaIndex, int totalAreas, int iterationNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onIterationComplete(int iterationNumber, boolean converged, double maxError) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onBeforeIteration(int iterationNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onModelStart(int totalAreas) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default void onModelComplete(int totalIterations, boolean converged) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        default boolean onProcessAreaError(String areaName, ProcessSystem process, Exception exception) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // Convergence tolerances (relative errors)
    private double flowTolerance = 1e-4;

    private double temperatureTolerance = 1e-4;

    private double pressureTolerance = 1e-4;

    // Convergence tracking
    private int lastIterationCount = 0;

    private double lastMaxFlowError = Double.MAX_VALUE;

    private double lastMaxTemperatureError = Double.MAX_VALUE;

    private double lastMaxPressureError = Double.MAX_VALUE;

    private boolean modelConverged = false;

    private boolean lastAllProcessesSolved = false;

    private boolean lastBoundaryValuesConverged = false;

    private int lastBoundaryStreamCount = 0;

    public boolean isRunStep() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRunStep(boolean runStep) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseOptimizedExecution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseOptimizedExecution(boolean useOptimizedExecution) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPreventNestedParallelExecution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPreventNestedParallelExecution(boolean preventNestedParallelExecution) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseAdaptiveModelParallelism() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseAdaptiveModelParallelism(boolean useAdaptiveModelParallelism) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseIncrementalAreaExecution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseIncrementalAreaExecution(boolean useIncrementalAreaExecution) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int enableFastLargeModelMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseFastRecycleConvergence() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseFastRecycleConvergence(boolean useFastRecycleConvergence) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseCoordinatedRecycleAcceleration(boolean useCoordinatedRecycleAcceleration) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseCoordinatedRecycleAcceleration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseFlashWarmStart(boolean useWarmStart) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseFlashWarmStart() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlowTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowTolerance(double flowTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureTolerance(double temperatureTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureTolerance(double pressureTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLastIterationCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isModelConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastMaxFlowError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastMaxTemperatureError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastMaxPressureError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProgressListener(ModelProgressListener listener) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ModelProgressListener getProgressListener() {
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

    public boolean add(String name, ProcessSystem process) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void invalidateTopology() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getProcessSystemNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RunStatus getRunStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRunStatusJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int size() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean has(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================
    // Plant-wide capacity / bottleneck analysis (multi-area aware)
    // ================================================================
    public List<String> getBottleneckRanking() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSectionLowFlowThreshold(double threshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean setSectionLowFlowThreshold(String unitName, double threshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int setSectionLowFlowThresholdFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<String> getBypassedUnits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int deactivateSection(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int deactivateSection(String areaName, String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int activateSection(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int activateSection(String areaName, String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void activateAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.iec81346.ReferenceDesignationGenerator generateReferenceDesignations(String locationPrefix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.iec81346.ReferenceDesignationGenerator generateReferenceDesignations(String functionPrefix, String locationPrefix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.ProcessEquipmentInterface getUnitByReferenceDesignation(String refDesignation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean remove(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int setRecycleAccelerationMethod(AccelerationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyChange(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyDestruction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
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

    public double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.util.exergy.ExergyAnalysisReport getExergyAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Convert Joules to the requested energy / power unit.
     *
     * @param valueJ value in Joules (treated identically to watts for rate quantities)
     * @param unit target unit (J, kJ, MJ, W, kW, MW)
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

    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EventScheduler getEventScheduler() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEventScheduler(EventScheduler scheduler) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIntegratorStrategy(IntegratorStrategy strategy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs all ProcessSystems, using parallel execution for independent systems.
     *
     * <p>
     * If there are multiple independent ProcessSystems (no shared streams between them), they are executed concurrently
     * using the NeqSim thread pool. Systems that depend on each other are executed sequentially in insertion order.
     * </p>
     */
    private void runAllProcesses() {
        runAllProcesses(null);
    }

    /**
     * Runs runnable ProcessSystems, using parallel execution for independent systems.
     *
     * @param runnableAreas process areas to run, or {@code null} to run every area
     */
    private void runAllProcesses(java.util.Set<ProcessSystem> runnableAreas) {
        runAllProcesses(runnableAreas, getAreaExecutionPlan());
    }

    /**
     * Runs runnable ProcessSystems using a caller-supplied area execution plan.
     *
     * @param runnableAreas process areas to run, or {@code null} to run every area
     * @param areaPlan cached inter-area execution plan
     */
    private void runAllProcesses(java.util.Set<ProcessSystem> runnableAreas, AreaExecutionPlan areaPlan) {
        if (processes.size() <= 1) {
            // Single process - run directly, no parallelism overhead
            for (ProcessSystem process : processes.values()) {
                if (shouldRunArea(process, runnableAreas)) {
                    runSingleProcess(process);
                }
            }
            return;
        }
        // Partition processes into levels based on inter-area stream dependencies.
        // Areas at the same level are independent and can run in parallel; later
        // levels run after their predecessors complete. This generalises the
        // previous all-or-nothing logic: a 6-area plant with 4 independent areas
        // and one producer→consumer pair now parallelises the 4 (plus the pair
        // serialised) instead of falling back to fully sequential.
        List<List<ProcessSystem>> levels = areaPlan.levels;
        for (List<ProcessSystem> level : levels) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            List<ProcessSystem> activeLevel = filterRunnableAreas(level, runnableAreas);
            if (activeLevel.isEmpty()) {
                continue;
            }
            if (activeLevel.size() == 1) {
                runSingleProcess(activeLevel.get(0));
            } else if (shouldPreserveInnerParallelism(activeLevel)) {
                for (ProcessSystem process : activeLevel) {
                    runSingleProcess(process, true);
                }
            } else {
                List<Future<?>> futures = new ArrayList<>();
                for (ProcessSystem process : activeLevel) {
                    final ProcessSystem proc = process;
                    final boolean allowInnerParallel = !preventNestedParallelExecution;
                    futures.add(neqsim.util.NeqSimThreadPool.submit(() -> {
                        runSingleProcess(proc, allowInnerParallel);
                    }));
                }
                waitForFutures(futures);
            }
        }
    }

    /**
     * Runs a single ProcessSystem using the configured execution strategy.
     *
     * @param process the process to run
     */
    private void runSingleProcess(ProcessSystem process) {
        runSingleProcess(process, true);
    }

    /**
     * Runs a single ProcessSystem with optional child-level parallelism.
     *
     * @param process the process to run
     * @param allowInnerParallelExecution true to allow the child ProcessSystem to choose optimized parallel/hybrid
     * execution, false to force sequential child execution for this run
     */
    private void runSingleProcess(ProcessSystem process, boolean allowInnerParallelExecution) {
        // Skip areas whose units are all bypassed (manually locked or auto-bypassed via
        // low-flow detection). The inner convergence loop in ProcessSystem.run() would do
        // no useful work but still pay the iteration / event / state-snapshot overhead.
        if (isFullyBypassed(process)) {
            return;
        }
        boolean previousOptimizedExecution = process.isUseOptimizedExecution();
        try {
            process.setUseOptimizedExecution(useOptimizedExecution && allowInnerParallelExecution);
            process.run();
        } catch (Exception e) {
            logger.error("Error running process " + process.getName() + ": " + e.getMessage(), e);
        } finally {
            process.setUseOptimizedExecution(previousOptimizedExecution);
        }
    }

    /**
     * Returns true when every unit in the given process is currently bypassed (manually locked inactive or auto-bypassed
     * via low-flow detection). Such areas have no work to do and may be skipped by
     * {@link #runSingleProcess(ProcessSystem, boolean)} without affecting results.
     *
     * @param process the process area to inspect
     * @return true if there is at least one unit and all of them are bypassed
     */
    private boolean isFullyBypassed(ProcessSystem process) {
        int total = process.getUnitOperations().size();
        if (total == 0) {
            return false;
        }
        return process.getBypassedUnits().size() == total;
    }

    /**
     * Runs all ProcessSystems once in step mode using insertion order.
     */
    private void runAllProcessSteps() {
        for (ProcessSystem process : processes.values()) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            runSingleProcessStep(process);
        }
    }

    /**
     * Runs a single ProcessSystem once in step mode.
     *
     * <p>
     * Areas flagged with {@link ProcessSystem#setSolveFullyInModelStep(boolean)} are fully converged (recycles included)
     * instead of advancing a single pass, allowing selected sub-processes to reach a consistent state on every model step
     * while the rest of the plant single-steps.
     * </p>
     *
     * @param process the process to run in step mode
     */
    private void runSingleProcessStep(ProcessSystem process) {
        try {
            if (process.isSolveFullyInModelStep()) {
                process.run();
            } else {
                process.run_step();
            }
        } catch (Exception e) {
            logger.error("Error running process step " + process.getName() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Runs all ProcessSystems in step mode with optional progress hooks.
     *
     * @param iterationNumber step-mode iteration number reported to progress hooks
     */
    private void runAllProcessStepsWithHooks(int iterationNumber) {
        if (progressListener == null && !publishEvents) {
            runAllProcessSteps();
            return;
        }
        int totalAreas = processes.size();
        int areaIdx = 0;
        for (Map.Entry<String, ProcessSystem> entry : processes.entrySet()) {
            try {
                if (Thread.currentThread().isInterrupted()) {
                    logger.debug("Thread was interrupted, exiting run()...");
                    return;
                }
                notifyBeforeProcessArea(entry.getKey(), entry.getValue(), areaIdx, totalAreas, iterationNumber);
                if (entry.getValue().isSolveFullyInModelStep()) {
                    entry.getValue().run();
                } else {
                    entry.getValue().run_step();
                }
                notifyProcessAreaComplete(entry.getKey(), entry.getValue(), areaIdx, totalAreas, iterationNumber);
            } catch (Exception e) {
                logger.error("Error running process step: " + e.getMessage(), e);
                publishModelEvent(ProcessEvent.EventType.ERROR, "Error in process area '" + entry.getKey() + "': " + e.getMessage(), ProcessEvent.Severity.ERROR);
                if (!notifyProcessAreaError(entry.getKey(), entry.getValue(), e)) {
                    break;
                }
            }
            areaIdx++;
        }
    }

    /**
     * Checks whether a process area should run in the current outer iteration.
     *
     * @param process process area to check
     * @param runnableAreas process areas selected for execution, or {@code null} for all areas
     * @return true if the area should be run
     */
    private boolean shouldRunArea(ProcessSystem process, java.util.Set<ProcessSystem> runnableAreas) {
        return runnableAreas == null || runnableAreas.contains(process);
    }

    /**
     * Filters a level down to areas selected for execution.
     *
     * @param level process areas in one execution level
     * @param runnableAreas process areas selected for execution, or {@code null} for all areas
     * @return active areas from the level in original order
     */
    private List<ProcessSystem> filterRunnableAreas(List<ProcessSystem> level, java.util.Set<ProcessSystem> runnableAreas) {
        if (runnableAreas == null) {
            return level;
        }
        List<ProcessSystem> activeLevel = new ArrayList<>();
        for (ProcessSystem process : level) {
            if (runnableAreas.contains(process)) {
                activeLevel.add(process);
            }
        }
        return activeLevel;
    }

    /**
     * Runs all ProcessSystems with listener hooks, firing before/after area callbacks sequentially. For dependent
     * processes (shared streams), runs sequentially with hooks. For independent processes without a listener, delegates
     * to the parallel strategy.
     *
     * @param iterationNumber current outer iteration number (starts at 1)
     */
    private void runAllProcessesWithHooks(int iterationNumber) {
        runAllProcessesWithHooks(iterationNumber, null);
    }

    /**
     * Runs all ProcessSystems with listener hooks and optional dirty-area filtering.
     *
     * @param iterationNumber current outer iteration number (starts at 1)
     * @param runnableAreas process areas to run, or {@code null} to run every area
     */
    private void runAllProcessesWithHooks(int iterationNumber, java.util.Set<ProcessSystem> runnableAreas) {
        runAllProcessesWithHooks(iterationNumber, runnableAreas, getAreaExecutionPlan());
    }

    /**
     * Runs all ProcessSystems with listener hooks using a caller-supplied area plan.
     *
     * @param iterationNumber current outer iteration number (starts at 1)
     * @param runnableAreas process areas to run, or {@code null} to run every area
     * @param areaPlan cached inter-area execution plan
     */
    private void runAllProcessesWithHooks(int iterationNumber, java.util.Set<ProcessSystem> runnableAreas, AreaExecutionPlan areaPlan) {
        int totalAreas = processes.size();
        // If no listener is attached and events disabled, delegate to the
        // parallel-aware method
        if (progressListener == null && !publishEvents) {
            runAllProcesses(runnableAreas, areaPlan);
            return;
        }
        // Build area execution levels. Areas on the same level run in parallel;
        // consecutive levels run sequentially. Hooks fire before/after each area.
        List<List<ProcessSystem>> levels = areaPlan.levels;
        // Map each ProcessSystem to its insertion-order index for hook indexing.
        Map<ProcessSystem, Integer> areaIndex = new java.util.IdentityHashMap<>();
        Map<ProcessSystem, String> areaName = new java.util.IdentityHashMap<>();
        {
            int idx = 0;
            for (Map.Entry<String, ProcessSystem> entry : processes.entrySet()) {
                areaIndex.put(entry.getValue(), idx);
                areaName.put(entry.getValue(), entry.getKey());
                idx++;
            }
        }
        for (List<ProcessSystem> level : levels) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            List<ProcessSystem> activeLevel = level;
            // Fire "before" hooks for all areas in this level first (main thread)
            for (ProcessSystem process : activeLevel) {
                notifyBeforeProcessArea(areaName.get(process), process, areaIndex.get(process), totalAreas, iterationNumber);
            }
            if (activeLevel.size() == 1) {
                ProcessSystem process = activeLevel.get(0);
                try {
                    runSingleProcess(process);
                    notifyProcessAreaComplete(areaName.get(process), process, areaIndex.get(process), totalAreas, iterationNumber);
                } catch (Exception e) {
                    publishModelEvent(ProcessEvent.EventType.ERROR, "Error in process area '" + areaName.get(process) + "': " + e.getMessage(), ProcessEvent.Severity.ERROR);
                    if (!notifyProcessAreaError(areaName.get(process), process, e)) {
                        return;
                    }
                }
            } else if (shouldPreserveInnerParallelism(activeLevel)) {
                for (ProcessSystem process : activeLevel) {
                    try {
                        runSingleProcess(process, true);
                        notifyProcessAreaComplete(areaName.get(process), process, areaIndex.get(process), totalAreas, iterationNumber);
                    } catch (Exception e) {
                        publishModelEvent(ProcessEvent.EventType.ERROR, "Error in process area '" + areaName.get(process) + "': " + e.getMessage(), ProcessEvent.Severity.ERROR);
                        if (!notifyProcessAreaError(areaName.get(process), process, e)) {
                            return;
                        }
                    }
                }
            } else {
                List<Future<?>> futures = new ArrayList<>();
                for (ProcessSystem process : activeLevel) {
                    final ProcessSystem proc = process;
                    final boolean allowInnerParallel = !preventNestedParallelExecution;
                    futures.add(neqsim.util.NeqSimThreadPool.submit(() -> {
                        runSingleProcess(proc, allowInnerParallel);
                    }));
                }
                waitForFutures(futures);
                // Fire "after" hooks for the completed level
                for (ProcessSystem process : activeLevel) {
                    notifyProcessAreaComplete(areaName.get(process), process, areaIndex.get(process), totalAreas, iterationNumber);
                }
            }
        }
    }

    /**
     * Determines whether a parallel area level should preserve child ProcessSystem parallelism.
     *
     * @param activeLevel process areas ready to run at the same model dependency level
     * @return true if the level should run areas sequentially with child optimized execution enabled
     */
    private boolean shouldPreserveInnerParallelism(List<ProcessSystem> activeLevel) {
        if (!useAdaptiveModelParallelism || !preventNestedParallelExecution || !useOptimizedExecution || activeLevel == null || activeLevel.size() <= 1) {
            return false;
        }
        int maxInnerParallelism = 1;
        int innerParallelismScore = 0;
        for (ProcessSystem process : activeLevel) {
            int estimatedParallelism = estimateInnerParallelism(process);
            maxInnerParallelism = Math.max(maxInnerParallelism, estimatedParallelism);
            innerParallelismScore += Math.max(0, estimatedParallelism - 1);
        }
        return maxInnerParallelism > activeLevel.size() && innerParallelismScore >= activeLevel.size();
    }

    /**
     * Estimates useful child-level parallelism for a ProcessSystem.
     *
     * @param process process area to inspect
     * @return estimated maximum child parallelism, with one as the conservative floor
     */
    private int estimateInnerParallelism(ProcessSystem process) {
        if (process == null || process.hasAdjusters()) {
            return 1;
        }
        try {
            neqsim.process.processmodel.graph.ProcessGraph.ParallelPartition partition = process.getParallelPartition();
            if (partition == null) {
                return 1;
            }
            return Math.max(1, partition.getMaxParallelism());
        } catch (Exception exception) {
            if (logger.isDebugEnabled()) {
                logger.debug("Could not estimate inner parallelism for process " + process.getName(), exception);
            }
            return 1;
        }
    }

    /**
     * Finds groups of independent ProcessSystems that can run in parallel.
     *
     * <p>
     * Two ProcessSystems are dependent if any outlet stream of one is used as an inlet stream of another. Independent
     * systems have no shared stream references.
     * </p>
     *
     * @return list of groups, where systems within each group are independent of each other
     */
    private List<List<ProcessSystem>> findIndependentProcessGroups() {
        List<ProcessSystem> allProcesses = new ArrayList<>(processes.values());
        if (allProcesses.size() <= 1) {
            List<List<ProcessSystem>> result = new ArrayList<>();
            result.add(allProcesses);
            return result;
        }
        // Collect all stream objects for each process
        List<java.util.Set<Object>> processStreams = new ArrayList<>();
        for (ProcessSystem process : allProcesses) {
            java.util.Set<Object> streams = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (Object unit : process.getUnitOperations()) {
                if (unit instanceof StreamInterface) {
                    streams.add(unit);
                }
            }
            processStreams.add(streams);
        }
        // Check if any two processes share stream objects
        boolean hasSharedStreams = false;
        for (int i = 0; i < allProcesses.size() && !hasSharedStreams; i++) {
            for (int j = i + 1; j < allProcesses.size() && !hasSharedStreams; j++) {
                for (Object stream : processStreams.get(i)) {
                    if (processStreams.get(j).contains(stream)) {
                        hasSharedStreams = true;
                        break;
                    }
                }
            }
        }
        List<List<ProcessSystem>> result = new ArrayList<>();
        if (!hasSharedStreams) {
            // All independent - single group with all processes
            result.add(allProcesses);
        } else {
            // Has dependencies - each process is its own group (sequential execution)
            for (ProcessSystem process : allProcesses) {
                List<ProcessSystem> single = new ArrayList<>();
                single.add(process);
                result.add(single);
            }
        }
        return result;
    }

    /**
     * Gets cached inter-area execution levels, rebuilding only after topology invalidation.
     *
     * @return ordered list of execution levels; each level contains areas that can run in parallel
     */
    private List<List<ProcessSystem>> getAreaExecutionLevels() {
        return getAreaExecutionPlan().levels;
    }

    /**
     * Gets the cached inter-area execution plan.
     *
     * @return cached execution plan for the current model topology
     */
    private AreaExecutionPlan getAreaExecutionPlan() {
        if (cachedAreaExecutionPlan == null || areaExecutionPlanDirty || isAreaExecutionPlanStale(cachedAreaExecutionPlan)) {
            cachedAreaExecutionPlan = buildAreaExecutionPlan();
            areaExecutionPlanDirty = false;
        }
        return cachedAreaExecutionPlan;
    }

    /**
     * Checks whether a cached area execution plan is stale.
     *
     * @param plan cached plan to inspect
     * @return true if registered areas or child topology versions differ from the cached plan
     */
    private boolean isAreaExecutionPlanStale(AreaExecutionPlan plan) {
        if (plan == null || plan.structureVersions.size() != processes.size()) {
            return true;
        }
        for (ProcessSystem process : processes.values()) {
            Long cachedVersion = plan.structureVersions.get(process);
            if (cachedVersion == null || cachedVersion.longValue() != process.getStructureVersion()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Captures structure versions for all process areas in insertion order.
     *
     * @param allProcesses process areas to capture
     * @return identity map from process area to current structure version
     */
    private Map<ProcessSystem, Long> captureStructureVersions(List<ProcessSystem> allProcesses) {
        Map<ProcessSystem, Long> structureVersions = new java.util.IdentityHashMap<>();
        for (ProcessSystem process : allProcesses) {
            structureVersions.put(process, Long.valueOf(process.getStructureVersion()));
        }
        return structureVersions;
    }

    /**
     * Builds the inter-area execution plan from current ProcessSystem stream wiring.
     *
     * <p>
     * Direction is inferred from stream ownership: if a stream is an outlet of some equipment in area A and also present
     * as a consumed inlet or member stream in area B, then A is the producer and B is the consumer, so A → B in the
     * meta-graph. Ambiguous links fall back to insertion order to preserve legacy behaviour.
     * </p>
     *
     * @return execution plan containing levels, adjacency, and boundary-stream consumers
     */
    private AreaExecutionPlan buildAreaExecutionPlan() {
        List<ProcessSystem> allProcesses = new ArrayList<>(processes.values());
        int n = allProcesses.size();
        Map<ProcessSystem, Long> structureVersions = captureStructureVersions(allProcesses);
        Map<ProcessSystem, java.util.Set<ProcessSystem>> successorMap = new IdentityHashMap<>();
        java.util.Set<Object> boundaryStreams = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        Map<Object, java.util.Set<ProcessSystem>> boundaryConsumers = new IdentityHashMap<>();
        for (ProcessSystem process : allProcesses) {
            successorMap.put(process, java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()));
        }
        if (n == 0) {
            return new AreaExecutionPlan(new ArrayList<>(), successorMap, boundaryStreams, boundaryConsumers, structureVersions);
        }
        // Index processes by their position in the insertion order for
        // tie-breaking on ambiguous shared-stream directions.
        Map<ProcessSystem, Integer> index = new java.util.IdentityHashMap<>();
        for (int i = 0; i < n; i++) {
            index.put(allProcesses.get(i), i);
        }
        // For each process, collect the set of stream objects it OUTPUTS (appears
        // as outlet of some equipment in that process) and the set of stream
        // objects it CONSUMES (appears as unit-level membership or inlet of some
        // equipment there).
        List<java.util.Set<Object>> outputs = new ArrayList<>(n);
        List<java.util.Set<Object>> members = new ArrayList<>(n);
        for (ProcessSystem p : allProcesses) {
            java.util.Set<Object> outs = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            java.util.Set<Object> mem = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (Object unit : p.getUnitOperations()) {
                if (unit instanceof StreamInterface) {
                    mem.add(unit);
                }
                if (unit instanceof neqsim.process.equipment.ProcessEquipmentInterface) {
                    try {
                        java.util.List<StreamInterface> outletStreams = ((neqsim.process.equipment.ProcessEquipmentInterface) unit).getOutletStreams();
                        if (outletStreams != null) {
                            outs.addAll(outletStreams);
                        }
                    } catch (Exception e) {
                        // Not all equipment implements getOutletStreams cleanly; ignore.
                    }
                    try {
                        java.util.List<StreamInterface> inletStreams = ((neqsim.process.equipment.ProcessEquipmentInterface) unit).getInletStreams();
                        if (inletStreams != null) {
                            mem.addAll(inletStreams);
                        }
                    } catch (Exception e) {
                        // ignore
                    }
                }
            }
            outputs.add(outs);
            members.add(mem);
        }
        java.util.Map<Object, Integer> occurrenceCounts = new java.util.IdentityHashMap<>();
        for (int i = 0; i < n; i++) {
            java.util.Set<Object> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            seen.addAll(outputs.get(i));
            seen.addAll(members.get(i));
            for (Object stream : seen) {
                occurrenceCounts.merge(stream, 1, Integer::sum);
            }
        }
        for (Map.Entry<Object, Integer> entry : occurrenceCounts.entrySet()) {
            if (entry.getValue() == null || entry.getValue() < 2) {
                continue;
            }
            Object stream = entry.getKey();
            boundaryStreams.add(stream);
            java.util.Set<ProcessSystem> consumers = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            java.util.Set<ProcessSystem> participants = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (int j = 0; j < n; j++) {
                boolean produced = outputs.get(j).contains(stream);
                boolean member = members.get(j).contains(stream);
                if (produced || member) {
                    participants.add(allProcesses.get(j));
                }
                if (member && !produced) {
                    consumers.add(allProcesses.get(j));
                }
            }
            if (consumers.isEmpty()) {
                consumers.addAll(participants);
            }
            boundaryConsumers.put(stream, consumers);
        }
        // Build directed adjacency: A → B iff some stream is outputs(A) and also
        // appears in members(B) but not in outputs(B).
        int[] inDegree = new int[n];
        List<List<Integer>> successors = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            successors.add(new ArrayList<>());
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    continue;
                }
                boolean linked = false;
                for (Object s : outputs.get(i)) {
                    if (outputs.get(j).contains(s)) {
                        // Produced in both — ambiguous. Treat as link only in insertion order.
                        if (index.get(allProcesses.get(i)) < index.get(allProcesses.get(j))) {
                            linked = true;
                            break;
                        }
                    } else if (members.get(j).contains(s)) {
                        linked = true;
                        break;
                    }
                }
                if (linked) {
                    successors.get(i).add(j);
                    successorMap.get(allProcesses.get(i)).add(allProcesses.get(j));
                    inDegree[j]++;
                }
            }
        }
        // Kahn topological sort with level assignment.
        int[] level = new int[n];
        java.util.Deque<Integer> queue = new java.util.ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.add(i);
            }
        }
        int processed = 0;
        while (!queue.isEmpty()) {
            int u = queue.poll();
            processed++;
            for (int v : successors.get(u)) {
                level[v] = Math.max(level[v], level[u] + 1);
                if (--inDegree[v] == 0) {
                    queue.add(v);
                }
            }
        }
        if (processed < n) {
            // Cycle detected (should be rare - indicates two areas produce streams
            // consumed by each other). Fall back to insertion order one-per-level.
            List<List<ProcessSystem>> fallback = new ArrayList<>();
            for (ProcessSystem p : allProcesses) {
                List<ProcessSystem> single = new ArrayList<>();
                single.add(p);
                fallback.add(single);
            }
            return new AreaExecutionPlan(fallback, successorMap, boundaryStreams, boundaryConsumers, structureVersions);
        }
        int maxLevel = 0;
        for (int l : level) {
            maxLevel = Math.max(maxLevel, l);
        }
        List<List<ProcessSystem>> levels = new ArrayList<>();
        for (int l = 0; l <= maxLevel; l++) {
            levels.add(new ArrayList<>());
        }
        for (int i = 0; i < n; i++) {
            levels.get(level[i]).add(allProcesses.get(i));
        }
        return new AreaExecutionPlan(levels, successorMap, boundaryStreams, boundaryConsumers, structureVersions);
    }

    /**
     * Waits for all futures to complete and logs any errors.
     *
     * @param futures list of futures to wait for
     */
    private void waitForFutures(List<Future<?>> futures) {
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("ProcessModel execution interrupted");
                break;
            } catch (ExecutionException e) {
                logger.error("ProcessModel parallel execution error: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Collect the identity-set of streams that cross area boundaries in the current {@link ProcessModel}. A stream is a
     * boundary stream if it appears in at least two {@link ProcessSystem}s.
     *
     * @return identity-based set of boundary streams (may be empty)
     */
    private java.util.Set<Object> collectBoundaryStreams() {
        return getAreaExecutionPlan().boundaryStreams;
    }

    /**
     * Capture current boundary stream states by stream object identity.
     *
     * @param boundaryStreams identity-set of streams to capture
     * @return identity map from stream object to [flowRate, temperature, pressure]
     */
    private Map<Object, double[]> captureBoundaryStreamStates(java.util.Set<Object> boundaryStreams) {
        Map<Object, double[]> states = new java.util.IdentityHashMap<>();
        if (boundaryStreams == null || boundaryStreams.isEmpty()) {
            return states;
        }
        for (Object boundaryObject : boundaryStreams) {
            if (!(boundaryObject instanceof StreamInterface)) {
                continue;
            }
            StreamInterface stream = (StreamInterface) boundaryObject;
            try {
                double flow = stream.getFlowRate("kg/hr");
                double temp = stream.getTemperature("K");
                double press = stream.getPressure("bara");
                states.put(boundaryObject, new double[] { flow, temp, press });
            } catch (Exception exception) {
                // Skip streams that cannot be read.
            }
        }
        return states;
    }

    /**
     * Finds boundary streams that changed beyond any configured convergence tolerance.
     *
     * @param previous previous boundary stream states
     * @param current current boundary stream states
     * @return identity-set of changed boundary stream objects
     */
    private java.util.Set<Object> findChangedBoundaryStreams(Map<Object, double[]> previous, Map<Object, double[]> current) {
        java.util.Set<Object> changed = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (Map.Entry<Object, double[]> entry : current.entrySet()) {
            double[] prev = previous.get(entry.getKey());
            if (prev == null) {
                changed.add(entry.getKey());
                continue;
            }
            double[] curr = entry.getValue();
            double flowBase = Math.max(Math.abs(prev[0]), 1e-10);
            double tempBase = Math.max(prev[1], 1.0);
            double pressBase = Math.max(prev[2], 1e-10);
            boolean flowChanged = Math.abs(curr[0] - prev[0]) / flowBase >= flowTolerance;
            boolean tempChanged = Math.abs(curr[1] - prev[1]) / tempBase >= temperatureTolerance;
            boolean pressureChanged = Math.abs(curr[2] - prev[2]) / pressBase >= pressureTolerance;
            if (flowChanged || tempChanged || pressureChanged) {
                changed.add(entry.getKey());
            }
        }
        return changed;
    }

    /**
     * Selects areas to rerun on the next outer iteration based on changed boundary streams.
     *
     * @param changedBoundaryStreams streams that changed beyond convergence tolerance
     * @return areas to run on the next iteration, or {@code null} to run every area
     */
    private java.util.Set<ProcessSystem> getDirtyAreasForNextIteration(java.util.Set<Object> changedBoundaryStreams) {
        return getDirtyAreasForNextIteration(getAreaExecutionPlan(), changedBoundaryStreams);
    }

    /**
     * Selects areas to rerun using an already resolved area execution plan.
     *
     * @param plan cached area execution plan
     * @param changedBoundaryStreams streams that changed beyond convergence tolerance
     * @return areas to run on the next iteration, or {@code null} to run every area
     */
    private java.util.Set<ProcessSystem> getDirtyAreasForNextIteration(AreaExecutionPlan plan, java.util.Set<Object> changedBoundaryStreams) {
        if (!useIncrementalAreaExecution || progressListener != null || publishEvents || changedBoundaryStreams == null || changedBoundaryStreams.isEmpty()) {
            return null;
        }
        java.util.Set<ProcessSystem> dirtyAreas = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        java.util.ArrayDeque<ProcessSystem> queue = new java.util.ArrayDeque<>();
        for (Object stream : changedBoundaryStreams) {
            java.util.Set<ProcessSystem> consumers = plan.boundaryConsumers.get(stream);
            if (consumers == null) {
                return null;
            }
            for (ProcessSystem consumer : consumers) {
                if (dirtyAreas.add(consumer)) {
                    queue.add(consumer);
                }
            }
        }
        while (!queue.isEmpty()) {
            ProcessSystem current = queue.poll();
            java.util.Set<ProcessSystem> successors = plan.successors.get(current);
            if (successors == null) {
                continue;
            }
            for (ProcessSystem successor : successors) {
                if (dirtyAreas.add(successor)) {
                    queue.add(successor);
                }
            }
        }
        if (dirtyAreas.isEmpty() || dirtyAreas.size() >= processes.size()) {
            return null;
        }
        return dirtyAreas;
    }

    /**
     * Calculate maximum relative errors between previous and current stream states.
     *
     * @param previous previous stream states
     * @param current current stream states
     * @return array of [maxFlowError, maxTempError, maxPressError]
     */
    private double[] calculateConvergenceErrors(Map<?, double[]> previous, Map<?, double[]> current) {
        double maxFlowErr = 0.0;
        double maxTempErr = 0.0;
        double maxPressErr = 0.0;
        for (Object key : current.keySet()) {
            if (previous.containsKey(key)) {
                double[] prev = previous.get(key);
                double[] curr = current.get(key);
                // Skip near-zero (inactive / bypassed) boundary streams so that low-flow
                // sections do not block global convergence.
                if (Math.max(Math.abs(prev[0]), Math.abs(curr[0])) < 1e-9) {
                    continue;
                }
                // Flow rate relative error (with min threshold to avoid div by zero)
                double flowBase = Math.max(Math.abs(prev[0]), 1e-10);
                double flowErr = Math.abs(curr[0] - prev[0]) / flowBase;
                maxFlowErr = Math.max(maxFlowErr, flowErr);
                // Temperature relative error (use Kelvin to avoid issues near 0)
                double tempBase = Math.max(prev[1], 1.0);
                double tempErr = Math.abs(curr[1] - prev[1]) / tempBase;
                maxTempErr = Math.max(maxTempErr, tempErr);
                // Pressure relative error
                double pressBase = Math.max(prev[2], 1e-10);
                double pressErr = Math.abs(curr[2] - prev[2]) / pressBase;
                maxPressErr = Math.max(maxPressErr, pressErr);
            }
        }
        return new double[] { maxFlowErr, maxTempErr, maxPressErr };
    }

    public String getConvergenceSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean runUntilConverged(int maxIterations, double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConvergenceReportJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builds a single error entry for {@link #getConvergenceReportJson()}.
     *
     * @param error the relative error value for the variable
     * @param tolerance the convergence tolerance for the variable
     * @return a JSON object with {@code value}, {@code tolerance} and {@code converged} fields
     */
    private JsonObject buildErrorEntry(double error, double tolerance) {
        JsonObject entry = new JsonObject();
        entry.addProperty("value", error);
        entry.addProperty("tolerance", tolerance);
        entry.addProperty("converged", error < tolerance);
        return entry;
    }

    /**
     * Gets names of unit operations that currently report unsolved status.
     *
     * @param process process system to inspect
     * @return list of unsolved unit names in process execution order
     */
    private List<String> getUnsolvedUnitNames(ProcessSystem process) {
        List<String> names = new ArrayList<>();
        for (ProcessEquipmentInterface unit : process.getUnitOperations()) {
            if (!unit.solved()) {
                names.add(unit.getName());
            }
        }
        return names;
    }

    /**
     * Formats a unit-name list for compact convergence diagnostics.
     *
     * @param unitNames names to format
     * @param maxNames maximum number of names to include before truncating
     * @return comma-separated unit list with truncation count when needed
     */
    private String formatUnitNameList(List<String> unitNames, int maxNames) {
        StringBuilder names = new StringBuilder();
        int includedNames = Math.min(unitNames.size(), maxNames);
        for (int unitIndex = 0; unitIndex < includedNames; unitIndex++) {
            if (unitIndex > 0) {
                names.append(", ");
            }
            names.append(unitNames.get(unitIndex));
        }
        if (unitNames.size() > maxNames) {
            names.append(", ... (").append(unitNames.size() - maxNames).append(" more)");
        }
        return names.toString();
    }

    public String getExecutionPartitionInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.concurrent.Future<?> runAsTask() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Starts this model in a new thread and returns that thread.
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

    public boolean isFinished() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runStep() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Thread> getThreads() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Collection<ProcessSystem> getAllProcesses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessModelGraphvizExporter createGraphvizExporter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toDOT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void exportToGraphviz(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Path> exportAreaDOT(Path outputDirectory) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Path> exportAreaDOT(String outputDirectory) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, ProcessSystem.MassBalanceResult>> checkMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, ProcessSystem.MassBalanceResult>> checkMassBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, ProcessSystem.MassBalanceResult>> getFailedMassBalance(String unit, double percentThreshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, ProcessSystem.MassBalanceResult>> getFailedMassBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, ProcessSystem.MassBalanceResult>> getFailedMassBalance(double percentThreshold) {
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

    public String getReport_json() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson(boolean prettyPrint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Collects stream references that are locally produced by one process area.
     *
     * @param areaName name of the process area being exported
     * @param process process area being exported
     * @param exporter exporter used for this area
     * @param producedStreamReferences identity map to populate with produced stream references
     */
    private void collectProducedStreamReferences(String areaName, ProcessSystem process, JsonProcessExporter exporter, IdentityHashMap<StreamInterface, AreaStreamReference> producedStreamReferences) {
        for (ProcessEquipmentInterface unit : process.getUnitOperations()) {
            if (unit instanceof StreamInterface) {
                addProducedStreamReference(areaName, (StreamInterface) unit, exporter, producedStreamReferences);
            }
            List<StreamInterface> outlets = unit.getOutletStreams();
            if (outlets != null) {
                for (StreamInterface outlet : outlets) {
                    addProducedStreamReference(areaName, outlet, exporter, producedStreamReferences);
                }
            }
        }
    }

    /**
     * Adds one locally produced stream reference to the identity map.
     *
     * @param areaName name of the producing process area
     * @param stream produced stream object
     * @param exporter exporter used for this area
     * @param producedStreamReferences identity map to populate with produced stream references
     */
    private void addProducedStreamReference(String areaName, StreamInterface stream, JsonProcessExporter exporter, IdentityHashMap<StreamInterface, AreaStreamReference> producedStreamReferences) {
        if (stream == null || producedStreamReferences.containsKey(stream)) {
            return;
        }
        String streamReference = exporter.getStreamReference(stream);
        if (streamReference != null) {
            producedStreamReferences.put(stream, new AreaStreamReference(areaName, streamReference));
        }
    }

    /**
     * Exports live inter-area stream links for model-level JSON round-tripping.
     *
     * @param producedStreamReferences identity map from produced streams to source references
     * @return JSON array of inter-area link definitions
     */
    private JsonArray exportInterAreaLinks(IdentityHashMap<StreamInterface, AreaStreamReference> producedStreamReferences) {
        JsonArray links = new JsonArray();
        for (Map.Entry<String, ProcessSystem> areaEntry : processes.entrySet()) {
            String targetAreaName = areaEntry.getKey();
            ProcessSystem targetProcess = areaEntry.getValue();
            for (ProcessEquipmentInterface unit : targetProcess.getUnitOperations()) {
                if (unit instanceof StreamInterface) {
                    continue;
                }
                List<StreamInterface> inlets = getEquipmentInletStreams(unit);
                for (int inletIndex = 0; inletIndex < inlets.size(); inletIndex++) {
                    StreamInterface inlet = inlets.get(inletIndex);
                    AreaStreamReference source = producedStreamReferences.get(inlet);
                    if (source == null || source.areaName.equals(targetAreaName)) {
                        continue;
                    }
                    JsonObject link = new JsonObject();
                    link.addProperty("sourceArea", source.areaName);
                    link.addProperty("source", source.streamReference);
                    link.addProperty("targetArea", targetAreaName);
                    link.addProperty("targetUnit", unit.getName());
                    link.addProperty("targetInletIndex", inletIndex);
                    links.add(link);
                }
            }
        }
        return links;
    }

    public static ProcessModel fromJson(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Applies model-level execution settings from the root JSON object onto a ProcessModel.
     *
     * @param model the model to configure
     * @param root the root JSON object that may contain settings keys
     */
    private static void applyModelSettings(ProcessModel model, com.google.gson.JsonObject root) {
        if (root.has("runStep")) {
            model.setRunStep(root.get("runStep").getAsBoolean());
        }
        if (root.has("maxIterations")) {
            model.setMaxIterations(root.get("maxIterations").getAsInt());
        }
        if (root.has("flowTolerance")) {
            model.setFlowTolerance(root.get("flowTolerance").getAsDouble());
        }
        if (root.has("temperatureTolerance")) {
            model.setTemperatureTolerance(root.get("temperatureTolerance").getAsDouble());
        }
        if (root.has("pressureTolerance")) {
            model.setPressureTolerance(root.get("pressureTolerance").getAsDouble());
        }
        if (root.has("useOptimizedExecution")) {
            model.setUseOptimizedExecution(root.get("useOptimizedExecution").getAsBoolean());
        }
        if (root.has("preventNestedParallelExecution")) {
            model.setPreventNestedParallelExecution(root.get("preventNestedParallelExecution").getAsBoolean());
        }
        if (root.has("useAdaptiveModelParallelism")) {
            model.setUseAdaptiveModelParallelism(root.get("useAdaptiveModelParallelism").getAsBoolean());
        }
        if (root.has("useIncrementalAreaExecution")) {
            model.setUseIncrementalAreaExecution(root.get("useIncrementalAreaExecution").getAsBoolean());
        }
        if (root.has("useFastRecycleConvergence")) {
            model.setUseFastRecycleConvergence(root.get("useFastRecycleConvergence").getAsBoolean());
        }
        if (root.has("useCoordinatedRecycleAcceleration")) {
            model.setUseCoordinatedRecycleAcceleration(root.get("useCoordinatedRecycleAcceleration").getAsBoolean());
        }
        if (root.has("useFlashWarmStart")) {
            model.setUseFlashWarmStart(root.get("useFlashWarmStart").getAsBoolean());
        }
    }

    public static ProcessModelResult buildFromJson(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessModelResult buildFromJsonAndRun(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> applyInterAreaLinks(JsonArray interAreaLinks) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Applies one inter-area stream link.
     *
     * @param link JSON link definition
     * @param warnings mutable warning list to append to
     * @return true if the link was applied and model topology changed
     */
    private boolean applyInterAreaLink(JsonObject link, List<String> warnings) {
        String sourceArea = getString(link, "sourceArea");
        String sourceReference = getString(link, "source");
        String targetArea = getString(link, "targetArea");
        String targetUnitName = getString(link, "targetUnit");
        int targetInletIndex = link.has("targetInletIndex") ? link.get("targetInletIndex").getAsInt() : 0;
        ProcessSystem sourceProcess = processes.get(sourceArea);
        ProcessSystem targetProcess = processes.get(targetArea);
        if (sourceProcess == null) {
            warnings.add("Inter-area link source area not found: " + sourceArea);
            return false;
        }
        if (targetProcess == null) {
            warnings.add("Inter-area link target area not found: " + targetArea);
            return false;
        }
        StreamInterface sourceStream = resolveAreaStreamReference(sourceProcess, sourceReference);
        if (sourceStream == null) {
            warnings.add("Inter-area link source stream not found: " + sourceArea + "::" + sourceReference);
            return false;
        }
        ProcessEquipmentInterface targetUnit = targetProcess.getUnit(targetUnitName);
        if (targetUnit == null) {
            warnings.add("Inter-area link target unit not found: " + targetArea + "::" + targetUnitName);
            return false;
        }
        if (!replaceInletReference(targetUnit, targetInletIndex, sourceStream)) {
            warnings.add("Could not apply inter-area link to " + targetArea + "::" + targetUnitName + " inlet " + targetInletIndex);
            return false;
        }
        targetProcess.invalidateGraph();
        return true;
    }

    /**
     * Gets a string field from a JSON object.
     *
     * @param object JSON object to inspect
     * @param field field name
     * @return field value, or an empty string when absent
     */
    private String getString(JsonObject object, String field) {
        if (object.has(field) && !object.get(field).isJsonNull()) {
            return object.get(field).getAsString();
        }
        return "";
    }

    /**
     * Resolves a stream reference inside one process area.
     *
     * @param process process area containing the referenced unit
     * @param reference stream reference such as {@code feed}, {@code Sep.gasOut}, or {@code Tee.split0}
     * @return resolved stream, or {@code null} when no stream matches the reference
     */
    private StreamInterface resolveAreaStreamReference(ProcessSystem process, String reference) {
        if (reference == null || reference.trim().isEmpty()) {
            return null;
        }
        String unitName = reference;
        String port = "outlet";
        if (reference.contains(".")) {
            String[] parts = reference.split("\\.", 2);
            unitName = parts[0];
            port = parts[1].toLowerCase();
        }
        ProcessEquipmentInterface unit = process.getUnit(unitName);
        if (unit == null) {
            return null;
        }
        if (unit instanceof StreamInterface) {
            return (StreamInterface) unit;
        }
        return resolveEquipmentOutlet(unit, port);
    }

    /**
     * Resolves a port name on an equipment unit to an outlet stream.
     *
     * @param unit equipment unit producing the stream
     * @param port outlet port name
     * @return outlet stream, or {@code null} when no matching port exists
     */
    private StreamInterface resolveEquipmentOutlet(ProcessEquipmentInterface unit, String port) {
        try {
            if ("gasout".equals(port) || "gas".equals(port)) {
                return (StreamInterface) unit.getClass().getMethod("getGasOutStream").invoke(unit);
            }
            if ("liquidout".equals(port) || "liquid".equals(port)) {
                return (StreamInterface) unit.getClass().getMethod("getLiquidOutStream").invoke(unit);
            }
            if ("oilout".equals(port) || "oil".equals(port)) {
                return (StreamInterface) unit.getClass().getMethod("getOilOutStream").invoke(unit);
            }
            if ("waterout".equals(port) || "water".equals(port)) {
                return (StreamInterface) unit.getClass().getMethod("getWaterOutStream").invoke(unit);
            }
            int splitIndex = parseNumericSuffix(port, "split");
            if (splitIndex >= 0) {
                return (StreamInterface) unit.getClass().getMethod("getSplitStream", int.class).invoke(unit, splitIndex);
            }
            int outletIndex = parseNumericSuffix(port, "outlet");
            if (outletIndex >= 0 && unit instanceof HeatExchanger) {
                return ((HeatExchanger) unit).getOutStream(outletIndex);
            }
            int heatExchangerIndex = parseNumericSuffix(port, "hx");
            if (heatExchangerIndex >= 0 && unit instanceof HeatExchanger) {
                return ((HeatExchanger) unit).getOutStream(heatExchangerIndex);
            }
            if (unit instanceof HeatExchanger) {
                return ((HeatExchanger) unit).getOutStream(0);
            }
            return (StreamInterface) unit.getClass().getMethod("getOutletStream").invoke(unit);
        } catch (Exception exception) {
            List<StreamInterface> outlets = unit.getOutletStreams();
            if (outlets != null && !outlets.isEmpty()) {
                return outlets.get(0);
            }
            return null;
        }
    }

    /**
     * Parses a non-negative integer suffix from a port name.
     *
     * @param value port name to parse
     * @param prefix expected prefix before the number
     * @return parsed suffix, or {@code -1} when the value does not match
     */
    private int parseNumericSuffix(String value, String prefix) {
        if (value == null || !value.startsWith(prefix) || value.length() <= prefix.length()) {
            return -1;
        }
        try {
            return Integer.parseInt(value.substring(prefix.length()));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    /**
     * Replaces one inlet reference on an equipment unit with a live inter-area stream.
     *
     * @param targetUnit equipment whose inlet should be replaced
     * @param targetInletIndex zero-based inlet index
     * @param sourceStream replacement source stream
     * @return true if the inlet was replaced
     */
    private boolean replaceInletReference(ProcessEquipmentInterface targetUnit, int targetInletIndex, StreamInterface sourceStream) {
        if (targetUnit instanceof HeatExchanger) {
            try {
                ((HeatExchanger) targetUnit).setFeedStream(targetInletIndex, sourceStream);
                return true;
            } catch (Exception exception) {
                return false;
            }
        }
        if (invokeIndexedStreamReplacement(targetUnit, targetInletIndex, sourceStream)) {
            return true;
        }
        if (targetInletIndex == 0 && invokeSingleInletSetter(targetUnit, sourceStream)) {
            return true;
        }
        return false;
    }

    /**
     * Invokes a {@code replaceStream(int, StreamInterface)} style method when available.
     *
     * @param targetUnit equipment whose inlet should be replaced
     * @param targetInletIndex zero-based inlet index
     * @param sourceStream replacement source stream
     * @return true if a replacement method existed and completed
     */
    private boolean invokeIndexedStreamReplacement(ProcessEquipmentInterface targetUnit, int targetInletIndex, StreamInterface sourceStream) {
        try {
            java.lang.reflect.Method replaceStream = targetUnit.getClass().getMethod("replaceStream", int.class, StreamInterface.class);
            replaceStream.invoke(targetUnit, targetInletIndex, sourceStream);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    /**
     * Invokes a single-inlet setter on equipment with one inlet.
     *
     * @param targetUnit equipment whose inlet should be replaced
     * @param sourceStream replacement source stream
     * @return true if a setter existed and completed
     */
    private boolean invokeSingleInletSetter(ProcessEquipmentInterface targetUnit, StreamInterface sourceStream) {
        try {
            java.lang.reflect.Method setInletStream = targetUnit.getClass().getMethod("setInletStream", StreamInterface.class);
            setInletStream.invoke(targetUnit, sourceStream);
            return true;
        } catch (Exception firstException) {
            try {
                java.lang.reflect.Method setFeedStream = targetUnit.getClass().getMethod("setFeedStream", StreamInterface.class);
                setFeedStream.invoke(targetUnit, sourceStream);
                return true;
            } catch (Exception secondException) {
                return false;
            }
        }
    }

    /**
     * Gets inlet streams from equipment with a reflection fallback for legacy unit operations.
     *
     * @param unit equipment unit to inspect
     * @return list of current inlet streams, possibly empty
     */
    private List<StreamInterface> getEquipmentInletStreams(ProcessEquipmentInterface unit) {
        List<StreamInterface> inlets = new ArrayList<>();
        try {
            List<StreamInterface> listedInlets = unit.getInletStreams();
            if (listedInlets != null) {
                for (StreamInterface inlet : listedInlets) {
                    if (inlet != null) {
                        inlets.add(inlet);
                    }
                }
            }
        } catch (Exception exception) {
            // Fall back below for equipment without robust getInletStreams support.
        }
        if (inlets.isEmpty()) {
            try {
                StreamInterface inlet = (StreamInterface) unit.getClass().getMethod("getInletStream").invoke(unit);
                if (inlet != null) {
                    inlets.add(inlet);
                }
            } catch (Exception exception) {
                // No single inlet accessor available.
            }
        }
        return inlets;
    }

    public static ProcessModel fromJsonAndRun(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValidationResult validateSetup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, ValidationResult> validateAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isReadyToRun() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getValidationReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ NEQSIM FILE SERIALIZATION ============
    public boolean saveToNeqsim(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessModel loadFromNeqsim(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean saveAuto(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessModel loadAuto(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ JSON STATE SERIALIZATION ============
    public boolean saveStateToFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ProcessModel loadStateFromFile(String filename) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.processmodel.lifecycle.ProcessModelState exportState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ AUTO-SIZING METHODS ============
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

    public int setCapacityAnalysisEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ CAPACITY & BOTTLENECK ANALYSIS (whole-plant) ============
    public java.util.List<neqsim.process.equipment.capacity.CapacityConstrainedEquipment> getConstrainedEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface getBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBottleneckUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAnyHardLimitExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.capacity.BottleneckResult findBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAnyEquipmentOverloaded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getCapacityUtilizationSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getEquipmentNearCapacityLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int disableAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int enableAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUtilizationSnapshotJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ PRIVATE HOOK / EVENT HELPER METHODS ============
    /**
     * Notify the listener that the model is starting.
     *
     * @param totalAreas total number of process areas
     */
    private void notifyModelStart(int totalAreas) {
        if (progressListener != null) {
            try {
                progressListener.onModelStart(totalAreas);
            } catch (Exception ex) {
                logger.warn("ModelProgressListener threw exception in onModelStart: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the listener that the model has completed.
     *
     * @param totalIterations total iterations performed
     * @param converged whether the model converged
     */
    private void notifyModelComplete(int totalIterations, boolean converged) {
        if (progressListener != null) {
            try {
                progressListener.onModelComplete(totalIterations, converged);
            } catch (Exception ex) {
                logger.warn("ModelProgressListener threw exception in onModelComplete: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the listener that an iteration is about to start.
     *
     * @param iterationNumber the iteration about to start
     */
    private void notifyBeforeIteration(int iterationNumber) {
        if (progressListener != null) {
            try {
                progressListener.onBeforeIteration(iterationNumber);
            } catch (Exception ex) {
                logger.warn("ModelProgressListener threw exception in onBeforeIteration: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the listener that an iteration has completed.
     *
     * @param iterationNumber the iteration that completed
     * @param converged whether convergence was achieved
     * @param maxError maximum relative error across all variables
     */
    private void notifyIterationComplete(int iterationNumber, boolean converged, double maxError) {
        if (progressListener != null) {
            try {
                progressListener.onIterationComplete(iterationNumber, converged, maxError);
            } catch (Exception ex) {
                logger.warn("ModelProgressListener threw exception in onIterationComplete: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the listener that a process area is about to run.
     *
     * @param areaName name of the area
     * @param process the ProcessSystem
     * @param areaIndex area index
     * @param totalAreas total number of areas
     * @param iterationNumber current iteration
     */
    private void notifyBeforeProcessArea(String areaName, ProcessSystem process, int areaIndex, int totalAreas, int iterationNumber) {
        if (progressListener != null) {
            try {
                progressListener.onBeforeProcessArea(areaName, process, areaIndex, totalAreas, iterationNumber);
            } catch (Exception ex) {
                logger.warn("ModelProgressListener threw exception in onBeforeProcessArea: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the listener that a process area has completed.
     *
     * @param areaName name of the area
     * @param process the ProcessSystem
     * @param areaIndex area index
     * @param totalAreas total number of areas
     * @param iterationNumber current iteration
     */
    private void notifyProcessAreaComplete(String areaName, ProcessSystem process, int areaIndex, int totalAreas, int iterationNumber) {
        if (progressListener != null) {
            try {
                progressListener.onProcessAreaComplete(areaName, process, areaIndex, totalAreas, iterationNumber);
            } catch (Exception ex) {
                logger.warn("ModelProgressListener threw exception in onProcessAreaComplete: " + ex.getMessage());
            }
        }
    }

    /**
     * Notify the listener that a process area encountered an error.
     *
     * @param areaName name of the failed area
     * @param process the ProcessSystem that failed
     * @param exception the exception
     * @return true to continue execution, false to abort
     */
    private boolean notifyProcessAreaError(String areaName, ProcessSystem process, Exception exception) {
        if (progressListener != null) {
            try {
                return progressListener.onProcessAreaError(areaName, process, exception);
            } catch (Exception ex) {
                logger.warn("ModelProgressListener threw exception in onProcessAreaError: " + ex.getMessage());
            }
        }
        return false;
    }

    /**
     * Publish a model-level event to the ProcessEventBus if event publishing is enabled.
     *
     * @param type the event type
     * @param description event description
     * @param severity event severity
     */
    private void publishModelEvent(ProcessEvent.EventType type, String description, ProcessEvent.Severity severity) {
        if (publishEvents) {
            try {
                ProcessEvent event = new ProcessEvent(ProcessEvent.generateId(), type, "ProcessModel", description, severity);
                ProcessEventBus.getInstance().publish(event);
            } catch (Exception ex) {
                logger.warn("Failed to publish ProcessModel event: " + ex.getMessage());
            }
        }
    }

    /**
     * Run auto-validation on all ProcessSystems. Called once before the first iteration when autoValidate is enabled.
     * Validation failures are logged as warnings.
     */
    private void runModelAutoValidation() {
        for (Map.Entry<String, ProcessSystem> entry : processes.entrySet()) {
            String areaName = entry.getKey();
            ProcessSystem process = entry.getValue();
            try {
                ValidationResult result = process.validateSetup();
                if (result != null && !result.isValid()) {
                    logger.warn("Validation warning for area '" + areaName + "': " + result);
                    if (publishEvents) {
                        publishModelEvent(ProcessEvent.EventType.WARNING, "Validation warning for area '" + areaName + "': " + result.toString(), ProcessEvent.Severity.WARNING);
                    }
                }
            } catch (Exception ex) {
                logger.debug("Could not validate area '" + areaName + "': " + ex.getMessage());
            }
        }
    }

    // ========================== Checkpointing ==========================
    public boolean isCheckpointEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCheckpointEnabled(boolean checkpointEnabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getCheckpointInterval() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCheckpointInterval(int checkpointInterval) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCheckpointPath() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCheckpointPath(String checkpointPath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========================== Automation API ==========================
    /**
     * Cached automation facade for this process model. Lazily initialized on first call so that diagnostic state persists
     * across calls.
     */
    private transient neqsim.process.automation.ProcessAutomation cachedAutomation;

    public neqsim.process.automation.ProcessAutomation getAutomation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getUnitNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAreaNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getUnitNames(String areaName) {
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
}
