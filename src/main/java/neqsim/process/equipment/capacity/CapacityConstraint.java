package neqsim.process.equipment.capacity;

import java.io.Serializable;
import java.util.function.DoubleSupplier;

/**
 * Represents a capacity constraint for process equipment.
 *
 * <p>
 * A capacity constraint defines a limit on equipment operation, such as maximum speed, flow rate, or load factor. It
 * tracks the current value, design value, and maximum allowable value, and calculates utilization as a percentage of
 * design capacity.
 * </p>
 *
 * <p>
 * Example usage:
 * </p>
 *
 * <pre>
 * CapacityConstraint speedConstraint = new CapacityConstraint("speed", "RPM", ConstraintType.HARD)
 *     .setDesignValue(10000.0).setMaxValue(11000.0).setWarningThreshold(0.9)
 *     .setValueSupplier(() -&gt; compressor.getSpeed());
 * </pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class CapacityConstraint implements Serializable {

    /**
     * Serialization version.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Maximum utilization value returned by {@link #getUtilization()}. Caps extreme values (e.g., when design value is
     * near zero or current value is far beyond design) to prevent unbounded utilization percentages that confuse
     * optimization and reporting.
     */
    private static final double MAX_UTILIZATION = 9.99;

    /**
     * Enum defining the type of capacity constraint.
     */
    public enum ConstraintType {

        /**
         * Hard constraint that cannot be exceeded (e.g., max speed, surge limit). Exceeding this constraint causes
         * equipment failure or trip.
         */
        HARD,
        /**
         * Soft constraint that can be temporarily exceeded (e.g., design flow rate). Exceeding this constraint may reduce
         * equipment life or efficiency.
         */
        SOFT,
        /**
         * Design basis value for information only. Used for reporting and optimization guidance.
         */
        DESIGN
    }

    /**
     * Enum defining the severity level of constraint violations.
     *
     * <p>
     * Used by the optimizer to determine how to handle constraint violations:
     * <ul>
     * <li>CRITICAL: Equipment damage or safety hazard - optimization must stop</li>
     * <li>HARD: Exceeds design limits - marks solution as infeasible</li>
     * <li>SOFT: Exceeds recommended limits - applies penalty to objective</li>
     * <li>ADVISORY: Information only - no impact on optimization</li>
     * </ul>
     */
    public enum ConstraintSeverity {

        /**
         * Critical violation - exceeding causes equipment damage or safety hazard. Examples: surge, overspeed,
         * over-temperature. Optimizer must stop immediately when this is violated.
         */
        CRITICAL,
        /**
         * Hard violation - exceeding means solution is infeasible. Examples: design capacity, maximum power. Optimizer
         * marks solution as infeasible.
         */
        HARD,
        /**
         * Soft violation - exceeding is undesirable but acceptable. Examples: efficiency targets, recommended operating
         * range. Optimizer applies penalty to objective function.
         */
        SOFT,
        /**
         * Advisory only - information for reporting. Examples: turndown ratio, design point deviation. No impact on
         * optimization.
         */
        ADVISORY
    }

    /**
     * Name of the constraint (e.g., "speed", "gasLoadFactor").
     */
    private final String name;

    /**
     * Unit of measurement (e.g., "RPM", "m/s", "kW").
     */
    private final String unit;

    /**
     * Override unit for mutable unit changes.
     */
    private String unitOverride = null;

    /**
     * Type of constraint (HARD, SOFT, or DESIGN).
     */
    private final ConstraintType type;

    /**
     * Severity level for optimization (CRITICAL, HARD, SOFT, ADVISORY).
     */
    private ConstraintSeverity severity = ConstraintSeverity.HARD;

    /**
     * Design/rated value for this constraint.
     */
    private double designValue = Double.MAX_VALUE;

    /**
     * Absolute maximum value (for HARD constraints).
     */
    private double maxValue = Double.MAX_VALUE;

    /**
     * Minimum required value (for constraints like residence time).
     */
    private double minValue = 0.0;

    /**
     * Fraction of design value that triggers a warning (e.g., 0.9 = 90%).
     */
    private double warningThreshold = 0.9;

    /**
     * Supplier function to get current value from equipment. Marked transient because lambdas/method references are not
     * serializable. After deserialization, this will be null and the cached currentValue will be used instead.
     */
    private transient DoubleSupplier valueSupplier;

    /**
     * Cached current value (updated when getCurrentValue() is called).
     */
    private double currentValue = 0.0;

    /**
     * Description of the constraint for documentation.
     */
    private String description = "";

    /**
     * Whether this constraint is enabled for capacity analysis.
     */
    private boolean enabled = true;

    /**
     * Describes the source of the design value used in this constraint.
     *
     * <p>
     * Typical values:
     * </p>
     * <ul>
     * <li>"equipment" — set directly on the equipment object via API</li>
     * <li>"designCapacities" — supplied via JSON designCapacities input</li>
     * <li>"mechanicalDesign" — derived from mechanical design calculations</li>
     * <li>"default" — a strategy-level default (not from actual equipment data)</li>
     * <li>"not_set" — no design value has been provided</li>
     * </ul>
     */
    private String dataSource = "not_set";

    /**
     * Marginal economic value (shadow price) of relaxing this constraint.
     *
     * <p>
     * The shadow price is the incremental objective improvement obtained per unit of additional capacity when this
     * constraint is binding — for example currency-per-day gained per extra unit of design rate, or per percentage point
     * of utilisation headroom unlocked. It is zero by default and is populated by a debottlenecking study (see
     * {@code neqsim.process.optimization.valuechain.DebottleneckingAdvisor}). A non-binding constraint has a shadow price
     * of zero.
     * </p>
     */
    private double shadowPrice = 0.0;

    /**
     * Creates a new capacity constraint.
     *
     * @param name the name of the constraint
     * @param unit the unit of measurement
     * @param type the constraint type (HARD, SOFT, or DESIGN)
     */
    public CapacityConstraint(String name, String unit, ConstraintType type) {
        this.name = name;
        this.unit = unit;
        this.type = type;
    }

    /**
     * Creates a new capacity constraint with default type SOFT and empty unit.
     *
     * <p>
     * This constructor is a convenience for building constraints where the unit and type can be set later using the
     * fluent API.
     * </p>
     *
     * @param name the name of the constraint
     */
    public CapacityConstraint(String name) {
        this.name = name;
        this.unit = "";
        this.type = ConstraintType.SOFT;
    }

    public CapacityConstraint setDesignValue(double designValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setMaxValue(double maxValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setMinValue(double minValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setWarningThreshold(double warningThreshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setSeverity(ConstraintSeverity severity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ConstraintSeverity getSeverity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCriticalViolation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setValueSupplier(DoubleSupplier supplier) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setDescription(String description) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setCurrentValue(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setUnit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCurrentValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUtilizationPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isViolated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isHardLimitExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isNearLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMarginPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Getters
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ConstraintType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDisplayDesignValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMinimumConstraint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWarningThreshold() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDataSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setDataSource(String dataSource) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShadowPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint setShadowPrice(double shadowPrice) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
