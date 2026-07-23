package neqsim.process.util.optimizer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Monte Carlo uncertainty analysis for process simulations.
 *
 * <p>
 * Runs N iterations of a process simulation with randomly sampled input parameters drawn from triangular distributions.
 * Computes P10/P50/P90 percentiles, mean, standard deviation, and probability of exceeding thresholds. Also generates
 * tornado sensitivity data by varying each parameter individually between its low and high bounds.
 * </p>
 *
 * <h2>Usage:</h2>
 *
 * <pre>
 * ProcessSystem process = ...;
 * process.run();
 *
 * MonteCarloSimulator mc = new MonteCarloSimulator(process, 200);
 * mc.addTriangularParameter("Gas Price", 0.8, 1.5, 2.5,
 *     (p, v) -&gt; { /* apply gas price to p *{@literal /} });
 * mc.addTriangularParameter("CAPEX multiplier", 0.85, 1.0, 1.4,
 *     (p, v) -&gt; { /* apply capex multiplier to p *{@literal /} });
 * mc.setOutputExtractor("NPV (MNOK)",
 *     p -&gt; calculateNPV(p));
 *
 * MonteCarloResult result = mc.run();
 * System.out.println("P10=" + result.getP10());
 * System.out.println("P50=" + result.getP50());
 * System.out.println("P90=" + result.getP90());
 * System.out.println(result.toJson());
 * </pre>
 *
 * @author Even Solbraa
 * @version 1.0
 * @see SensitivityAnalysis
 * @see BatchStudy
 */
public class MonteCarloSimulator implements Serializable {

    /**
     * Serialization version.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(MonteCarloSimulator.class);

    /**
     * Base process system to clone for each iteration.
     */
    private final ProcessSystem baseProcess;

    /**
     * Number of Monte Carlo iterations.
     */
    private int iterations;

    /**
     * Random number generator.
     */
    private Random random = new Random(42);

    /**
     * Uncertain input parameters.
     */
    private final List<UncertainParameter> parameters = new ArrayList<>();

    /**
     * Output extractor name.
     */
    private String outputName = "output";

    /**
     * Output value extractor function.
     */
    private transient Function<ProcessSystem, Double> outputExtractor;

    /**
     * Functional interface for applying a parameter value to a process system.
     */
    public interface ParameterApplier extends Serializable {

        /**
         * Applies a parameter value to a process system.
         *
         * @param process the process system to modify
         * @param value the parameter value to apply
         */
        void apply(ProcessSystem process, double value);
    }

    /**
     * Creates a Monte Carlo simulator.
     *
     * @param baseProcess the base process system to clone for each iteration
     * @param iterations number of Monte Carlo iterations (recommended 200+ for NeqSim)
     */
    public MonteCarloSimulator(ProcessSystem baseProcess, int iterations) {
        if (baseProcess == null) {
            throw new IllegalArgumentException("Base process cannot be null");
        }
        this.baseProcess = baseProcess;
        this.iterations = Math.max(10, iterations);
    }

    public MonteCarloSimulator setSeed(long seed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MonteCarloSimulator addTriangularParameter(String name, double low, double mode, double high, ParameterApplier applier) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MonteCarloSimulator addUniformParameter(String name, double low, double high, ParameterApplier applier) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MonteCarloSimulator setOutputExtractor(String name, Function<ProcessSystem, Double> extractor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MonteCarloResult run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Samples a value from the parameter's distribution.
     *
     * @param param the parameter to sample
     * @return sampled value
     */
    private double sampleValue(UncertainParameter param) {
        if ("uniform".equals(param.distribution)) {
            return param.low + random.nextDouble() * (param.high - param.low);
        }
        // Triangular distribution
        return sampleTriangular(param.low, param.mode, param.high);
    }

    /**
     * Samples from a triangular distribution.
     *
     * @param low minimum value
     * @param mode most likely value
     * @param high maximum value
     * @return sampled value
     */
    private double sampleTriangular(double low, double mode, double high) {
        double u = random.nextDouble();
        double fc = (mode - low) / (high - low);
        if (u < fc) {
            return low + Math.sqrt(u * (high - low) * (mode - low));
        } else {
            return high - Math.sqrt((1 - u) * (high - low) * (high - mode));
        }
    }

    /**
     * Computes tornado sensitivity by varying each parameter low/high while holding others at mode.
     *
     * @return list of tornado entries sorted by swing (descending)
     */
    private List<TornadoEntry> computeTornado() {
        List<TornadoEntry> tornado = new ArrayList<>();
        for (int i = 0; i < parameters.size(); i++) {
            UncertainParameter param = parameters.get(i);
            try {
                // Run with parameter at LOW
                double lowResult = runWithSingleParamOverride(i, param.low);
                // Run with parameter at HIGH
                double highResult = runWithSingleParamOverride(i, param.high);
                double swing = Math.abs(highResult - lowResult);
                String label = param.name + " (" + param.low + "-" + param.high + ")";
                tornado.add(new TornadoEntry(label, lowResult, highResult, swing));
            } catch (Exception e) {
                logger.warn("Tornado calc failed for {}: {}", param.name, e.getMessage());
            }
        }
        // Sort by swing descending
        tornado.sort((a, b) -> Double.compare(b.swing, a.swing));
        return tornado;
    }

    /**
     * Runs with one parameter overridden and all others at their mode values.
     *
     * @param paramIndex index of the parameter to override
     * @param overrideValue value to use for the overridden parameter
     * @return output value
     * @throws Exception if simulation fails
     */
    private double runWithSingleParamOverride(int paramIndex, double overrideValue) throws Exception {
        ProcessSystem copy = baseProcess.copy();
        for (int i = 0; i < parameters.size(); i++) {
            UncertainParameter param = parameters.get(i);
            double value = (i == paramIndex) ? overrideValue : param.mode;
            param.applier.apply(copy, value);
        }
        copy.run();
        return outputExtractor.apply(copy);
    }

    // ============================================================
    // Data classes
    // ============================================================
    /**
     * An uncertain input parameter.
     */
    private static class UncertainParameter implements Serializable {

        private static final long serialVersionUID = 1L;

        final String name;

        final double low;

        final double mode;

        final double high;

        final String distribution;

        final ParameterApplier applier;

        /**
         * Creates an uncertain parameter.
         *
         * @param name parameter name
         * @param low minimum value
         * @param mode most likely value
         * @param high maximum value
         * @param distribution distribution type
         * @param applier applier function
         */
        UncertainParameter(String name, double low, double mode, double high, String distribution, ParameterApplier applier) {
            this.name = name;
            this.low = low;
            this.mode = mode;
            this.high = high;
            this.distribution = distribution;
            this.applier = applier;
        }
    }

    /**
     * A tornado sensitivity entry.
     */
    public static class TornadoEntry implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Parameter description.
         */
        public final String parameter;

        /**
         * Output value when parameter is at low end.
         */
        public final double lowResult;

        /**
         * Output value when parameter is at high end.
         */
        public final double highResult;

        /**
         * Absolute swing (|high - low|).
         */
        public final double swing;

        /**
         * Creates a tornado entry.
         *
         * @param parameter parameter description
         * @param lowResult result at low value
         * @param highResult result at high value
         * @param swing absolute swing
         */
        TornadoEntry(String parameter, double lowResult, double highResult, double swing) {
            this.parameter = parameter;
            this.lowResult = lowResult;
            this.highResult = highResult;
            this.swing = swing;
        }
    }

    /**
     * Results of a Monte Carlo simulation.
     */
    public static class MonteCarloResult implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String outputName;

        private final double[] sortedValues;

        private final int totalIterations;

        private final int successCount;

        private final int failCount;

        private final List<TornadoEntry> tornado;

        private final List<UncertainParameter> parameters;

        /**
         * Creates a Monte Carlo result.
         *
         * @param outputName name of the output variable
         * @param sortedValues sorted array of successful output values
         * @param totalIterations total iterations attempted
         * @param successCount successful iterations
         * @param failCount failed iterations
         * @param tornado tornado sensitivity entries
         * @param parameters input parameters
         */
        MonteCarloResult(String outputName, double[] sortedValues, int totalIterations, int successCount, int failCount, List<TornadoEntry> tornado, List<UncertainParameter> parameters) {
            this.outputName = outputName;
            this.sortedValues = sortedValues;
            this.totalIterations = totalIterations;
            this.successCount = successCount;
            this.failCount = failCount;
            this.tornado = tornado;
            this.parameters = parameters;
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

        public double getProbabilityBelow(double threshold) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPercentile(double percentile) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<TornadoEntry> getTornado() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
