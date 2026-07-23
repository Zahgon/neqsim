package neqsim.process.util.optimizer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.capacity.CapacityConstraint;
import neqsim.process.equipment.capacity.EquipmentCapacityStrategy;
import neqsim.process.equipment.capacity.EquipmentCapacityStrategyRegistry;
import neqsim.process.processmodel.ProcessModule;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Unified process optimization engine.
 *
 * <p>
 * This class provides a comprehensive API for process optimization combining:
 * </p>
 * <ul>
 * <li>Flow rate optimization (finding max throughput for given pressure drop)</li>
 * <li>Pressure optimization (finding required pressures for target flow)</li>
 * <li>Equipment constraint evaluation across entire process</li>
 * <li>Multi-objective optimization (maximize throughput while minimizing power)</li>
 * <li>Gradient-based optimization for faster convergence</li>
 * <li>Sensitivity analysis for constraint insights</li>
 * </ul>
 *
 * <p>
 * <strong>Optimization Levels:</strong>
 * </p>
 * <ul>
 * <li><strong>Low-level:</strong> Single equipment constraint evaluation</li>
 * <li><strong>Mid-level:</strong> Process segment optimization (inlet to outlet)</li>
 * <li><strong>High-level:</strong> Full process system optimization with recycles</li>
 * </ul>
 *
 * <p>
 * <strong>Example Usage:</strong>
 * </p>
 *
 * <pre>
 * ProcessOptimizationEngine engine = new ProcessOptimizationEngine(processSystem);
 *
 * // Find maximum throughput with gradient acceleration
 * engine.setSearchAlgorithm(SearchAlgorithm.GRADIENT_ACCELERATED);
 * OptimizationResult result = engine.findMaximumThroughput(inletPressure, outletPressure, minFlow, maxFlow);
 *
 * // Get sensitivity analysis
 * SensitivityResult sens = engine.analyzeSensitivity(result.getOptimalValue());
 *
 * // Evaluate all constraints
 * ConstraintReport report = engine.evaluateAllConstraints();
 *
 * // Generate lift curve
 * LiftCurve curve = engine.generateLiftCurve(pressures, temperatures, waterCuts, GORs);
 * </pre>
 *
 * @author NeqSim Development Team
 * @version 2.0
 */
public class ProcessOptimizationEngine implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Logger.
     */
    private static final Logger logger = LogManager.getLogger(ProcessOptimizationEngine.class);

    /**
     * The process system to optimize.
     */
    private ProcessSystem processSystem;

    /**
     * The process module to optimize (alternative to processSystem).
     */
    private ProcessModule processModule;

    /**
     * Strategy registry for equipment constraint evaluation.
     */
    private transient EquipmentCapacityStrategyRegistry strategyRegistry;

    /**
     * Optimization tolerance.
     */
    private double tolerance = 1e-6;

    /**
     * Maximum iterations for optimization.
     */
    private int maxIterations = 100;

    /**
     * Search algorithm to use.
     */
    private SearchAlgorithm searchAlgorithm = SearchAlgorithm.GOLDEN_SECTION;

    /**
     * Whether to check all constraints during optimization.
     */
    private boolean enforceConstraints = true;

    /**
     * Constraint evaluation cache.
     */
    private transient Map<String, List<CapacityConstraint>> constraintCache;

    // Armijo-Wolfe line search parameters
    // Sufficient decrease parameter
    private double armijoC1 = 1e-4;

    // Curvature condition parameter
    private double wolfeC2 = 0.9;

    private int maxLineSearchIterations = 20;

    // BFGS parameters
    private double bfgsGradientTolerance = 1e-6;

    /**
     * Name of the feed stream to vary during optimization.
     */
    private String feedStreamName = null;

    /**
     * Name of the outlet stream to monitor during optimization.
     */
    private String outletStreamName = null;

    /**
     * Search algorithm options.
     */
    public enum SearchAlgorithm {

        /**
         * Simple binary search for monotonic objectives.
         */
        BINARY_SEARCH,
        /**
         * Golden section search for unimodal objectives.
         */
        GOLDEN_SECTION,
        /**
         * Nelder-Mead simplex method for multi-dimensional.
         */
        NELDER_MEAD,
        /**
         * Particle swarm optimization for global search.
         */
        PARTICLE_SWARM,
        /**
         * Steepest ascent with adaptive step size.
         *
         * <p>
         * Uses finite-difference gradient estimation with exponential step-size decay. First-order method; convergence may
         * be slow near the optimum.
         * </p>
         */
        GRADIENT_DESCENT,
        /**
         * Steepest ascent with Armijo-Wolfe line search for guaranteed convergence.
         *
         * <p>
         * Ensures sufficient decrease (Armijo) and curvature (Wolfe) conditions at each step. More robust than plain
         * gradient descent but still first-order.
         * </p>
         */
        GRADIENT_DESCENT_ARMIJO_WOLFE,
        /**
         * Scalar BFGS quasi-Newton method for 1-D flow optimization.
         *
         * <p>
         * Maintains an approximation of the inverse second derivative using secant updates. Provides superlinear
         * convergence near the optimum for smooth 1-D problems. Note: this is a scalar (1-D) simplification, not a full
         * matrix BFGS.
         * </p>
         */
        BFGS,
        /**
         * Sequential Quadratic Programming for constrained multi-variable optimization.
         *
         * <p>
         * Full matrix BFGS with active-set QP sub-problems and L1 merit function line search. Handles equality constraints,
         * inequality constraints, and variable bounds natively. Suitable for multi-variable process optimization with
         * nonlinear constraints (e.g., equipment limits, material balance).
         * </p>
         *
         * @see SQPoptimizer
         */
        SEQUENTIAL_QUADRATIC_PROGRAMMING
    }

    /**
     * Default constructor.
     */
    public ProcessOptimizationEngine() {
        this.strategyRegistry = EquipmentCapacityStrategyRegistry.getInstance();
        this.constraintCache = new HashMap<String, List<CapacityConstraint>>();
    }

    /**
     * Gets the strategy registry, initializing if needed (after deserialization).
     *
     * @return the strategy registry, never null
     */
    private EquipmentCapacityStrategyRegistry getStrategyRegistry() {
        if (strategyRegistry == null) {
            strategyRegistry = EquipmentCapacityStrategyRegistry.getInstance();
        }
        return strategyRegistry;
    }

    /**
     * Constructor with process system.
     *
     * @param processSystem the process system to optimize
     */
    public ProcessOptimizationEngine(ProcessSystem processSystem) {
        this();
        this.processSystem = processSystem;
    }

    /**
     * Constructor with process module.
     *
     * @param processModule the process module to optimize
     */
    public ProcessOptimizationEngine(ProcessModule processModule) {
        this();
        this.processModule = processModule;
    }

    // ==================== Helper Methods for ProcessSystem/ProcessModule
    // ====================
    /**
     * Run the simulation (either ProcessSystem or ProcessModule).
     */
    private void runSimulation() {
        if (processSystem != null) {
            processSystem.run();
        } else if (processModule != null) {
            processModule.run();
        }
    }

    /**
     * Get all unit operations from either ProcessSystem or ProcessModule.
     *
     * @return list of all unit operations
     */
    private List<ProcessEquipmentInterface> getAllUnitOperations() {
        List<ProcessEquipmentInterface> allUnits = new ArrayList<>();
        if (processSystem != null) {
            allUnits.addAll(processSystem.getUnitOperations());
        } else if (processModule != null) {
            for (ProcessSystem sys : processModule.getAllProcessSystems()) {
                allUnits.addAll(sys.getUnitOperations());
            }
        }
        return allUnits;
    }

    /**
     * Check if a process (system or module) is configured.
     *
     * @return true if either processSystem or processModule is set
     */
    private boolean hasProcess() {
        return processSystem != null || processModule != null;
    }

    /**
     * Get the primary ProcessSystem (first one if using module).
     *
     * @return the ProcessSystem or null
     */
    private ProcessSystem getPrimaryProcessSystem() {
        if (processSystem != null) {
            return processSystem;
        }
        if (processModule != null) {
            List<ProcessSystem> systems = processModule.getAllProcessSystems();
            if (!systems.isEmpty()) {
                return systems.get(0);
            }
        }
        return null;
    }

    public OptimizationResult findMaximumThroughput(double inletPressure, double outletPressure, double minFlow, double maxFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult findRequiredInletPressure(double targetFlow, double outletPressure, double minPressure, double maxPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ConstraintReport evaluateAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String findBottleneckEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LiftCurveData generateLiftCurve(double[] pressures, double[] temperatures, double[] waterCuts, double[] GORs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates a single lift curve point.
     *
     * @param pressure the inlet pressure in bara
     * @param temperature the temperature in Kelvin
     * @param waterCut the water cut fraction (0-1)
     * @param gor the gas-oil ratio
     * @return the evaluated lift curve point, or null if evaluation fails
     */
    private LiftCurvePoint evaluateLiftCurvePoint(double pressure, double temperature, double waterCut, double gor) {
        try {
            // Set conditions and find max flow
            setInletConditions(pressure, temperature, waterCut, gor);
            // Find max flow at these conditions
            double maxFlow = findMaxFlowAtConditions(pressure);
            LiftCurvePoint point = new LiftCurvePoint();
            point.setInletPressure(pressure);
            point.setTemperature(temperature);
            point.setWaterCut(waterCut);
            point.setGOR(gor);
            point.setMaxFlowRate(maxFlow);
            return point;
        } catch (Exception e) {
            logger.warn("Failed to evaluate lift curve point at P=" + pressure, e);
            return null;
        }
    }

    /**
     * Golden section search for maximum flow.
     *
     * @param inletPressure the inlet pressure in bara
     * @param outletPressure the outlet pressure in bara
     * @param minFlow the minimum flow rate to search
     * @param maxFlow the maximum flow rate to search
     * @return the maximum achievable flow rate found by golden section search
     */
    private double goldenSectionSearch(double inletPressure, double outletPressure, double minFlow, double maxFlow) {
        double phi = (1.0 + Math.sqrt(5.0)) / 2.0;
        double a = minFlow;
        double b = maxFlow;
        double c = b - (b - a) / phi;
        double d = a + (b - a) / phi;
        for (int iter = 0; iter < maxIterations && (b - a) > tolerance; iter++) {
            double fc = evaluateFlowObjective(inletPressure, outletPressure, c);
            double fd = evaluateFlowObjective(inletPressure, outletPressure, d);
            if (fc < fd) {
                // Maximum is between c and b
                a = c;
                c = d;
                d = a + (b - a) / phi;
            } else {
                // Maximum is between a and d
                b = d;
                d = c;
                c = b - (b - a) / phi;
            }
        }
        return (a + b) / 2.0;
    }

    /**
     * Binary search for maximum flow.
     *
     * @param inletPressure the inlet pressure in bara
     * @param outletPressure the outlet pressure in bara
     * @param minFlow the minimum flow rate to search
     * @param maxFlow the maximum flow rate to search
     * @return the maximum achievable flow rate
     */
    private double binarySearch(double inletPressure, double outletPressure, double minFlow, double maxFlow) {
        double low = minFlow;
        double high = maxFlow;
        for (int iter = 0; iter < maxIterations && (high - low) > tolerance; iter++) {
            double mid = (low + high) / 2.0;
            if (canAchieveFlow(inletPressure, outletPressure, mid)) {
                // Can achieve this flow, try higher
                low = mid;
            } else {
                // Cannot achieve, try lower
                high = mid;
            }
        }
        return low;
    }

    /**
     * Binary search for required inlet pressure.
     *
     * @param targetFlow the target flow rate to achieve
     * @param outletPressure the outlet pressure in bara
     * @param minPressure the minimum pressure to search in bara
     * @param maxPressure the maximum pressure to search in bara
     * @return the minimum inlet pressure required to achieve the target flow
     */
    private double pressureBinarySearch(double targetFlow, double outletPressure, double minPressure, double maxPressure) {
        double low = minPressure;
        double high = maxPressure;
        for (int iter = 0; iter < maxIterations && (high - low) > tolerance; iter++) {
            double mid = (low + high) / 2.0;
            if (canAchieveFlowWithPressure(targetFlow, mid, outletPressure)) {
                // Can achieve with this pressure, try lower
                high = mid;
            } else {
                // Cannot achieve, need higher pressure
                low = mid;
            }
        }
        return high;
    }

    /**
     * Evaluates the flow objective function.
     *
     * @param inletPressure the inlet pressure in bara
     * @param outletPressure the outlet pressure in bara
     * @param flow the flow rate to evaluate
     * @return the flow value if feasible, or negative max value if infeasible
     */
    private double evaluateFlowObjective(double inletPressure, double outletPressure, double flow) {
        if (!canAchieveFlow(inletPressure, outletPressure, flow)) {
            // Penalize infeasible
            return -Double.MAX_VALUE;
        }
        // Maximize flow
        return flow;
    }

    /**
     * Checks if a flow rate can be achieved.
     *
     * @param inletPressure the inlet pressure in bara
     * @param outletPressure the outlet pressure in bara
     * @param flow the flow rate to check
     * @return true if the flow rate can be achieved at the given pressures
     */
    private boolean canAchieveFlow(double inletPressure, double outletPressure, double flow) {
        if (!hasProcess()) {
            return true;
        }
        try {
            setFeedFlowRate(flow);
            setInletPressure(inletPressure);
            runSimulation();
            // Check outlet pressure
            double actualOutletPressure = getOutletPressure();
            if (actualOutletPressure < outletPressure * 0.99) {
                return false;
            }
            // Check constraints if enabled
            if (enforceConstraints) {
                return areAllConstraintsSatisfied();
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks if flow can be achieved with given inlet pressure.
     *
     * @param flow the target flow rate
     * @param inletPressure the inlet pressure to test
     * @param outletPressure the required outlet pressure
     * @return true if the outlet pressure meets the requirement
     */
    private boolean canAchieveFlowWithPressure(double flow, double inletPressure, double outletPressure) {
        if (!hasProcess()) {
            return true;
        }
        try {
            setFeedFlowRate(flow);
            setInletPressure(inletPressure);
            runSimulation();
            double actualOutletPressure = getOutletPressure();
            return actualOutletPressure >= outletPressure * 0.99;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks if all constraints are satisfied.
     *
     * @return true if all equipment constraints are within limits
     */
    private boolean areAllConstraintsSatisfied() {
        if (!hasProcess()) {
            return true;
        }
        List<ProcessEquipmentInterface> units = getAllUnitOperations();
        for (int i = 0; i < units.size(); i++) {
            ProcessEquipmentInterface equipment = units.get(i);
            EquipmentCapacityStrategy strategy = getStrategyRegistry().findStrategy(equipment);
            if (strategy != null && !strategy.isWithinHardLimits(equipment)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Evaluates all constraint violations.
     *
     * @return list of constraint violation descriptions
     */
    private List<String> evaluateAllConstraintViolations() {
        List<String> violations = new ArrayList<String>();
        if (!hasProcess()) {
            return violations;
        }
        List<ProcessEquipmentInterface> units = getAllUnitOperations();
        for (int i = 0; i < units.size(); i++) {
            ProcessEquipmentInterface equipment = units.get(i);
            EquipmentCapacityStrategy strategy = getStrategyRegistry().findStrategy(equipment);
            if (strategy != null) {
                List<CapacityConstraint> eqViolations = strategy.getViolations(equipment);
                for (CapacityConstraint c : eqViolations) {
                    if (c.isMinimumConstraint()) {
                        violations.add(equipment.getName() + ": " + c.getName() + " (" + c.getCurrentValue() + " < " + c.getMinValue() + ")");
                    } else {
                        violations.add(equipment.getName() + ": " + c.getName() + " (" + c.getCurrentValue() + " > " + c.getMaxValue() + ")");
                    }
                }
            }
        }
        return violations;
    }

    /**
     * Finds the maximum achievable flow at the given inlet pressure.
     *
     * <p>
     * Uses golden section search with a hardcoded outlet pressure of 1.0 bara and a flow range from 0 to 1,000,000 kg/hr.
     * These defaults are intended for quick sensitivity analysis; for precise work, use {@link #findMaximumThroughput}
     * with explicit bounds.
     * </p>
     *
     * @param inletPressure the inlet pressure in bara
     * @return the maximum feasible flow in kg/hr
     */
    private double findMaxFlowAtConditions(double inletPressure) {
        double minFlow = 0.0;
        // kg/hr
        double maxFlow = 1000000.0;
        // bara - typical separator/export
        double outletPressure = 1.0;
        return goldenSectionSearch(inletPressure, outletPressure, minFlow, maxFlow);
    }

    // ==========================================================================
    // Gradient-Based Optimization Methods
    // ==========================================================================
    public double gradientDescentSearch(double inletPressure, double outletPressure, double initialFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimates the gradient of the objective function using finite differences.
     *
     * @param inletPressure inlet pressure in bara
     * @param outletPressure outlet pressure in bara
     * @param flow current flow rate in kg/hr
     * @return estimated gradient
     */
    private double estimateGradient(double inletPressure, double outletPressure, double flow) {
        // Step size for finite difference
        double h = Math.max(flow * 0.001, 1.0);
        double fPlus = evaluateConstrainedObjective(inletPressure, outletPressure, flow + h);
        double fMinus = evaluateConstrainedObjective(inletPressure, outletPressure, flow - h);
        double gradient = (fPlus - fMinus) / (2.0 * h);
        // If both endpoints are heavily penalized (both infeasible), the gradient may
        // be
        // near zero which stalls the optimizer. In this case, use a heuristic: assume
        // decreasing flow is the right direction (more likely to become feasible).
        if (Math.abs(gradient) < 1e-12 && fPlus < 0 && fMinus < 0) {
            // Both infeasible - return a small negative gradient to decrease flow
            return -1.0;
        }
        return gradient;
    }

    /**
     * Evaluates the objective function with adaptive constraint penalty.
     *
     * <p>
     * The penalty magnitude scales with the flow rate so that the penalty always dominates the objective regardless of
     * problem scale.
     * </p>
     *
     * @param inletPressure inlet pressure in bara
     * @param outletPressure outlet pressure in bara
     * @param flow flow rate in kg/hr
     * @return objective value (flow rate with penalty for constraint violations)
     */
    private double evaluateConstrainedObjective(double inletPressure, double outletPressure, double flow) {
        if (flow <= 0) {
            return -Double.MAX_VALUE;
        }
        if (!canAchieveFlow(inletPressure, outletPressure, flow)) {
            // Adaptive quadratic penalty scaled by the flow magnitude itself
            double violation = calculateConstraintViolationMagnitude();
            double penaltyScale = Math.max(flow, 1.0);
            return flow - penaltyScale * violation * violation;
        }
        // Maximize flow when feasible
        return flow;
    }

    /**
     * Calculates the total magnitude of constraint violations.
     *
     * @return sum of squared constraint violations
     */
    private double calculateConstraintViolationMagnitude() {
        double totalViolation = 0.0;
        if (!hasProcess()) {
            return 0.0;
        }
        List<ProcessEquipmentInterface> units = getAllUnitOperations();
        for (int i = 0; i < units.size(); i++) {
            ProcessEquipmentInterface equipment = units.get(i);
            EquipmentCapacityStrategy strategy = getStrategyRegistry().findStrategy(equipment);
            if (strategy != null) {
                List<CapacityConstraint> violations = strategy.getViolations(equipment);
                for (CapacityConstraint c : violations) {
                    double excess = c.getCurrentValue() - c.getMaxValue();
                    if (excess > 0) {
                        // Normalized violation
                        totalViolation += excess / c.getMaxValue();
                    }
                }
            }
        }
        return totalViolation;
    }

    // ==========================================================================
    // Advanced Optimization Methods: Armijo-Wolfe Line Search and BFGS
    // ==========================================================================
    public double gradientDescentArmijoWolfeSearch(double inletPressure, double outletPressure, double initialFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Performs Armijo-Wolfe line search to find step size satisfying both conditions.
     *
     * @param inletPressure inlet pressure in bara
     * @param outletPressure outlet pressure in bara
     * @param flow current flow rate
     * @param direction search direction
     * @param f0 objective at current point
     * @param directionalDerivative gradient dot direction
     * @param initialAlpha initial step size guess
     * @return step size satisfying Armijo-Wolfe conditions, or initial alpha if failed
     */
    private double armijoWolfeLineSearch(double inletPressure, double outletPressure, double flow, double direction, double f0, double directionalDerivative, double initialAlpha) {
        double alphaLo = 0.0;
        // Bounded upper limit instead of MAX_VALUE
        double alphaHi = initialAlpha * 10.0;
        double alpha = initialAlpha;
        double bestAlpha = initialAlpha;
        double bestObjective = f0;
        for (int i = 0; i < maxLineSearchIterations; i++) {
            double newFlow = flow + alpha * direction;
            // Ensure positive flow
            if (newFlow <= 0) {
                alphaHi = alpha;
                alpha = (alphaLo + alphaHi) / 2.0;
                if (alpha < 1e-10) {
                    break;
                }
                continue;
            }
            double fNew = evaluateConstrainedObjective(inletPressure, outletPressure, newFlow);
            // Handle invalid values
            if (Double.isNaN(fNew) || Double.isInfinite(fNew)) {
                alphaHi = alpha;
                alpha = (alphaLo + alphaHi) / 2.0;
                continue;
            }
            // Track best found
            if (fNew > bestObjective) {
                bestAlpha = alpha;
                bestObjective = fNew;
            }
            // Check Armijo condition (sufficient decrease)
            // For maximization: f(new) >= f0 + c1*alpha*grad
            boolean armijoSatisfied = fNew >= f0 + armijoC1 * alpha * directionalDerivative;
            if (!armijoSatisfied) {
                // Step too large, reduce
                alphaHi = alpha;
                alpha = (alphaLo + alphaHi) / 2.0;
                continue;
            }
            // Check Wolfe curvature condition
            double gradNew = estimateGradient(inletPressure, outletPressure, newFlow);
            // Handle invalid gradient
            if (Double.isNaN(gradNew) || Double.isInfinite(gradNew)) {
                // Return best found so far
                return bestAlpha;
            }
            double newDirectionalDerivative = gradNew * direction;
            // For maximization: |grad_new| <= c2 * |grad_old|
            boolean wolfeSatisfied = Math.abs(newDirectionalDerivative) <= wolfeC2 * Math.abs(directionalDerivative);
            if (wolfeSatisfied) {
                // Found acceptable step
                return alpha;
            }
            // Curvature not satisfied
            if (newDirectionalDerivative * direction > 0) {
                // Gradient still positive (for maximization), try larger step
                alphaLo = alpha;
                alpha = Math.min(2.0 * alpha, alphaHi);
            } else {
                // Overshot, reduce step
                alphaHi = alpha;
                alpha = (alphaLo + alphaHi) / 2.0;
            }
            // Check for convergence
            if (alphaHi - alphaLo < 1e-10) {
                break;
            }
        }
        // Return best alpha found
        return bestAlpha > 0 ? bestAlpha : initialAlpha * 0.1;
    }

    public double bfgsSearch(double inletPressure, double outletPressure, double initialFlow, double minFlow, double maxFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setArmijoC1(double c1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWolfeC2(double c2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBfgsGradientTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxLineSearchIterations(int iterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // Sensitivity Analysis Methods
    // ==========================================================================
    public SensitivityResult analyzeSensitivity(double optimalFlow, double inletPressure, double outletPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimates how much flow can increase before hitting a constraint.
     *
     * @param currentFlow current flow rate in kg/hr
     * @param inletPressure inlet pressure in bara
     * @param outletPressure outlet pressure in bara
     * @return estimated flow buffer in kg/hr
     */
    private double estimateFlowBuffer(double currentFlow, double inletPressure, double outletPressure) {
        // 1% increase
        double testFlow = currentFlow * 1.01;
        int steps = 0;
        int maxSteps = 50;
        while (canAchieveFlow(inletPressure, outletPressure, testFlow) && steps < maxSteps) {
            testFlow *= 1.01;
            steps++;
        }
        return testFlow - currentFlow;
    }

    public Map<String, Double> calculateShadowPrices(double optimalFlow, double inletPressure, double outletPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // FlowRateOptimizer Integration
    // ==========================================================================
    public FlowRateOptimizer createFlowRateOptimizer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowRateOptimizer generateComprehensiveLiftCurve(String feedStreamName, double[] inletPressures, double outletPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==========================================================================
    // ProcessConstraintEvaluator Integration
    // ==========================================================================
    /**
     * Constraint evaluator for caching and sensitivity analysis.
     */
    private transient ProcessConstraintEvaluator constraintEvaluator;

    public ProcessConstraintEvaluator getConstraintEvaluator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessConstraintEvaluator.ConstraintEvaluationResult evaluateConstraintsWithCache() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> calculateFlowSensitivities(double baseFlowRate, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double estimateMaximumFlow(double currentFlowRate, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Helper methods for process manipulation
    /**
     * Sets the feed flow rate.
     *
     * <p>
     * If a feed stream name is specified via {@link #setFeedStreamName(String)}, that stream will be used. Otherwise, the
     * first unit operation is assumed to be the feed stream.
     * </p>
     *
     * @param flowKgPerHr flow rate in kg/hr
     */
    private void setFeedFlowRate(double flowKgPerHr) {
        ProcessEquipmentInterface feedUnit = getFeedStream();
        if (feedUnit != null && feedUnit.getFluid() != null) {
            feedUnit.getFluid().setTotalFlowRate(flowKgPerHr, "kg/hr");
        }
    }

    /**
     * Sets the inlet pressure.
     *
     * @param pressureBara pressure in bara
     */
    private void setInletPressure(double pressureBara) {
        ProcessEquipmentInterface feedUnit = getFeedStream();
        if (feedUnit != null && feedUnit.getFluid() != null) {
            feedUnit.getFluid().setPressure(pressureBara, "bara");
        }
    }

    /**
     * Gets the feed stream being used for optimization.
     *
     * <p>
     * If a feed stream name is specified, finds that stream by name. Otherwise, returns the first unit operation.
     * </p>
     *
     * @return the feed stream, or null if not found
     */
    private ProcessEquipmentInterface getFeedStream() {
        List<ProcessEquipmentInterface> units = getAllUnitOperations();
        if (units.isEmpty()) {
            return null;
        }
        // If feed stream name is specified, find it
        if (feedStreamName != null && !feedStreamName.isEmpty()) {
            for (ProcessEquipmentInterface unit : units) {
                if (feedStreamName.equals(unit.getName())) {
                    return unit;
                }
            }
            logger.warn("Feed stream '{}' not found, using first unit operation", feedStreamName);
        }
        // Default to first unit operation
        return units.get(0);
    }

    public ProcessOptimizationEngine setFeedStreamName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFeedStreamName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Sets inlet conditions.
     *
     * @param pressure the inlet pressure in bara
     * @param temperature the inlet temperature in Kelvin
     * @param waterCut the water cut fraction
     * @param gor the gas-oil ratio
     */
    private void setInletConditions(double pressure, double temperature, double waterCut, double gor) {
        // Simplified - actual implementation would modify fluid composition
        setInletPressure(pressure);
        // Additional composition changes based on waterCut and GOR would go here
    }

    /**
     * Gets the outlet stream used for optimization.
     *
     * <p>
     * If {@link #setOutletStreamName(String)} was called, returns that stream. Otherwise returns the last unit operation
     * in the process.
     * </p>
     *
     * @return the outlet stream, or null if not found
     */
    private ProcessEquipmentInterface getOutletStream() {
        List<ProcessEquipmentInterface> units = getAllUnitOperations();
        if (units.isEmpty()) {
            return null;
        }
        // If outlet stream name is specified, find it
        if (outletStreamName != null && !outletStreamName.isEmpty()) {
            for (ProcessEquipmentInterface unit : units) {
                if (outletStreamName.equals(unit.getName())) {
                    return unit;
                }
            }
            logger.warn("Outlet stream '{}' not found, using last unit operation", outletStreamName);
        }
        // Default to last unit operation
        return units.get(units.size() - 1);
    }

    public ProcessOptimizationEngine setOutletStreamName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getOutletStreamName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the outlet pressure from the configured outlet stream.
     *
     * @return outlet pressure in bara, or 0.0 if no outlet stream found
     */
    private double getOutletPressure() {
        ProcessEquipmentInterface outletUnit = getOutletStream();
        if (outletUnit != null && outletUnit.getFluid() != null) {
            return outletUnit.getFluid().getPressure("bara");
        }
        return 0.0;
    }

    public double getOutletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletFlowRate(String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Configuration methods
    public ProcessSystem getProcessSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProcessSystem(ProcessSystem processSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SearchAlgorithm getSearchAlgorithm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSearchAlgorithm(SearchAlgorithm algorithm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnforceConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnforceConstraints(boolean enforce) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearCache() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Inner classes for results
    /**
     * Result of an optimization run.
     */
    public static class OptimizationResult implements Serializable {

        private static final long serialVersionUID = 2L;

        private String objective;

        private double optimalValue;

        private boolean converged;

        private String errorMessage;

        private String bottleneck;

        private List<String> constraintViolations = new ArrayList<String>();

        private SensitivityResult sensitivity;

        private double inletPressure;

        private double outletPressure;

        public String getObjective() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setObjective(String objective) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOptimalValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setOptimalValue(double optimalValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isConverged() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setConverged(boolean converged) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getErrorMessage() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setErrorMessage(String errorMessage) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getBottleneck() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setBottleneck(String bottleneck) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getConstraintViolations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setConstraintViolations(List<String> violations) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SensitivityResult getSensitivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setSensitivity(SensitivityResult sensitivity) {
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

        public boolean isNearCapacity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAvailableMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Constraint report for entire process.
     */
    public static class ConstraintReport implements Serializable {

        private static final long serialVersionUID = 1L;

        private List<EquipmentConstraintStatus> equipmentStatuses = new ArrayList<EquipmentConstraintStatus>();

        public void addEquipmentStatus(EquipmentConstraintStatus status) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<EquipmentConstraintStatus> getEquipmentStatuses() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EquipmentConstraintStatus getBottleneck() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Constraint status for single equipment.
     */
    public static class EquipmentConstraintStatus implements Serializable {

        private static final long serialVersionUID = 1L;

        private String equipmentName;

        private String equipmentType;

        private double utilization;

        private boolean withinLimits;

        private String bottleneckConstraint;

        private List<CapacityConstraint> constraints = new ArrayList<CapacityConstraint>();

        public String getEquipmentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEquipmentName(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getEquipmentType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEquipmentType(String type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setUtilization(double utilization) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isWithinLimits() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWithinLimits(boolean withinLimits) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getBottleneckConstraint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setBottleneckConstraint(String constraint) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<CapacityConstraint> getConstraints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setConstraints(List<CapacityConstraint> constraints) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Lift curve data container.
     */
    public static class LiftCurveData implements Serializable {

        private static final long serialVersionUID = 1L;

        private List<LiftCurvePoint> points = new ArrayList<LiftCurvePoint>();

        public void addPoint(LiftCurvePoint point) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<LiftCurvePoint> getPoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int size() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Single point on a lift curve.
     */
    public static class LiftCurvePoint implements Serializable {

        private static final long serialVersionUID = 1L;

        private double inletPressure;

        private double temperature;

        private double waterCut;

        private double gor;

        private double maxFlowRate;

        public double getInletPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setInletPressure(double pressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTemperature(double temp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWaterCut() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWaterCut(double wc) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getGOR() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setGOR(double gor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxFlowRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setMaxFlowRate(double flow) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Sensitivity analysis result.
     */
    public static class SensitivityResult implements Serializable {

        private static final long serialVersionUID = 1L;

        private double baseFlow;

        private double flowGradient;

        private String tightestConstraint;

        private double tightestMargin;

        private double flowBuffer;

        private Map<String, Double> constraintMargins = new HashMap<String, Double>();

        public double getBaseFlow() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setBaseFlow(double baseFlow) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFlowGradient() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowGradient(double flowGradient) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getTightestConstraint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTightestConstraint(String tightestConstraint) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTightestMargin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTightestMargin(double tightestMargin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFlowBuffer() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowBuffer(double flowBuffer) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getConstraintMargins() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setConstraintMargins(Map<String, Double> constraintMargins) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isAtCapacity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getBottleneckEquipment() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // ==========================================================================
    // ADJUSTER INTEGRATION
    // ==========================================================================
    public List<neqsim.process.equipment.util.Adjuster> getAdjusters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<neqsim.process.equipment.util.Adjuster> disableAdjusters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void enableAdjusters(List<neqsim.process.equipment.util.Adjuster> adjusters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimizeWithAdjustersDisabled(double inletPressure, double outletPressure, double minFlow, double maxFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.util.Adjuster createFlowAdjuster(String name, String feedStreamName, String targetEquipmentName, String targetVariable, double targetValue, String targetUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimizeWithAdjusterTargets(double inletPressure, double outletPressure, double minFlow, double maxFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks if all Adjusters can converge at the given flow rate.
     *
     * @param flowRate flow rate to test in kg/hr
     * @return true if all Adjusters converge
     */
    private boolean checkAdjusterConvergence(double flowRate) {
        if (!hasProcess()) {
            return true;
        }
        // Set the flow rate
        setFeedFlowRate(flowRate);
        // Run the process with Adjusters active
        try {
            runSimulation();
        } catch (Exception e) {
            logger.debug("Process failed at flow rate {}: {}", flowRate, e.getMessage());
            return false;
        }
        // Check if all Adjusters converged
        for (neqsim.process.equipment.util.Adjuster adj : getAdjusters()) {
            if (adj.isActive() && !adj.solved()) {
                return false;
            }
        }
        return true;
    }
}
