package neqsim.process.util.optimizer;

import neqsim.process.processmodel.ProcessSystem;

/**
 * Unified constraint interface for process optimization.
 *
 * <p>
 * This interface provides a common contract for constraints used by both internal NeqSim optimizers
 * ({@link ProductionOptimizer}, {@link ProcessOptimizationEngine}) and external optimizers (SciPy, NLopt, Pyomo, etc.)
 * through {@link ProcessSimulationEvaluator}.
 * </p>
 *
 * <p>
 * All constraint types in the system implement this interface:
 * </p>
 * <ul>
 * <li>{@link ProductionOptimizer.OptimizationConstraint} — functional constraints on process-level metrics</li>
 * <li>{@link ProcessSimulationEvaluator.ConstraintDefinition} — NLP-style bounds for external optimizers</li>
 * <li>Equipment capacity constraints via {@link CapacityConstraintAdapter}</li>
 * </ul>
 *
 * <p>
 * <strong>Convention:</strong> margin is positive when satisfied, negative when violated.
 * {@code margin(process) &gt;= 0} means the constraint is satisfied.
 * </p>
 *
 * <p>
 * <strong>Example for external SciPy optimizer:</strong>
 * </p>
 *
 * <pre>
 * // Java side: build constraint vector from ProcessConstraint list
 * List&lt;ProcessConstraint&gt; allConstraints = evaluator.getAllProcessConstraints();
 * double[] margins = new double[allConstraints.size()];
 * for (int i = 0; i &lt; allConstraints.size(); i++) {
 *   margins[i] = allConstraints.get(i).margin(process);
 * }
 * // margins array is the g(x) &gt;= 0 vector for NLP solvers
 * </pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 * @see ProductionOptimizer.OptimizationConstraint
 * @see ProcessSimulationEvaluator.ConstraintDefinition
 * @see CapacityConstraintAdapter
 * @see ConstraintPenaltyCalculator
 */
public interface ProcessConstraint {

    /**
     * Returns the name of this constraint.
     *
     * @return constraint name, never null
     */
    String getName();

    /**
     * Computes the constraint margin for the given process state.
     *
     * <p>
     * Convention:
     * </p>
     * <ul>
     * <li>margin &gt;= 0 means the constraint is satisfied</li>
     * <li>margin &lt; 0 means the constraint is violated (more negative = worse)</li>
     * </ul>
     *
     * @param process the process system in its current state (already run)
     * @return constraint margin (positive = satisfied, negative = violated)
     */
    double margin(ProcessSystem process);

    default boolean isSatisfied(ProcessSystem process) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the severity of this constraint.
     *
     * <p>
     * Uses the unified {@link ConstraintSeverityLevel} enum that maps across all constraint types.
     * </p>
     *
     * @return constraint severity level
     */
    ConstraintSeverityLevel getSeverityLevel();

    /**
     * Returns the penalty weight for this constraint.
     *
     * <p>
     * Higher weight means constraint violations are penalized more strongly in penalty-based optimization methods.
     * </p>
     *
     * @return penalty weight (non-negative)
     */
    double getPenaltyWeight();

    default double penalty(ProcessSystem process) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default boolean isHard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
