package neqsim.process.optimization.valuechain;

import java.io.Serializable;
import java.util.Locale;

/**
 * Converts a converged process operating point into a single economic objective value.
 *
 * <p>
 * This is the foundational value-chain objective: it rolls produced sales streams into revenue, consumed energy into
 * operating cost, and the carbon associated with that energy into a carbon cost, then returns the net daily value (and,
 * for life-of-field work, the present value of an annual cash flow). It is an open analogue of the "activated
 * economics" layer found in commercial flowsheet optimizers, but it lives <em>inside</em> the optimization loop so it
 * can be used directly as the objective of {@code AgenticProcessOptimizer} or any of the value-chain optimizers in this
 * package.
 * </p>
 *
 * <p>
 * The class is deliberately decoupled from the flowsheet: callers pass already-computed physical quantities (export gas
 * rate, oil rate, total shaft/electrical power) so the objective is pure, fast, and trivially testable. The carbon
 * price can be overridden per call to sweep a CO <sub>2</sub>-price axis and build a revenue-versus-emissions Pareto
 * front without re-running the simulation.
 * </p>
 *
 * <pre>
 * ValueChainObjective obj = new ValueChainObjective(econ);
 * ValueChainObjective.ValueResult r = obj.evaluate(3.2e6, 0.0, 4500.0);
 * double npv = obj.presentValueOfAnnualCashFlow(r.getNetValueNokPerDay(), 0);
 * </pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ValueChainObjective implements Serializable {

    /**
     * Serialization version identifier.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Days of production assumed per calendar year for annualisation.
     */
    public static final double PRODUCTION_DAYS_PER_YEAR = 365.0;

    /**
     * The economic parameters backing this objective.
     */
    private final EconomicParameters econ;

    /**
     * Immutable breakdown of the economic value of a single operating point.
     */
    public static class ValueResult implements Serializable {

        /**
         * Serialization version identifier.
         */
        private static final long serialVersionUID = 1000L;

        /**
         * Sales revenue in currency per day.
         */
        private final double revenueNokPerDay;

        /**
         * Energy operating cost in currency per day.
         */
        private final double energyCostNokPerDay;

        /**
         * Carbon cost in currency per day.
         */
        private final double carbonCostNokPerDay;

        /**
         * Emitted CO2 in tonnes per day.
         */
        private final double co2TonnePerDay;

        /**
         * Net value (revenue minus energy and carbon cost) in currency per day.
         */
        private final double netValueNokPerDay;

        /**
         * Creates an immutable value result.
         *
         * @param revenueNokPerDay sales revenue in currency per day
         * @param energyCostNokPerDay energy operating cost in currency per day
         * @param carbonCostNokPerDay carbon cost in currency per day
         * @param co2TonnePerDay emitted CO2 in tonnes per day
         * @param netValueNokPerDay net value in currency per day
         */
        public ValueResult(double revenueNokPerDay, double energyCostNokPerDay, double carbonCostNokPerDay, double co2TonnePerDay, double netValueNokPerDay) {
            this.revenueNokPerDay = revenueNokPerDay;
            this.energyCostNokPerDay = energyCostNokPerDay;
            this.carbonCostNokPerDay = carbonCostNokPerDay;
            this.co2TonnePerDay = co2TonnePerDay;
            this.netValueNokPerDay = netValueNokPerDay;
        }

        public double getRevenueNokPerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEnergyCostNokPerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCarbonCostNokPerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCo2TonnePerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNetValueNokPerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Formats a double for JSON output with six significant digits.
         *
         * @param value the value to format
         * @return the formatted string
         */
        private static String fmt(double value) {
            return String.format(Locale.US, "%.6g", value);
        }
    }

    /**
     * Creates a value-chain objective backed by the supplied economic parameters.
     *
     * @param econ the economic parameters (must not be null)
     */
    public ValueChainObjective(EconomicParameters econ) {
        if (econ == null) {
            throw new IllegalArgumentException("EconomicParameters must not be null");
        }
        this.econ = econ;
    }

    public EconomicParameters getEconomicParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValueResult evaluate(double exportGasSm3PerDay, double exportOilSm3PerDay, double totalPowerKw) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValueResult evaluate(double exportGasSm3PerDay, double exportOilSm3PerDay, double totalPowerKw, double carbonPriceNokPerTonne) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double presentValueOfAnnualCashFlow(double netValueNokPerDay, double year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
