package neqsim.process.mechanicaldesign.separator.conformity;

import java.io.Serializable;

/**
 * Result of a single conformity check against a design standard.
 *
 * <p>
 * Each check evaluates an actual operating value against a limit from a named standard (e.g., TR3500). The result
 * includes the check name, the internal it applies to (if any), the actual value, the limit, and a pass/warning/fail
 * status.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ConformityResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Status of a conformity check.
     */
    public enum Status {

        /**
         * Actual value is within the acceptable range.
         */
        PASS,
        /**
         * Actual value is close to the limit (within warning threshold).
         */
        WARNING,
        /**
         * Actual value exceeds the limit.
         */
        FAIL,
        /**
         * Check could not be evaluated (missing data or not applicable).
         */
        NOT_APPLICABLE
    }

    /**
     * Direction of the limit check.
     */
    public enum LimitDirection {

        /**
         * Actual value must be BELOW the limit (e.g., K-factor, momentum).
         */
        MAXIMUM,
        /**
         * Actual value must be ABOVE the limit (e.g., drainage head, retention time).
         */
        MINIMUM
    }

    private final String checkName;

    private final String standard;

    private final String internalType;

    private final double actualValue;

    private final double limitValue;

    private final String unit;

    private final Status status;

    private final LimitDirection direction;

    private final String description;

    /**
     * Constructs a ConformityResult.
     *
     * @param checkName short identifier for the check (e.g., "k-factor", "inlet-momentum")
     * @param standard the conformity standard (e.g., "TR3500", "API-12J")
     * @param internalType the internal this check applies to (e.g., "mesh-pad", "demisting-cyclones") or empty string for
     * vessel-level checks
     * @param actualValue the calculated actual value
     * @param limitValue the acceptance limit from the standard
     * @param unit the engineering unit (e.g., "m/s", "Pa", "mm")
     * @param direction whether the limit is a maximum or minimum
     * @param description human-readable description of the check
     */
    public ConformityResult(String checkName, String standard, String internalType, double actualValue, double limitValue, String unit, LimitDirection direction, String description) {
        this.checkName = checkName;
        this.standard = standard;
        this.internalType = internalType;
        this.actualValue = actualValue;
        this.limitValue = limitValue;
        this.unit = unit;
        this.direction = direction;
        this.description = description;
        this.status = evaluateStatus(actualValue, limitValue, direction);
    }

    public static ConformityResult notApplicable(String checkName, String standard, String reason) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates the status based on actual value, limit, and direction.
     *
     * @param actual the actual value
     * @param limit the limit value
     * @param dir the direction (MAXIMUM or MINIMUM)
     * @return the evaluated status
     */
    private static Status evaluateStatus(double actual, double limit, LimitDirection dir) {
        if (Double.isNaN(actual) || Double.isNaN(limit)) {
            return Status.NOT_APPLICABLE;
        }
        double warningThreshold = 0.9;
        if (dir == LimitDirection.MAXIMUM) {
            if (actual > limit) {
                return Status.FAIL;
            } else if (actual > limit * warningThreshold) {
                return Status.WARNING;
            }
            return Status.PASS;
        } else {
            // MINIMUM: actual must be >= limit
            if (actual < limit) {
                return Status.FAIL;
            } else if (actual < limit * (1.0 + (1.0 - warningThreshold))) {
                return Status.WARNING;
            }
            return Status.PASS;
        }
    }

    public String getCheckName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStandard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getInternalType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLimitValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Status getStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LimitDirection getDirection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPassed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
