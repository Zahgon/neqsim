package neqsim.thermo;

/**
 * ThermodynamicModelSettings interface.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public interface ThermodynamicModelSettings extends java.io.Serializable {

    /**
     * Constant <code>phaseFractionMinimumLimit=1e-12</code>.
     */
    static double phaseFractionMinimumLimit = 1e-12;

    /**
     * Constant <code>MAX_NUMBER_OF_COMPONENTS=200</code>.
     */
    int MAX_NUMBER_OF_COMPONENTS = 200;

    /**
     * When {@code true}, {@code Component.init(type=0)} preserves existing K-values instead of resetting them to the
     * Wilson initial guess. Enables a warm-start that can speed up iterative flashes (PSflash, PHflash, dew/bubble point)
     * and recycle loops by 2-3x, but may converge to numerically slightly different (though physically equivalent)
     * solutions than the cold Wilson path. Default is {@code false} to preserve exact numerical reproducibility for
     * regression baselines. Set via {@link #setUseWarmStartKValues(boolean)} or the system property
     * {@code neqsim.warmStartK=true}.
     *
     * <p>
     * The flag is stored per-thread ({@link ThreadLocal}) so that concurrent flash calls do not interfere with each
     * other's try/finally restoration. The process-wide initial value is read from the {@code neqsim.warmStartK} system
     * property.
     */
    boolean DEFAULT_USE_WARM_START_K = Boolean.getBoolean("neqsim.warmStartK");

    /**
     * Mutable per-thread flag holder.
     */
    final class Flags {

        private static final ThreadLocal<Boolean> useWarmStartKValues = new ThreadLocal<Boolean>() {

            @Override
            protected Boolean initialValue() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        };

        private Flags() {
        }
    }

    static boolean isUseWarmStartKValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void setUseWarmStartKValues(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
