package neqsim.process.util.report.safety;

/**
 * Represents the severity level of a deviation detected in a safety report.
 */
public enum SeverityLevel {

    /**
     * Metric is within acceptable limits.
     */
    NORMAL,
    /**
     * Metric is drifting towards the configured limits.
     */
    WARNING,
    /**
     * Metric is outside the configured limits and requires immediate action.
     */
    CRITICAL;

    public SeverityLevel combine(SeverityLevel other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
