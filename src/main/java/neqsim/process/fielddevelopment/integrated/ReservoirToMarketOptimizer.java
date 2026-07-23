package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reservoir-to-market production optimiser.
 *
 * <p>
 * Optimises the field-wide operating point of an {@link IntegratedProductionModel} - the per-well choke openings and,
 * optionally, the export-header pressure - to maximise an economic objective (revenue or total rate) subject to a
 * facility throughput capacity constraint. This closes the loop between reservoir deliverability, gathering hydraulics
 * and the topside/market boundary, the same coupling performed by Petex GAP and Schlumberger Pipesim network
 * optimisation.
 * </p>
 *
 * <p>
 * The search is a self-contained bounded coordinate-ascent over the choke decision variables (each in [0, 1]) with a
 * quadratic penalty for exceeding the facility capacity. Every candidate is evaluated by a full network solve, but the
 * well deliverability surrogates keep each evaluation cheap. The optimiser never throws and returns a schema-versioned
 * JSON result, so it is safe to drive from an agentic loop.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see IntegratedProductionModel
 */
public class ReservoirToMarketOptimizer implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Optimisation objective.
     */
    public enum Objective {

        /**
         * Maximise revenue (rate &times; price).
         */
        REVENUE,
        /**
         * Maximise total field rate.
         */
        RATE
    }

    /**
     * Result of a reservoir-to-market optimisation.
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class OptimizationResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final boolean feasible;

        private final double objectiveValue;

        private final double fieldRate;

        private final double revenue;

        private final Map<String, Double> chokeSettings;

        private final Map<String, Double> wellRates;

        private final int evaluations;

        /**
         * Creates an optimisation result.
         *
         * @param feasible whether the capacity constraint is satisfied
         * @param objectiveValue best objective value found
         * @param fieldRate field rate at the optimum in Sm3/day
         * @param revenue revenue at the optimum in currency per day
         * @param chokeSettings per-well choke openings (0..1)
         * @param wellRates per-well rate in Sm3/day
         * @param evaluations number of network solves performed
         */
        public OptimizationResult(boolean feasible, double objectiveValue, double fieldRate, double revenue, Map<String, Double> chokeSettings, Map<String, Double> wellRates, int evaluations) {
            this.feasible = feasible;
            this.objectiveValue = objectiveValue;
            this.fieldRate = fieldRate;
            this.revenue = revenue;
            this.chokeSettings = chokeSettings;
            this.wellRates = wellRates;
            this.evaluations = evaluations;
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getObjectiveValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFieldRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRevenue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getChokeSettings() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getWellRates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getEvaluations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Appends a string-double map as JSON key-values.
         *
         * @param sb target builder
         * @param map map to append
         */
        private void appendMap(StringBuilder sb, Map<String, Double> map) {
            int i = 0;
            for (Map.Entry<String, Double> e : map.entrySet()) {
                if (i++ > 0) {
                    sb.append(",");
                }
                sb.append("\"").append(e.getKey()).append("\":").append(num(e.getValue()));
            }
        }

        /**
         * Formats a double for JSON.
         *
         * @param v value
         * @return formatted string
         */
        private String num(double v) {
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                return "null";
            }
            return String.format(java.util.Locale.US, "%.6g", v);
        }
    }

    private final IntegratedProductionModel model;

    private Objective objective = Objective.REVENUE;

    // Sm3/day
    private double facilityCapacity = Double.MAX_VALUE;

    /**
     * Dimensionless penalty multiplier. The capacity penalty slope is this multiple of the marginal objective value, so
     * values &gt; 1 make the throughput constraint bind tightly (the optimiser always prefers backing off a choke to
     * exceeding capacity).
     */
    private double capacityPenaltyWeight = 50.0;

    private int maxIterations = 40;

    /**
     * Creates an optimiser for an integrated production model.
     *
     * @param model the integrated production model to optimise
     */
    public ReservoirToMarketOptimizer(IntegratedProductionModel model) {
        this.model = model;
    }

    public ReservoirToMarketOptimizer setObjective(Objective objective) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReservoirToMarketOptimizer setFacilityCapacity(double capacitySm3PerDay) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReservoirToMarketOptimizer setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Internal optimisation routine.
     *
     * @return the optimisation result
     */
    private OptimizationResult optimizeInternal() {
        List<IntegratedProductionModel.WellUnit> wells = model.getWells();
        int n = wells.size();
        double[] choke = new double[n];
        for (int i = 0; i < n; i++) {
            // start fully open
            choke[i] = 1.0;
            wells.get(i).getWellBranch().setChokeFactor(1.0);
        }
        int[] evalCount = new int[1];
        double bestScore = score(evalCount);
        double step = 0.5;
        for (int sweep = 0; sweep < maxIterations; sweep++) {
            boolean improved = false;
            for (int i = 0; i < n; i++) {
                double current = choke[i];
                double[] candidates = new double[] { clamp(current + step), clamp(current - step) };
                for (int c = 0; c < candidates.length; c++) {
                    double cand = candidates[c];
                    if (cand == current) {
                        continue;
                    }
                    wells.get(i).getWellBranch().setChokeFactor(cand);
                    double s = score(evalCount);
                    if (s > bestScore + 1.0e-9) {
                        bestScore = s;
                        choke[i] = cand;
                        current = cand;
                        improved = true;
                    } else {
                        wells.get(i).getWellBranch().setChokeFactor(current);
                    }
                }
            }
            if (!improved) {
                step *= 0.5;
                if (step < 1.0e-3) {
                    break;
                }
            }
        }
        // Final evaluation at the best chokes.
        for (int i = 0; i < n; i++) {
            wells.get(i).getWellBranch().setChokeFactor(choke[i]);
        }
        IntegratedSolveResult res = model.solve();
        Map<String, Double> chokeMap = new LinkedHashMap<String, Double>();
        for (int i = 0; i < n; i++) {
            chokeMap.put(wells.get(i).getName(), choke[i]);
        }
        boolean feasible = res.getFieldRate() <= facilityCapacity * 1.0001;
        double objVal = objective == Objective.REVENUE ? res.getRevenue() : res.getFieldRate();
        return new OptimizationResult(feasible, objVal, res.getFieldRate(), res.getRevenue(), chokeMap, res.getWellRates(), evalCount[0]);
    }

    /**
     * Scores the current choke configuration with a capacity penalty.
     *
     * <p>
     * The penalty is expressed in objective units (revenue or rate) and uses a steep linear term whose slope is
     * {@code capacityPenaltyWeight} times the marginal objective value, plus a smooth quadratic term. Because the linear
     * slope exceeds the marginal gain from opening a choke, the optimiser drives the field rate down onto the capacity
     * bound instead of overshooting it.
     * </p>
     *
     * @param evalCount single-element evaluation counter, incremented per call
     * @return penalised objective value
     */
    private double score(int[] evalCount) {
        evalCount[0]++;
        IntegratedSolveResult res = model.solve();
        double fieldRate = res.getFieldRate();
        double base = objective == Objective.REVENUE ? res.getRevenue() : fieldRate;
        double over = fieldRate - facilityCapacity;
        if (over > 0.0) {
            // Marginal objective value per unit field rate (revenue: price; rate: 1.0).
            double marginal = objective == Objective.REVENUE ? (fieldRate > 0.0 ? res.getRevenue() / fieldRate : 0.0) : 1.0;
            if (marginal <= 0.0) {
                marginal = 1.0;
            }
            double overFraction = over / Math.max(1.0, facilityCapacity);
            base -= capacityPenaltyWeight * marginal * over + capacityPenaltyWeight * marginal * over * overFraction;
        }
        return base;
    }

    /**
     * Clamps a choke opening to the valid range.
     *
     * @param v candidate value
     * @return value clamped to [0, 1]
     */
    private double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
