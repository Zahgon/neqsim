package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;
import java.util.Map;

/**
 * Result of a single steady-state solve of an {@link IntegratedProductionModel}.
 *
 * @author NeqSim
 * @version 1.0
 * @see IntegratedProductionModel#solve()
 */
public class IntegratedSolveResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final boolean converged;

    private final int iterations;

    // Sm3/day
    private final double fieldRate;

    // Sm3/day
    private final Map<String, Double> wellRates;

    // bara
    private final Map<String, Double> nodePressures;

    // currency/day
    private final double revenue;

    // kWh/day
    private final double energyKWhPerDay;

    // kg CO2/day
    private final double emissionsKgPerDay;

    private final String method;

    /**
     * Creates an integrated solve result.
     *
     * @param converged whether the network solve converged
     * @param iterations solver iteration count
     * @param fieldRate total field export rate in Sm3/day
     * @param wellRates per-well rate in Sm3/day keyed by well name
     * @param nodePressures node pressures in bara keyed by node name
     * @param revenue revenue rate in currency per day
     * @param energyKWhPerDay processing/compression energy in kWh per day
     * @param emissionsKgPerDay CO2 emissions in kg per day
     * @param method solver method that produced the result
     */
    public IntegratedSolveResult(boolean converged, int iterations, double fieldRate, Map<String, Double> wellRates, Map<String, Double> nodePressures, double revenue, double energyKWhPerDay, double emissionsKgPerDay, String method) {
        this.converged = converged;
        this.iterations = iterations;
        this.fieldRate = fieldRate;
        this.wellRates = wellRates;
        this.nodePressures = nodePressures;
        this.revenue = revenue;
        this.energyKWhPerDay = energyKWhPerDay;
        this.emissionsKgPerDay = emissionsKgPerDay;
        this.method = method;
    }

    public boolean isConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFieldRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getWellRates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getNodePressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRevenue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnergyKWhPerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEmissionsKgPerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
