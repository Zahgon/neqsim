package neqsim.process.equipment.pipeline.twophasepipe.numerics;

/**
 * Conservative state limiters for transient two-fluid numerics.
 */
public final class ConservativeStateLimiter {

    private static final double EPS = 1e-12;

    private ConservativeStateLimiter() {
    }

    public static void enforceThreePhaseMassPositivity(double[] state, double[] fallback) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static boolean hasNonFinite(double[] state) {
        for (double value : state) {
            if (!Double.isFinite(value)) {
                return true;
            }
        }
        return false;
    }

    private static void restoreFiniteFallback(double[] state, double[] fallback) {
        if (fallback != null) {
            int n = Math.min(state.length, fallback.length);
            boolean fallbackFinite = true;
            for (int i = 0; i < n; i++) {
                if (!Double.isFinite(fallback[i])) {
                    fallbackFinite = false;
                    break;
                }
            }
            if (fallbackFinite) {
                System.arraycopy(fallback, 0, state, 0, n);
                for (int i = n; i < state.length; i++) {
                    if (!Double.isFinite(state[i])) {
                        state[i] = 0.0;
                    }
                }
                return;
            }
        }
        for (int i = 0; i < state.length; i++) {
            if (!Double.isFinite(state[i])) {
                state[i] = 0.0;
            }
        }
    }

    private static void redistributePositiveMass(double[] state, int massCount, double totalMass, double positiveMass) {
        double massScale = totalMass / positiveMass;
        for (int i = 0; i < massCount; i++) {
            double oldMass = state[i];
            double newMass = oldMass > 0.0 ? oldMass * massScale : 0.0;
            int momentumIndex = i + 3;
            if (momentumIndex < state.length) {
                if (oldMass > EPS && Double.isFinite(state[momentumIndex])) {
                    state[momentumIndex] *= newMass / oldMass;
                } else {
                    state[momentumIndex] = 0.0;
                }
            }
            state[i] = newMass;
        }
    }

    private static boolean fallbackHasPositiveMass(double[] fallback, int massCount) {
        if (fallback == null || fallback.length < massCount) {
            return false;
        }
        double totalMass = 0.0;
        for (int i = 0; i < massCount; i++) {
            if (!Double.isFinite(fallback[i]) || fallback[i] < 0.0) {
                return false;
            }
            totalMass += fallback[i];
        }
        return totalMass > EPS;
    }

    private static void zeroMassAndMomentum(double[] state, int massCount) {
        for (int i = 0; i < massCount; i++) {
            state[i] = 0.0;
            int momentumIndex = i + 3;
            if (momentumIndex < state.length) {
                state[momentumIndex] = 0.0;
            }
        }
    }
}
