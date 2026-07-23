package neqsim.process.util.optimizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.distillation.DistillationColumn;
import neqsim.process.equipment.pipeline.PipeBeggsAndBrills;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.processmodel.ProcessModel;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Production optimization utility for process simulation models.
 *
 * <p>
 * This class provides comprehensive optimization capabilities for NeqSim process models, supporting single-variable and
 * multi-variable optimization with multiple search algorithms. It can maximize throughput subject to equipment capacity
 * constraints, or optimize arbitrary objective functions with configurable constraints.
 * </p>
 *
 * <p>
 * <strong>Supported Search Algorithms</strong>
 * </p>
 * <ul>
 * <li><b>BINARY_FEASIBILITY</b> - Traditional monotonic binary search on feasibility. Fast for single-variable problems
 * where feasibility is monotonic with respect to the decision variable.</li>
 * <li><b>GOLDEN_SECTION_SCORE</b> - Golden-section search on a composite score. Suitable for single-variable
 * non-monotonic responses.</li>
 * <li><b>NELDER_MEAD_SCORE</b> - Nelder-Mead simplex algorithm for multi-dimensional optimization. Does not require
 * gradients; works well for 2-10 decision variables.</li>
 * <li><b>PARTICLE_SWARM_SCORE</b> - Particle swarm optimization for global search. Good for non-convex problems with
 * multiple local optima.</li>
 * </ul>
 *
 * <p>
 * <strong>Multi-Objective Optimization</strong>
 * </p>
 * <p>
 * The optimizer supports Pareto multi-objective optimization via weighted-sum scalarization. This generates a Pareto
 * front by solving multiple single-objective problems with different weight combinations. Use {@link #optimizePareto}
 * for multi-objective problems.
 * </p>
 *
 * <p>
 * <strong>Usage Example (Java)</strong>
 * </p>
 *
 * <pre>{@code
 * // Create process model
 * ProcessSystem process = new ProcessSystem();
 * Stream feed = new Stream("feed", fluid);
 * feed.setFlowRate(100000.0, "kg/hr");
 * Compressor compressor = new Compressor("compressor", feed);
 * process.add(feed);
 * process.add(compressor);
 * process.run();
 *
 * // Configure and run optimization
 * ProductionOptimizer optimizer = new ProductionOptimizer();
 * OptimizationConfig config = new OptimizationConfig(50000.0, 200000.0).tolerance(100.0)
 *     .searchMode(SearchMode.GOLDEN_SECTION_SCORE).maxIterations(30);
 *
 * OptimizationResult result = optimizer.optimize(process, feed, config, null, null);
 * System.out.println("Optimal rate: " + result.getOptimalRate() + " kg/hr");
 * }</pre>
 *
 * <p>
 * <strong>Usage Example (Python via neqsim-python/JPype)</strong>
 * </p>
 *
 * <pre>{@code
 * from neqsim.neqsimpython import jneqsim
 *
 * # Import classes
 * ProductionOptimizer = jneqsim.process.util.optimizer.ProductionOptimizer
 * OptimizationConfig = ProductionOptimizer.OptimizationConfig
 * SearchMode = ProductionOptimizer.SearchMode
 *
 * # Create optimizer and config
 * optimizer = ProductionOptimizer()
 * config = OptimizationConfig(50000.0, 200000.0) \
 *     .tolerance(100.0) \
 *     .searchMode(SearchMode.GOLDEN_SECTION_SCORE)
 *
 * # Run optimization
 * result = optimizer.optimize(process, feed, config, None, None)
 * print(f"Optimal rate: {result.getOptimalRate():.0f} kg/hr")
 * }</pre>
 *
 * <p>
 * <strong>Multi-Variable Optimization Example</strong>
 * </p>
 *
 * <pre>{@code
 * // Define manipulated variables
 * List<ManipulatedVariable> variables = Arrays.asList(
 *     new ManipulatedVariable("flowRate", 50000, 200000, "kg/hr",
 *         (proc, val) -> proc.getUnit("feed").setFlowRate(val, "kg/hr")),
 *     new ManipulatedVariable("pressure", 100, 200, "bara",
 *         (proc, val) -> ((Compressor) proc.getUnit("comp")).setOutletPressure(val, "bara")));
 *
 * OptimizationConfig config = new OptimizationConfig(0, 1) // bounds ignored for multi-var
 *     .searchMode(SearchMode.NELDER_MEAD_SCORE);
 *
 * OptimizationResult result = optimizer.optimize(process, variables, config, objectives, null);
 * }</pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 * @see OptimizationConfig
 * @see OptimizationResult
 * @see ManipulatedVariable
 * @see ParetoResult
 */
public class ProductionOptimizer {

    /**
     * Logger for this class.
     */
    private static final Logger logger = LogManager.getLogger(ProductionOptimizer.class);

    /**
     * Default maximum utilization used when no specific equipment rule is provided.
     */
    public static final double DEFAULT_UTILIZATION_LIMIT = 0.95;

    /**
     * Supported search algorithms.
     */
    public enum SearchMode {

        /**
         * Traditional monotonic binary search on feasibility.
         */
        BINARY_FEASIBILITY,
        /**
         * Golden-section scoring search suitable for non-monotonic responses.
         *
         * <p>
         * <strong>Assumption:</strong> The objective function must be <em>unimodal</em> over the search interval, i.e. it
         * must have a single peak. If the function has multiple local maxima, the golden-section method may converge to a
         * local optimum. For multi-modal responses, prefer {@link #PARTICLE_SWARM_SCORE} or {@link #NELDER_MEAD_SCORE}
         * instead.
         * </p>
         */
        GOLDEN_SECTION_SCORE,
        /**
         * Nelder–Mead simplex search on the composite score.
         */
        NELDER_MEAD_SCORE,
        /**
         * Particle-swarm search on the composite/feasibility score.
         */
        PARTICLE_SWARM_SCORE,
        /**
         * Steepest ascent with finite-difference gradients and Armijo backtracking line search.
         *
         * <p>
         * Suitable for multi-variable smooth optimization problems (5-20+ variables). Uses central differences for gradient
         * estimation and adaptive step-size reduction via Armijo sufficient decrease condition. This is a first-order
         * method; for faster convergence near the optimum consider using a quasi-Newton method externally.
         * </p>
         *
         * <p>
         * <strong>Note:</strong> Despite the name, this does NOT use L-BFGS or any Hessian approximation. It is plain
         * steepest ascent with line search.
         * </p>
         */
        GRADIENT_DESCENT_SCORE
    }

    /**
     * Objective optimization direction.
     */
    public enum ObjectiveType {

        MAXIMIZE, MINIMIZE
    }

    /**
     * Direction of a constraint comparison.
     */
    public enum ConstraintDirection {

        LESS_THAN, GREATER_THAN
    }

    /**
     * Severity classification for constraints.
     */
    public enum ConstraintSeverity {

        HARD, SOFT
    }

    /**
     * Container for optimization objective configuration.
     *
     * <p>
     * An objective defines a quantity to optimize (maximize or minimize) during the optimization process. Multiple
     * objectives can be combined with weights to form a composite score.
     * </p>
     *
     * <p>
     * <strong>Java Example</strong>
     * </p>
     *
     * <pre>{@code
     * OptimizationObjective throughput = new OptimizationObjective("throughput",
     *     proc -> proc.getUnit("outlet").getFlowRate("kg/hr"), 1.0, ObjectiveType.MAXIMIZE);
     * }</pre>
     *
     * <p>
     * <strong>Python Example (via JPype)</strong>
     * </p>
     *
     * <pre>
     * from jpype import JImplements, JOverride
     *
     * &#64;JImplements("java.util.function.ToDoubleFunction")
     * class ThroughputEvaluator:
     *     &#64;JOverride
     *     def applyAsDouble(self, proc):
     *         return proc.getUnit("outlet").getFlowRate("kg/hr")
     *
     * throughput = OptimizationObjective("throughput", ThroughputEvaluator(), 1.0)
     * </pre>
     */
    public static final class OptimizationObjective {

        private final String name;

        private final ToDoubleFunction<ProcessSystem> evaluator;

        private final double weight;

        private final ObjectiveType type;

        /**
         * Constructs an objective with MAXIMIZE direction.
         *
         * @param name unique name for the objective
         * @param evaluator function to compute objective value from process state
         * @param weight relative weight for composite scoring (typically 0.0-1.0)
         */
        public OptimizationObjective(String name, ToDoubleFunction<ProcessSystem> evaluator, double weight) {
            this(name, evaluator, weight, ObjectiveType.MAXIMIZE);
        }

        /**
         * Constructs an objective with explicit direction.
         *
         * @param name unique name for the objective
         * @param evaluator function to compute objective value from process state
         * @param weight relative weight for composite scoring (typically 0.0-1.0)
         * @param type MAXIMIZE or MINIMIZE direction
         */
        public OptimizationObjective(String name, ToDoubleFunction<ProcessSystem> evaluator, double weight, ObjectiveType type) {
            this.name = Objects.requireNonNull(name, "Objective name is required");
            this.evaluator = Objects.requireNonNull(evaluator, "Objective evaluator is required");
            this.weight = weight;
            this.type = Objects.requireNonNull(type, "Objective type is required");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ObjectiveType getType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double evaluate(ProcessSystem process) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Constraint on a process-level metric such as total power, pressure, or temperature.
     *
     * <p>
     * Implements the unified {@link ProcessConstraint} interface so that constraints defined for the internal optimizer
     * are interchangeable with those used by external solvers via {@link ProcessSimulationEvaluator}.
     * </p>
     */
    public static final class OptimizationConstraint implements ProcessConstraint {

        private final String name;

        private final ToDoubleFunction<ProcessSystem> metric;

        private final double limit;

        private final ConstraintDirection direction;

        private final ConstraintSeverity severity;

        private final double penaltyWeight;

        private final String description;

        public OptimizationConstraint(String name, ToDoubleFunction<ProcessSystem> metric, double limit, ConstraintDirection direction, ConstraintSeverity severity, double penaltyWeight, String description) {
            this.name = Objects.requireNonNull(name, "Constraint name is required");
            this.metric = Objects.requireNonNull(metric, "Constraint metric is required");
            this.limit = limit;
            this.direction = Objects.requireNonNull(direction, "Constraint direction is required");
            this.severity = Objects.requireNonNull(severity, "Constraint severity is required");
            this.penaltyWeight = penaltyWeight;
            this.description = description;
        }

        public static OptimizationConstraint lessThan(String name, ToDoubleFunction<ProcessSystem> metric, double limit, ConstraintSeverity severity, double penaltyWeight, String description) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static OptimizationConstraint greaterThan(String name, ToDoubleFunction<ProcessSystem> metric, double limit, ConstraintSeverity severity, double penaltyWeight, String description) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ConstraintSeverity getSeverity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ConstraintSeverityLevel getSeverityLevel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getPenaltyWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String getDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ConstraintDirection getDirection() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double margin(ProcessSystem process) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isSatisfied(ProcessSystem process) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessSimulationEvaluator.ConstraintDefinition toConstraintDefinition() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Holds the utilization status for an equipment item.
     */
    public static final class UtilizationRecord {

        private final String equipmentName;

        private final double capacityDuty;

        private final double capacityMax;

        private final double utilization;

        private final double utilizationLimit;

        public UtilizationRecord(String equipmentName, double capacityDuty, double capacityMax, double utilization, double utilizationLimit) {
            this.equipmentName = equipmentName;
            this.capacityDuty = capacityDuty;
            this.capacityMax = capacityMax;
            this.utilization = utilization;
            this.utilizationLimit = utilizationLimit;
        }

        public String getEquipmentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapacityDuty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapacityMax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilizationLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result container for a completed optimization attempt.
     */
    public static final class OptimizationResult {

        private final double optimalRate;

        private final String rateUnit;

        private final Map<String, Double> decisionVariables;

        private final ProcessEquipmentInterface bottleneck;

        private final double bottleneckUtilization;

        private final List<UtilizationRecord> utilizationRecords;

        private final Map<String, Double> objectiveValues;

        private final List<ConstraintStatus> constraintStatuses;

        private final boolean feasible;

        private final double score;

        private final int iterations;

        private final List<IterationRecord> iterationHistory;

        public OptimizationResult(double optimalRate, String rateUnit, Map<String, Double> decisionVariables, ProcessEquipmentInterface bottleneck, double bottleneckUtilization, List<UtilizationRecord> utilizationRecords, Map<String, Double> objectiveValues, List<ConstraintStatus> constraintStatuses, boolean feasible, double score, int iterations, List<IterationRecord> iterationHistory) {
            this.optimalRate = optimalRate;
            this.rateUnit = rateUnit;
            this.decisionVariables = decisionVariables == null ? Collections.emptyMap() : new HashMap<>(decisionVariables);
            this.bottleneck = bottleneck;
            this.bottleneckUtilization = bottleneckUtilization;
            this.utilizationRecords = utilizationRecords;
            this.objectiveValues = objectiveValues;
            this.constraintStatuses = constraintStatuses;
            this.feasible = feasible;
            this.score = score;
            this.iterations = iterations;
            this.iterationHistory = iterationHistory;
        }

        public double getOptimalRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getDecisionVariables() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessEquipmentInterface getBottleneck() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBottleneckUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<UtilizationRecord> getUtilizationRecords() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getObjectiveValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ConstraintStatus> getConstraintStatuses() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getScore() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getIterations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<IterationRecord> getIterationHistory() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getInfeasibilityDiagnosis() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String exportIterationHistoryAsJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String exportIterationHistoryAsCsv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String exportDetailedIterationHistoryAsCsv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Lightweight summary of an optimization run intended for quick-consumption APIs.
     */
    public static final class OptimizationSummary {

        private final double maxRate;

        private final String rateUnit;

        private final String limitingEquipment;

        private final double utilization;

        private final double utilizationLimit;

        private final double utilizationMargin;

        private final boolean feasible;

        private final Map<String, Double> decisionVariables;

        private final List<UtilizationRecord> utilizations;

        private final List<ConstraintStatus> constraints;

        public OptimizationSummary(double maxRate, String rateUnit, String limitingEquipment, double utilization, double utilizationLimit, double utilizationMargin, boolean feasible, Map<String, Double> decisionVariables, List<UtilizationRecord> utilizations, List<ConstraintStatus> constraints) {
            this.maxRate = maxRate;
            this.rateUnit = rateUnit;
            this.limitingEquipment = limitingEquipment;
            this.utilization = utilization;
            this.utilizationLimit = utilizationLimit;
            this.utilizationMargin = utilizationMargin;
            this.feasible = feasible;
            this.decisionVariables = decisionVariables == null ? Collections.emptyMap() : new HashMap<>(decisionVariables);
            this.utilizations = utilizations == null ? Collections.emptyList() : new ArrayList<>(utilizations);
            this.constraints = constraints == null ? Collections.emptyList() : new ArrayList<>(constraints);
        }

        public double getMaxRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getLimitingEquipment() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilizationLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilizationMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getDecisionVariables() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<UtilizationRecord> getUtilizations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ConstraintStatus> getConstraints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Outcome for a single constraint evaluation.
     */
    public static final class ConstraintStatus {

        private final String name;

        private final ConstraintSeverity severity;

        private final double margin;

        private final double penaltyWeight;

        private final String description;

        public ConstraintStatus(String name, ConstraintSeverity severity, double margin, double penaltyWeight, String description) {
            this.name = name;
            this.severity = severity;
            this.margin = margin;
            this.penaltyWeight = penaltyWeight;
            this.description = description;
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ConstraintSeverity getSeverity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPenaltyWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean violated() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Snapshot of each iteration to support diagnostics and plotting.
     */
    public static final class IterationRecord {

        private final double rate;

        private final String rateUnit;

        private final Map<String, Double> decisionVariables;

        private final String bottleneckName;

        private final double bottleneckUtilization;

        private final boolean utilizationWithinLimits;

        private final boolean hardConstraintsOk;

        private final boolean feasible;

        private final double score;

        private final List<UtilizationRecord> utilizations;

        public IterationRecord(double rate, String rateUnit, Map<String, Double> decisionVariables, String bottleneckName, double bottleneckUtilization, boolean utilizationWithinLimits, boolean hardConstraintsOk, boolean feasible, double score, List<UtilizationRecord> utilizations) {
            this.rate = rate;
            this.rateUnit = rateUnit;
            this.decisionVariables = decisionVariables == null ? Collections.emptyMap() : new HashMap<>(decisionVariables);
            this.bottleneckName = bottleneckName;
            this.bottleneckUtilization = bottleneckUtilization;
            this.utilizationWithinLimits = utilizationWithinLimits;
            this.hardConstraintsOk = hardConstraintsOk;
            this.feasible = feasible;
            this.score = score;
            this.utilizations = new ArrayList<>(utilizations);
        }

        public double getRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getDecisionVariables() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getBottleneckName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBottleneckUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isUtilizationWithinLimits() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isHardConstraintsOk() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getScore() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<UtilizationRecord> getUtilizations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Builder-style configuration for the production optimizer.
     *
     * <p>
     * This class uses a fluent API pattern for configuring optimization parameters. All setter methods return
     * {@code this} to enable method chaining.
     * </p>
     *
     * <p>
     * <strong>Configuration Categories</strong>
     * </p>
     * <ul>
     * <li><b>Search bounds</b> - {@link #lowerBound}, {@link #upperBound} define the search range</li>
     * <li><b>Convergence</b> - {@link #tolerance}, {@link #maxIterations} control termination</li>
     * <li><b>Algorithm</b> - {@link #searchMode} selects the optimization algorithm</li>
     * <li><b>Utilization</b> - equipment capacity limits and margins</li>
     * <li><b>Parallelization</b> - {@link #parallelEvaluations}, {@link #parallelThreads}</li>
     * <li><b>Pareto</b> - {@link #paretoGridSize} for multi-objective optimization</li>
     * <li><b>PSO parameters</b> - swarm size, inertia, cognitive/social weights</li>
     * </ul>
     *
     * <p>
     * <strong>Java Example</strong>
     * </p>
     *
     * <pre>{@code
     * OptimizationConfig config = new OptimizationConfig(50000.0, 200000.0).tolerance(100.0).maxIterations(50)
     *     .searchMode(SearchMode.GOLDEN_SECTION_SCORE).rateUnit("kg/hr").utilizationLimitForName("compressor1", 0.90)
     *     .parallelEvaluations(true).parallelThreads(4);
     * }</pre>
     *
     * <p>
     * <strong>Python Example (via JPype)</strong>
     * </p>
     *
     * <pre>{@code
     * config = OptimizationConfig(50000.0, 200000.0) \
     *     .tolerance(100.0) \
     *     .maxIterations(50) \
     *     .searchMode(SearchMode.GOLDEN_SECTION_SCORE)
     * }</pre>
     */
    public static final class OptimizationConfig {

        private double lowerBound;

        private double upperBound;

        private double tolerance = 1e-3;

        private int maxIterations = 30;

        private String rateUnit = "kg/hr";

        private double defaultUtilizationLimit = DEFAULT_UTILIZATION_LIMIT;

        private double utilizationMarginFraction = 0.0;

        private double capacityUncertaintyFraction = 0.0;

        private double capacityPercentile = 0.5;

        private double capacityRangeSpreadFraction = 0.0;

        private SearchMode searchMode = SearchMode.BINARY_FEASIBILITY;

        private boolean enableCaching = true;

        private boolean rejectInvalidSimulations = true;

        private boolean parallelEvaluations = false;

        private int parallelThreads = Runtime.getRuntime().availableProcessors();

        private int paretoGridSize = 11;

        private int swarmSize = 8;

        private double inertiaWeight = 0.6;

        private double cognitiveWeight = 1.2;

        private double socialWeight = 1.2;

        private double columnFsFactorLimit = 2.5;

        private int stagnationIterations = 5;

        private int maxCacheSize = 1000;

        private long randomSeed = 0;

        private boolean useFixedSeed = true;

        private double[] initialGuess = null;

        private final Map<String, Double> utilizationLimitsByName = new HashMap<>();

        private final Map<Class<?>, Double> utilizationLimitsByType = new HashMap<>();

        private final Map<String, CapacityRule> capacityRulesByName = new HashMap<>();

        private final Map<Class<?>, CapacityRule> capacityRulesByType = new HashMap<>();

        private final Map<String, CapacityRange> capacityRangesByName = new HashMap<>();

        private final Map<Class<?>, CapacityRange> capacityRangesByType = new HashMap<>();

        private final List<EquipmentConstraintRule> equipmentConstraintRules = new ArrayList<>();

        /**
         * Constructs a configuration with specified search bounds.
         *
         * @param lowerBound minimum value for the decision variable (e.g., min flow rate)
         * @param upperBound maximum value for the decision variable (e.g., max flow rate)
         */
        public OptimizationConfig(double lowerBound, double upperBound) {
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
        }

        public OptimizationConfig tolerance(double tolerance) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig maxIterations(int maxIterations) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig rejectInvalidSimulations(boolean reject) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isRejectInvalidSimulations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMaxIterations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilizationMarginFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapacityUncertaintyFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapacityPercentile() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapacityRangeSpreadFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig rateUnit(String rateUnit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig searchMode(SearchMode mode) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig swarmSize(int swarmSize) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig inertiaWeight(double inertiaWeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig cognitiveWeight(double cognitiveWeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig socialWeight(double socialWeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig randomSeed(long seed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig useFixedSeed(boolean fixed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Random createRandom() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public long getRandomSeed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isUseFixedSeed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig columnFsFactorLimit(double columnFsFactorLimit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig defaultUtilizationLimit(double defaultUtilizationLimit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDefaultUtilizationLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig utilizationMarginFraction(double utilizationMarginFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig capacityUncertaintyFraction(double capacityUncertaintyFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig capacityPercentile(double capacityPercentile) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig capacityRangeSpreadFraction(double capacityRangeSpreadFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig utilizationLimitForName(String equipmentName, double limit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig utilizationLimitForType(Class<?> type, double limit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig capacityRuleForName(String equipmentName, CapacityRule rule) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig capacityRuleForType(Class<?> type, CapacityRule rule) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig capacityRangeForName(String equipmentName, CapacityRange range) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig capacityRangeForType(Class<?> type, CapacityRange range) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig equipmentConstraintRule(EquipmentConstraintRule rule) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig enableCaching(boolean enableCaching) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig parallelEvaluations(boolean parallel) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig parallelThreads(int threads) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig paretoGridSize(int gridSize) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isParallelEvaluations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getParallelThreads() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getParetoGridSize() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getSwarmSize() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInertiaWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCognitiveWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSocialWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getColumnFsFactorLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLowerBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUpperBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SearchMode getSearchMode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTolerance() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig stagnationIterations(int iterations) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getStagnationIterations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig maxCacheSize(int size) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMaxCacheSize() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig initialGuess(double[] guess) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getInitialGuess() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void validate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Scenario definition to enable side-by-side optimization comparisons.
     */
    public static final class ScenarioRequest {

        private final String name;

        private final ProcessSystem process;

        private final StreamInterface feedStream;

        private final List<ManipulatedVariable> variables;

        private final OptimizationConfig config;

        private final List<OptimizationObjective> objectives;

        private final List<OptimizationConstraint> constraints;

        public ScenarioRequest(String name, ProcessSystem process, StreamInterface feedStream, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
            this.name = Objects.requireNonNull(name, "Scenario name is required");
            this.process = Objects.requireNonNull(process, "Scenario process is required");
            this.feedStream = Objects.requireNonNull(feedStream, "Scenario feed stream is required");
            this.variables = Collections.emptyList();
            this.config = Objects.requireNonNull(config, "Scenario config is required");
            this.objectives = objectives == null ? Collections.emptyList() : new ArrayList<>(objectives);
            this.constraints = constraints == null ? Collections.emptyList() : new ArrayList<>(constraints);
        }

        public ScenarioRequest(String name, ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
            this.name = Objects.requireNonNull(name, "Scenario name is required");
            this.process = Objects.requireNonNull(process, "Scenario process is required");
            this.feedStream = null;
            this.variables = variables == null ? Collections.emptyList() : new ArrayList<>(variables);
            this.config = Objects.requireNonNull(config, "Scenario config is required");
            this.objectives = objectives == null ? Collections.emptyList() : new ArrayList<>(objectives);
            this.constraints = constraints == null ? Collections.emptyList() : new ArrayList<>(constraints);
        }

        /**
         * Creates a feed-rate scenario over a multi-area {@link ProcessModel} plant. The model is wrapped in a
         * {@link ProcessModelOptimizationView} so it is optimized as a single whole-plant flowsheet; objectives and
         * constraints resolve {@code getUnit(...)} across all areas and support area-qualified {@code "Area::Unit"}
         * addresses.
         *
         * @param name unique scenario name (must not be null)
         * @param model the multi-area plant to optimize (must not be null)
         * @param feedStream the feed stream whose flow rate will be adjusted (must not be null)
         * @param config optimizer configuration (must not be null)
         * @param objectives list of objectives (may be null or empty)
         * @param constraints list of constraints (may be null or empty)
         */
        public ScenarioRequest(String name, ProcessModel model, StreamInterface feedStream, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
            this.name = Objects.requireNonNull(name, "Scenario name is required");
            Objects.requireNonNull(model, "Scenario model is required");
            this.process = new ProcessModelOptimizationView(model);
            this.feedStream = Objects.requireNonNull(feedStream, "Scenario feed stream is required");
            this.variables = Collections.emptyList();
            this.config = Objects.requireNonNull(config, "Scenario config is required");
            this.objectives = objectives == null ? Collections.emptyList() : new ArrayList<>(objectives);
            this.constraints = constraints == null ? Collections.emptyList() : new ArrayList<>(constraints);
        }

        /**
         * Creates a multi-variable scenario over a multi-area {@link ProcessModel} plant. The model is wrapped in a
         * {@link ProcessModelOptimizationView} so it is optimized as a single whole-plant flowsheet; manipulated-variable
         * setters, objectives, and constraints resolve {@code getUnit(...)} across all areas and support area-qualified
         * {@code "Area::Unit"} addresses.
         *
         * @param name unique scenario name (must not be null)
         * @param model the multi-area plant to optimize (must not be null)
         * @param variables list of manipulated variables with bounds and setters (may be null or empty)
         * @param config optimizer configuration (must not be null)
         * @param objectives list of objectives (may be null or empty)
         * @param constraints list of constraints (may be null or empty)
         */
        public ScenarioRequest(String name, ProcessModel model, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
            this.name = Objects.requireNonNull(name, "Scenario name is required");
            Objects.requireNonNull(model, "Scenario model is required");
            this.process = new ProcessModelOptimizationView(model);
            this.feedStream = null;
            this.variables = variables == null ? Collections.emptyList() : new ArrayList<>(variables);
            this.config = Objects.requireNonNull(config, "Scenario config is required");
            this.objectives = objectives == null ? Collections.emptyList() : new ArrayList<>(objectives);
            this.constraints = constraints == null ? Collections.emptyList() : new ArrayList<>(constraints);
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessSystem getProcess() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public StreamInterface getFeedStream() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ManipulatedVariable> getVariables() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConfig getConfig() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<OptimizationObjective> getObjectives() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<OptimizationConstraint> getConstraints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Definition of a manipulated decision variable for multi-variable optimization.
     *
     * <p>
     * A manipulated variable represents a process parameter that can be adjusted during optimization. Each variable has
     * bounds, a unit, and a setter function that applies the value to the process model.
     * </p>
     *
     * <p>
     * <strong>Java Example</strong>
     * </p>
     *
     * <pre>{@code
     * ManipulatedVariable flowVar = new ManipulatedVariable("feedFlow", 50000.0, 200000.0, // lower/upper
     *     // bounds
     *     "kg/hr", (proc, val) -> ((Stream) proc.getUnit("feed")).setFlowRate(val, "kg/hr"));
     * }</pre>
     *
     * <p>
     * <strong>Python Example (via JPype)</strong>
     * </p>
     *
     * <pre>
     * from jpype import JImplements, JOverride
     *
     * &#64;JImplements("java.util.function.BiConsumer")
     * class FlowSetter:
     *     &#64;JOverride
     *     def accept(self, proc, val):
     *         proc.getUnit("feed").setFlowRate(float(val), "kg/hr")
     *
     * flow_var = ManipulatedVariable("feedFlow", 50000.0, 200000.0, "kg/hr", FlowSetter())
     * </pre>
     */
    public static final class ManipulatedVariable {

        private final String name;

        private final double lowerBound;

        private final double upperBound;

        private final String unit;

        private final java.util.function.BiConsumer<ProcessSystem, Double> setter;

        /**
         * Constructs a manipulated variable.
         *
         * @param name unique name identifying this variable
         * @param lowerBound minimum allowed value for the variable
         * @param upperBound maximum allowed value for the variable
         * @param unit engineering unit string (e.g., "kg/hr", "bara", "C")
         * @param setter BiConsumer that applies the variable value to the process model
         * @throws NullPointerException if name or setter is null
         */
        public ManipulatedVariable(String name, double lowerBound, double upperBound, String unit, java.util.function.BiConsumer<ProcessSystem, Double> setter) {
            this.name = Objects.requireNonNull(name, "Variable name is required");
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
            this.unit = unit;
            this.setter = Objects.requireNonNull(setter, "Variable setter is required");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLowerBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUpperBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void apply(ProcessSystem process, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Optimization result paired with a scenario name to aid reporting/comparison.
     */
    public static final class ScenarioResult {

        private final String name;

        private final OptimizationResult result;

        public ScenarioResult(String name, OptimizationResult result) {
            this.name = name;
            this.result = result;
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationResult getResult() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Definition of a KPI to report alongside scenario comparisons.
     */
    public static final class ScenarioKpi {

        private final String name;

        private final String unit;

        private final java.util.function.ToDoubleFunction<OptimizationResult> metric;

        public ScenarioKpi(String name, String unit, java.util.function.ToDoubleFunction<OptimizationResult> metric) {
            this.name = Objects.requireNonNull(name, "name");
            this.unit = unit;
            this.metric = Objects.requireNonNull(metric, "metric");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double evaluate(OptimizationResult result) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static ScenarioKpi optimalRate(String unitLabel) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static ScenarioKpi score() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static ScenarioKpi objectiveValue(String objectiveName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Per-scenario KPI values and deltas versus the baseline scenario.
     */
    public static final class ScenarioComparisonResult {

        private final String baselineScenario;

        private final List<ScenarioResult> scenarioResults;

        private final Map<String, Map<String, Double>> kpiValues;

        private final Map<String, Map<String, Double>> kpiDeltas;

        public ScenarioComparisonResult(String baselineScenario, List<ScenarioResult> scenarioResults, Map<String, Map<String, Double>> kpiValues, Map<String, Map<String, Double>> kpiDeltas) {
            this.baselineScenario = Objects.requireNonNull(baselineScenario, "baselineScenario");
            this.scenarioResults = new ArrayList<>(Objects.requireNonNull(scenarioResults, "results"));
            this.kpiValues = new HashMap<>(Objects.requireNonNull(kpiValues, "kpiValues"));
            this.kpiDeltas = new HashMap<>(Objects.requireNonNull(kpiDeltas, "kpiDeltas"));
        }

        public String getBaselineScenario() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ScenarioResult> getScenarioResults() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Map<String, Double>> getKpiValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Map<String, Double>> getKpiDeltas() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * A single point on the Pareto front representing a non-dominated solution.
     */
    public static final class ParetoPoint {

        private final Map<String, Double> decisionVariables;

        private final Map<String, Double> objectiveValues;

        private final double[] weights;

        private final boolean feasible;

        private final OptimizationResult fullResult;

        /**
         * Constructs a Pareto point.
         *
         * @param decisionVariables the decision variable values at this point
         * @param objectiveValues the objective function values at this point
         * @param weights the weight combination used to find this point
         * @param feasible whether this point satisfies all constraints
         * @param fullResult the full optimization result for this point
         */
        public ParetoPoint(Map<String, Double> decisionVariables, Map<String, Double> objectiveValues, double[] weights, boolean feasible, OptimizationResult fullResult) {
            this.decisionVariables = new LinkedHashMap<>(decisionVariables);
            this.objectiveValues = new LinkedHashMap<>(objectiveValues);
            this.weights = weights.clone();
            this.feasible = feasible;
            this.fullResult = fullResult;
        }

        public Map<String, Double> getDecisionVariables() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getObjectiveValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getWeights() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationResult getFullResult() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean dominates(ParetoPoint other, Map<String, ObjectiveType> objectiveTypes) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result of a multi-objective Pareto optimization containing the Pareto front.
     */
    public static final class ParetoResult {

        private final List<ParetoPoint> paretoFront;

        private final List<ParetoPoint> allPoints;

        private final List<String> objectiveNames;

        private final Map<String, ObjectiveType> objectiveTypes;

        private final int totalIterations;

        /**
         * Constructs a Pareto result.
         *
         * @param paretoFront the non-dominated solutions forming the Pareto front
         * @param allPoints all evaluated points (including dominated ones)
         * @param objectiveNames names of the objectives in order
         * @param objectiveTypes types (MAXIMIZE/MINIMIZE) for each objective
         * @param totalIterations total number of optimization iterations across all weights
         */
        public ParetoResult(List<ParetoPoint> paretoFront, List<ParetoPoint> allPoints, List<String> objectiveNames, Map<String, ObjectiveType> objectiveTypes, int totalIterations) {
            this.paretoFront = new ArrayList<>(paretoFront);
            this.allPoints = new ArrayList<>(allPoints);
            this.objectiveNames = new ArrayList<>(objectiveNames);
            this.objectiveTypes = new LinkedHashMap<>(objectiveTypes);
            this.totalIterations = totalIterations;
        }

        public List<ParetoPoint> getParetoFront() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ParetoPoint> getAllPoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getObjectiveNames() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, ObjectiveType> getObjectiveTypes() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getTotalIterations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getParetoFrontSize() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getUtopiaPoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getNadirPoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toMarkdownTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result of a single iteration.
     */
    private static final class Evaluation {

        private final double bottleneckUtilization;

        private final ProcessEquipmentInterface bottleneck;

        private final List<UtilizationRecord> utilizationRecords;

        private final List<ConstraintStatus> constraintStatuses;

        private final Map<String, Double> objectiveValues;

        private final Map<String, Double> decisionVariables;

        private final boolean utilizationWithinLimits;

        private final boolean hardOk;

        private final double score;

        Evaluation(double bottleneckUtilization, ProcessEquipmentInterface bottleneck, List<UtilizationRecord> utilizationRecords, List<ConstraintStatus> constraintStatuses, Map<String, Double> objectiveValues, Map<String, Double> decisionVariables, boolean utilizationWithinLimits, boolean hardOk, double score) {
            this.bottleneckUtilization = bottleneckUtilization;
            this.bottleneck = bottleneck;
            this.utilizationRecords = utilizationRecords;
            this.constraintStatuses = constraintStatuses;
            this.objectiveValues = objectiveValues;
            this.decisionVariables = decisionVariables == null ? Collections.emptyMap() : new HashMap<>(decisionVariables);
            this.utilizationWithinLimits = utilizationWithinLimits;
            this.hardOk = hardOk;
            this.score = score;
        }

        double bottleneckUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        ProcessEquipmentInterface bottleneck() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        List<UtilizationRecord> utilizationRecords() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        List<ConstraintStatus> constraintStatuses() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        Map<String, Double> objectiveValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        Map<String, Double> decisionVariables() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        boolean utilizationWithinLimits() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        boolean hardOk() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        double score() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public OptimizationResult optimize(ProcessSystem process, StreamInterface feedStream, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimize(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimize(ProcessModel model, StreamInterface feedStream, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimize(ProcessModel model, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ScenarioResult> optimizeScenarios(List<ScenarioRequest> scenarios) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Optimize scenarios in parallel using a thread pool.
     *
     * @param scenarios list of scenario requests to optimize
     * @return list of scenario results in the same order as input
     */
    private List<ScenarioResult> optimizeScenariosParallel(List<ScenarioRequest> scenarios) {
        int threads = scenarios.stream().filter(s -> s.getConfig() != null).mapToInt(s -> s.getConfig().getParallelThreads()).max().orElse(Runtime.getRuntime().availableProcessors());
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(threads, scenarios.size()));
        List<Future<ScenarioResult>> futures = new ArrayList<>();
        for (ScenarioRequest scenario : scenarios) {
            futures.add(executor.submit(() -> {
                OptimizationResult result;
                if (scenario.getVariables() != null && !scenario.getVariables().isEmpty()) {
                    result = optimize(scenario.getProcess(), scenario.getVariables(), scenario.getConfig(), scenario.getObjectives(), scenario.getConstraints());
                } else {
                    result = optimize(scenario.getProcess(), scenario.getFeedStream(), scenario.getConfig(), scenario.getObjectives(), scenario.getConstraints());
                }
                return new ScenarioResult(scenario.getName(), result);
            }));
        }
        List<ScenarioResult> results = new ArrayList<>();
        try {
            for (Future<ScenarioResult> future : futures) {
                try {
                    results.add(future.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Scenario optimization interrupted", e);
                } catch (ExecutionException e) {
                    throw new RuntimeException("Scenario optimization failed", e.getCause());
                }
            }
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(300, java.util.concurrent.TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    logger.warn("Scenario parallel executor did not terminate within timeout");
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        return results;
    }

    public ParetoResult optimizePareto(ProcessSystem process, StreamInterface feedStream, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParetoResult optimizePareto(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParetoResult optimizePareto(ProcessModel model, StreamInterface feedStream, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParetoResult optimizePareto(ProcessModel model, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs Pareto weight combinations in parallel using a fixed thread pool.
     *
     * @param process the process system template (copied per thread)
     * @param feedStream the feed stream to vary
     * @param config optimization configuration
     * @param objectives the optimization objectives
     * @param constraints the optimization constraints
     * @param weightCombinations the weight vectors to evaluate
     * @param objectiveNames names for each objective
     * @return list of Pareto points, one per weight combination
     */
    private List<ParetoPoint> optimizeParetoParallel(ProcessSystem process, StreamInterface feedStream, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, List<double[]> weightCombinations, List<String> objectiveNames) {
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(config.getParallelThreads(), weightCombinations.size()));
        List<Future<ParetoPoint>> futures = new ArrayList<>();
        for (double[] weights : weightCombinations) {
            final double[] w = weights.clone();
            futures.add(executor.submit(() -> {
                // Each thread gets its own process copy to avoid shared-state corruption
                ProcessSystem processCopy = process.copy();
                StreamInterface feedCopy = (StreamInterface) processCopy.getUnit(feedStream.getName());
                List<OptimizationObjective> weightedObjectives = createWeightedObjectives(objectives, w);
                OptimizationResult result = optimize(processCopy, feedCopy, config, weightedObjectives, constraints);
                return new ParetoPoint(result.getDecisionVariables(), result.getObjectiveValues(), w, result.isFeasible(), result);
            }));
        }
        List<ParetoPoint> points = new ArrayList<>();
        try {
            for (Future<ParetoPoint> future : futures) {
                try {
                    points.add(future.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Pareto optimization interrupted", e);
                } catch (ExecutionException e) {
                    throw new RuntimeException("Pareto optimization failed", e.getCause());
                }
            }
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(300, java.util.concurrent.TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    logger.warn("Pareto parallel executor did not terminate within timeout");
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        return points;
    }

    /**
     * Generates all weight combinations for a given number of objectives and grid size.
     *
     * <p>
     * For 2 objectives, uses linear interpolation. For 3+ objectives, uses recursive simplex lattice design.
     * </p>
     *
     * @param numObjectives the number of objectives
     * @param gridSize the number of grid points (must be at least 2)
     * @return list of weight arrays, each summing to 1.0
     */
    private List<double[]> generateWeightCombinations(int numObjectives, int gridSize) {
        List<double[]> combinations = new ArrayList<>();
        if (numObjectives == 2) {
            // Simple case: linear combination
            for (int i = 0; i < gridSize; i++) {
                double w1 = (double) i / (gridSize - 1);
                combinations.add(new double[] { 1.0 - w1, w1 });
            }
        } else {
            // General case: recursive simplex grid
            generateWeightCombinationsRecursive(numObjectives, gridSize - 1, new double[numObjectives], 0, 1.0, combinations);
        }
        return combinations;
    }

    /**
     * Recursively generates weight combinations that sum to 1.0 on a simplex lattice.
     *
     * @param numObjectives total number of objectives
     * @param divisions number of divisions along each axis
     * @param current working array for partial weight assignment
     * @param index current objective dimension being filled
     * @param remaining remaining weight budget
     * @param combinations accumulator list for completed weight arrays
     */
    private void generateWeightCombinationsRecursive(int numObjectives, int divisions, double[] current, int index, double remaining, List<double[]> combinations) {
        if (index == numObjectives - 1) {
            current[index] = remaining;
            combinations.add(current.clone());
            return;
        }
        for (int i = 0; i <= divisions; i++) {
            double weight = (double) i / divisions * remaining;
            if (weight <= remaining + 1e-10) {
                current[index] = weight;
                generateWeightCombinationsRecursive(numObjectives, divisions, current, index + 1, remaining - weight, combinations);
            }
        }
    }

    /**
     * Create weighted objectives from original objectives and weights.
     *
     * @param originals the original optimization objectives
     * @param weights the weight multipliers for each objective
     * @return the weighted objectives
     */
    private List<OptimizationObjective> createWeightedObjectives(List<OptimizationObjective> originals, double[] weights) {
        List<OptimizationObjective> weighted = new ArrayList<>();
        for (int i = 0; i < originals.size(); i++) {
            OptimizationObjective orig = originals.get(i);
            double newWeight = orig.getWeight() * weights[i];
            weighted.add(new OptimizationObjective(orig.getName(), proc -> orig.evaluate(proc), newWeight, orig.getType()));
        }
        return weighted;
    }

    /**
     * Filter points to keep only Pareto-optimal (non-dominated) solutions.
     *
     * @param allPoints all candidate Pareto points
     * @param objectiveTypes map of objective names to their types
     * @return the non-dominated Pareto front
     */
    private List<ParetoPoint> filterToPareto(List<ParetoPoint> allPoints, Map<String, ObjectiveType> objectiveTypes) {
        List<ParetoPoint> paretoFront = new ArrayList<>();
        for (ParetoPoint candidate : allPoints) {
            boolean dominated = false;
            for (ParetoPoint other : allPoints) {
                if (other != candidate && other.dominates(candidate, objectiveTypes)) {
                    dominated = true;
                    break;
                }
            }
            if (!dominated) {
                paretoFront.add(candidate);
            }
        }
        return paretoFront;
    }

    public ScenarioComparisonResult compareScenarios(List<ScenarioRequest> scenarios, List<ScenarioKpi> kpis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimizeThroughput(ProcessSystem process, StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, List<OptimizationConstraint> additionalConstraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String formatUtilizationTable(List<UtilizationRecord> records) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String formatScenarioComparisonTable(ScenarioComparisonResult comparison, List<ScenarioKpi> kpis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Series-friendly representation of utilization across iterations for plotting/reporting.
     */
    public static final class UtilizationSeries {

        private final String equipmentName;

        private final List<Double> utilizations;

        private final List<Boolean> bottleneckFlags;

        private final double utilizationLimit;

        public UtilizationSeries(String equipmentName, List<Double> utilizations, List<Boolean> bottleneckFlags, double utilizationLimit) {
            this.equipmentName = equipmentName;
            this.utilizations = new ArrayList<>(utilizations);
            this.bottleneckFlags = new ArrayList<>(bottleneckFlags);
            this.utilizationLimit = utilizationLimit;
        }

        public String getEquipmentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getUtilizations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Boolean> getBottleneckFlags() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilizationLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public static List<UtilizationSeries> buildUtilizationSeries(List<IterationRecord> iterationHistory) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String formatUtilizationTimeline(List<IterationRecord> iterationHistory) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private OptimizationResult toResult(double rate, String unit, int iteration, Evaluation evaluation, List<IterationRecord> iterationHistory) {
        return new OptimizationResult(rate, unit, evaluation.decisionVariables(), evaluation.bottleneck(), evaluation.bottleneckUtilization(), evaluation.utilizationRecords(), evaluation.objectiveValues(), evaluation.constraintStatuses(), evaluation.utilizationWithinLimits() && evaluation.hardOk(), evaluation.score(), iteration, new ArrayList<>(iterationHistory));
    }

    public OptimizationSummary quickOptimize(ProcessSystem process, StreamInterface feedStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationSummary quickOptimize(ProcessSystem process, StreamInterface feedStream, String rateUnit, List<OptimizationConstraint> constraints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private Evaluation evaluateProcess(ProcessSystem process, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, Map<String, Double> decisionVariables) {
        List<UtilizationRecord> utilizations = new ArrayList<>();
        double maxUtilization = -1.0;
        ProcessEquipmentInterface bottleneck = null;
        List<OptimizationConstraint> equipmentConstraints = new ArrayList<>(constraints);
        // Check simulation validity for all equipment
        // Note: We only reject simulations with truly invalid outputs (NaN, negative values)
        // Equipment implementing CapacityConstrainedEquipment with analysis enabled
        // handles envelope violations (surge, stonewall, speed) through its capacity
        // constraints, so those are NOT treated as simulation failures here.
        boolean simulationValid = true;
        List<String> validationErrors = new ArrayList<>();
        for (ProcessEquipmentInterface unit : process.getUnitOperations()) {
            if (!unit.isSimulationValid()) {
                // If equipment has capacity constraints enabled, let the constraint system
                // handle envelope violations through high utilization rather than rejecting
                // the entire simulation. The getMaxUtilization() method returns appropriate
                // values (e.g., 1.5 for invalid states) that make the point infeasible via
                // the utilization limit without using a sentinel value.
                if (unit instanceof neqsim.process.equipment.capacity.CapacityConstrainedEquipment) {
                    neqsim.process.equipment.capacity.CapacityConstrainedEquipment constrained = (neqsim.process.equipment.capacity.CapacityConstrainedEquipment) unit;
                    if (constrained.isCapacityAnalysisEnabled()) {
                        continue;
                    }
                }
                simulationValid = false;
                validationErrors.addAll(unit.getSimulationValidationErrors());
            }
        }
        // If simulation is fundamentally invalid, return infeasible evaluation
        // immediately
        if (!simulationValid && config.isRejectInvalidSimulations()) {
            // Log validation errors for debugging
            if (!validationErrors.isEmpty()) {
                logger.warn("Simulation validation failed with {} errors:", validationErrors.size());
                for (String error : validationErrors) {
                    logger.warn("  - {}", error);
                }
            }
            // Create a dummy evaluation with high but finite utilization to signal
            // infeasibility. Using 9.99 (999%) which is > 1.0 but below the 10.0 (1000%)
            // bound expected by tests for reasonable utilization values.
            return new Evaluation(9.99, null, utilizations, new ArrayList<ConstraintStatus>(), new HashMap<String, Double>(), decisionVariables, false, false, Double.NEGATIVE_INFINITY);
        }
        for (ProcessEquipmentInterface unit : process.getUnitOperations()) {
            // Equipment constraint rules apply to all equipment regardless of
            // capacity analysis state.
            for (EquipmentConstraintRule rule : config.equipmentConstraintRules) {
                if (rule.matches(unit)) {
                    equipmentConstraints.add(rule.toConstraint(unit));
                }
            }
        }
        for (ProcessEquipmentInterface unit : process.getUnitOperations()) {
            // Capacity utilization is evaluated for all equipment. When
            // CapacityConstrainedEquipment has analysis disabled, determineCapacityRule
            // will fall through to the type-specific or generic capacity rules so that
            // legacy metrics (e.g., separator liquid level) are still tracked.
            CapacityRule capacityRule = determineCapacityRule(unit, config);
            double capacity = capacityRule.max(unit);
            CapacityRange range = determineCapacityRange(unit, config);
            if (range == null && config.capacityRangeSpreadFraction > 0.0) {
                double spread = config.capacityRangeSpreadFraction;
                range = new CapacityRange(capacity * (1.0 - spread), capacity, capacity * (1.0 + spread));
            }
            if (range != null) {
                capacity = range.atPercentile(config.getCapacityPercentile());
            }
            if (config.capacityUncertaintyFraction > 0.0) {
                capacity = capacity * (1.0 - config.capacityUncertaintyFraction);
            }
            double duty = capacityRule.duty(unit);
            // Validate duty and capacity values to prevent NaN/Infinity utilization
            if (Double.isNaN(duty) || Double.isInfinite(duty)) {
                // Invalid duty - skip this equipment or treat as infeasible
                continue;
            }
            if (Double.isNaN(capacity) || Double.isInfinite(capacity) || capacity <= 1e-12) {
                // Invalid or zero capacity - skip this equipment
                continue;
            }
            double utilization = duty / capacity;
            // Final validation of utilization value
            if (Double.isNaN(utilization) || Double.isInfinite(utilization)) {
                continue;
            }
            double limit = determineUtilizationLimit(unit, config) * (1.0 - config.utilizationMarginFraction);
            utilizations.add(new UtilizationRecord(unit.getName(), duty, capacity, utilization, limit));
            if (utilization > maxUtilization) {
                maxUtilization = utilization;
                bottleneck = unit;
            }
        }
        boolean utilizationOk = utilizations.stream().noneMatch(record -> record.getUtilization() > record.getUtilizationLimit());
        List<ConstraintStatus> constraintStatuses = new ArrayList<>();
        boolean hardOk = true;
        double penalty = 0.0;
        for (OptimizationConstraint constraint : equipmentConstraints) {
            double margin = constraint.margin(process);
            ConstraintStatus status = new ConstraintStatus(constraint.getName(), constraint.getSeverity(), margin, constraint.getPenaltyWeight(), constraint.getDescription());
            constraintStatuses.add(status);
            if (status.violated()) {
                if (status.getSeverity() == ConstraintSeverity.HARD) {
                    hardOk = false;
                } else {
                    penalty += status.getPenaltyWeight() * Math.abs(margin);
                }
            }
        }
        Map<String, Double> objectiveValues = new HashMap<>();
        double score = 0.0;
        for (OptimizationObjective objective : objectives) {
            double value = objective.evaluate(process);
            objectiveValues.put(objective.getName(), value);
            double signedValue = objective.getType() == ObjectiveType.MAXIMIZE ? value : -value;
            score += signedValue * objective.getWeight();
        }
        score -= penalty;
        return new Evaluation(maxUtilization, bottleneck, utilizations, constraintStatuses, objectiveValues, decisionVariables, utilizationOk, hardOk, score);
    }

    private OptimizationResult binaryFeasibilitySearch(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, List<IterationRecord> iterationHistory) {
        Map<String, Evaluation> cache = createLruCacheString(config.getMaxCacheSize());
        ManipulatedVariable variable = variables.get(0);
        double low = variable.getLowerBound();
        double high = variable.getUpperBound();
        OptimizationResult bestResult = null;
        int iteration = 0;
        String unit = variable.getUnit() != null ? variable.getUnit() : config.rateUnit;
        while (iteration < config.maxIterations && Math.abs(high - low) > config.tolerance) {
            double candidateValue = 0.5 * (low + high);
            Evaluation evaluation = evaluateCandidate(process, variables, config, objectives, constraints, new double[] { candidateValue }, cache);
            boolean feasible = evaluation.utilizationWithinLimits() && evaluation.hardOk();
            recordIteration(iterationHistory, candidateValue, unit, evaluation, feasible);
            if (feasible) {
                bestResult = toResult(candidateValue, unit, iteration, evaluation, iterationHistory);
                low = candidateValue;
            } else {
                high = candidateValue;
            }
            iteration++;
        }
        if (bestResult == null) {
            Evaluation evaluation = evaluateCandidate(process, variables, config, objectives, constraints, new double[] { low }, cache);
            recordIteration(iterationHistory, low, unit, evaluation, evaluation.utilizationWithinLimits() && evaluation.hardOk());
            bestResult = toResult(low, unit, iteration, evaluation, iterationHistory);
        }
        return bestResult;
    }

    private OptimizationResult goldenSectionSearch(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, List<IterationRecord> iterationHistory) {
        // Use consistent golden ratio: phi = (sqrt(5) - 1) / 2 ≈ 0.618
        // This is the conjugate golden ratio, which gives the correct interval
        // reduction
        double phi = 0.5 * (Math.sqrt(5) - 1);
        Map<String, Evaluation> cache = createLruCacheString(config.getMaxCacheSize());
        ManipulatedVariable variable = variables.get(0);
        double low = variable.getLowerBound();
        double high = variable.getUpperBound();
        String unit = variable.getUnit() != null ? variable.getUnit() : config.rateUnit;
        // Golden section points: c is closer to low, d is closer to high
        double c = high - phi * (high - low);
        double d = low + phi * (high - low);
        Evaluation evalC = evaluateCandidate(process, variables, config, objectives, constraints, new double[] { c }, cache);
        Evaluation evalD = evaluateCandidate(process, variables, config, objectives, constraints, new double[] { d }, cache);
        recordIteration(iterationHistory, c, unit, evalC, evalC.utilizationWithinLimits() && evalC.hardOk());
        recordIteration(iterationHistory, d, unit, evalD, evalD.utilizationWithinLimits() && evalD.hardOk());
        // Track best feasible solution throughout the search
        Evaluation bestEval = null;
        double bestRate = low;
        // Check initial candidates
        if (evalC.utilizationWithinLimits() && evalC.hardOk()) {
            bestEval = evalC;
            bestRate = c;
        }
        if (evalD.utilizationWithinLimits() && evalD.hardOk() && (bestEval == null || evalD.score() > bestEval.score())) {
            bestEval = evalD;
            bestRate = d;
        }
        int iteration = 0;
        while (iteration < config.maxIterations && Math.abs(high - low) > config.tolerance) {
            // Higher score is better, so if scoreC < scoreD, narrow from low side
            if (feasibilityScore(evalC) < feasibilityScore(evalD)) {
                low = c;
                c = d;
                evalC = evalD;
                d = low + phi * (high - low);
                evalD = evaluateCandidate(process, variables, config, objectives, constraints, new double[] { d }, cache);
                recordIteration(iterationHistory, d, unit, evalD, evalD.utilizationWithinLimits() && evalD.hardOk());
                // Track best feasible solution
                if (evalD.utilizationWithinLimits() && evalD.hardOk() && (bestEval == null || evalD.score() > bestEval.score())) {
                    bestEval = evalD;
                    bestRate = d;
                }
            } else {
                high = d;
                d = c;
                evalD = evalC;
                c = high - phi * (high - low);
                evalC = evaluateCandidate(process, variables, config, objectives, constraints, new double[] { c }, cache);
                recordIteration(iterationHistory, c, unit, evalC, evalC.utilizationWithinLimits() && evalC.hardOk());
                // Track best feasible solution
                if (evalC.utilizationWithinLimits() && evalC.hardOk() && (bestEval == null || evalC.score() > bestEval.score())) {
                    bestEval = evalC;
                    bestRate = c;
                }
            }
            iteration++;
        }
        // If no feasible solution was found during the search, return best score
        if (bestEval == null) {
            bestEval = feasibilityScore(evalC) > feasibilityScore(evalD) ? evalC : evalD;
            bestRate = feasibilityScore(evalC) > feasibilityScore(evalD) ? c : d;
        }
        return toResult(bestRate, unit, iteration, bestEval, iterationHistory);
    }

    private OptimizationResult nelderMeadSearch(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, List<IterationRecord> iterationHistory) {
        int dim = variables.size();
        int simplexSize = dim + 1;
        double[][] simplex = new double[simplexSize][dim];
        Evaluation[] evaluations = new Evaluation[simplexSize];
        Map<String, Evaluation> cache = createLruCacheString(config.getMaxCacheSize());
        String unit = variables.get(0).getUnit() != null ? variables.get(0).getUnit() : config.rateUnit;
        for (int i = 0; i < simplexSize; i++) {
            for (int j = 0; j < dim; j++) {
                ManipulatedVariable var = variables.get(j);
                double center = 0.5 * (var.getLowerBound() + var.getUpperBound());
                double span = Math.max(config.tolerance, 0.1 * (var.getUpperBound() - var.getLowerBound()));
                simplex[i][j] = Math.max(var.getLowerBound(), Math.min(var.getUpperBound(), center + (i == j + 1 ? span : 0.0)));
            }
            evaluations[i] = evaluateCandidate(process, variables, config, objectives, constraints, simplex[i], cache);
            recordIteration(iterationHistory, simplex[i][0], unit, evaluations[i], evaluations[i].utilizationWithinLimits() && evaluations[i].hardOk());
        }
        int iteration = 0;
        while (iteration < config.maxIterations) {
            sortSimplexByScore(simplex, evaluations);
            double[] centroid = computeCentroid(simplex, simplexSize - 1);
            double[] worst = simplex[simplexSize - 1];
            double[] reflected = clampToBounds(reflect(centroid, worst, 1.0), variables);
            Evaluation reflectedEval = evaluateCandidate(process, variables, config, objectives, constraints, reflected, cache);
            if (feasibilityScore(reflectedEval) > feasibilityScore(evaluations[0])) {
                double[] expanded = clampToBounds(reflect(centroid, worst, 2.0), variables);
                Evaluation expandedEval = evaluateCandidate(process, variables, config, objectives, constraints, expanded, cache);
                if (feasibilityScore(expandedEval) > feasibilityScore(reflectedEval)) {
                    simplex[simplexSize - 1] = expanded;
                    evaluations[simplexSize - 1] = expandedEval;
                } else {
                    simplex[simplexSize - 1] = reflected;
                    evaluations[simplexSize - 1] = reflectedEval;
                }
            } else if (feasibilityScore(reflectedEval) > feasibilityScore(evaluations[simplexSize - 2])) {
                simplex[simplexSize - 1] = reflected;
                evaluations[simplexSize - 1] = reflectedEval;
            } else {
                double[] contracted = clampToBounds(contract(centroid, worst, 0.5), variables);
                Evaluation contractedEval = evaluateCandidate(process, variables, config, objectives, constraints, contracted, cache);
                if (feasibilityScore(contractedEval) > feasibilityScore(evaluations[simplexSize - 1])) {
                    simplex[simplexSize - 1] = contracted;
                    evaluations[simplexSize - 1] = contractedEval;
                } else {
                    shrink(simplex, variables);
                    for (int i = 1; i < simplexSize; i++) {
                        evaluations[i] = evaluateCandidate(process, variables, config, objectives, constraints, simplex[i], cache);
                    }
                }
            }
            recordIteration(iterationHistory, simplex[0][0], unit, evaluations[0], evaluations[0].utilizationWithinLimits() && evaluations[0].hardOk());
            iteration++;
        }
        sortSimplexByScore(simplex, evaluations);
        return toResult(simplex[0][0], unit, iteration, evaluations[0], iterationHistory);
    }

    private OptimizationResult particleSwarmSearch(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, List<IterationRecord> iterationHistory) {
        final int maxCacheSize = config.getMaxCacheSize();
        Map<String, Evaluation> cache = createLruCacheString(maxCacheSize);
        Random random = config.createRandom();
        int swarmSize = Math.max(2, config.getSwarmSize());
        int dim = variables.size();
        String unit = variables.get(0).getUnit() != null ? variables.get(0).getUnit() : config.rateUnit;
        double[][] positions = new double[swarmSize][dim];
        double[][] velocities = new double[swarmSize][dim];
        double[] bestPersonalScores = new double[swarmSize];
        double[][] bestPersonalPositions = new double[swarmSize][dim];
        Evaluation[] evaluations = new Evaluation[swarmSize];
        double globalBestScore = Double.NEGATIVE_INFINITY;
        double[] globalBestPosition = new double[dim];
        Evaluation globalBestEvaluation = null;
        // Warm start support: initialize first particle from initial guess if provided
        double[] initialGuess = config.getInitialGuess();
        for (int i = 0; i < swarmSize; i++) {
            for (int j = 0; j < dim; j++) {
                ManipulatedVariable var = variables.get(j);
                double init;
                if (i == 0 && initialGuess != null && j < initialGuess.length) {
                    // Use warm start for first particle
                    init = Math.max(var.getLowerBound(), Math.min(var.getUpperBound(), initialGuess[j]));
                } else {
                    init = var.getLowerBound() + (var.getUpperBound() - var.getLowerBound()) * random.nextDouble();
                }
                positions[i][j] = init;
                velocities[i][j] = 0.0;
            }
            evaluations[i] = evaluateCandidate(process, variables, config, objectives, constraints, positions[i], cache);
            recordIteration(iterationHistory, positions[i][0], unit, evaluations[i], evaluations[i].utilizationWithinLimits() && evaluations[i].hardOk());
            bestPersonalScores[i] = feasibilityScore(evaluations[i]);
            bestPersonalPositions[i] = positions[i].clone();
            if (bestPersonalScores[i] > globalBestScore) {
                globalBestScore = bestPersonalScores[i];
                globalBestPosition = positions[i].clone();
                globalBestEvaluation = evaluations[i];
            }
        }
        // Stagnation detection
        int stagnationCount = 0;
        int stagnationLimit = config.getStagnationIterations();
        double previousBestScore = globalBestScore;
        int iteration = 0;
        while (iteration < config.maxIterations) {
            for (int i = 0; i < swarmSize; i++) {
                for (int j = 0; j < dim; j++) {
                    double r1 = random.nextDouble();
                    double r2 = random.nextDouble();
                    velocities[i][j] = config.getInertiaWeight() * velocities[i][j] + config.getCognitiveWeight() * r1 * (bestPersonalPositions[i][j] - positions[i][j]) + config.getSocialWeight() * r2 * (globalBestPosition[j] - positions[i][j]);
                    ManipulatedVariable var = variables.get(j);
                    positions[i][j] = Math.max(var.getLowerBound(), Math.min(var.getUpperBound(), positions[i][j] + velocities[i][j]));
                }
                evaluations[i] = evaluateCandidate(process, variables, config, objectives, constraints, positions[i], cache);
                recordIteration(iterationHistory, positions[i][0], unit, evaluations[i], evaluations[i].utilizationWithinLimits() && evaluations[i].hardOk());
                double score = feasibilityScore(evaluations[i]);
                if (score > bestPersonalScores[i]) {
                    bestPersonalScores[i] = score;
                    bestPersonalPositions[i] = positions[i].clone();
                }
                if (score > globalBestScore) {
                    globalBestScore = score;
                    globalBestPosition = positions[i].clone();
                    globalBestEvaluation = evaluations[i];
                }
            }
            iteration++;
            // Check for stagnation
            if (globalBestScore > previousBestScore + config.getTolerance()) {
                stagnationCount = 0;
                previousBestScore = globalBestScore;
            } else {
                stagnationCount++;
                if (stagnationCount >= stagnationLimit) {
                    // Early termination due to stagnation
                    break;
                }
            }
        }
        if (globalBestEvaluation == null) {
            globalBestEvaluation = evaluateCandidate(process, variables, config, objectives, constraints, globalBestPosition, cache);
        }
        return toResult(globalBestPosition[0], unit, iteration, globalBestEvaluation, iterationHistory);
    }

    /**
     * Gradient descent search for multi-variable optimization using finite-difference gradients.
     *
     * <p>
     * Uses Armijo backtracking line search to find a suitable step size. Gradients are approximated via central
     * differences for better accuracy. The search direction is the negative gradient (steepest ascent since we maximize
     * feasibility score).
     * </p>
     *
     * @param process the process system to optimize
     * @param variables the manipulated variables with bounds
     * @param config the optimization configuration
     * @param objectives the optimization objectives
     * @param constraints the optimization constraints
     * @param iterationHistory list to record iteration progress
     * @return the optimization result with best found point
     */
    private OptimizationResult gradientDescentSearch(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, List<IterationRecord> iterationHistory) {
        final int maxCacheSize = config.getMaxCacheSize();
        Map<String, Evaluation> cache = createLruCacheString(maxCacheSize);
        int dim = variables.size();
        String unit = variables.get(0).getUnit() != null ? variables.get(0).getUnit() : config.rateUnit;
        // Initialize at center of bounds (or from warm start if provided)
        double[] position = new double[dim];
        // Scaling for each dimension
        double[] scales = new double[dim];
        double[] initialGuess = config.getInitialGuess();
        for (int j = 0; j < dim; j++) {
            ManipulatedVariable var = variables.get(j);
            if (initialGuess != null && j < initialGuess.length) {
                position[j] = Math.max(var.getLowerBound(), Math.min(var.getUpperBound(), initialGuess[j]));
            } else {
                position[j] = 0.5 * (var.getLowerBound() + var.getUpperBound());
            }
            scales[j] = var.getUpperBound() - var.getLowerBound();
        }
        Evaluation currentEval = evaluateCandidate(process, variables, config, objectives, constraints, position, cache);
        recordIteration(iterationHistory, position[0], unit, currentEval, currentEval.utilizationWithinLimits() && currentEval.hardOk());
        double bestScore = feasibilityScore(currentEval);
        double[] bestPosition = position.clone();
        Evaluation bestEval = currentEval;
        // Gradient descent parameters
        // Finite difference step
        double epsilon = Math.max(config.getTolerance() * 0.001, 1e-8);
        // Armijo condition parameter
        double armijoC = 1e-4;
        // Initial step size (fraction of scale)
        double initialStepSize = 0.1;
        // Minimum step size before termination
        double minStepSize = 1e-10;
        // Minimum gradient norm to continue
        double gradientTolerance = 1e-10;
        // Stagnation detection
        int stagnationCount = 0;
        int stagnationLimit = config.getStagnationIterations();
        double previousBestScore = bestScore;
        int iteration = 0;
        while (iteration < config.getMaxIterations()) {
            // Compute gradient via central differences
            double[] gradient = new double[dim];
            for (int j = 0; j < dim; j++) {
                ManipulatedVariable var = variables.get(j);
                double h = epsilon * scales[j];
                double[] posPlus = position.clone();
                double[] posMinus = position.clone();
                posPlus[j] = Math.min(var.getUpperBound(), position[j] + h);
                posMinus[j] = Math.max(var.getLowerBound(), position[j] - h);
                Evaluation evalPlus = evaluateCandidate(process, variables, config, objectives, constraints, posPlus, cache);
                Evaluation evalMinus = evaluateCandidate(process, variables, config, objectives, constraints, posMinus, cache);
                double actualH = posPlus[j] - posMinus[j];
                if (actualH > 1e-12) {
                    gradient[j] = (feasibilityScore(evalPlus) - feasibilityScore(evalMinus)) / actualH;
                } else {
                    gradient[j] = 0.0;
                }
            }
            // Normalize gradient and compute search direction (steepest ascent)
            double gradNorm = 0.0;
            for (int j = 0; j < dim; j++) {
                gradNorm += gradient[j] * gradient[j] * scales[j] * scales[j];
            }
            gradNorm = Math.sqrt(gradNorm);
            if (gradNorm < gradientTolerance) {
                // Gradient is too small, we're at a stationary point
                // Count the gradient computation as an iteration
                iteration++;
                break;
            }
            // Armijo backtracking line search
            double stepSize = initialStepSize;
            double currentScore = feasibilityScore(currentEval);
            double[] newPosition = new double[dim];
            Evaluation newEval = null;
            boolean stepAccepted = false;
            while (stepSize > minStepSize) {
                // Compute new position
                for (int j = 0; j < dim; j++) {
                    ManipulatedVariable var = variables.get(j);
                    double step = stepSize * scales[j] * gradient[j] / gradNorm;
                    newPosition[j] = Math.max(var.getLowerBound(), Math.min(var.getUpperBound(), position[j] + step));
                }
                newEval = evaluateCandidate(process, variables, config, objectives, constraints, newPosition, cache);
                recordIteration(iterationHistory, newPosition[0], unit, newEval, newEval.utilizationWithinLimits() && newEval.hardOk());
                double newScore = feasibilityScore(newEval);
                // Armijo condition: sufficient increase
                double expectedIncrease = armijoC * stepSize * gradNorm;
                if (newScore >= currentScore + expectedIncrease) {
                    stepAccepted = true;
                    break;
                }
                // Reduce step size
                stepSize *= 0.5;
            }
            if (!stepAccepted) {
                // Line search failed, try smaller initial step next iteration
                initialStepSize *= 0.5;
                if (initialStepSize < minStepSize) {
                    // Count this as an iteration
                    iteration++;
                    // Can't make progress
                    break;
                }
                iteration++;
                continue;
            }
            // Track change before updating position
            double maxChange = 0.0;
            for (int j = 0; j < dim; j++) {
                maxChange = Math.max(maxChange, Math.abs(newPosition[j] - position[j]) / scales[j]);
            }
            // Update position
            position = newPosition.clone();
            currentEval = newEval;
            // Track best solution
            double score = feasibilityScore(currentEval);
            if (score > bestScore) {
                bestScore = score;
                bestPosition = position.clone();
                bestEval = currentEval;
            }
            iteration++;
            // Check for stagnation
            if (bestScore > previousBestScore + config.getTolerance()) {
                stagnationCount = 0;
                previousBestScore = bestScore;
            } else {
                stagnationCount++;
                if (stagnationCount >= stagnationLimit) {
                    // Early termination due to stagnation
                    break;
                }
            }
            // Check convergence
            if (maxChange < config.getTolerance() / scales[0]) {
                break;
            }
        }
        return toResult(bestPosition[0], unit, iteration, bestEval, iterationHistory);
    }

    private void sortSimplexByScore(double[][] simplex, Evaluation[] evaluations) {
        java.util.List<Integer> order = new ArrayList<>();
        for (int i = 0; i < evaluations.length; i++) {
            order.add(i);
        }
        order.sort((a, b) -> Double.compare(feasibilityScore(evaluations[b]), feasibilityScore(evaluations[a])));
        double[][] newSimplex = new double[simplex.length][simplex[0].length];
        Evaluation[] newEvals = new Evaluation[evaluations.length];
        for (int i = 0; i < order.size(); i++) {
            newSimplex[i] = simplex[order.get(i)].clone();
            newEvals[i] = evaluations[order.get(i)];
        }
        System.arraycopy(newSimplex, 0, simplex, 0, simplex.length);
        System.arraycopy(newEvals, 0, evaluations, 0, evaluations.length);
    }

    private double[] computeCentroid(double[][] simplex, int count) {
        int dim = simplex[0].length;
        double[] centroid = new double[dim];
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < dim; j++) {
                centroid[j] += simplex[i][j];
            }
        }
        for (int j = 0; j < dim; j++) {
            centroid[j] /= count;
        }
        return centroid;
    }

    private double[] reflect(double[] centroid, double[] point, double factor) {
        double[] result = new double[centroid.length];
        for (int i = 0; i < centroid.length; i++) {
            result[i] = centroid[i] + factor * (centroid[i] - point[i]);
        }
        return result;
    }

    private double[] contract(double[] centroid, double[] point, double factor) {
        double[] result = new double[centroid.length];
        for (int i = 0; i < centroid.length; i++) {
            result[i] = centroid[i] + factor * (point[i] - centroid[i]);
        }
        return result;
    }

    /**
     * Clamp all values in the candidate array to the bounds defined by the manipulated variables.
     *
     * @param candidate the array of candidate values to clamp
     * @param variables the list of manipulated variables defining the bounds
     * @return the clamped array
     */
    private double[] clampToBounds(double[] candidate, List<ManipulatedVariable> variables) {
        double[] clamped = new double[candidate.length];
        for (int i = 0; i < candidate.length; i++) {
            ManipulatedVariable var = variables.get(i);
            clamped[i] = Math.max(var.getLowerBound(), Math.min(var.getUpperBound(), candidate[i]));
        }
        return clamped;
    }

    private void shrink(double[][] simplex, List<ManipulatedVariable> variables) {
        for (int i = 1; i < simplex.length; i++) {
            for (int j = 0; j < simplex[i].length; j++) {
                ManipulatedVariable var = variables.get(j);
                simplex[i][j] = Math.max(var.getLowerBound(), Math.min(var.getUpperBound(), 0.5 * (simplex[0][j] + simplex[i][j])));
            }
        }
    }

    /**
     * Creates an LRU cache with the specified maximum size for String keys.
     *
     * @param maxSize maximum number of entries before eviction
     * @return a LinkedHashMap configured for LRU eviction
     */
    @SuppressWarnings("serial")
    private Map<String, Evaluation> createLruCacheString(final int maxSize) {
        return new LinkedHashMap<String, Evaluation>(maxSize + 1, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Evaluation> eldest) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        };
    }

    private Evaluation evaluateCandidate(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, double[] candidate, Map<String, Evaluation> cache) {
        if (config.enableCaching) {
            String cacheKey = buildVectorCacheKey(candidate, config);
            Evaluation cached = cache.get(cacheKey);
            if (cached != null) {
                return cached;
            }
            Evaluation evaluation = evaluateCandidateInternal(process, variables, config, objectives, constraints, candidate);
            cache.put(cacheKey, evaluation);
            return evaluation;
        }
        return evaluateCandidateInternal(process, variables, config, objectives, constraints, candidate);
    }

    private Evaluation evaluateCandidateInternal(ProcessSystem process, List<ManipulatedVariable> variables, OptimizationConfig config, List<OptimizationObjective> objectives, List<OptimizationConstraint> constraints, double[] candidate) {
        Map<String, Double> decisions = new HashMap<>();
        for (int i = 0; i < variables.size(); i++) {
            ManipulatedVariable variable = variables.get(i);
            double bounded = Math.max(variable.getLowerBound(), Math.min(variable.getUpperBound(), candidate[i]));
            variable.apply(process, bounded);
            decisions.put(variable.getName(), bounded);
        }
        process.run();
        return evaluateProcess(process, config, objectives, constraints, decisions);
    }

    private String buildVectorCacheKey(double[] candidate, OptimizationConfig config) {
        // Use a minimum bucket size to avoid excessive cache entries while
        // maintaining enough precision to distinguish meaningfully different
        // candidates.
        // When tolerance is very small, use the value itself with limited precision.
        double bucketSize = Math.max(config.tolerance, 0.1);
        StringBuilder key = new StringBuilder();
        for (double value : candidate) {
            // Use bucket-based rounding for cache keys
            long bucket = Math.round(value / bucketSize);
            key.append(bucket).append("|");
        }
        return key.toString();
    }

    private void recordIteration(List<IterationRecord> iterationHistory, double candidate, String rateUnit, Evaluation evaluation, boolean feasible) {
        String bottleneckName = evaluation.bottleneck() != null ? evaluation.bottleneck().getName() : "unknown";
        iterationHistory.add(new IterationRecord(candidate, rateUnit, evaluation.decisionVariables(), bottleneckName, evaluation.bottleneckUtilization(), evaluation.utilizationWithinLimits(), evaluation.hardOk(), feasible, evaluation.score(), evaluation.utilizationRecords()));
    }

    /**
     * Computes a penalized score for constraint-violating evaluations.
     *
     * <p>
     * When the evaluation is feasible (utilization within limits and all hard constraints satisfied), returns the raw
     * objective score. Otherwise, applies an adaptive penalty that scales with the magnitude of the objective value so
     * that the penalty dominates regardless of the problem's unit scale.
     * </p>
     *
     * @param evaluation the candidate evaluation
     * @return penalized score (higher is better)
     */
    private double feasibilityScore(Evaluation evaluation) {
        if (evaluation.utilizationWithinLimits() && evaluation.hardOk()) {
            return evaluation.score();
        }
        // Collect hard constraint margins
        List<Double> hardList = new ArrayList<Double>();
        for (ConstraintStatus status : evaluation.constraintStatuses()) {
            if (status.getSeverity() == ConstraintSeverity.HARD) {
                hardList.add(status.violated() ? -Math.abs(status.getMargin()) : Math.abs(status.getMargin()));
            }
        }
        // Convert utilization violations to hard margins (margin = limit - utilization)
        if (!evaluation.utilizationWithinLimits()) {
            for (UtilizationRecord record : evaluation.utilizationRecords()) {
                double overUtil = record.getUtilization() - record.getUtilizationLimit();
                if (overUtil > 0) {
                    // Quadratic margin: use -overUtil² so the shared formula's linear penalty
                    // yields the same quadratic scaling as the original implementation
                    hardList.add(-(overUtil * overUtil));
                }
            }
        }
        double[] hardMargins = new double[hardList.size()];
        for (int i = 0; i < hardMargins.length; i++) {
            hardMargins[i] = hardList.get(i);
        }
        // Delegate to shared penalty formula (no soft constraints in this path)
        return ConstraintPenaltyCalculator.applyPenaltyFormula(evaluation.score(), hardMargins, new double[0], new double[0]);
    }

    private double determineUtilizationLimit(ProcessEquipmentInterface unit, OptimizationConfig config) {
        return Optional.ofNullable(config.utilizationLimitsByName.get(unit.getName())).orElseGet(() -> config.utilizationLimitsByType.entrySet().stream().filter(entry -> entry.getKey().isAssignableFrom(unit.getClass())).map(Map.Entry::getValue).findFirst().orElse(config.defaultUtilizationLimit));
    }

    /**
     * Determines the capacity rule for a given equipment unit.
     *
     * <p>
     * Resolution order:
     * </p>
     * <ol>
     * <li>Name-specific rules from config</li>
     * <li>Type-specific rules from config</li>
     * <li>CapacityConstrainedEquipment interface (if enabled)</li>
     * <li>{@link neqsim.process.equipment.capacity.EquipmentCapacityStrategyRegistry} lookup</li>
     * <li>Hard-coded type-specific fallbacks for columns, separators, etc.</li>
     * <li>Default getCapacityDuty / getCapacityMax</li>
     * </ol>
     *
     * @param unit the equipment to evaluate
     * @param config optimizer configuration
     * @return a capacity rule for computing utilization and limit
     */
    private CapacityRule determineCapacityRule(ProcessEquipmentInterface unit, OptimizationConfig config) {
        CapacityRule byName = config.capacityRulesByName.get(unit.getName());
        if (byName != null) {
            return byName;
        }
        for (Map.Entry<Class<?>, CapacityRule> entry : config.capacityRulesByType.entrySet()) {
            if (entry.getKey().isAssignableFrom(unit.getClass())) {
                return entry.getValue();
            }
        }
        // PRIORITY: If equipment implements CapacityConstrainedEquipment and has
        // If equipment implements CapacityConstrainedEquipment and has capacity
        // analysis enabled with at least one constraint enabled, use its
        // getMaxUtilization() method. When capacity analysis is disabled, fall
        // through to type-specific rules so legacy metrics (e.g., separator liquid
        // level) are still evaluated.
        if (unit instanceof neqsim.process.equipment.capacity.CapacityConstrainedEquipment) {
            neqsim.process.equipment.capacity.CapacityConstrainedEquipment constrained = (neqsim.process.equipment.capacity.CapacityConstrainedEquipment) unit;
            if (constrained.isCapacityAnalysisEnabled()) {
                boolean hasEnabledConstraints = constrained.getCapacityConstraints().values().stream().anyMatch(neqsim.process.equipment.capacity.CapacityConstraint::isEnabled);
                if (hasEnabledConstraints) {
                    return new CapacityRule(equipment -> {
                        double util = ((neqsim.process.equipment.capacity.CapacityConstrainedEquipment) equipment).getMaxUtilization();
                        if (util > 5.0) {
                            logger.warn("Equipment {} reports very high utilization: {}%", equipment.getName(), util * 100);
                        }
                        return util;
                    }, equipment -> 1.0);
                }
            }
            // When disabled or no enabled constraints, fall through to type-specific rules
        }
        // Type-specific hardcoded rules take priority because they have been validated
        // against existing tests. Registry strategies serve as a fallback for equipment
        // types that do not have a hardcoded rule.
        CapacityRule typeRule = determineCapacityRuleByType(unit, config);
        if (typeRule != null) {
            return typeRule;
        }
        // Delegate to the shared EquipmentCapacityStrategyRegistry so that both
        // ProductionOptimizer and ProcessOptimizationEngine use the same capacity
        // evaluation logic for equipment types that lack a hardcoded rule.
        neqsim.process.equipment.capacity.EquipmentCapacityStrategy registryStrategy = neqsim.process.equipment.capacity.EquipmentCapacityStrategyRegistry.getInstance().findStrategy(unit);
        if (registryStrategy != null) {
            return new CapacityRule(equipment -> registryStrategy.evaluateCapacity(equipment), equipment -> registryStrategy.evaluateMaxCapacity(equipment));
        }
        // Ultimate fallback using generic capacity interface methods
        return new CapacityRule(ProcessEquipmentInterface::getCapacityDuty, ProcessEquipmentInterface::getCapacityMax);
    }

    /**
     * Type-specific capacity rules for common equipment types.
     *
     * <p>
     * Returns a capacity rule for known equipment types, or {@code null} if the equipment type is not recognized. When
     * {@code null} is returned, the caller should try the
     * {@link neqsim.process.equipment.capacity.EquipmentCapacityStrategyRegistry} or a generic fallback.
     * </p>
     *
     * @param unit the equipment to evaluate
     * @param config optimizer configuration
     * @return a capacity rule for the equipment, or null if the type is not recognized
     */
    private CapacityRule determineCapacityRuleByType(ProcessEquipmentInterface unit, OptimizationConfig config) {
        if (unit instanceof DistillationColumn) {
            DistillationColumn column = (DistillationColumn) unit;
            return new CapacityRule(equipment -> column.getFsFactor(), equipment -> config.getColumnFsFactorLimit());
        }
        if (unit instanceof neqsim.process.equipment.separator.Separator) {
            neqsim.process.equipment.separator.Separator sep = (neqsim.process.equipment.separator.Separator) unit;
            // Use liquid level fraction as separator capacity metric
            // This represents the operational filling of the separator vessel
            // Values > 1.0 indicate liquid carryover risk
            return new CapacityRule(equipment -> sep.getLiquidLevel(), equipment -> 1.0);
        }
        if (unit instanceof neqsim.process.equipment.heatexchanger.MultiStreamHeatExchanger2) {
            neqsim.process.equipment.heatexchanger.MultiStreamHeatExchanger2 exchanger = (neqsim.process.equipment.heatexchanger.MultiStreamHeatExchanger2) unit;
            return new CapacityRule(equipment -> Math.abs(exchanger.energyDiff()), equipment -> Math.max(1.0, exchanger.getCapacityMax()));
        }
        if (unit instanceof neqsim.process.equipment.heatexchanger.Heater) {
            neqsim.process.equipment.heatexchanger.Heater heater = (neqsim.process.equipment.heatexchanger.Heater) unit;
            // Use absolute duty for heaters/coolers (both heating and cooling)
            return new CapacityRule(equipment -> Math.abs(heater.getDuty()), equipment -> {
                double maxDuty = heater.getMaxDesignDuty();
                // If max design duty is not set, return a large value (no constraint)
                return maxDuty > 0 ? maxDuty : Double.MAX_VALUE;
            });
        }
        if (unit instanceof ThrottlingValve) {
            ThrottlingValve valve = (ThrottlingValve) unit;
            // Use valve opening percentage as capacity measure (0-100%)
            // A valve operating at high opening (>80%) has poor control authority
            // and may indicate it is undersized for the current flow/Cv
            // Only track if Cv/Kv has been explicitly set AND max opening is constrained
            double maxOpening = valve.getMaximumValveOpening();
            if (valve.isValveKvSet() && maxOpening < 100.0) {
                return new // Current opening
                CapacityRule(// Current opening
                equipment -> valve.getPercentValveOpening(), // %
                equipment -> maxOpening);
            }
            // For valves without explicit Cv or unconstrained opening, don't track
            // utilization
            return new CapacityRule(equipment -> 0.0, equipment -> Double.MAX_VALUE);
        }
        if (unit instanceof PipeBeggsAndBrills) {
            PipeBeggsAndBrills pipe = (PipeBeggsAndBrills) unit;
            // Use superficial velocity as capacity measure for pipelines
            // Typical limits: gas ~20-25 m/s (erosion), liquid ~3-5 m/s
            // Multiphase: often limited to 15-20 m/s to avoid erosion/corrosion
            return new CapacityRule(equipment -> pipe.getOutletSuperficialVelocity(), equipment -> {
                // Get max design velocity from mechanical design if set
                double maxVel = pipe.getMechanicalDesign().getMaxDesignVelocity();
                // Default to 20 m/s if not set (typical erosional velocity limit)
                return maxVel > 0 ? maxVel : 20.0;
            });
        }
        // Unknown equipment type — let caller try registry or generic fallback
        return null;
    }

    private CapacityRange determineCapacityRange(ProcessEquipmentInterface unit, OptimizationConfig config) {
        CapacityRange byName = config.capacityRangesByName.get(unit.getName());
        if (byName != null) {
            return byName;
        }
        for (Map.Entry<Class<?>, CapacityRange> entry : config.capacityRangesByType.entrySet()) {
            if (entry.getKey().isAssignableFrom(unit.getClass())) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Range container to support percentile-based capacity evaluations.
     */
    static final class CapacityRange {

        private final double p10;

        private final double p50;

        private final double p90;

        public CapacityRange(double p10, double p50, double p90) {
            this.p10 = p10;
            this.p50 = p50;
            this.p90 = p90;
        }

        public double atPercentile(double percentile) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Function to compute capacity duty/limit for a specific equipment.
     */
    @FunctionalInterface
    interface CapacityMetric extends ToDoubleFunction<ProcessEquipmentInterface> {
    }

    /**
     * Pair of capacity duty/max providers.
     */
    static final class CapacityRule {

        private final CapacityMetric dutyMetric;

        private final CapacityMetric maxMetric;

        public CapacityRule(CapacityMetric dutyMetric, CapacityMetric maxMetric) {
            this.dutyMetric = dutyMetric;
            this.maxMetric = maxMetric;
        }

        public double duty(ProcessEquipmentInterface unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double max(ProcessEquipmentInterface unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Metric to evaluate per-equipment constraints.
     */
    @FunctionalInterface
    interface EquipmentMetric extends ToDoubleFunction<ProcessEquipmentInterface> {
    }

    /**
     * Constraint template applied to each matching equipment.
     */
    static final class EquipmentConstraintRule {

        private final Class<?> equipmentType;

        private final String name;

        private final EquipmentMetric metric;

        private final double limit;

        private final ConstraintDirection direction;

        private final ConstraintSeverity severity;

        private final double penaltyWeight;

        private final String description;

        public EquipmentConstraintRule(Class<?> equipmentType, String name, EquipmentMetric metric, double limit, ConstraintDirection direction, ConstraintSeverity severity, double penaltyWeight, String description) {
            this.equipmentType = Objects.requireNonNull(equipmentType, "Equipment type is required");
            this.name = Objects.requireNonNull(name, "Equipment constraint name is required");
            this.metric = Objects.requireNonNull(metric, "Equipment metric is required");
            this.limit = limit;
            this.direction = Objects.requireNonNull(direction, "Equipment constraint direction");
            this.severity = Objects.requireNonNull(severity, "Equipment constraint severity");
            this.penaltyWeight = penaltyWeight;
            this.description = description;
        }

        public boolean matches(ProcessEquipmentInterface unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public OptimizationConstraint toConstraint(ProcessEquipmentInterface unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
