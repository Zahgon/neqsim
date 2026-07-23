package neqsim.process.util.optimizer;

import neqsim.process.equipment.capacity.CapacityConstraint;

/**
 * Unified severity level for all constraint types in the optimization framework.
 *
 * <p>
 * This enum provides a common 4-level severity classification that maps between:
 * </p>
 * <ul>
 * <li>{@link CapacityConstraint.ConstraintSeverity} — equipment-level (CRITICAL/HARD/SOFT/ADVISORY)</li>
 * <li>{@link ProductionOptimizer.ConstraintSeverity} — optimizer-level (HARD/SOFT)</li>
 * <li>{@link ProcessSimulationEvaluator.ConstraintDefinition#isHard()} — boolean flag</li>
 * </ul>
 *
 * <p>
 * <strong>Optimizer behavior by level:</strong>
 * </p>
 * <table>
 * <caption>Constraint severity levels and optimizer behavior</caption>
 * <tr>
 * <th>Level</th>
 * <th>Optimizer Impact</th>
 * <th>Example</th>
 * </tr>
 * <tr>
 * <td>CRITICAL</td>
 * <td>Solution rejected; optimizer may abort</td>
 * <td>Compressor surge, overspeed trip</td>
 * </tr>
 * <tr>
 * <td>HARD</td>
 * <td>Solution marked infeasible</td>
 * <td>Design capacity, max power</td>
 * </tr>
 * <tr>
 * <td>SOFT</td>
 * <td>Penalty applied to objective</td>
 * <td>Recommended operating range</td>
 * </tr>
 * <tr>
 * <td>ADVISORY</td>
 * <td>No optimization impact; reporting only</td>
 * <td>Turndown ratio, design deviation</td>
 * </tr>
 * </table>
 *
 * @author NeqSim Development Team
 * @version 1.0
 * @see ProcessConstraint
 */
public enum ConstraintSeverityLevel {

    /**
     * Critical violation — equipment damage or safety hazard. Optimizer must stop or reject solution immediately.
     */
    CRITICAL,
    /**
     * Hard violation — solution is infeasible if violated. Optimizer marks solution as infeasible.
     */
    HARD,
    /**
     * Soft violation — undesirable but acceptable. Optimizer applies penalty to objective function.
     */
    SOFT,
    /**
     * Advisory — informational only with no optimization impact. Used for reporting and monitoring.
     */
    ADVISORY;

    public static ConstraintSeverityLevel fromCapacitySeverity(CapacityConstraint.ConstraintSeverity severity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ConstraintSeverityLevel fromOptimizerSeverity(ProductionOptimizer.ConstraintSeverity severity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ConstraintSeverityLevel fromIsHard(boolean isHard) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionOptimizer.ConstraintSeverity toOptimizerSeverity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint.ConstraintSeverity toCapacitySeverity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean toIsHard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
