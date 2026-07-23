package neqsim.process.processmodel.dexpi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Describes validation profiles for round-tripping DEXPI data through NeqSim.
 *
 * <p>
 * The minimal runnable profile validates that a process contains runnable {@link DexpiStream} segments (with line/fluid
 * references and operating conditions), tagged equipment and at least one piece of equipment alongside the piping
 * network.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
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
