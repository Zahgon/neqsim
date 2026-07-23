package neqsim.process.materials;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Result from one material degradation or compatibility mechanism check.
 *
 * <p>
 * Examples include CO2 corrosion, sour service, chloride SCC, oxygen corrosion, dense CO2, hydrogen embrittlement,
 * HTHA, ammonia SCC, CUI, erosion-corrosion, MIC, galvanic corrosion, and fatigue/FIV screening.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class DamageMechanismAssessment implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Mechanism name.
     */
    private final String mechanism;

    /**
     * Standard or recommended practice used for the assessment.
     */
    private final String standard;

    /**
     * Status string: PASS, WARNING, FAIL, or INFO.
     */
    private final String status;

    /**
     * Severity string: LOW, MEDIUM, HIGH, or CRITICAL.
     */
    private final String severity;

    /**
     * Human-readable finding message.
     */
    private final String message;

    /**
     * Recommended action or mitigation.
     */
    private final String recommendation;

    /**
     * Calculation details and trace values.
     */
    private final Map<String, Object> details = new LinkedHashMap<String, Object>();

    /**
     * Creates a mechanism assessment.
     *
     * @param mechanism mechanism name
     * @param standard standard or recommended practice
     * @param status assessment status
     * @param severity severity level
     * @param message finding message
     * @param recommendation recommended action
     */
    public DamageMechanismAssessment(String mechanism, String standard, String status, String severity, String message, String recommendation) {
        this.mechanism = mechanism == null ? "" : mechanism;
        this.standard = standard == null ? "" : standard;
        this.status = status == null ? "INFO" : status;
        this.severity = severity == null ? "LOW" : severity;
        this.message = message == null ? "" : message;
        this.recommendation = recommendation == null ? "" : recommendation;
    }

    public static DamageMechanismAssessment pass(String mechanism, String standard, String message, String recommendation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DamageMechanismAssessment info(String mechanism, String standard, String message, String recommendation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DamageMechanismAssessment warning(String mechanism, String standard, String severity, String message, String recommendation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DamageMechanismAssessment fail(String mechanism, String standard, String severity, String message, String recommendation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DamageMechanismAssessment addDetail(String key, Object value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMechanism() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStandard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFailing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWarning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
