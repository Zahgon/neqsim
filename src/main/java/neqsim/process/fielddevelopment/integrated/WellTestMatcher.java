package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Fits an inflow-performance relationship (IPR) to measured well-test data and produces a fast
 * {@link WellDeliverabilityCurve} surrogate.
 *
 * <p>
 * Two IPR models are supported, mirroring PROSPER/PIPESIM well-test matching:
 * </p>
 * <ul>
 * <li><b>Productivity index (PI)</b> - linear, single-phase liquid inflow q = J&middot;(p_r - p_wf).</li>
 * <li><b>Vogel</b> - two-phase (solution-gas drive) inflow q/q_max = 1 - 0.2(p_wf/p_r) - 0.8(p_wf/p_r)&sup2;.</li>
 * </ul>
 *
 * <p>
 * The matcher minimises the sum of squared rate residuals over the reservoir pressure and deliverability parameter
 * using a self-contained bounded coordinate search (no external optimiser dependency), so it is safe to call inside
 * agentic loops. The fitted curve can then be dropped straight into an {@link IntegratedProductionModel}.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see WellDeliverabilityCurve
 * @see IntegratedProductionModel
 */
public class WellTestMatcher implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * A single well-test observation.
     */
    private static class TestPoint implements Serializable {

        private static final long serialVersionUID = 1000L;

        // Sm3/day
        private final double rate;

        // bara (Pwf or back pressure)
        private final double flowingPressure;

        TestPoint(double rate, double flowingPressure) {
            this.rate = rate;
            this.flowingPressure = flowingPressure;
        }
    }

    /**
     * Result of a well-test match.
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class MatchResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final WellDeliverabilityCurve curve;

        private final double reservoirPressure;

        private final double deliverabilityParameter;

        private final double rmsError;

        private final String model;

        /**
         * Creates a match result.
         *
         * @param curve fitted deliverability curve
         * @param reservoirPressure fitted reservoir (shut-in) pressure in bara
         * @param deliverabilityParameter fitted PI (Sm3/day/bar) or AOFP (Sm3/day)
         * @param rmsError root-mean-square rate residual in Sm3/day
         * @param model model name ("PI" or "Vogel")
         */
        public MatchResult(WellDeliverabilityCurve curve, double reservoirPressure, double deliverabilityParameter, double rmsError, String model) {
            this.curve = curve;
            this.reservoirPressure = reservoirPressure;
            this.deliverabilityParameter = deliverabilityParameter;
            this.rmsError = rmsError;
            this.model = model;
        }

        public WellDeliverabilityCurve getCurve() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReservoirPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDeliverabilityParameter() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRmsError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getModel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final List<TestPoint> points = new ArrayList<TestPoint>();

    public WellTestMatcher addTestPoint(double rateSm3PerDay, double flowingPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MatchResult fitProductivityIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MatchResult fitVogel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the maximum flowing pressure among the test points.
     *
     * @return maximum flowing pressure in bara
     */
    private double maxFlowingPressure() {
        double max = 0.0;
        for (TestPoint tp : points) {
            max = Math.max(max, tp.flowingPressure);
        }
        return max;
    }
}
