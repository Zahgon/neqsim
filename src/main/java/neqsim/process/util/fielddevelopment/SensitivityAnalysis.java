package neqsim.process.util.fielddevelopment;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.util.optimizer.ProductionOptimizer;
import neqsim.process.util.optimizer.ProductionOptimizer.OptimizationConfig;
import neqsim.process.util.optimizer.ProductionOptimizer.OptimizationResult;

/**
 * Monte Carlo sensitivity analysis for field development uncertainty quantification.
 *
 * <p>
 * This class provides comprehensive uncertainty analysis capabilities including:
 * <ul>
 * <li>Monte Carlo simulation with configurable probability distributions</li>
 * <li>P10/P50/P90 calculation for key outputs</li>
 * <li>Tornado diagram generation for sensitivity ranking</li>
 * <li>Spider plot data generation</li>
 * <li>Parallel execution for performance</li>
 * <li>Integration with {@link ProductionOptimizer} for process simulation</li>
 * </ul>
 *
 * <h2>Uncertainty Quantification Concepts</h2>
 * <p>
 * Field development decisions are made under uncertainty. Key uncertain parameters include:
 * <ul>
 * <li>Reservoir properties (permeability, porosity, STOIIP)</li>
 * <li>Fluid properties (GOR, API gravity, viscosity)</li>
 * <li>Facility performance (equipment efficiencies, capacities)</li>
 * <li>Operating conditions (temperatures, pressures)</li>
 * <li>Economic factors (oil price, CAPEX, OPEX)</li>
 * </ul>
 *
 * <h2>Probability Distributions</h2>
 * <p>
 * The following distributions are supported:
 * <ul>
 * <li>{@link DistributionType#NORMAL} - Symmetric uncertainty around mean</li>
 * <li>{@link DistributionType#LOGNORMAL} - Positive-valued, right-skewed</li>
 * <li>{@link DistributionType#TRIANGULAR} - Defined by min, mode, max</li>
 * <li>{@link DistributionType#UNIFORM} - Equal probability in range</li>
 * </ul>
 *
 * <h2>Sensitivity Analysis Methods</h2>
 * <p>
 * The class supports multiple sensitivity analysis approaches:
 * <ul>
 * <li><b>Monte Carlo</b>: Random sampling of all parameters simultaneously</li>
 * <li><b>Tornado (One-at-a-time)</b>: Vary each parameter from P10 to P90 individually</li>
 * <li><b>Spider Plot</b>: Systematic variation of each parameter across its range</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * SensitivityAnalysis sensitivity = new SensitivityAnalysis(facilityProcess);
 *
 * // Add uncertain parameters
 * sensitivity.addParameter(UncertainParameter.triangular("feedTemperature", 15.0, 20.0, 25.0,
 *     (proc, val) -> feedStream.setTemperature(val, "C")));
 *
 * sensitivity.addParameter(UncertainParameter.lognormal("reservoirPressure", 180.0, 200.0, 230.0,
 *     (proc, val) -> feedStream.setPressure(val, "bara")));
 *
 * // Run Monte Carlo simulation
 * SensitivityConfig config = new SensitivityConfig().numberOfTrials(1000).parallel(true);
 *
 * MonteCarloResult result = sensitivity.runMonteCarloOptimization(feedStream, 1000.0, 50000.0, "kg/hr",
 *     opt -> opt.getOptimalRate(), config);
 *
 * System.out.printf("P10: %.0f, P50: %.0f, P90: %.0f%n", result.getP10(), result.getP50(), result.getP90());
 * System.out.println(result.toTornadoMarkdown());
 * }</pre>
 *
 * @author ESOL
 * @version 1.0
 * @see ProductionOptimizer
 * @see ProductionProfile
 */
public class SensitivityAnalysis implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Default number of Monte Carlo trials.
     */
    public static final int DEFAULT_NUMBER_OF_TRIALS = 1000;

    /**
     * Base process system for simulation.
     */
    private final ProcessSystem baseProcess;

    /**
     * List of uncertain parameters.
     */
    private final List<UncertainParameter> parameters;

    /**
     * Random number generator.
     */
    private transient Random rng;

    /**
     * Probability distribution types for uncertain parameters.
     *
     * <p>
     * Each distribution is parameterized by P10, P50, and P90 percentiles, which are converted to the native distribution
     * parameters internally.
     */
    public enum DistributionType {

        /**
         * Normal (Gaussian) distribution.
         * <p>
         * Symmetric distribution defined by mean (P50) and standard deviation. The P10-P90 range spans approximately 2.56
         * standard deviations.
         */
        NORMAL,
        /**
         * Log-normal distribution.
         * <p>
         * Right-skewed distribution for strictly positive values. Useful for reservoir parameters, costs, and other
         * non-negative quantities.
         */
        LOGNORMAL,
        /**
         * Triangular distribution.
         * <p>
         * Defined by minimum (P10), mode (P50), and maximum (P90). Simple to elicit from experts and widely used in
         * subsurface uncertainty.
         */
        TRIANGULAR,
        /**
         * Uniform distribution.
         * <p>
         * Equal probability between minimum and maximum. Used when only range is known, not likely value.
         */
        UNIFORM
    }

    /**
     * Uncertain parameter definition.
     *
     * <p>
     * Encapsulates a parameter that varies between simulation runs, including its probability distribution and how to
     * apply values to the process model.
     */
    public static final class UncertainParameter implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String name;

        private final DistributionType distribution;

        private final double p10;

        private final double p50;

        private final double p90;

        private final String unit;

        private final transient BiConsumer<ProcessSystem, Double> setter;

        /**
         * Creates an uncertain parameter.
         *
         * @param name parameter name for reporting
         * @param p10 10th percentile (low case)
         * @param p50 50th percentile (base case)
         * @param p90 90th percentile (high case)
         * @param distribution probability distribution type
         * @param unit engineering unit (for reporting)
         * @param setter function to apply parameter value to process
         */
        public UncertainParameter(String name, double p10, double p50, double p90, DistributionType distribution, String unit, BiConsumer<ProcessSystem, Double> setter) {
            this.name = Objects.requireNonNull(name, "Parameter name is required");
            this.p10 = p10;
            this.p50 = p50;
            this.p90 = p90;
            this.distribution = Objects.requireNonNull(distribution, "Distribution is required");
            this.unit = unit;
            this.setter = Objects.requireNonNull(setter, "Setter is required");
            if (p10 > p50 || p50 > p90) {
                throw new IllegalArgumentException("Percentiles must be ordered: P10 <= P50 <= P90");
            }
        }

        public static UncertainParameter triangular(String name, double min, double mode, double max, BiConsumer<ProcessSystem, Double> setter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static UncertainParameter triangular(String name, double min, double mode, double max, String unit, BiConsumer<ProcessSystem, Double> setter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static UncertainParameter normal(String name, double p10, double p50, double p90, BiConsumer<ProcessSystem, Double> setter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static UncertainParameter lognormal(String name, double p10, double p50, double p90, BiConsumer<ProcessSystem, Double> setter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public static UncertainParameter uniform(String name, double min, double max, BiConsumer<ProcessSystem, Double> setter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double sample(Random rng) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private double sampleNormal(Random rng) {
            // Convert P10/P90 to standard deviation
            // P10 = mean - 1.28*sigma, P90 = mean + 1.28*sigma
            double mean = p50;
            double sigma = (p90 - p10) / (2 * 1.28155);
            return mean + sigma * rng.nextGaussian();
        }

        private double sampleLognormal(Random rng) {
            // Convert P10/P50/P90 to lognormal parameters
            double logP10 = Math.log(p10);
            double logP50 = Math.log(p50);
            double logP90 = Math.log(p90);
            double mu = logP50;
            double sigma = (logP90 - logP10) / (2 * 1.28155);
            double logValue = mu + sigma * rng.nextGaussian();
            return Math.exp(logValue);
        }

        private double sampleTriangular(Random rng) {
            double u = rng.nextDouble();
            // min
            double a = p10;
            // mode
            double c = p50;
            // max
            double b = p90;
            if (b == a) {
                return a;
            }
            double fc = (c - a) / (b - a);
            if (u < fc) {
                return a + Math.sqrt(u * (b - a) * (c - a));
            } else {
                return b - Math.sqrt((1 - u) * (b - a) * (b - c));
            }
        }

        private double sampleUniform(Random rng) {
            return p10 + rng.nextDouble() * (p90 - p10);
        }

        public void apply(ProcessSystem process, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DistributionType getDistribution() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getP10() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getP50() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getP90() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRange() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Single Monte Carlo trial result.
     *
     * <p>
     * Contains the sampled parameter values and resulting output for one trial.
     */
    public static final class TrialResult implements Serializable, Comparable<TrialResult> {

        private static final long serialVersionUID = 1000L;

        private final int trialNumber;

        private final Map<String, Double> sampledParameters;

        private final double outputValue;

        private final String bottleneck;

        private final boolean feasible;

        private final boolean converged;

        /**
         * Creates a trial result.
         *
         * @param trialNumber trial index
         * @param sampledParameters map of parameter name to sampled value
         * @param outputValue output metric value
         * @param bottleneck bottleneck equipment name (may be null)
         * @param feasible true if solution was feasible
         * @param converged true if simulation converged
         */
        public TrialResult(int trialNumber, Map<String, Double> sampledParameters, double outputValue, String bottleneck, boolean feasible, boolean converged) {
            this.trialNumber = trialNumber;
            this.sampledParameters = new LinkedHashMap<>(sampledParameters);
            this.outputValue = outputValue;
            this.bottleneck = bottleneck;
            this.feasible = feasible;
            this.converged = converged;
        }

        public int getTrialNumber() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getSampledParameters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutputValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getBottleneck() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isConverged() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int compareTo(TrialResult other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Complete Monte Carlo analysis result.
     *
     * <p>
     * Contains all trial results and computed statistics including percentiles, mean, standard deviation, and sensitivity
     * rankings.
     */
    public static final class MonteCarloResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final List<TrialResult> trials;

        private final double p10;

        private final double p50;

        private final double p90;

        private final double mean;

        private final double stdDev;

        private final double min;

        private final double max;

        private final Map<String, Double> tornadoSensitivities;

        private final List<String> mostSensitiveParameters;

        private final int feasibleCount;

        private final int convergedCount;

        private final String outputName;

        private final String outputUnit;

        /**
         * Creates a Monte Carlo result.
         *
         * @param trials list of trial results
         * @param tornadoSensitivities map of parameter name to sensitivity
         * @param outputName name of output metric
         * @param outputUnit unit of output metric
         */
        public MonteCarloResult(List<TrialResult> trials, Map<String, Double> tornadoSensitivities, String outputName, String outputUnit) {
            this.trials = new ArrayList<>(trials);
            this.tornadoSensitivities = new LinkedHashMap<>(tornadoSensitivities);
            this.outputName = outputName;
            this.outputUnit = outputUnit;
            // Sort trials by output value for percentile calculation
            List<TrialResult> sorted = new ArrayList<>(trials);
            Collections.sort(sorted);
            // Calculate statistics
            this.min = sorted.isEmpty() ? 0 : sorted.get(0).getOutputValue();
            this.max = sorted.isEmpty() ? 0 : sorted.get(sorted.size() - 1).getOutputValue();
            this.p10 = getPercentileFromSorted(sorted, 0.10);
            this.p50 = getPercentileFromSorted(sorted, 0.50);
            this.p90 = getPercentileFromSorted(sorted, 0.90);
            double sum = 0;
            double sumSq = 0;
            int feasible = 0;
            int converged = 0;
            for (TrialResult trial : trials) {
                sum += trial.getOutputValue();
                sumSq += trial.getOutputValue() * trial.getOutputValue();
                if (trial.isFeasible()) {
                    feasible++;
                }
                if (trial.isConverged()) {
                    converged++;
                }
            }
            int n = trials.size();
            this.mean = n > 0 ? sum / n : 0;
            this.stdDev = n > 1 ? Math.sqrt((sumSq - sum * sum / n) / (n - 1)) : 0;
            this.feasibleCount = feasible;
            this.convergedCount = converged;
            // Sort parameters by sensitivity
            this.mostSensitiveParameters = tornadoSensitivities.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed()).map(Map.Entry::getKey).collect(Collectors.toList());
        }

        private double getPercentileFromSorted(List<TrialResult> sorted, double percentile) {
            if (sorted.isEmpty()) {
                return 0;
            }
            int index = (int) Math.ceil(percentile * sorted.size()) - 1;
            index = Math.max(0, Math.min(index, sorted.size() - 1));
            return sorted.get(index).getOutputValue();
        }

        public List<TrialResult> getTrials() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getP10() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getP50() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getP90() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMean() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getStdDev() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMin() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPercentile(double percentile) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getTornadoSensitivities() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getMostSensitiveParameters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getFeasibleCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getConvergedCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getOutputName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getOutputUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][] getHistogramData(int numBins) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toTornadoMarkdown() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toSummaryMarkdown() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toCSV(List<String> parameterNames) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Configuration for sensitivity analysis.
     *
     * <p>
     * Builder-style configuration for Monte Carlo simulation parameters.
     */
    public static final class SensitivityConfig implements Serializable {

        private static final long serialVersionUID = 1000L;

        private int numberOfTrials = DEFAULT_NUMBER_OF_TRIALS;

        private long randomSeed = System.currentTimeMillis();

        private boolean useFixedSeed = false;

        private boolean parallel = true;

        private int parallelThreads = Runtime.getRuntime().availableProcessors();

        private boolean includeBaseCase = true;

        private double convergenceTolerance = 0.01;

        /**
         * Creates a default configuration.
         */
        public SensitivityConfig() {
        }

        public SensitivityConfig numberOfTrials(int trials) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SensitivityConfig randomSeed(long seed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SensitivityConfig parallel(boolean parallel) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SensitivityConfig parallelThreads(int threads) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SensitivityConfig includeBaseCase(boolean include) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getNumberOfTrials() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public long getRandomSeed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isUseFixedSeed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isParallel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getParallelThreads() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isIncludeBaseCase() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Spider plot data point.
     *
     * <p>
     * Contains a parameter value and corresponding output value for spider plots.
     */
    public static final class SpiderPoint implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double parameterValue;

        // -1 to 1 scale (P10 to P90)
        private final double normalizedParameter;

        private final double outputValue;

        /**
         * Creates a spider point.
         *
         * @param parameterValue actual parameter value
         * @param normalizedParameter normalized value (-1 to 1)
         * @param outputValue resulting output
         */
        public SpiderPoint(double parameterValue, double normalizedParameter, double outputValue) {
            this.parameterValue = parameterValue;
            this.normalizedParameter = normalizedParameter;
            this.outputValue = outputValue;
        }

        public double getParameterValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNormalizedParameter() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutputValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Creates a sensitivity analysis for a process system.
     *
     * @param process base process system
     */
    public SensitivityAnalysis(ProcessSystem process) {
        this(process, new Random());
    }

    /**
     * Creates a sensitivity analysis with specified RNG.
     *
     * @param process base process system
     * @param rng random number generator
     */
    public SensitivityAnalysis(ProcessSystem process, Random rng) {
        this.baseProcess = Objects.requireNonNull(process, "Process is required");
        this.rng = Objects.requireNonNull(rng, "Random generator is required");
        this.parameters = new ArrayList<>();
    }

    public SensitivityAnalysis addParameter(UncertainParameter param) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SensitivityAnalysis clearParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<UncertainParameter> getParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MonteCarloResult runMonteCarloOptimization(StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, ToDoubleFunction<OptimizationResult> outputMetric, SensitivityConfig config) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs trials sequentially.
     *
     * @param feedStream the feed stream for optimization
     * @param lowerBound the lower bound of the rate search range
     * @param upperBound the upper bound of the rate search range
     * @param rateUnit the unit for rate values
     * @param outputMetric the function extracting the output metric from optimization results
     * @param config the sensitivity analysis configuration
     * @param localRng the random number generator for sampling
     * @return the list of trial results
     */
    private List<TrialResult> runSequentialTrials(StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, ToDoubleFunction<OptimizationResult> outputMetric, SensitivityConfig config, Random localRng) {
        List<TrialResult> results = new ArrayList<>();
        ProductionOptimizer optimizer = new ProductionOptimizer();
        OptimizationConfig optConfig = new OptimizationConfig(lowerBound, upperBound).rateUnit(rateUnit);
        for (int trial = 0; trial < config.getNumberOfTrials(); trial++) {
            try {
                // Sample parameters
                Map<String, Double> sampled = new LinkedHashMap<>();
                for (UncertainParameter param : parameters) {
                    double value = param.sample(localRng);
                    sampled.put(param.getName(), value);
                    param.apply(baseProcess, value);
                }
                // Run optimization
                OptimizationResult optResult = optimizer.optimize(baseProcess, feedStream, optConfig, Collections.emptyList(), Collections.emptyList());
                double output = outputMetric.applyAsDouble(optResult);
                String bottleneck = optResult.getBottleneck() != null ? optResult.getBottleneck().getName() : null;
                results.add(new TrialResult(trial, sampled, output, bottleneck, optResult.isFeasible(), true));
            } catch (Exception e) {
                // Record failed trial
                Map<String, Double> sampled = new LinkedHashMap<>();
                results.add(new TrialResult(trial, sampled, Double.NaN, null, false, false));
            }
        }
        return results;
    }

    /**
     * Runs trials in parallel.
     *
     * @param feedStream the feed stream for optimization
     * @param lowerBound lower bound of the rate range
     * @param upperBound upper bound of the rate range
     * @param rateUnit unit for production rates
     * @param outputMetric function to extract output metric from optimization result
     * @param config sensitivity analysis configuration
     * @param localRng random number generator for sampling
     * @return list of trial results
     */
    private List<TrialResult> runParallelTrials(StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, ToDoubleFunction<OptimizationResult> outputMetric, SensitivityConfig config, Random localRng) {
        // Pre-generate all random samples (thread-safe)
        List<Map<String, Double>> allSamples = new ArrayList<>();
        for (int trial = 0; trial < config.getNumberOfTrials(); trial++) {
            Map<String, Double> sampled = new LinkedHashMap<>();
            for (UncertainParameter param : parameters) {
                sampled.put(param.getName(), param.sample(localRng));
            }
            allSamples.add(sampled);
        }
        ExecutorService executor = Executors.newFixedThreadPool(config.getParallelThreads());
        List<Future<TrialResult>> futures = new ArrayList<>();
        for (int trial = 0; trial < config.getNumberOfTrials(); trial++) {
            final int trialNum = trial;
            final Map<String, Double> sampled = allSamples.get(trial);
            futures.add(executor.submit(() -> runSingleTrial(trialNum, sampled, feedStream, lowerBound, upperBound, rateUnit, outputMetric)));
        }
        List<TrialResult> results = new ArrayList<>();
        for (Future<TrialResult> future : futures) {
            try {
                results.add(future.get());
            } catch (Exception e) {
                results.add(new TrialResult(results.size(), Collections.emptyMap(), Double.NaN, null, false, false));
            }
        }
        executor.shutdown();
        return results;
    }

    /**
     * Runs a single trial (used for parallel execution).
     *
     * @param trialNum the trial number
     * @param sampled map of sampled parameter values
     * @param feedStream the feed stream for optimization
     * @param lowerBound lower bound of the rate range
     * @param upperBound upper bound of the rate range
     * @param rateUnit unit for production rates
     * @param outputMetric function to extract output metric from optimization result
     * @return the trial result
     */
    private TrialResult runSingleTrial(int trialNum, Map<String, Double> sampled, StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, ToDoubleFunction<OptimizationResult> outputMetric) {
        try {
            // Apply parameters (note: this modifies shared state, may need cloning for true parallelism)
            for (UncertainParameter param : parameters) {
                Double value = sampled.get(param.getName());
                if (value != null) {
                    param.apply(baseProcess, value);
                }
            }
            ProductionOptimizer optimizer = new ProductionOptimizer();
            OptimizationConfig optConfig = new OptimizationConfig(lowerBound, upperBound).rateUnit(rateUnit);
            OptimizationResult optResult = optimizer.optimize(baseProcess, feedStream, optConfig, Collections.emptyList(), Collections.emptyList());
            double output = outputMetric.applyAsDouble(optResult);
            String bottleneck = optResult.getBottleneck() != null ? optResult.getBottleneck().getName() : null;
            return new TrialResult(trialNum, sampled, output, bottleneck, optResult.isFeasible(), true);
        } catch (Exception e) {
            return new TrialResult(trialNum, sampled, Double.NaN, null, false, false);
        }
    }

    public Map<String, Double> runTornadoAnalysis(StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, ToDoubleFunction<OptimizationResult> outputMetric) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private Map<String, Double> runTornadoAnalysisInternal(StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, ToDoubleFunction<OptimizationResult> outputMetric) {
        Map<String, Double> sensitivities = new LinkedHashMap<>();
        ProductionOptimizer optimizer = new ProductionOptimizer();
        OptimizationConfig optConfig = new OptimizationConfig(lowerBound, upperBound).rateUnit(rateUnit);
        // Set all to base case (P50)
        for (UncertainParameter param : parameters) {
            param.apply(baseProcess, param.getP50());
        }
        // Get base case output
        double baseOutput = 0;
        try {
            OptimizationResult baseResult = optimizer.optimize(baseProcess, feedStream, optConfig, Collections.emptyList(), Collections.emptyList());
            baseOutput = outputMetric.applyAsDouble(baseResult);
        } catch (Exception e) {
            // Use 0 if base case fails
        }
        // Vary each parameter
        for (UncertainParameter param : parameters) {
            try {
                // Set to P10
                param.apply(baseProcess, param.getP10());
                OptimizationResult lowResult = optimizer.optimize(baseProcess, feedStream, optConfig, Collections.emptyList(), Collections.emptyList());
                double lowOutput = outputMetric.applyAsDouble(lowResult);
                // Set to P90
                param.apply(baseProcess, param.getP90());
                OptimizationResult highResult = optimizer.optimize(baseProcess, feedStream, optConfig, Collections.emptyList(), Collections.emptyList());
                double highOutput = outputMetric.applyAsDouble(highResult);
                // Reset to P50
                param.apply(baseProcess, param.getP50());
                // Calculate sensitivity
                double sensitivity = Math.abs(highOutput - lowOutput);
                sensitivities.put(param.getName(), sensitivity);
            } catch (Exception e) {
                sensitivities.put(param.getName(), 0.0);
            }
        }
        return sensitivities;
    }

    public Map<String, List<SpiderPoint>> runSpiderAnalysis(StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit, int stepsPerParameter, ToDoubleFunction<OptimizationResult> outputMetric) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the random number generator.
     *
     * @return RNG (creates if null)
     */
    private Random getRng() {
        if (rng == null) {
            rng = new Random();
        }
        return rng;
    }

    public void setRng(Random rng) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem getBaseProcess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
