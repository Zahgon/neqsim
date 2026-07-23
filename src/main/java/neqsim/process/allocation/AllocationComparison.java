package neqsim.process.allocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;

/**
 * Compares the results of several {@link AllocationMethod}s run on the same base case, auto-evaluates how much they
 * disagree, reports how each method would benefit each owner (source), and recommends a method.
 *
 * <p>
 * The recommendation follows the fidelity-versus-cost ladder of the three facility-split methods. Differences are
 * measured as the maximum relative difference of any source's per-product (gas / oil / water) allocation between two
 * methods:
 * </p>
 *
 * <ul>
 * <li>If the all-in proxy and the stand-alone re-simulation disagree by more than the tolerance, commingling introduces
 * material non-linear (compositional / thermal) coupling, so the most faithful method
 * ({@link AllocationMethod#STAND_ALONE}) is recommended and a base-case refresh is flagged.</li>
 * <li>Else if the common recovery factor and the all-in proxy disagree by more than the tolerance, source-dependent
 * routing matters but the coupling is weak, so the cheaper linear proxy ({@link AllocationMethod#ALL_IN}) is
 * recommended.</li>
 * <li>Otherwise all methods agree within the tolerance, so the cheapest and most auditable common recovery factor
 * ({@link AllocationMethod#COMPONENT_RATIO}) is recommended.</li>
 * </ul>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class AllocationComparison {

    /**
     * Schema version for the JSON export.
     */
    public static final String SCHEMA_VERSION = "1.0";

    /**
     * Default agreement tolerance (relative, fraction) for the auto-recommendation.
     */
    public static final double DEFAULT_TOLERANCE = 0.01;

    /**
     * Minimum absolute product flow (kg/hr) below which a relative difference is ignored as numerical noise.
     */
    private static final double FLOW_NOISE_FLOOR = 1.0e-6;

    /**
     * Product categories used for owner-benefit comparison.
     */
    private static final ProductType[] COMPARED_PRODUCTS = new ProductType[] { ProductType.GAS, ProductType.OIL, ProductType.WATER };

    /**
     * The per-method allocation results, in run order.
     */
    private final Map<AllocationMethod, ProductionAllocationResult> results;

    /**
     * The per-method wall-clock runtime in milliseconds.
     */
    private final Map<AllocationMethod, Long> runtimeMillis;

    /**
     * The agreement tolerance used for the recommendation.
     */
    private double tolerance = DEFAULT_TOLERANCE;

    /**
     * The recommended method (computed lazily).
     */
    private AllocationMethod recommendedMethod;

    /**
     * The rationale string for the recommendation (computed lazily).
     */
    private String recommendationRationale;

    /**
     * Creates a comparison from the given per-method results and runtimes.
     *
     * @param results the per-method allocation results, in run order; must be non-null and non-empty
     * @param runtimeMillis the per-method runtimes in milliseconds; must be non-null
     */
    public AllocationComparison(Map<AllocationMethod, ProductionAllocationResult> results, Map<AllocationMethod, Long> runtimeMillis) {
        this.results = new LinkedHashMap<>(results);
        this.runtimeMillis = new LinkedHashMap<>(runtimeMillis);
    }

    public AllocationComparison setTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionAllocationResult getResult(AllocationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<AllocationMethod, ProductionAllocationResult> getResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getRuntimeMillis(AllocationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxRelativeDifference(AllocationMethod a, AllocationMethod b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AllocationMethod getRecommendedMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecommendationRationale() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates the pairwise agreement of the available methods and selects the recommended method and rationale.
     */
    private void evaluate() {
        boolean hasCr = results.containsKey(AllocationMethod.COMPONENT_RATIO);
        boolean hasAi = results.containsKey(AllocationMethod.ALL_IN);
        boolean hasSa = results.containsKey(AllocationMethod.STAND_ALONE);
        if (hasAi && hasSa) {
            double dAiSa = getMaxRelativeDifference(AllocationMethod.ALL_IN, AllocationMethod.STAND_ALONE);
            if (dAiSa > tolerance) {
                recommendedMethod = AllocationMethod.STAND_ALONE;
                recommendationRationale = String.format("All-in and stand-alone disagree by %.2f%% (> %.2f%% tolerance): commingling introduces material " + "non-linear compositional/thermal coupling, so the most faithful stand-alone re-simulation is " + "recommended; consider refreshing the base case.", dAiSa * 100.0, tolerance * 100.0);
                return;
            }
        }
        if (hasCr && hasAi) {
            double dCrAi = getMaxRelativeDifference(AllocationMethod.COMPONENT_RATIO, AllocationMethod.ALL_IN);
            if (dCrAi > tolerance) {
                recommendedMethod = AllocationMethod.ALL_IN;
                recommendationRationale = String.format("Common recovery factor and all-in disagree by %.2f%% (> %.2f%% tolerance): source-dependent routing " + "matters but commingling coupling is weak, so the linear all-in proxy is recommended as a cheaper " + "alternative to stand-alone re-simulation.", dCrAi * 100.0, tolerance * 100.0);
                return;
            }
        }
        if (hasCr) {
            recommendedMethod = AllocationMethod.COMPONENT_RATIO;
            recommendationRationale = String.format("All evaluated methods agree within the %.2f%% tolerance, so the cheapest and most auditable common " + "recovery factor is sufficient.", tolerance * 100.0);
            return;
        }
        // Fall back to the most faithful method that was actually run.
        if (hasSa) {
            recommendedMethod = AllocationMethod.STAND_ALONE;
        } else if (hasAi) {
            recommendedMethod = AllocationMethod.ALL_IN;
        } else {
            recommendedMethod = results.keySet().iterator().next();
        }
        recommendationRationale = "Recommending the highest-fidelity method that was run.";
    }

    public List<OwnerSensitivity> getOwnerSensitivity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * One row of the owner-benefit table: a single source's allocation of a single product under each method, plus the
     * spread across methods.
     *
     * @author NeqSim Development Team
     * @version 1.0
     */
    public static class OwnerSensitivity {

        /**
         * The source (owner) name.
         */
        private final String source;

        /**
         * The product category.
         */
        private final ProductType product;

        /**
         * The flow unit of the values.
         */
        private final String unit;

        /**
         * The per-method allocated flow.
         */
        private final Map<AllocationMethod, Double> perMethod;

        /**
         * The spread (max minus min) across methods, in {@link #unit}.
         */
        private final double spread;

        /**
         * Creates an owner-sensitivity row.
         *
         * @param source the source name; must be non-null
         * @param product the product category; must be non-null
         * @param unit the flow unit; must be non-null
         * @param perMethod the per-method allocated flow; must be non-null
         * @param spread the spread across methods in {@code unit}
         */
        OwnerSensitivity(String source, ProductType product, String unit, Map<AllocationMethod, Double> perMethod, double spread) {
            this.source = source;
            this.product = product;
            this.unit = unit;
            this.perMethod = new LinkedHashMap<>(perMethod);
            this.spread = spread;
        }

        public String getSource() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProductType getProduct() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<AllocationMethod, Double> getPerMethod() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSpread() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
