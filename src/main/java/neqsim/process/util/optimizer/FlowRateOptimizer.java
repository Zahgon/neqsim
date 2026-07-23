package neqsim.process.util.optimizer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.TwoPortInterface;
import neqsim.process.equipment.capacity.CapacityConstrainedEquipment;
import neqsim.process.equipment.capacity.CapacityConstraint;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.compressor.CompressorChartGenerator;
import neqsim.process.equipment.compressor.CompressorChartInterface;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessModel;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.util.optimizer.FlowRateOptimizationResult.ConstraintViolation;
import neqsim.process.util.optimizer.FlowRateOptimizationResult.Status;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Optimizer for finding flow rate given inlet and outlet pressure constraints.
 *
 * <p>
 * This class determines the flow rate required to achieve a specified pressure drop across process systems containing
 * equipment such as pipelines, compressors, separators, and heat exchangers. It uses bisection search with constraint
 * checking to find the optimal operating point.
 * </p>
 *
 * <h2>Supported Configurations</h2>
 * <ul>
 * <li><b>ProcessSystem</b> - Single process system with inlet/outlet streams</li>
 * <li><b>ProcessModel</b> - Multiple coordinated ProcessSystems</li>
 * </ul>
 *
 * <h2>Key Features for Production Optimization</h2>
 * <ul>
 * <li>Automatic compressor chart generation based on design point</li>
 * <li>Equipment capacity constraint checking (surge, stonewall, power limits)</li>
 * <li>Lift curve generation for Eclipse/E300 reservoir simulator integration</li>
 * <li>Total power optimization across multiple compressors</li>
 * <li>Equipment utilization tracking and reporting</li>
 * </ul>
 *
 * <h2>Constraint Handling</h2>
 * <p>
 * The optimizer checks capacity constraints at each iteration including:
 * <ul>
 * <li>Compressor surge margin (configurable via {@link #setMinSurgeMargin(double)})</li>
 * <li>Compressor stonewall limits</li>
 * <li>Power limits (individual and total)</li>
 * <li>Speed limits</li>
 * <li>Equipment utilization limits</li>
 * </ul>
 * If hard constraints are violated at all feasible flow rates, the result is marked as INFEASIBLE_CONSTRAINT.
 *
 * <h2>Example Usage - ProcessSystem with Compressors</h2>
 *
 * <pre>
 * // Create a compression process
 * SystemInterface gas = new SystemSrkEos(298.15, 50.0);
 * gas.addComponent("methane", 0.9);
 * gas.addComponent("ethane", 0.1);
 * gas.setMixingRule("classic");
 *
 * Stream feed = new Stream("Feed", gas);
 * feed.setFlowRate(50000, "kg/hr");
 *
 * Compressor comp1 = new Compressor("LP Compressor", feed);
 * comp1.setOutletPressure(100.0, "bara");
 *
 * Compressor comp2 = new Compressor("HP Compressor", comp1.getOutletStream());
 * comp2.setOutletPressure(150.0, "bara");
 *
 * ProcessSystem process = new ProcessSystem();
 * process.add(feed);
 * process.add(comp1);
 * process.add(comp2);
 * process.run();
 *
 * // Create optimizer and generate lift curves
 * FlowRateOptimizer optimizer = new FlowRateOptimizer(process, "Feed", "HP Compressor");
 * optimizer.setMinSurgeMargin(0.15); // 15% surge margin
 * optimizer.setMaxPowerLimit(5000.0); // 5 MW per compressor
 * optimizer.configureProcessCompressorCharts();
 *
 * // Generate capacity table for reservoir simulator
 * double[] inletPressures = { 50, 60, 70, 80 }; // bara
 * double[] outletPressures = { 140, 145, 150, 155 }; // bara
 * ProcessCapacityTable table = optimizer.generateProcessCapacityTable(inletPressures, outletPressures, "bara", 0.95);
 *
 * System.out.println(table.toEclipseFormat());
 * </pre>
 *
 * <h2>Example Usage - ProcessModel</h2>
 *
 * <pre>
 * ProcessModel model = new ProcessModel();
 * model.add("upstream", upstreamSystem);
 * model.add("downstream", downstreamSystem);
 *
 * FlowRateOptimizer optimizer = new FlowRateOptimizer(model, "inletStream", "outletStream");
 * FlowRateOptimizationResult result = optimizer.findFlowRate(150.0, 50.0, "bara");
 * </pre>
 *
 * @author ESOL
 * @version 2.0
 * @see ProcessCapacityTable
 * @see ProcessLiftCurveTable
 * @see LiftCurveGenerator
 */
public class FlowRateOptimizer implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(FlowRateOptimizer.class);

    /**
     * Mode of operation for the optimizer.
     */
    public enum Mode {

        /**
         * Operating on a single ProcessSystem.
         */
        PROCESS_SYSTEM,
        /**
         * Operating on a ProcessModel with multiple ProcessSystems.
         */
        PROCESS_MODEL
    }

    // Configuration
    private Mode mode;

    private ProcessSystem processSystem;

    private ProcessModel processModel;

    private String inletStreamName;

    private String outletStreamName;

    // Optimization parameters
    private int maxIterations = 50;

    private double tolerance = 1e-4;

    // kg/hr
    private double minFlowRate = 0.001;

    // kg/hr
    private double maxFlowRate = 1e9;

    // kg/hr
    private double initialFlowGuess = 1000.0;

    // Constraint parameters
    // m/s
    private double maxVelocity = Double.MAX_VALUE;

    private boolean checkCapacityConstraints = true;

    // Compressor-specific parameters
    // 10% minimum surge margin
    private double minSurgeMargin = 0.10;

    // Whether to solve for compressor speed
    private boolean solveSpeed = true;

    // Maximum power in kW
    private double maxPowerLimit = Double.MAX_VALUE;

    // Maximum speed in RPM
    private double maxSpeedLimit = Double.MAX_VALUE;

    // Minimum speed in RPM
    private double minSpeedLimit = 0.0;

    // Auto-generate chart if not configured
    private boolean autoGenerateCompressorChart = true;

    // Number of speed lines for auto-generated chart
    private int numberOfChartSpeeds = 5;

    // 15% margin above design speed for max speed
    private double speedMarginAboveDesign = 0.15;

    // Process-level optimization parameters
    // Auto-setup compressor charts
    private boolean autoConfigureProcessCompressors = true;

    // Maximum total power for all compressors
    private double maxTotalPowerLimit = Double.MAX_VALUE;

    // Maximum utilization for any equipment (1.0=100%)
    private double maxEquipmentUtilization = 1.0;

    // Parallel execution parameters
    // Enable parallel lift curve generation
    private boolean enableParallelEvaluation = false;

    // Number of threads
    private int parallelThreads = Runtime.getRuntime().availableProcessors();

    // Progress monitoring
    private transient ProgressCallback progressCallback;

    private boolean enableProgressLogging = false;

    // Internal state
    private StreamInterface inletStream;

    private StreamInterface outletStream;

    // The outlet equipment (may be same as
    private ProcessEquipmentInterface outletEquipment;

    // outletStream)
    private SystemInterface baseFluid;

    /**
     * Callback interface for monitoring optimization progress.
     *
     * <p>
     * Implement this interface to receive progress updates during lift curve generation or other long-running operations.
     * This is useful for GUI integration or progress reporting.
     * </p>
     */
    public interface ProgressCallback {

        /**
         * Called to report progress.
         *
         * @param current current step number
         * @param total total number of steps
         * @param message description of current operation
         */
        void onProgress(int current, int total, String message);
    }

    /**
     * Creates a flow rate optimizer for a ProcessSystem.
     *
     * @param processSystem the process system to optimize
     * @param inletStreamName name of the inlet stream
     * @param outletStreamName name of the outlet stream
     */
    public FlowRateOptimizer(ProcessSystem processSystem, String inletStreamName, String outletStreamName) {
        this.mode = Mode.PROCESS_SYSTEM;
        this.processSystem = processSystem;
        this.inletStreamName = inletStreamName;
        this.outletStreamName = outletStreamName;
        // Find streams
        ProcessEquipmentInterface inletUnit = processSystem.getUnit(inletStreamName);
        ProcessEquipmentInterface outletUnit = processSystem.getUnit(outletStreamName);
        // Store the outlet equipment
        this.outletEquipment = outletUnit;
        if (inletUnit instanceof StreamInterface) {
            this.inletStream = (StreamInterface) inletUnit;
        }
        if (outletUnit instanceof StreamInterface) {
            this.outletStream = (StreamInterface) outletUnit;
        } else if (outletUnit instanceof TwoPortInterface) {
            // Try to get outlet stream from two-port equipment
            this.outletStream = ((TwoPortInterface) outletUnit).getOutletStream();
        }
        if (inletStream != null && inletStream.getThermoSystem() != null) {
            this.baseFluid = inletStream.getThermoSystem().clone();
            double currentFlow = baseFluid.getFlowRate("kg/hr");
            if (currentFlow > 0) {
                this.initialFlowGuess = currentFlow;
            }
        }
    }

    /**
     * Creates a flow rate optimizer for a ProcessModel with multiple ProcessSystems.
     *
     * @param processModel the process model to optimize
     * @param inletStreamName name of the inlet stream (in first ProcessSystem)
     * @param outletStreamName name of the outlet stream (in last ProcessSystem)
     */
    public FlowRateOptimizer(ProcessModel processModel, String inletStreamName, String outletStreamName) {
        this.mode = Mode.PROCESS_MODEL;
        this.processModel = processModel;
        this.inletStreamName = inletStreamName;
        this.outletStreamName = outletStreamName;
        // Find streams across all ProcessSystems
        for (ProcessSystem ps : processModel.getAllProcesses()) {
            if (this.inletStream == null) {
                ProcessEquipmentInterface inletUnit = ps.getUnit(inletStreamName);
                if (inletUnit instanceof StreamInterface) {
                    this.inletStream = (StreamInterface) inletUnit;
                }
            }
            if (this.outletStream == null) {
                ProcessEquipmentInterface outletUnit = ps.getUnit(outletStreamName);
                if (outletUnit != null) {
                    // Store the outlet equipment
                    this.outletEquipment = outletUnit;
                }
                if (outletUnit instanceof StreamInterface) {
                    this.outletStream = (StreamInterface) outletUnit;
                } else if (outletUnit instanceof TwoPortInterface) {
                    this.outletStream = ((TwoPortInterface) outletUnit).getOutletStream();
                }
            }
        }
        if (inletStream != null && inletStream.getThermoSystem() != null) {
            this.baseFluid = inletStream.getThermoSystem().clone();
            double currentFlow = baseFluid.getFlowRate("kg/hr");
            if (currentFlow > 0) {
                this.initialFlowGuess = currentFlow;
            }
        }
    }

    public List<String> validateConfiguration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void validateOrThrow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowRateOptimizationResult findFlowRate(double inletPressure, double outletPressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowRateOptimizationResult findInletPressure(double flowRate, String flowRateUnit, double outletPressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates the outlet pressure for a given flow rate and inlet pressure.
     *
     * @param flowRate flow rate in kg/hr
     * @param inletPressure inlet pressure
     * @param pressureUnit pressure unit
     * @return outlet pressure in the same unit
     */
    private double evaluateOutletPressure(double flowRate, double inletPressure, String pressureUnit) {
        return evaluateOutletPressureAtFlow(flowRate, "kg/hr", inletPressure, pressureUnit);
    }

    /**
     * Evaluates outlet pressure for given flow rate and inlet pressure.
     *
     * @param flowRate flow rate
     * @param flowRateUnit flow rate unit
     * @param inletPressure inlet pressure
     * @param pressureUnit pressure unit
     * @return outlet pressure
     */
    private double evaluateOutletPressureAtFlow(double flowRate, String flowRateUnit, double inletPressure, String pressureUnit) {
        switch(mode) {
            case PROCESS_SYSTEM:
                return evaluateProcessSystem(flowRate, flowRateUnit, inletPressure, pressureUnit);
            case PROCESS_MODEL:
                return evaluateProcessModel(flowRate, flowRateUnit, inletPressure, pressureUnit);
            default:
                throw new IllegalStateException("Unknown mode: " + mode);
        }
    }

    // ============ Process System Optimization Methods ============
    public void configureProcessCompressorCharts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Configures a single compressor with a performance chart.
     *
     * @param comp the compressor to configure
     */
    private void configureCompressorChart(Compressor comp) {
        CompressorChartInterface chart = comp.getCompressorChart();
        // Check if chart needs to be generated
        boolean needsChart = (chart == null || !chart.isUseCompressorChart()) && autoGenerateCompressorChart;
        if (needsChart) {
            logger.info("Auto-generating compressor chart for {}", comp.getName());
            // Generate chart using CompressorChartGenerator
            CompressorChartGenerator gen = new CompressorChartGenerator(comp);
            gen.setChartType("interpolate and extrapolate");
            // Generate the chart with multiple speed lines
            CompressorChartInterface newChart = gen.generateCompressorChart("normal curves", numberOfChartSpeeds);
            comp.setCompressorChart(newChart);
            comp.getCompressorChart().setUseCompressorChart(true);
            comp.setSolveSpeed(solveSpeed);
            // Set maximum speed with margin above design speed
            double designSpeed = comp.getSpeed();
            double maxSpeed = designSpeed * (1.0 + speedMarginAboveDesign);
            comp.setMaximumSpeed(maxSpeed);
            logger.info("Chart generated for {} with {} speed lines, max speed set to {} RPM", comp.getName(), numberOfChartSpeeds, maxSpeed);
        }
    }

    public List<Compressor> getProcessCompressors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Separator> getProcessSeparators() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateTotalCompressorPower(String powerUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxEquipmentUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, EquipmentUtilizationData> getEquipmentUtilizationReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOperatingPoint findProcessOperatingPoint(double flowRate, String flowRateUnit, double inletPressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates process and captures power data for each compressor.
     *
     * @param flowRate the inlet flow rate
     * @param flowRateUnit the unit for flow rate
     * @param inletPressure the inlet pressure
     * @param pressureUnit the unit for pressure
     * @param point the operating point to store compressor data in
     * @return the outlet pressure in the specified pressure unit
     */
    private double evaluateProcessWithPower(double flowRate, String flowRateUnit, double inletPressure, String pressureUnit, ProcessOperatingPoint point) {
        // Set inlet conditions
        SystemInterface fluid = inletStream.getThermoSystem().clone();
        fluid.setTotalFlowRate(flowRate, flowRateUnit);
        fluid.setPressure(inletPressure, pressureUnit);
        ThermodynamicOperations ops = new ThermodynamicOperations(fluid);
        ops.TPflash();
        inletStream.setThermoSystem(fluid);
        // Run the process
        if (mode == Mode.PROCESS_SYSTEM) {
            processSystem.run();
        } else {
            processModel.run();
        }
        // Capture compressor data
        List<Compressor> compressors = getProcessCompressors();
        for (Compressor comp : compressors) {
            CompressorOperatingPoint compPoint = new CompressorOperatingPoint();
            compPoint.setFlowRate(comp.getInletStream().getFlowRate(flowRateUnit));
            compPoint.setFlowRateUnit(flowRateUnit);
            compPoint.setInletPressure(comp.getInletStream().getPressure(pressureUnit));
            compPoint.setOutletPressure(comp.getOutletStream().getPressure(pressureUnit));
            compPoint.setPressureUnit(pressureUnit);
            compPoint.setSpeed(comp.getSpeed());
            compPoint.setPower(comp.getPower("kW"));
            compPoint.setPolytropicHead(comp.getPolytropicFluidHead());
            compPoint.setPolytropicEfficiency(comp.getPolytropicEfficiency());
            compPoint.setSurgeMargin(comp.getDistanceToSurge());
            compPoint.setInSurge(comp.isSurge());
            compPoint.setAtStoneWall(comp.isStoneWall());
            compPoint.setFeasible(!comp.isSurge() && !comp.isStoneWall());
            point.addCompressorOperatingPoint(comp.getName(), compPoint);
        }
        // Get outlet pressure
        return outletStream.getPressure(pressureUnit);
    }

    /**
     * Checks if any violations are hard violations.
     *
     * @param violations the list of constraint violations to check
     * @return true if any violation is a hard violation
     */
    private boolean hasHardViolations(List<ConstraintViolation> violations) {
        for (ConstraintViolation v : violations) {
            if (v.isHardViolation()) {
                return true;
            }
        }
        return false;
    }

    public ProcessPerformanceTable generateProcessPerformanceTable(double[] flowRates, String flowRateUnit, double inletPressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessLiftCurveTable generateProcessLiftCurve(double[] flowRates, String flowRateUnit, double[] inletPressures, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOperatingPoint findMinimumTotalPowerOperatingPoint(double inletPressure, double targetOutletPressure, String pressureUnit, double minFlow, double maxFlow, String flowRateUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOperatingPoint findMaximumFeasibleFlowRate(double inletPressure, String pressureUnit, double targetUtilization) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessOperatingPoint findMaxFlowRateAtPressureBoundaries(double inletPressure, double targetOutletPressure, String pressureUnit, double maxUtilization) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the outlet equipment.
     *
     * @return the outlet equipment
     */
    private ProcessEquipmentInterface getOutletEquipment() {
        return outletEquipment;
    }

    /**
     * Checks if all compressors in the operating point are within feasible limits.
     *
     * @param point the process operating point
     * @return true if all compressors are feasible
     */
    private boolean checkCompressorsFeasible(ProcessOperatingPoint point) {
        Map<String, CompressorOperatingPoint> compPoints = point.getCompressorOperatingPoints();
        for (CompressorOperatingPoint cp : compPoints.values()) {
            // Check surge
            if (cp.isInSurge()) {
                return false;
            }
            // Check stonewall
            if (cp.isAtStoneWall()) {
                return false;
            }
            // Check surge margin
            if (cp.getSurgeMargin() < minSurgeMargin) {
                return false;
            }
            // Check power limit
            if (maxPowerLimit < Double.MAX_VALUE && cp.getPower() > maxPowerLimit) {
                return false;
            }
            // Check speed limits
            if (cp.getSpeed() > maxSpeedLimit || cp.getSpeed() < minSpeedLimit) {
                return false;
            }
        }
        return true;
    }

    public ProcessCapacityTable generateProcessCapacityTable(double[] inletPressures, double[] outletPressures, String pressureUnit, double maxUtilization) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Generates capacity table using sequential evaluation.
     *
     * @param table the table to populate
     * @param inletPressures array of inlet pressures
     * @param outletPressures array of outlet pressures
     * @param pressureUnit the pressure unit
     * @param maxUtilization maximum allowed equipment utilization
     * @param totalEvals total number of evaluations for progress
     */
    private void generateCapacityTableSequential(ProcessCapacityTable table, double[] inletPressures, double[] outletPressures, String pressureUnit, double maxUtilization, int totalEvals) {
        int evalCount = 0;
        for (int i = 0; i < inletPressures.length; i++) {
            for (int j = 0; j < outletPressures.length; j++) {
                evalCount++;
                try {
                    reportProgress(evalCount, totalEvals, String.format("Evaluating Pin=%.1f, Pout=%.1f %s", inletPressures[i], outletPressures[j], pressureUnit));
                    ProcessOperatingPoint point = findMaxFlowRateAtPressureBoundaries(inletPressures[i], outletPressures[j], pressureUnit, maxUtilization);
                    table.setOperatingPoint(i, j, point);
                } catch (Exception e) {
                    logger.debug("Error at Pin={}, Pout={}: {}", inletPressures[i], outletPressures[j], e.getMessage());
                }
            }
        }
    }

    /**
     * Generates capacity table using parallel evaluation with thread pool.
     *
     * <p>
     * This method creates a cloned FlowRateOptimizer for each thread to ensure thread safety. Each evaluation is
     * submitted to a thread pool, and results are collected into the table.
     * </p>
     *
     * @param table the table to populate
     * @param inletPressures array of inlet pressures
     * @param outletPressures array of outlet pressures
     * @param pressureUnit the pressure unit
     * @param maxUtilization maximum allowed equipment utilization
     * @param totalEvals total number of evaluations for progress
     */
    private void generateCapacityTableParallel(ProcessCapacityTable table, double[] inletPressures, double[] outletPressures, String pressureUnit, double maxUtilization, int totalEvals) {
        // Thread-safe progress counter
        AtomicInteger evalCount = new AtomicInteger(0);
        // Store results in thread-safe map (key: "i,j" -> value: ProcessOperatingPoint)
        ConcurrentHashMap<String, ProcessOperatingPoint> results = new ConcurrentHashMap<String, ProcessOperatingPoint>();
        // Create thread pool
        ExecutorService executor = Executors.newFixedThreadPool(parallelThreads);
        List<Future<?>> futures = new ArrayList<Future<?>>();
        try {
            // Submit evaluation tasks
            for (int i = 0; i < inletPressures.length; i++) {
                for (int j = 0; j < outletPressures.length; j++) {
                    final int rowIdx = i;
                    final int colIdx = j;
                    final double inletP = inletPressures[i];
                    final double outletP = outletPressures[j];
                    Callable<Void> task = new Callable<Void>() {

                        @Override
                        public Void call() {
                            throw new UnsupportedOperationException("STUB: not implemented");
                        }
                    };
                    futures.add(executor.submit(task));
                }
            }
            // Wait for all tasks to complete
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (Exception e) {
                    logger.debug("Error waiting for parallel task: {}", e.getMessage());
                }
            }
        } finally {
            // Shutdown executor
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        // Populate table from results
        for (int i = 0; i < inletPressures.length; i++) {
            for (int j = 0; j < outletPressures.length; j++) {
                ProcessOperatingPoint point = results.get(i + "," + j);
                table.setOperatingPoint(i, j, point);
            }
        }
    }

    /**
     * Creates a thread-safe clone of this optimizer for parallel evaluation.
     *
     * <p>
     * This method clones the underlying ProcessSystem to ensure each thread has its own independent copy. The clone
     * maintains all configuration settings but operates on a separate process instance.
     * </p>
     *
     * @return a cloned FlowRateOptimizer for thread-safe use
     */
    private FlowRateOptimizer createThreadSafeClone() {
        // Clone the process system for thread safety
        ProcessSystem clonedProcess = processSystem.copy();
        // Create new optimizer with cloned process
        FlowRateOptimizer clone = new FlowRateOptimizer(clonedProcess, inletStreamName, outletStreamName);
        // Copy configuration settings
        clone.maxIterations = this.maxIterations;
        clone.tolerance = this.tolerance;
        clone.minFlowRate = this.minFlowRate;
        clone.maxFlowRate = this.maxFlowRate;
        clone.initialFlowGuess = this.initialFlowGuess;
        clone.maxVelocity = this.maxVelocity;
        clone.checkCapacityConstraints = this.checkCapacityConstraints;
        clone.minSurgeMargin = this.minSurgeMargin;
        clone.solveSpeed = this.solveSpeed;
        clone.maxPowerLimit = this.maxPowerLimit;
        clone.maxSpeedLimit = this.maxSpeedLimit;
        clone.minSpeedLimit = this.minSpeedLimit;
        clone.autoGenerateCompressorChart = this.autoGenerateCompressorChart;
        clone.numberOfChartSpeeds = this.numberOfChartSpeeds;
        clone.speedMarginAboveDesign = this.speedMarginAboveDesign;
        clone.autoConfigureProcessCompressors = this.autoConfigureProcessCompressors;
        clone.maxTotalPowerLimit = this.maxTotalPowerLimit;
        clone.maxEquipmentUtilization = this.maxEquipmentUtilization;
        // Disable parallel in clone to avoid nested parallelism
        clone.enableParallelEvaluation = false;
        // Don't copy progress callback - each thread reports independently
        clone.enableProgressLogging = false;
        return clone;
    }

    public ProcessOperatingPoint[] generateCapacityCurve(double inletPressure, double[] outletPressures, String pressureUnit, double maxUtilization, String flowRateUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates ProcessSystem outlet pressure.
     *
     * @param flowRate the flow rate value
     * @param flowRateUnit the unit of the flow rate
     * @param inletPressure the inlet pressure value
     * @param pressureUnit the unit of the pressure
     * @return the outlet pressure in the specified pressure unit
     */
    private double evaluateProcessSystem(double flowRate, String flowRateUnit, double inletPressure, String pressureUnit) {
        // Set inlet conditions directly on the stream's thermo system
        inletStream.getThermoSystem().setTotalFlowRate(flowRate, flowRateUnit);
        inletStream.getThermoSystem().setPressure(inletPressure, pressureUnit);
        // Run TPflash to equilibrate
        ThermodynamicOperations ops = new ThermodynamicOperations(inletStream.getThermoSystem());
        ops.TPflash();
        // Run the process system
        processSystem.run();
        // Get outlet pressure from the outlet equipment (which could be pipeline or stream)
        if (outletEquipment instanceof TwoPortInterface) {
            return ((TwoPortInterface) outletEquipment).getOutletStream().getPressure(pressureUnit);
        }
        return outletStream.getPressure(pressureUnit);
    }

    /**
     * Evaluates ProcessModel outlet pressure.
     *
     * @param flowRate the flow rate value
     * @param flowRateUnit the unit of the flow rate
     * @param inletPressure the inlet pressure value
     * @param pressureUnit the unit of the pressure
     * @return the outlet pressure in the specified pressure unit
     */
    private double evaluateProcessModel(double flowRate, String flowRateUnit, double inletPressure, String pressureUnit) {
        // Set inlet conditions directly on the stream's thermo system
        inletStream.getThermoSystem().setTotalFlowRate(flowRate, flowRateUnit);
        inletStream.getThermoSystem().setPressure(inletPressure, pressureUnit);
        // Run TPflash to equilibrate
        ThermodynamicOperations ops = new ThermodynamicOperations(inletStream.getThermoSystem());
        ops.TPflash();
        // Run the process model (handles multi-system convergence)
        processModel.run();
        // Get outlet pressure from the outlet equipment (which could be pipeline or stream)
        if (outletEquipment instanceof TwoPortInterface) {
            return ((TwoPortInterface) outletEquipment).getOutletStream().getPressure(pressureUnit);
        }
        return outletStream.getPressure(pressureUnit);
    }

    /**
     * Checks capacity constraints on all equipment.
     *
     * @return list of constraint violations
     */
    private List<ConstraintViolation> checkConstraints() {
        List<ConstraintViolation> violations = new ArrayList<ConstraintViolation>();
        if (!checkCapacityConstraints) {
            return violations;
        }
        // Check capacity constraints on equipment
        List<ProcessEquipmentInterface> equipment = getEquipmentList();
        for (ProcessEquipmentInterface equip : equipment) {
            if (equip instanceof CapacityConstrainedEquipment) {
                try {
                    CapacityConstrainedEquipment constrained = (CapacityConstrainedEquipment) equip;
                    Map<String, CapacityConstraint> constraints = constrained.getCapacityConstraints();
                    if (constraints != null) {
                        for (Map.Entry<String, CapacityConstraint> entry : constraints.entrySet()) {
                            CapacityConstraint c = entry.getValue();
                            if (c.isViolated()) {
                                boolean isHard = c.getType() == CapacityConstraint.ConstraintType.HARD || c.getSeverity() == CapacityConstraint.ConstraintSeverity.CRITICAL || c.getSeverity() == CapacityConstraint.ConstraintSeverity.HARD;
                                violations.add(new ConstraintViolation(c.getName(), equip.getName(), c.getCurrentValue(), c.getDesignValue(), c.getUnit(), isHard));
                            }
                        }
                    }
                } catch (Exception e) {
                    logger.debug("Could not check constraints for {}: {}", equip.getName(), e.getMessage());
                }
            }
        }
        return violations;
    }

    /**
     * Gets list of all equipment to check for constraints.
     *
     * @return list of all process equipment in the current mode
     */
    private List<ProcessEquipmentInterface> getEquipmentList() {
        List<ProcessEquipmentInterface> equipment = new ArrayList<ProcessEquipmentInterface>();
        switch(mode) {
            case PROCESS_SYSTEM:
                equipment.addAll(processSystem.getUnitOperations());
                break;
            case PROCESS_MODEL:
                for (ProcessSystem ps : processModel.getAllProcesses()) {
                    equipment.addAll(ps.getUnitOperations());
                }
                break;
        }
        return equipment;
    }

    // ============ Getters and Setters ============
    public int getMaxIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinFlowRate(double minFlowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxFlowRate(double maxFlowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInitialFlowGuess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialFlowGuess(double initialFlowGuess) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxVelocity(double maxVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCheckCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCheckCapacityConstraints(boolean checkCapacityConstraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Mode getMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinSurgeMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinSurgeMargin(double minSurgeMargin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSolveSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolveSpeed(boolean solveSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxPowerLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxPowerLimit(double maxPowerLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxSpeedLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxSpeedLimit(double maxSpeedLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinSpeedLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinSpeedLimit(double minSpeedLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAutoGenerateCompressorChart() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAutoGenerateCompressorChart(boolean autoGenerateCompressorChart) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfChartSpeeds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfChartSpeeds(int numberOfChartSpeeds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpeedMarginAboveDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSpeedMarginAboveDesign(double speedMarginAboveDesign) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAutoConfigureProcessCompressors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAutoConfigureProcessCompressors(boolean autoConfigureProcessCompressors) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTotalPowerLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTotalPowerLimit(double maxTotalPowerLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxEquipmentUtilizationLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxEquipmentUtilizationLimit(double maxEquipmentUtilization) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProgressCallback(ProgressCallback callback) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProgressCallback getProgressCallback() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnableProgressLogging(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnableParallelEvaluation(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isParallelEvaluationEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setParallelThreads(int threads) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getParallelThreads() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reports progress to callback and/or logger.
     *
     * @param current current step
     * @param total total steps
     * @param message progress message
     */
    private void reportProgress(int current, int total, String message) {
        if (progressCallback != null) {
            progressCallback.onProgress(current, total, message);
        }
        if (enableProgressLogging) {
            logger.info("Progress {}/{}: {}", current, total, message);
        }
    }

    // ============ Professional Lift Curve Generation ============
    /**
     * Configuration class for professional lift curve generation.
     *
     * <p>
     * This builder class encapsulates best practices for generating lift curves suitable for integration with reservoir
     * simulators like Eclipse E300. It provides sensible defaults while allowing customization of all parameters.
     * </p>
     *
     * <p>
     * <strong>Example Usage</strong>
     * </p>
     *
     * <pre>
     * LiftCurveConfiguration config = new LiftCurveConfiguration().withInletPressureRange(50.0, 90.0, 5) // 50-90 bara, 5
     *     // points
     *     .withOutletPressureRange(130.0, 160.0, 4) // 130-160 bara, 4 points
     *     .withSurgeMargin(0.15) // 15% surge margin
     *     .withMaxPowerLimit(5000.0) // 5 MW limit
     *     .withMaxUtilization(0.95) // 95% max utilization
     *     .withProgressLogging(true);
     *
     * LiftCurveResult result = optimizer.generateProfessionalLiftCurves(config);
     * System.out.println(result.getCapacityTable().toEclipseFormat());
     * </pre>
     *
     * @author ESOL
     * @version 1.0
     */
    public static class LiftCurveConfiguration implements Serializable {

        private static final long serialVersionUID = 1L;

        // Pressure ranges
        private double minInletPressure = 50.0;

        private double maxInletPressure = 100.0;

        private int numInletPressurePoints = 5;

        private double minOutletPressure = 120.0;

        private double maxOutletPressure = 180.0;

        private int numOutletPressurePoints = 5;

        private String pressureUnit = "bara";

        // Flow rate configuration
        private double minFlowRate = 10000.0;

        private double maxFlowRate = 200000.0;

        private int numFlowRatePoints = 10;

        private String flowRateUnit = "kg/hr";

        // Compressor constraints
        // 15% default
        private double surgeMargin = 0.15;

        private double maxPowerLimit = Double.MAX_VALUE;

        private double maxTotalPowerLimit = Double.MAX_VALUE;

        private double maxSpeedLimit = Double.MAX_VALUE;

        private double minSpeedLimit = 0.0;

        // Equipment constraints
        // 95% default for safety margin
        private double maxUtilization = 0.95;

        // Progress and logging
        private boolean enableProgressLogging = false;

        private transient ProgressCallback progressCallback;

        // Output options
        private boolean generateCapacityTable = true;

        private boolean generateLiftCurveTable = true;

        private boolean generatePerformanceTable = true;

        /**
         * Default constructor with sensible defaults for offshore gas compression.
         */
        public LiftCurveConfiguration() {
        }

        public LiftCurveConfiguration withInletPressureRange(double minPressure, double maxPressure, int numPoints) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withOutletPressureRange(double minPressure, double maxPressure, int numPoints) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withFlowRateRange(double minFlow, double maxFlow, int numPoints) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withPressureUnit(String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withFlowRateUnit(String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withSurgeMargin(double margin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withMaxPowerLimit(double powerKw) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withMaxTotalPowerLimit(double powerKw) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withSpeedLimits(double minSpeed, double maxSpeed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withMaxUtilization(double utilization) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withProgressLogging(boolean enabled) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withProgressCallback(ProgressCallback callback) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LiftCurveConfiguration withTables(boolean capacity, boolean liftCurve, boolean performance) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getInletPressures() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getOutletPressures() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getFlowRates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private double[] generateLinearArray(double min, double max, int points) {
            if (points <= 1) {
                return new double[] { min };
            }
            double[] arr = new double[points];
            double step = (max - min) / (points - 1);
            for (int i = 0; i < points; i++) {
                arr[i] = min + i * step;
            }
            return arr;
        }

        // Getters
        public String getPressureUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSurgeMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxPowerLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxTotalPowerLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxSpeedLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMinSpeedLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isEnableProgressLogging() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProgressCallback getProgressCallback() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isGenerateCapacityTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isGenerateLiftCurveTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isGeneratePerformanceTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result container for professional lift curve generation.
     *
     * <p>
     * Contains all generated tables and summary information from a lift curve generation run.
     * </p>
     *
     * @author ESOL
     * @version 1.0
     */
    public static class LiftCurveResult implements Serializable {

        private static final long serialVersionUID = 1L;

        private ProcessCapacityTable capacityTable;

        private ProcessLiftCurveTable liftCurveTable;

        private ProcessPerformanceTable performanceTable;

        private long generationTimeMs;

        private int totalEvaluations;

        private int feasiblePoints;

        private List<String> warnings = new ArrayList<String>();

        /**
         * Default constructor.
         */
        public LiftCurveResult() {
        }

        public ProcessCapacityTable getCapacityTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCapacityTable(ProcessCapacityTable capacityTable) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessLiftCurveTable getLiftCurveTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setLiftCurveTable(ProcessLiftCurveTable liftCurveTable) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessPerformanceTable getPerformanceTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPerformanceTable(ProcessPerformanceTable performanceTable) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public long getGenerationTimeMs() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setGenerationTimeMs(long generationTimeMs) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getTotalEvaluations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTotalEvaluations(int totalEvaluations) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getFeasiblePoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFeasiblePoints(int feasiblePoints) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getWarnings() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void addWarning(String warning) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFeasibilityPercentage() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getSummary() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public LiftCurveResult generateProfessionalLiftCurves(LiftCurveConfiguration config) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LiftCurveResult generateProfessionalLiftCurves(double minInletPressure, double maxInletPressure, double minOutletPressure, double maxOutletPressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ Inner Classes ============
    /**
     * Simple data class representing compressor operating state within a ProcessSystem.
     *
     * <p>
     * This is a simplified compressor operating point used for tracking compressor performance within process system
     * optimization. It stores the essential operating parameters.
     * </p>
     *
     * @author ESOL
     * @version 1.0
     */
    public static class CompressorOperatingPoint implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1001L;

        private double flowRate;

        private String flowRateUnit = "m3/hr";

        private double inletPressure;

        private double outletPressure;

        private String pressureUnit = "bara";

        private double speed;

        private double power;

        private double polytropicHead;

        private double polytropicEfficiency;

        private double surgeMargin;

        private boolean inSurge;

        private boolean atStoneWall;

        private boolean feasible;

        /**
         * Default constructor.
         */
        public CompressorOperatingPoint() {
        }

        public double getFlowRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRate(double flowRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRateUnit(String flowRateUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInletPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setInletPressure(double inletPressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutletPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setOutletPressure(double outletPressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPressureUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPressureUnit(String pressureUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSpeed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setSpeed(double speed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPower() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPower(double power) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPolytropicHead() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPolytropicHead(double polytropicHead) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPolytropicEfficiency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPolytropicEfficiency(double polytropicEfficiency) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSurgeMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setSurgeMargin(double surgeMargin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isInSurge() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setInSurge(boolean inSurge) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isAtStoneWall() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setAtStoneWall(boolean atStoneWall) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFeasible(boolean feasible) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPressureRatio() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // ============ Process-Level Inner Classes ============
    /**
     * Contains equipment utilization data for reporting.
     *
     * @author ESOL
     * @version 1.0
     */
    public static class EquipmentUtilizationData implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1003L;

        private String name;

        private String equipmentType;

        private double utilization = Double.NaN;

        private double capacity = Double.NaN;

        private double duty = Double.NaN;

        private double power = Double.NaN;

        private double speed = Double.NaN;

        private double surgeMargin = Double.NaN;

        private double stonewallMargin = Double.NaN;

        /**
         * Default constructor.
         */
        public EquipmentUtilizationData() {
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setName(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getEquipmentType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEquipmentType(String equipmentType) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setUtilization(double utilization) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapacity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCapacity(double capacity) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDuty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setDuty(double duty) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPower() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPower(double power) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSpeed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setSpeed(double speed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSurgeMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setSurgeMargin(double surgeMargin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getStonewallMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setStonewallMargin(double stonewallMargin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Represents a complete process operating point with all equipment data.
     *
     * <p>
     * This class encapsulates the complete operating state of a process system at a specific flow rate and inlet
     * pressure. It includes:
     * <ul>
     * <li>Overall process conditions (flow, pressures)</li>
     * <li>Total compressor power consumption</li>
     * <li>Individual compressor operating points</li>
     * <li>Equipment utilization data</li>
     * <li>Constraint status</li>
     * </ul>
     *
     * @author ESOL
     * @version 1.0
     */
    public static class ProcessOperatingPoint implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1004L;

        private double flowRate;

        private String flowRateUnit = "kg/hr";

        private double inletPressure;

        private double outletPressure;

        private String pressureUnit = "bara";

        // Total compressor power in kW
        private double totalPower;

        private double maxUtilization;

        private boolean feasible;

        private Map<String, CompressorOperatingPoint> compressorPoints = new HashMap<String, CompressorOperatingPoint>();

        private Map<String, EquipmentUtilizationData> equipmentData = new HashMap<String, EquipmentUtilizationData>();

        private List<ConstraintViolation> constraintViolations = new ArrayList<ConstraintViolation>();

        /**
         * Default constructor.
         */
        public ProcessOperatingPoint() {
        }

        public void addCompressorOperatingPoint(String compressorName, CompressorOperatingPoint point) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public CompressorOperatingPoint getCompressorOperatingPoint(String compressorName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCompressorPower(String compressorName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getCompressorNames() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, CompressorOperatingPoint> getCompressorOperatingPoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFlowRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRate(double flowRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRateUnit(String flowRateUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInletPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setInletPressure(double inletPressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutletPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setOutletPressure(double outletPressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPressureUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPressureUnit(String pressureUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalPower() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTotalPower(double totalPower) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setMaxUtilization(double maxUtilization) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFeasible(boolean feasible) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, EquipmentUtilizationData> getEquipmentData() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEquipmentData(Map<String, EquipmentUtilizationData> equipmentData) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ConstraintViolation> getConstraintViolations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setConstraintViolations(List<ConstraintViolation> constraintViolations) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPressureRatio() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toDetailedString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Performance table for a process system at different flow rates.
     *
     * <p>
     * Stores operating points for a range of flow rates at a fixed inlet pressure, providing methods to access and format
     * process performance data.
     * </p>
     *
     * @author ESOL
     * @version 1.0
     */
    public static class ProcessPerformanceTable implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1005L;

        private String tableName;

        private double[] flowRates;

        private List<String> compressorNames;

        private String flowRateUnit = "kg/hr";

        private String pressureUnit = "bara";

        private double inletPressure;

        private ProcessOperatingPoint[] operatingPoints;

        /**
         * Creates a new process performance table.
         *
         * @param tableName name of the table
         * @param flowRates array of flow rates
         * @param compressorNames list of compressor names in the process
         */
        public ProcessPerformanceTable(String tableName, double[] flowRates, List<String> compressorNames) {
            this.tableName = tableName;
            this.flowRates = flowRates.clone();
            this.compressorNames = new ArrayList<String>(compressorNames);
            this.operatingPoints = new ProcessOperatingPoint[flowRates.length];
        }

        public void setOperatingPoint(int index, ProcessOperatingPoint point) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOperatingPoint getOperatingPoint(int index) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalPower(int index) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutletPressure(int index) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOperatingPoint findMinimumPowerPoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toFormattedString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        // Getters and setters
        public String getTableName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTableName(String tableName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getFlowRates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRateUnit(String flowRateUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPressureUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPressureUnit(String pressureUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInletPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setInletPressure(double inletPressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Process lift curve table for reservoir simulator integration.
     *
     * <p>
     * Stores operating points for a grid of flow rates and inlet pressures, providing methods to access pressure, power,
     * and utilization data. Output can be formatted for Eclipse VFP tables.
     * </p>
     *
     * @author ESOL
     * @version 1.0
     */
    public static class ProcessLiftCurveTable implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1006L;

        private String tableName;

        private double[] flowRates;

        private double[] inletPressures;

        private List<String> compressorNames;

        private String flowRateUnit = "kg/hr";

        private String pressureUnit = "bara";

        private ProcessOperatingPoint[][] operatingPoints;

        /**
         * Creates a new process lift curve table.
         *
         * @param tableName name of the table
         * @param flowRates array of flow rates
         * @param inletPressures array of inlet pressures
         * @param compressorNames list of compressor names
         */
        public ProcessLiftCurveTable(String tableName, double[] flowRates, double[] inletPressures, List<String> compressorNames) {
            this.tableName = tableName;
            this.flowRates = flowRates.clone();
            this.inletPressures = inletPressures.clone();
            this.compressorNames = new ArrayList<String>(compressorNames);
            this.operatingPoints = new ProcessOperatingPoint[flowRates.length][inletPressures.length];
        }

        public void setOperatingPoint(int flowIndex, int pressureIndex, ProcessOperatingPoint point) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOperatingPoint getOperatingPoint(int flowIndex, int pressureIndex) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][] getOutletPressureValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][] getTotalPowerValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][] getMaxUtilizationValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOperatingPoint findMinimumPowerPoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toFormattedString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toEclipseFormat() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        // Getters and setters
        public String getTableName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTableName(String tableName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getFlowRates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getInletPressures() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getCompressorNames() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRateUnit(String flowRateUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPressureUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPressureUnit(String pressureUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Represents a 2D capacity table showing maximum flow rates at different pressure boundary conditions.
     *
     * <p>
     * This table maps inlet/outlet pressure combinations to maximum achievable flow rates while respecting equipment
     * constraints. It is the inverse of the lift curve representation - instead of "flow vs outlet pressure at fixed
     * inlet pressure", it shows "max flow for each pressure combination".
     * </p>
     *
     * <p>
     * This format is particularly useful for reservoir simulators where pressures are known from deliverability curves
     * and the question is "what flow rate can the production system handle?"
     * </p>
     *
     * <p>
     * <strong>Table Structure</strong>
     * </p>
     *
     * <pre>
     *               Pout=130   Pout=140   Pout=150   Pout=160
     * Pin=60         12000      10500       8000       5000
     * Pin=70         15000      13000      11000       8500
     * Pin=80         18000      16000      14000      12000
     * Pin=90         20000      18500      17000      15500
     * </pre>
     *
     * @author EquinorASA
     * @version 1.0
     */
    public static class ProcessCapacityTable implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1006L;

        private String tableName;

        private double[] inletPressures;

        private double[] outletPressures;

        private List<String> compressorNames;

        private ProcessOperatingPoint[][] operatingPoints;

        private String pressureUnit = "bara";

        private String flowRateUnit = "kg/hr";

        private double maxUtilization = 1.0;

        /**
         * Constructs a capacity table.
         *
         * @param tableName the table name
         * @param inletPressures array of inlet pressures (rows)
         * @param outletPressures array of outlet pressures (columns)
         * @param compressorNames list of compressor names in the process
         */
        public ProcessCapacityTable(String tableName, double[] inletPressures, double[] outletPressures, List<String> compressorNames) {
            this.tableName = tableName;
            this.inletPressures = inletPressures.clone();
            this.outletPressures = outletPressures.clone();
            this.compressorNames = new ArrayList<String>(compressorNames);
            this.operatingPoints = new ProcessOperatingPoint[inletPressures.length][outletPressures.length];
        }

        public void setOperatingPoint(int inletIndex, int outletIndex, ProcessOperatingPoint point) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOperatingPoint getOperatingPoint(int inletIndex, int outletIndex) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][] getFlowRateValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][] getTotalPowerValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][] getMaxUtilizationValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOperatingPoint findMaxFlowRatePoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessOperatingPoint findMinimumPowerPoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int countFeasiblePoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toFormattedString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toEclipseFormat() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toCsv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        // Getters and setters
        public String getTableName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTableName(String tableName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getInletPressures() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getOutletPressures() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getCompressorNames() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPressureUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPressureUnit(String pressureUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRateUnit(String flowRateUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setMaxUtilization(double maxUtilization) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
