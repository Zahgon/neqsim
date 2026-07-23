package neqsim.mcp.model;

import com.google.gson.JsonObject;

/**
 * A diagnostic issue found during validation or simulation.
 *
 * <p>
 * Unifies the issue format used by {@code Validator.Issue} and {@code SimulationResult.ErrorDetail} into a single model
 * for MCP responses. Each issue has a severity, machine-readable code, human-readable message, and an optional
 * remediation hint.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class DiagnosticIssue {

    private final String severity;

    private final String code;

    private final String message;

    private final String remediation;

    /**
     * Creates a diagnostic issue.
     *
     * @param severity "error" or "warning"
     * @param code machine-readable issue code (e.g., "UNKNOWN_COMPONENT")
     * @param message human-readable description
     * @param remediation how to fix the issue, or null
     */
    public DiagnosticIssue(String severity, String code, String message, String remediation) {
        this.severity = severity;
        this.code = code;
        this.message = message;
        this.remediation = remediation;
    }

    public static DiagnosticIssue error(String code, String message, String remediation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DiagnosticIssue warning(String code, String message, String remediation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSeverity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRemediation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
