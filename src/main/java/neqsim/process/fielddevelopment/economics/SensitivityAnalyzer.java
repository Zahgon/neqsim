package neqsim.process.fielddevelopment.economics;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Sensitivity and uncertainty analysis for field development economics.
 *
 * <p>
 * This class provides tools for analyzing the uncertainty in economic metrics (NPV, IRR, payback) through sensitivity
 * analysis, scenario analysis, and Monte Carlo simulation.
 * </p>
 *
 * <h2>Analysis Types</h2>
 * <ul>
 * <li><b>Sensitivity Analysis</b>: Varies one parameter at a time to understand individual impact (tornado
 * diagrams)</li>
 * <li><b>Scenario Analysis</b>: Evaluates discrete scenarios (low, base, high cases)</li>
 * <li><b>Monte Carlo Simulation</b>: Probabilistic analysis with random sampling from distributions</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * // Set up base case engine
 * CashFlowEngine baseCase = new CashFlowEngine("NO");
 * baseCase.setCapex(800, 2025);
 * baseCase.setOilPrice(75.0);
 * // ... configure production, etc.
 *
 * // Create analyzer
 * SensitivityAnalyzer analyzer = new SensitivityAnalyzer(baseCase, 0.08);
 *
 * // Tornado analysis (+/-20% variation)
 * TornadoResult tornado = analyzer.tornadoAnalysis(0.20);
 * System.out.println(tornado.toMarkdownTable());
 *
 * // Monte Carlo simulation
 * analyzer.setOilPriceDistribution(60.0, 90.0); // Uniform distribution
 * analyzer.setCapexDistribution(700, 900);
 * MonteCarloResult mc = analyzer.monteCarloAnalysis(1000);
 * System.out.println("NPV P10: " + mc.getNpvP10());
 * System.out.println("NPV P50: " + mc.getNpvP50());
 * System.out.println("NPV P90: " + mc.getNpvP90());
 * }</pre>
 *
 * @author ESOL
 * @version 1.0
 * @see CashFlowEngine
 */
public class SensitivityAnalyzer implements Serializable {

    private static final long serialVersionUID = 1000L;

    // ============================================================================
    // INSTANCE VARIABLES
    // ============================================================================
    /**
     * Base case engine (used as template).
     */
    private final CashFlowEngine baseCase;

    /**
     * Discount rate for NPV calculations.
     */
    private final double discountRate;

    /**
     * Base case NPV for comparison.
     */
    private final double baseCaseNpv;

    // Monte Carlo distribution parameters
    private double oilPriceMin;

    private double oilPriceMax;

    private double gasPriceMin;

    private double gasPriceMax;

    private double capexMin;

    private double capexMax;

    private double opexFactorMin;

    private double opexFactorMax;

    private double productionFactorMin;

    private double productionFactorMax;

    /**
     * Random number generator for Monte Carlo.
     */
    private Random random;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    /**
     * Creates a new sensitivity analyzer for the given base case.
     *
     * @param baseCase the configured cash flow engine representing the base case
     * @param discountRate discount rate for NPV calculations
     */
    public SensitivityAnalyzer(CashFlowEngine baseCase, double discountRate) {
        if (baseCase == null) {
            throw new IllegalArgumentException("Base case cannot be null");
        }
        this.baseCase = baseCase;
        this.discountRate = discountRate;
        this.baseCaseNpv = baseCase.calculateNPV(discountRate);
        this.random = new Random();
        // Initialize distributions to base case (no variation)
        initializeDefaultDistributions();
    }

    private void initializeDefaultDistributions() {
        // Will be set when setXxxDistribution is called
        this.oilPriceMin = 0;
        this.oilPriceMax = 0;
        this.gasPriceMin = 0;
        this.gasPriceMax = 0;
        this.capexMin = 0;
        this.capexMax = 0;
        this.opexFactorMin = 1.0;
        this.opexFactorMax = 1.0;
        this.productionFactorMin = 1.0;
        this.productionFactorMax = 1.0;
    }

    // ============================================================================
    // TORNADO (SENSITIVITY) ANALYSIS
    // ============================================================================
    public TornadoResult tornadoAnalysis(double variationPercent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Analyzes a single parameter's sensitivity.
     *
     * @param name parameter name
     * @param variationPercent variation percentage
     * @param setter parameter setter function
     * @return tornado item with low/high NPV values
     */
    private TornadoItem analyzeParameter(String name, double variationPercent, ParameterSetter setter) {
        // Low case
        CashFlowEngine lowCase = cloneEngine();
        setter.set(lowCase, 1.0 - variationPercent);
        double lowNpv = lowCase.calculateNPV(discountRate);
        // High case
        CashFlowEngine highCase = cloneEngine();
        setter.set(highCase, 1.0 + variationPercent);
        double highNpv = highCase.calculateNPV(discountRate);
        return new TornadoItem(name, lowNpv, highNpv, baseCaseNpv);
    }

    // ============================================================================
    // SCENARIO ANALYSIS
    // ============================================================================
    public ScenarioResult scenarioAnalysis(double lowOilPrice, double highOilPrice, double lowGasPrice, double highGasPrice, double capexContingency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // MONTE CARLO ANALYSIS
    // ============================================================================
    public void setOilPriceDistribution(double minPrice, double maxPrice) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasPriceDistribution(double minPrice, double maxPrice) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCapexDistribution(double minCapex, double maxCapex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOpexFactorDistribution(double minFactor, double maxFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductionFactorDistribution(double minFactor, double maxFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRandomSeed(long seed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MonteCarloResult monteCarloAnalysis(int iterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // BREAKEVEN ANALYSIS
    // ============================================================================
    public BreakevenResult breakevenAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // HELPER METHODS
    // ============================================================================
    /**
     * Creates a clone of the base case engine.
     *
     * @return a new CashFlowEngine instance with copied settings
     */
    private CashFlowEngine cloneEngine() {
        return baseCase.copy();
    }

    /**
     * Scales the copied engine CAPEX schedule while preserving calendar timing.
     *
     * @param engine engine to update
     * @param factor multiplier applied to every CAPEX year
     */
    private void scaleCapexSchedule(CashFlowEngine engine, double factor) {
        Map<Integer, Double> scaled = new LinkedHashMap<Integer, Double>();
        for (Map.Entry<Integer, Double> entry : baseCase.getCapexSchedule().entrySet()) {
            scaled.put(entry.getKey(), entry.getValue() * factor);
        }
        if (scaled.isEmpty()) {
            engine.setCapex(baseCase.getTotalCapex() * factor, 2025);
        } else {
            engine.setCapexSchedule(scaled);
        }
    }

    /**
     * Scales the copied engine production profiles while preserving annual timing.
     *
     * @param engine engine to update
     * @param factor multiplier applied to oil, gas, and NGL production
     */
    private void scaleProductionProfile(CashFlowEngine engine, double factor) {
        engine.setProductionProfile(scaleProfile(baseCase.getOilProductionProfile(), factor), scaleProfile(baseCase.getGasProductionProfile(), factor), scaleProfile(baseCase.getNglProductionProfile(), factor));
    }

    /**
     * Scales one annual profile.
     *
     * @param profile year-to-volume profile
     * @param factor multiplier to apply
     * @return scaled profile
     */
    private Map<Integer, Double> scaleProfile(Map<Integer, Double> profile, double factor) {
        Map<Integer, Double> scaled = new LinkedHashMap<Integer, Double>();
        for (Map.Entry<Integer, Double> entry : profile.entrySet()) {
            scaled.put(entry.getKey(), entry.getValue() * factor);
        }
        return scaled;
    }

    private double uniformRandom(double min, double max) {
        return min + random.nextDouble() * (max - min);
    }

    private static double mean(double[] values) {
        double sum = 0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.length;
    }

    private static double stdDev(double[] values, double mean) {
        double sumSquares = 0;
        for (double v : values) {
            sumSquares += (v - mean) * (v - mean);
        }
        return Math.sqrt(sumSquares / values.length);
    }

    private static double percentile(double[] sortedValues, int percentile) {
        int index = (int) Math.ceil(percentile / 100.0 * sortedValues.length) - 1;
        index = Math.max(0, Math.min(index, sortedValues.length - 1));
        return sortedValues[index];
    }

    // ============================================================================
    // INNER INTERFACES
    // ============================================================================
    /**
     * Functional interface for setting parameters.
     */
    private interface ParameterSetter {

        void set(CashFlowEngine engine, double factor);
    }

    // ============================================================================
    // RESULT CLASSES
    // ============================================================================
    /**
     * Result of tornado (sensitivity) analysis.
     */
    public static final class TornadoResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double baseCaseNpv;

        private final double variationPercent;

        private final List<TornadoItem> items;

        TornadoResult(double baseCaseNpv, double variationPercent, List<TornadoItem> items) {
            this.baseCaseNpv = baseCaseNpv;
            this.variationPercent = variationPercent;
            this.items = Collections.unmodifiableList(new ArrayList<TornadoItem>(items));
        }

        public double getBaseCaseNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getVariationPercent() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<TornadoItem> getItems() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public TornadoItem getMostSensitiveParameter() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toMarkdownTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Single item in tornado analysis.
     */
    public static final class TornadoItem implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String parameterName;

        private final double lowNpv;

        private final double highNpv;

        private final double baseCaseNpv;

        TornadoItem(String parameterName, double lowNpv, double highNpv, double baseCaseNpv) {
            this.parameterName = parameterName;
            this.lowNpv = lowNpv;
            this.highNpv = highNpv;
            this.baseCaseNpv = baseCaseNpv;
        }

        public String getParameterName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLowNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHighNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBaseCaseNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSwing() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getImpactLevel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result of scenario analysis.
     */
    public static final class ScenarioResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double lowNpv;

        private final double lowIrr;

        private final double baseNpv;

        private final double baseIrr;

        private final double highNpv;

        private final double highIrr;

        ScenarioResult(double lowNpv, double lowIrr, double baseNpv, double baseIrr, double highNpv, double highIrr) {
            this.lowNpv = lowNpv;
            this.lowIrr = lowIrr;
            this.baseNpv = baseNpv;
            this.baseIrr = baseIrr;
            this.highNpv = highNpv;
            this.highIrr = highIrr;
        }

        public double getLowNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLowIrr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBaseNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBaseIrr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHighNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHighIrr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpvRange() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result of Monte Carlo analysis.
     */
    public static final class MonteCarloResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final int iterations;

        private final double npvMean;

        private final double npvStdDev;

        private final double npvP10;

        private final double npvP50;

        private final double npvP90;

        private final double irrMean;

        private final double irrP10;

        private final double irrP50;

        private final double irrP90;

        private final double probabilityPositiveNpv;

        private final double[] npvDistribution;

        MonteCarloResult(int iterations, double npvMean, double npvStdDev, double npvP10, double npvP50, double npvP90, double irrMean, double irrP10, double irrP50, double irrP90, double probabilityPositiveNpv, double[] npvDistribution) {
            this.iterations = iterations;
            this.npvMean = npvMean;
            this.npvStdDev = npvStdDev;
            this.npvP10 = npvP10;
            this.npvP50 = npvP50;
            this.npvP90 = npvP90;
            this.irrMean = irrMean;
            this.irrP10 = irrP10;
            this.irrP50 = irrP50;
            this.irrP90 = irrP90;
            this.probabilityPositiveNpv = probabilityPositiveNpv;
            this.npvDistribution = npvDistribution.clone();
        }

        public int getIterations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpvMean() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpvStdDev() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpvP10() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpvP50() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpvP90() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIrrMean() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIrrP10() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIrrP50() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIrrP90() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProbabilityPositiveNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getNpvDistribution() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCoefficientOfVariation() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result of breakeven analysis.
     */
    public static final class BreakevenResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double breakevenOilPrice;

        private final double breakevenGasPrice;

        private final double discountRate;

        BreakevenResult(double breakevenOilPrice, double breakevenGasPrice, double discountRate) {
            this.breakevenOilPrice = breakevenOilPrice;
            this.breakevenGasPrice = breakevenGasPrice;
            this.discountRate = discountRate;
        }

        public double getBreakevenOilPrice() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBreakevenGasPrice() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDiscountRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
