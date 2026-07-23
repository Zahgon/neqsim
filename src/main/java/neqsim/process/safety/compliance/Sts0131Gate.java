package neqsim.process.safety.compliance;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.GsonBuilder;
import neqsim.process.safety.depressurization.STS0131AcceptanceResult;
import neqsim.process.safety.risk.sis.nog070.Nog070SilDetermination;
import neqsim.process.safety.rupture.TrappedLiquidFireRuptureResult;

/**
 * Generalised STS-0131 acceptance gate.
 *
 * <p>
 * Equinor's STS-0131 ("Safety technology - supplementary requirements") gates a range of process safety result types -
 * not only depressurisation. This class consolidates several pass/fail checks (depressurisation, PSV sizing margin,
 * MDMT, trapped-liquid rupture, SIL versus NOG 070 minimum) into a single, traceable verdict.
 * </p>
 *
 * <p>
 * Each check is optional: only the checks explicitly added produce findings. The overall gate passes only when every
 * configured check passes.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class Sts0131Gate implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Severity of an STS-0131 finding.
     */
    public enum Severity {

        /**
         * Acceptance criterion met.
         */
        PASS,
        /**
         * Acceptance criterion not met but not safety critical.
         */
        WARNING,
        /**
         * Acceptance criterion not met and safety critical.
         */
        FAIL
    }

    /**
     * A single STS-0131 finding.
     */
    public static class Finding implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String checkName;

        private final Severity severity;

        private final String message;

        /**
         * Creates a finding.
         *
         * @param checkName short identifier for the check (e.g. "Depressurisation")
         * @param severity {@link Severity}
         * @param message human readable description
         */
        public Finding(String checkName, Severity severity, String message) {
            this.checkName = checkName;
            this.severity = severity;
            this.message = message;
        }

        public String getCheckName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Severity getSeverity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getMessage() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final List<Finding> findings = new ArrayList<Finding>();

    public Sts0131Gate addDepressurisation(STS0131AcceptanceResult result) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Sts0131Gate addPsvSizingMargin(double requiredAreaIn2, double selectedAreaIn2, double requiredMargin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Sts0131Gate addMdmt(double minimumWallTemperatureC, double designMdmtC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Sts0131Gate addTrappedLiquidRupture(TrappedLiquidFireRuptureResult result) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Sts0131Gate addSil(Nog070SilDetermination sil) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Sts0131Gate addCustom(String checkName, boolean ok, String message) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Finding> getFindings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAcceptable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int countFailures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
