package neqsim.process.processmodel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Describes validation profiles for round-tripping DEXPI data through NeqSim.
 */
public final class DexpiRoundTripProfile {

    private final String name;

    private DexpiRoundTripProfile(String name) {
        this.name = name;
    }

    public static DexpiRoundTripProfile minimalRunnableProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValidationResult validate(ProcessSystem processSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Profile validation result.
     */
    public static final class ValidationResult {

        private final boolean successful;

        private final List<String> violations;

        private ValidationResult(boolean successful, List<String> violations) {
            this.successful = successful;
            this.violations = violations;
        }

        public boolean isSuccessful() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getViolations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static final class Holder {

        private static final DexpiRoundTripProfile MINIMAL_RUNNABLE = new DexpiRoundTripProfile("minimalRunnable");

        private Holder() {
        }
    }
}
