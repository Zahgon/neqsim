package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gas-lift allocation optimiser using the equal-slope (Lagrangian) criterion.
 *
 * <p>
 * Given a fleet of gas-lifted wells, each with its own {@link GasLiftPerformanceCurve}, and a limited total lift-gas
 * budget, the optimal allocation maximises total oil when the incremental oil response dq_oil/dq_lift is equal across
 * all wells that receive gas (interior optimum) or a well is driven to a bound. This is the classic result reproduced
 * by Petex GAP's gas-lift optimisation.
 * </p>
 *
 * <p>
 * The optimiser performs a bisection on the common marginal slope &lambda;. For a trial &lambda; each well's lift rate
 * is the point where its incremental slope equals &lambda; (found by 1-D search and clamped to its capacity). The total
 * allocated gas increases monotonically as &lambda; decreases, so bisection converges robustly to the budget. If the
 * unconstrained optimum (every well at its GLPC peak) uses less than the budget, the surplus is simply not injected.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see GasLiftPerformanceCurve
 */
public class GasLiftNetworkOptimizer implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * A well registered for gas-lift allocation.
     */
    private static class LiftWell implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String name;

        private final GasLiftPerformanceCurve curve;

        LiftWell(String name, GasLiftPerformanceCurve curve) {
            this.name = name;
            this.curve = curve;
        }
    }

    /**
     * Result of a gas-lift allocation.
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class AllocationResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final Map<String, Double> liftRates;

        private final Map<String, Double> oilRates;

        private final double totalOil;

        private final double totalLift;

        /**
         * Creates an allocation result.
         *
         * @param liftRates per-well lift-gas allocation in Sm3/day
         * @param oilRates per-well oil rate in Sm3/day
         * @param totalOil total oil rate in Sm3/day
         * @param totalLift total lift gas used in Sm3/day
         */
        public AllocationResult(Map<String, Double> liftRates, Map<String, Double> oilRates, double totalOil, double totalLift) {
            this.liftRates = liftRates;
            this.oilRates = oilRates;
            this.totalOil = totalOil;
            this.totalLift = totalLift;
        }

        public Map<String, Double> getLiftRates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getOilRates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalOil() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalLift() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final List<LiftWell> wells = new ArrayList<LiftWell>();

    public GasLiftNetworkOptimizer addWell(String name, GasLiftPerformanceCurve curve) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AllocationResult allocate(double totalLiftGasSm3PerDay) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Finds the lift-gas rate at which a curve's incremental slope equals a target value.
     *
     * @param curve gas-lift performance curve
     * @param targetSlope target incremental slope
     * @return lift-gas rate in Sm3/day (clamped to [0, peak])
     */
    private double liftForSlope(GasLiftPerformanceCurve curve, double targetSlope) {
        double peak = curve.optimalLiftRate();
        if (curve.incrementalSlope(1.0e-3) <= targetSlope) {
            return 0.0;
        }
        if (curve.incrementalSlope(peak) >= targetSlope) {
            return peak;
        }
        double lo = 0.0;
        double hi = peak;
        for (int iter = 0; iter < 60; iter++) {
            double mid = 0.5 * (lo + hi);
            double slope = curve.incrementalSlope(mid);
            if (slope > targetSlope) {
                // slope decreases with lift, so move right
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return 0.5 * (lo + hi);
    }
}
