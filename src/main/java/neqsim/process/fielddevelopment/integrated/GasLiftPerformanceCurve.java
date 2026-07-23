package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Gas-lift performance curve (GLPC) relating injected lift-gas rate to produced oil rate.
 *
 * <p>
 * A gas-lifted well shows a characteristic response: as lift-gas rate increases the produced oil rate first rises
 * (reduced flowing gradient) then falls (excess friction from the added gas), passing through a single optimum. This
 * class stores that response either as tabulated points or as a smooth parametric form
 * </p>
 *
 * <p>
 * q_oil(q_lift) = q_base + a&radic;q_lift - b&middot;q_lift
 * </p>
 *
 * <p>
 * which has a unique maximum at q_lift* = (a / 2b)&sup2;. The incremental slope dq_oil/dq_lift is used by
 * {@link GasLiftNetworkOptimizer} to allocate a limited lift-gas budget across wells by the equal-slope (Lagrangian)
 * optimality criterion.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see GasLiftNetworkOptimizer
 */
public class GasLiftPerformanceCurve implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final boolean parametric;

    // Sm3/day oil at zero lift
    private final double qBase;

    // sqrt term coefficient
    private final double coeffA;

    // linear penalty coefficient
    private final double coeffB;

    // Sm3/day (ascending) for tabulated form
    private final double[] liftRates;

    // Sm3/day for tabulated form
    private final double[] oilRates;

    // Sm3/day cap
    private final double maxLiftRate;

    /**
     * Creates a parametric gas-lift performance curve.
     *
     * @param baseOilRateSm3PerDay oil rate at zero lift in Sm3/day
     * @param coeffA square-root response coefficient (&gt; 0)
     * @param coeffB linear friction-penalty coefficient (&gt; 0)
     * @param maxLiftRateSm3PerDay maximum lift-gas rate in Sm3/day
     */
    public GasLiftPerformanceCurve(double baseOilRateSm3PerDay, double coeffA, double coeffB, double maxLiftRateSm3PerDay) {
        this.parametric = true;
        this.qBase = baseOilRateSm3PerDay;
        this.coeffA = coeffA;
        this.coeffB = coeffB;
        this.liftRates = null;
        this.oilRates = null;
        this.maxLiftRate = maxLiftRateSm3PerDay;
    }

    /**
     * Creates a tabulated gas-lift performance curve.
     *
     * @param liftRatesSm3PerDay lift-gas rates in Sm3/day, strictly ascending; length &ge; 2
     * @param oilRatesSm3PerDay corresponding oil rates in Sm3/day
     */
    public GasLiftPerformanceCurve(double[] liftRatesSm3PerDay, double[] oilRatesSm3PerDay) {
        if (liftRatesSm3PerDay == null || oilRatesSm3PerDay == null || liftRatesSm3PerDay.length != oilRatesSm3PerDay.length || liftRatesSm3PerDay.length < 2) {
            throw new IllegalArgumentException("lift and oil arrays must be equal length, >= 2 points");
        }
        this.parametric = false;
        this.qBase = oilRatesSm3PerDay[0];
        this.coeffA = 0.0;
        this.coeffB = 0.0;
        this.liftRates = Arrays.copyOf(liftRatesSm3PerDay, liftRatesSm3PerDay.length);
        this.oilRates = Arrays.copyOf(oilRatesSm3PerDay, oilRatesSm3PerDay.length);
        this.maxLiftRate = liftRatesSm3PerDay[liftRatesSm3PerDay.length - 1];
    }

    public double oilRateAt(double liftRateSm3PerDay) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double incrementalSlope(double liftRateSm3PerDay) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double optimalLiftRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxLiftRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBaseOilRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
