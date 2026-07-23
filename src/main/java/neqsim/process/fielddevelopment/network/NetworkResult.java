package neqsim.process.fielddevelopment.network;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Result container for network solver.
 *
 * <p>
 * Contains all outputs from a network solution including well rates, pressures, and convergence information.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 * @see NetworkSolver
 */
public class NetworkResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Network name.
     */
    public String networkName;

    /**
     * Solution mode used.
     */
    public NetworkSolver.SolutionMode solutionMode;

    /**
     * Manifold pressure (bara).
     */
    public double manifoldPressure;

    /**
     * Total production rate (Sm3/day).
     */
    public double totalRate;

    /**
     * Individual well rates (Sm3/day).
     */
    public Map<String, Double> wellRates = new HashMap<>();

    /**
     * Wellhead pressures (bara).
     */
    public Map<String, Double> wellheadPressures = new HashMap<>();

    /**
     * Flowline pressure drops (bar).
     */
    public Map<String, Double> flowlinePressureDrops = new HashMap<>();

    /**
     * Well enabled status.
     */
    public Map<String, Boolean> wellEnabled = new HashMap<>();

    /**
     * Whether the solver converged.
     */
    public boolean converged;

    /**
     * Number of iterations.
     */
    public int iterations;

    /**
     * Final residual.
     */
    public double residual;

    /**
     * Creates a new network result.
     *
     * @param networkName network name
     */
    public NetworkResult(String networkName) {
        this.networkName = networkName;
    }

    public double getTotalRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellRate(String wellName, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellheadPressure(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlowlinePressureDrop(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWellEnabled(String wellName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getProducingWellCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummaryTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
