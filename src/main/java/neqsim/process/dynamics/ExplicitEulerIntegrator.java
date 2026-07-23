package neqsim.process.dynamics;

/**
 * Explicit Euler integrator: x_{n+1} = x_n + dt · f(t_n, x_n).
 *
 * <p>
 * First-order accurate, conditionally stable. Provided as a baseline reference and as a lightweight option for
 * non-stiff problems.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ExplicitEulerIntegrator implements IntegratorStrategy {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double step(double time, double state, Slope slope, double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
