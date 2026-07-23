package neqsim.process.automation;

import java.io.Serializable;
import com.google.gson.JsonObject;

/**
 * Outcome of a
 * {@link WriteValidator#validate(neqsim.process.equipment.ProcessEquipmentInterface, String, double, String) write
 * validation}. Carries a pass/fail flag together with a structured reason that can be returned to the calling agent as
 * JSON.
 *
 * <p>
 * Use the static factory methods {@link #ok()} for a passing check and {@link #fail(String, String)} or
 * {@link #warn(String, String)} for a failure or warning. The {@code severity} field distinguishes hard rejections
 * ({@code ERROR}) from soft hints ({@code WARNING}) — only {@code ERROR}-level results abort a transactional batch.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public final class WriteValidationResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Severity classification for a validation result.
     */
    public enum Severity {

        /**
         * Validation passed.
         */
        OK,
        /**
         * Soft warning: write is applied but the agent is informed of an unusual value.
         */
        WARNING,
        /**
         * Hard rejection: the write is refused and any enclosing batch is rolled back.
         */
        ERROR
    }

    private static final WriteValidationResult OK_INSTANCE = new WriteValidationResult(Severity.OK, null, null);

    private final Severity severity;

    private final String code;

    private final String message;

    /**
     * Creates a validation result.
     *
     * @param severity the severity classification; never null
     * @param code a short machine-readable code such as {@code "OUTLET_PRESSURE_BELOW_INLET"}, or {@code null} for
     * {@link Severity#OK}
     * @param message a human-readable explanation, or {@code null} for {@link Severity#OK}
     */
    public WriteValidationResult(Severity severity, String code, String message) {
        if (severity == null) {
            throw new IllegalArgumentException("severity must not be null");
        }
        this.severity = severity;
        this.code = code;
        this.message = message;
    }

    public static WriteValidationResult ok() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static WriteValidationResult fail(String code, String message) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static WriteValidationResult warn(String code, String message) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Severity getSeverity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAllowed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
