package neqsim.statistics.parameterfitting;

import java.util.Random;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardt;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtResult;

/**
 * High-level workflow for fitting model parameters to experimental data sets.
 *
 * @author Even Solbraa
 * @version 1.1
 */
public class ParameterFittingStudy {

    /**
     * Default robust objective tuning constant.
     */
    private static final double DEFAULT_ROBUST_TUNING_CONSTANT = 1.345;

    /**
     * Default maximum number of robust reweighting passes.
     */
    private static final int DEFAULT_MAX_ROBUST_ITERATIONS = 5;

    /**
     * Small residual and weight guard used by robust objective calculations.
     */
    private static final double NUMERICAL_EPSILON = 1.0e-12;

    private final ExperimentalDataSet dataSet;

    private final BaseFunction function;

    private final LevenbergMarquardt optimizer = new LevenbergMarquardt();

    private String[] parameterNames;

    private ParameterFittingSpec spec;

    private ObjectiveFunctionType objectiveFunctionType = ObjectiveFunctionType.WEIGHTED_LEAST_SQUARES;

    private double robustTuningConstant = DEFAULT_ROBUST_TUNING_CONSTANT;

    private int maxRobustIterations = DEFAULT_MAX_ROBUST_ITERATIONS;

    private int multiStartCount = 1;

    private long randomSeed = 12345L;

    private ExperimentalDataSet validationDataSet;

    private ParameterUpdateAdapter parameterUpdateAdapter;

    private Result result;

    /**
     * Creates a parameter fitting study.
     *
     * @param dataSet experimental data set to fit
     * @param function fitting function that predicts the measured response
     * @throws IllegalArgumentException if dataSet or function is null
     */
    public ParameterFittingStudy(ExperimentalDataSet dataSet, BaseFunction function) {
        if (dataSet == null) {
            throw new IllegalArgumentException("dataSet cannot be null");
        }
        if (function == null) {
            throw new IllegalArgumentException("function cannot be null");
        }
        this.dataSet = dataSet;
        this.function = function;
    }

    /**
     * Creates a parameter fitting study using a complete fitting specification.
     *
     * @param dataSet experimental data set to fit
     * @param function fitting function that predicts the measured response
     * @param spec fitting specification
     * @throws IllegalArgumentException if any argument is null or invalid
     */
    public ParameterFittingStudy(ExperimentalDataSet dataSet, BaseFunction function, ParameterFittingSpec spec) {
        this(dataSet, function);
        setSpec(spec);
    }

    public ParameterFittingStudy setSpec(ParameterFittingSpec spec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setInitialGuess(double[] initialGuess) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setParameterNames(String[] parameterNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setParameterBounds(double[][] bounds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setMaxNumberOfIterations(int maxNumberOfIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setObjectiveFunctionType(ObjectiveFunctionType objectiveFunctionType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setRobustTuningConstant(double robustTuningConstant) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setMaxRobustIterations(int maxRobustIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setMultiStartCount(int multiStartCount) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setRandomSeed(long randomSeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setValidationDataSet(ExperimentalDataSet validationDataSet) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingStudy setParameterUpdateAdapter(ParameterUpdateAdapter parameterUpdateAdapter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Result run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Result fit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingReport createReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingReport fitAndCreateReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LevenbergMarquardt getOptimizer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ExperimentalDataSet getDataSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BaseFunction getFunction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterFittingSpec getSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Result getResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs one multi-start candidate.
     *
     * @param fittingDataSet data set used for fitting
     * @param validation data set used for validation, or null
     * @param initialGuess physical initial parameter values
     * @return candidate result
     */
    private Result runSingleStart(ExperimentalDataSet fittingDataSet, ExperimentalDataSet validation, double[] initialGuess) {
        setPhysicalParameters(initialGuess);
        BaseFunction optimizationFunction = createOptimizationFunction();
        SampleSet sampleSet = fittingDataSet.toSampleSet(optimizationFunction);
        int robustPasses = objectiveFunctionType.isRobust() ? maxRobustIterations : 1;
        int completedRobustPasses = 0;
        for (int robustPass = 0; robustPass < robustPasses; robustPass++) {
            completedRobustPasses = robustPass + 1;
            optimizer.setSampleSet(sampleSet);
            optimizer.solve();
            setPhysicalParameters(resolvePhysicalParameters(optimizationFunction));
            if (!objectiveFunctionType.isRobust()) {
                break;
            }
            double[] weights = calculateRobustWeights(fittingDataSet);
            sampleSet = createWeightedSampleSet(fittingDataSet, optimizationFunction, weights);
        }
        return createResult(fittingDataSet, validation, optimizer.getResult(), completedRobustPasses, optimizationFunction);
    }

    /**
     * Creates the function passed to the optimizer.
     *
     * @return fitting function in optimizer parameter space
     */
    private BaseFunction createOptimizationFunction() {
        if (spec == null) {
            return function;
        }
        if (spec.hasTransformedParameters() || parameterUpdateAdapter != null) {
            return new SpecBackedFunction(function, spec, parameterUpdateAdapter);
        }
        function.setBounds(spec.getBounds());
        return function;
    }

    /**
     * Creates a result object from the final fitted function state.
     *
     * @param fittingDataSet data set used for fitting
     * @param validation data set used for validation, or null
     * @param optimizerResult optimizer result to include
     * @param robustPasses number of robust reweighting passes completed
     * @param optimizationFunction function used by the optimizer
     * @return fitting study result
     */
    private Result createResult(ExperimentalDataSet fittingDataSet, ExperimentalDataSet validation, LevenbergMarquardtResult optimizerResult, int robustPasses, BaseFunction optimizationFunction) {
        double[] fittedParameters = resolvePhysicalParameters(optimizationFunction);
        setPhysicalParameters(fittedParameters);
        Metrics fittingMetrics = calculateMetrics(fittingDataSet);
        Metrics validationMetrics = validation == null ? Metrics.notAvailable() : calculateMetrics(validation);
        double objectiveValue = calculateObjectiveValue(fittingDataSet, fittedParameters);
        return new Result(optimizerResult, fittedParameters, resolveParameterNames(), fittingMetrics.calculatedValues, fittingMetrics.residuals, fittingMetrics.weightedResiduals, fittingMetrics.rootMeanSquareError, fittingMetrics.meanAbsoluteError, fittingMetrics.weightedRootMeanSquareError, fittingMetrics.reducedChiSquare, objectiveFunctionType, objectiveValue, robustPasses, validationMetrics.calculatedValues, validationMetrics.residuals, validationMetrics.weightedResiduals, validationMetrics.rootMeanSquareError, validationMetrics.meanAbsoluteError, validationMetrics.weightedRootMeanSquareError);
    }

    /**
     * Calculates fit metrics for a data set using the physical fitting function.
     *
     * @param metricsDataSet data set to evaluate
     * @return calculated metrics
     */
    private Metrics calculateMetrics(ExperimentalDataSet metricsDataSet) {
        double[] calculatedValues = new double[metricsDataSet.size()];
        double[] residuals = new double[metricsDataSet.size()];
        double[] weightedResiduals = new double[metricsDataSet.size()];
        double sumSquared = 0.0;
        double sumAbsolute = 0.0;
        double sumWeightedSquared = 0.0;
        for (int i = 0; i < metricsDataSet.size(); i++) {
            ExperimentalDataPoint point = metricsDataSet.getPoint(i);
            calculatedValues[i] = function.calcValue(point.getDependentValues());
            residuals[i] = point.getMeasuredValue() - calculatedValues[i];
            weightedResiduals[i] = residuals[i] / point.getStandardDeviation();
            sumSquared += residuals[i] * residuals[i];
            sumAbsolute += Math.abs(residuals[i]);
            sumWeightedSquared += weightedResiduals[i] * weightedResiduals[i];
        }
        double rootMeanSquareError = Math.sqrt(sumSquared / metricsDataSet.size());
        double meanAbsoluteError = sumAbsolute / metricsDataSet.size();
        double weightedRootMeanSquareError = Math.sqrt(sumWeightedSquared / metricsDataSet.size());
        int degreesOfFreedom = Math.max(1, metricsDataSet.size() - currentPhysicalParameters().length);
        double reducedChiSquare = sumWeightedSquared / degreesOfFreedom;
        return new Metrics(calculatedValues, residuals, weightedResiduals, rootMeanSquareError, meanAbsoluteError, weightedRootMeanSquareError, reducedChiSquare);
    }

    /**
     * Calculates robust weights from current physical residuals.
     *
     * @param fittingDataSet data set used for fitting
     * @return robust weights for each data point
     */
    private double[] calculateRobustWeights(ExperimentalDataSet fittingDataSet) {
        double[] weights = new double[fittingDataSet.size()];
        for (int i = 0; i < fittingDataSet.size(); i++) {
            ExperimentalDataPoint point = fittingDataSet.getPoint(i);
            double residual = point.getMeasuredValue() - function.calcValue(point.getDependentValues());
            double standardized = residual / point.getStandardDeviation();
            weights[i] = robustWeight(standardized);
        }
        return weights;
    }

    /**
     * Calculates one robust weight from a standardized residual.
     *
     * @param standardizedResidual residual divided by experimental standard deviation
     * @return robust weight
     */
    private double robustWeight(double standardizedResidual) {
        double absResidual = Math.abs(standardizedResidual);
        double c = robustTuningConstant;
        if (objectiveFunctionType == ObjectiveFunctionType.ABSOLUTE_DEVIATION) {
            return Math.max(NUMERICAL_EPSILON, 1.0 / Math.max(absResidual, NUMERICAL_EPSILON));
        } else if (objectiveFunctionType == ObjectiveFunctionType.HUBER) {
            return absResidual <= c ? 1.0 : Math.max(NUMERICAL_EPSILON, c / absResidual);
        } else if (objectiveFunctionType == ObjectiveFunctionType.CAUCHY) {
            double scaled = standardizedResidual / c;
            return Math.max(NUMERICAL_EPSILON, 1.0 / (1.0 + scaled * scaled));
        } else if (objectiveFunctionType == ObjectiveFunctionType.TUKEY_BIWEIGHT) {
            if (absResidual >= c) {
                return NUMERICAL_EPSILON;
            }
            double scaled = standardizedResidual / c;
            double factor = 1.0 - scaled * scaled;
            return Math.max(NUMERICAL_EPSILON, factor * factor);
        }
        return 1.0;
    }

    /**
     * Creates a sample set with standard deviations adjusted by robust weights.
     *
     * @param fittingDataSet source data set
     * @param optimizationFunction function to attach to each sample
     * @param weights robust weights
     * @return weighted sample set
     */
    private SampleSet createWeightedSampleSet(ExperimentalDataSet fittingDataSet, BaseFunction optimizationFunction, double[] weights) {
        SampleSet sampleSet = new SampleSet();
        for (int i = 0; i < fittingDataSet.size(); i++) {
            ExperimentalDataPoint point = fittingDataSet.getPoint(i);
            double adjustedStandardDeviation = point.getStandardDeviation() / Math.sqrt(Math.max(NUMERICAL_EPSILON, weights[i]));
            SampleValue sample = new SampleValue(point.getMeasuredValue(), adjustedStandardDeviation, point.getDependentValues());
            sample.setReference(point.getReference());
            sample.setDescription(point.getDescription());
            sample.setFunction(optimizationFunction);
            sampleSet.add(sample);
        }
        return sampleSet;
    }

    /**
     * Calculates the configured objective value from physical residuals and priors.
     *
     * @param fittingDataSet data set used for fitting
     * @param fittedParameters physical fitted parameter values
     * @return objective value
     */
    private double calculateObjectiveValue(ExperimentalDataSet fittingDataSet, double[] fittedParameters) {
        double objectiveValue = 0.0;
        for (int i = 0; i < fittingDataSet.size(); i++) {
            ExperimentalDataPoint point = fittingDataSet.getPoint(i);
            double residual = point.getMeasuredValue() - function.calcValue(point.getDependentValues());
            double standardized = residual / point.getStandardDeviation();
            objectiveValue += robustLoss(standardized);
        }
        if (spec != null) {
            for (int i = 0; i < spec.getParameters().size(); i++) {
                FittingParameter parameter = spec.getParameters().get(i);
                if (parameter.hasPrior()) {
                    double standardized = (fittedParameters[i] - parameter.getPriorValue()) / parameter.getPriorStandardDeviation();
                    objectiveValue += standardized * standardized;
                }
            }
        }
        return objectiveValue;
    }

    /**
     * Calculates one robust loss contribution.
     *
     * @param standardizedResidual residual divided by experimental standard deviation
     * @return robust loss contribution
     */
    private double robustLoss(double standardizedResidual) {
        double absResidual = Math.abs(standardizedResidual);
        double c = robustTuningConstant;
        if (objectiveFunctionType == ObjectiveFunctionType.ABSOLUTE_DEVIATION) {
            return absResidual;
        } else if (objectiveFunctionType == ObjectiveFunctionType.HUBER) {
            return absResidual <= c ? standardizedResidual * standardizedResidual : 2.0 * c * absResidual - c * c;
        } else if (objectiveFunctionType == ObjectiveFunctionType.CAUCHY) {
            double scaled = standardizedResidual / c;
            return c * c * Math.log(1.0 + scaled * scaled);
        } else if (objectiveFunctionType == ObjectiveFunctionType.TUKEY_BIWEIGHT) {
            if (absResidual >= c) {
                return c * c / 3.0;
            }
            double scaled = standardizedResidual / c;
            double factor = 1.0 - scaled * scaled;
            return c * c / 3.0 * (1.0 - factor * factor * factor);
        }
        return standardizedResidual * standardizedResidual;
    }

    /**
     * Creates a deterministic random physical initial guess inside configured bounds.
     *
     * @param random random number generator
     * @return physical initial guess
     */
    private double[] createRandomInitialGuess(Random random) {
        if (spec == null) {
            return currentPhysicalParameters();
        }
        double[][] bounds = spec.getBounds();
        double[] values = new double[bounds.length];
        for (int i = 0; i < values.length; i++) {
            values[i] = bounds[i][0] + random.nextDouble() * (bounds[i][1] - bounds[i][0]);
        }
        return values;
    }

    /**
     * Returns the current physical parameter values from the original function.
     *
     * @return physical parameter values
     */
    private double[] currentPhysicalParameters() {
        return copyArray(function.getFittingParams());
    }

    /**
     * Resolves physical parameter values from the active optimization function.
     *
     * @param optimizationFunction active optimization function
     * @return physical parameter values
     */
    private double[] resolvePhysicalParameters(BaseFunction optimizationFunction) {
        if (optimizationFunction instanceof SpecBackedFunction) {
            return ((SpecBackedFunction) optimizationFunction).getPhysicalParameters();
        }
        return copyArray(optimizationFunction.getFittingParams());
    }

    /**
     * Sets physical parameter values on the original function and optional adapter.
     *
     * @param values physical parameter values
     */
    private void setPhysicalParameters(double[] values) {
        if (function.getFittingParams() == null || function.getFittingParams().length != values.length) {
            function.setInitialGuess(copyArray(values));
        } else {
            for (int i = 0; i < values.length; i++) {
                function.setFittingParams(i, values[i]);
            }
        }
        applyParameterAdapter(values);
    }

    /**
     * Applies physical parameter values to the optional adapter.
     *
     * @param values physical parameter values
     */
    private void applyParameterAdapter(double[] values) {
        if (parameterUpdateAdapter != null) {
            parameterUpdateAdapter.applyParameters(copyArray(values));
        }
    }

    /**
     * Resolves configured or default parameter names.
     *
     * @return parameter names matching the current parameter count
     */
    private String[] resolveParameterNames() {
        int parameterCount = function.getFittingParams().length;
        if (parameterNames == null || parameterNames.length != parameterCount) {
            return createDefaultParameterNames(parameterCount);
        }
        return copyArray(parameterNames);
    }

    /**
     * Validates a finite double array.
     *
     * @param name array name used in error messages
     * @param values values to validate
     * @throws IllegalArgumentException if values are null, empty or contain non-finite entries
     */
    private static void validateFiniteArray(String name, double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException(name + " must contain at least one value");
        }
        for (int i = 0; i < values.length; i++) {
            if (Double.isNaN(values[i]) || Double.isInfinite(values[i])) {
                throw new IllegalArgumentException(name + "[" + i + "] must be finite");
            }
        }
    }

    /**
     * Validates parameter bounds.
     *
     * @param bounds bounds to validate
     * @throws IllegalArgumentException if bounds are malformed or inconsistent with current params
     */
    private void validateBounds(double[][] bounds) {
        if (bounds == null || bounds.length == 0) {
            throw new IllegalArgumentException("bounds must contain at least one row");
        }
        if (function.getFittingParams() != null && bounds.length != function.getFittingParams().length) {
            throw new IllegalArgumentException("bounds must match the number of fitting params");
        }
        for (int i = 0; i < bounds.length; i++) {
            if (bounds[i] == null || bounds[i].length != 2) {
                throw new IllegalArgumentException("bounds[" + i + "] must contain lower and upper values");
            }
            if (Double.isNaN(bounds[i][0]) || Double.isInfinite(bounds[i][0]) || Double.isNaN(bounds[i][1]) || Double.isInfinite(bounds[i][1])) {
                throw new IllegalArgumentException("bounds[" + i + "] values must be finite");
            }
            if (bounds[i][0] > bounds[i][1]) {
                throw new IllegalArgumentException("bounds[" + i + "] lower value exceeds upper value");
            }
        }
    }

    /**
     * Creates default parameter names.
     *
     * @param parameterCount number of parameters
     * @return default names p0, p1, ...
     */
    private static String[] createDefaultParameterNames(int parameterCount) {
        String[] names = new String[parameterCount];
        for (int i = 0; i < parameterCount; i++) {
            names[i] = "p" + i;
        }
        return names;
    }

    /**
     * Copies a double array.
     *
     * @param values values to copy
     * @return copied array
     */
    private static double[] copyArray(double[] values) {
        double[] copy = new double[values.length];
        System.arraycopy(values, 0, copy, 0, values.length);
        return copy;
    }

    /**
     * Copies a string array.
     *
     * @param values values to copy
     * @return copied array
     */
    private static String[] copyArray(String[] values) {
        String[] copy = new String[values.length];
        System.arraycopy(values, 0, copy, 0, values.length);
        return copy;
    }

    /**
     * Copies a matrix array.
     *
     * @param values matrix values to copy
     * @return copied matrix
     */
    private static double[][] copyMatrix(double[][] values) {
        double[][] copy = new double[values.length][];
        for (int i = 0; i < values.length; i++) {
            copy[i] = copyArray(values[i]);
        }
        return copy;
    }

    /**
     * Metrics calculated for one data set.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    private static final class Metrics {

        private final double[] calculatedValues;

        private final double[] residuals;

        private final double[] weightedResiduals;

        private final double rootMeanSquareError;

        private final double meanAbsoluteError;

        private final double weightedRootMeanSquareError;

        private final double reducedChiSquare;

        /**
         * Creates metrics.
         *
         * @param calculatedValues calculated values
         * @param residuals residuals
         * @param weightedResiduals weighted residuals
         * @param rootMeanSquareError root mean square error
         * @param meanAbsoluteError mean absolute error
         * @param weightedRootMeanSquareError weighted root mean square error
         * @param reducedChiSquare reduced chi-square
         */
        private Metrics(double[] calculatedValues, double[] residuals, double[] weightedResiduals, double rootMeanSquareError, double meanAbsoluteError, double weightedRootMeanSquareError, double reducedChiSquare) {
            this.calculatedValues = copyArray(calculatedValues);
            this.residuals = copyArray(residuals);
            this.weightedResiduals = copyArray(weightedResiduals);
            this.rootMeanSquareError = rootMeanSquareError;
            this.meanAbsoluteError = meanAbsoluteError;
            this.weightedRootMeanSquareError = weightedRootMeanSquareError;
            this.reducedChiSquare = reducedChiSquare;
        }

        /**
         * Creates empty metrics for missing validation data.
         *
         * @return empty metrics
         */
        private static Metrics notAvailable() {
            return new Metrics(new double[0], new double[0], new double[0], Double.NaN, Double.NaN, Double.NaN, Double.NaN);
        }
    }

    /**
     * Optimizer-space wrapper that maps transformed parameters back to the physical function.
     *
     * @author Even Solbraa
     * @version 1.0
     */
    private static final class SpecBackedFunction extends BaseFunction {

        private final BaseFunction delegate;

        private final ParameterFittingSpec spec;

        private final ParameterUpdateAdapter adapter;

        /**
         * Creates a spec-backed fitting function.
         *
         * @param delegate physical fitting function
         * @param spec fitting specification
         * @param adapter optional parameter update adapter
         */
        private SpecBackedFunction(BaseFunction delegate, ParameterFittingSpec spec, ParameterUpdateAdapter adapter) {
            this.delegate = delegate;
            this.spec = spec;
            this.adapter = adapter;
            this.params = toInternal(delegate.getFittingParams(), spec);
            this.bounds = spec.getInternalBounds();
            syncDelegate();
        }

        @Override
        public double calcValue(double[] dependentValues) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setFittingParams(int i, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setInitialGuess(double[] guess) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Returns current physical parameter values.
         *
         * @return physical parameter values
         */
        private double[] getPhysicalParameters() {
            return spec.toExternalValues(params);
        }

        /**
         * Synchronizes the delegate function and optional adapter.
         */
        private void syncDelegate() {
            double[] physicalValues = getPhysicalParameters();
            for (int i = 0; i < physicalValues.length; i++) {
                delegate.setFittingParams(i, physicalValues[i]);
            }
            if (adapter != null) {
                adapter.applyParameters(physicalValues);
            }
        }

        /**
         * Converts physical values to optimizer-space values.
         *
         * @param values physical parameter values
         * @param spec fitting specification
         * @return optimizer-space parameter values
         */
        private static double[] toInternal(double[] values, ParameterFittingSpec spec) {
            if (values == null || values.length != spec.getParameters().size()) {
                return spec.getInternalInitialGuess();
            }
            double[] internalValues = new double[values.length];
            for (int i = 0; i < values.length; i++) {
                FittingParameter parameter = spec.getParameters().get(i);
                internalValues[i] = parameter.getTransform().toInternal(values[i], parameter.getLowerBound(), parameter.getUpperBound());
            }
            return internalValues;
        }
    }

    /**
     * Result from a parameter fitting study.
     *
     * @author Even Solbraa
     * @version 1.1
     */
    public static final class Result {

        private final LevenbergMarquardtResult optimizerResult;

        private final double[] fittedParameters;

        private final String[] parameterNames;

        private final double[] calculatedValues;

        private final double[] residuals;

        private final double[] weightedResiduals;

        private final double rootMeanSquareError;

        private final double meanAbsoluteError;

        private final double weightedRootMeanSquareError;

        private final double reducedChiSquare;

        private final ObjectiveFunctionType objectiveFunctionType;

        private final double objectiveValue;

        private final int robustIterations;

        private final double[] validationCalculatedValues;

        private final double[] validationResiduals;

        private final double[] validationWeightedResiduals;

        private final double validationRootMeanSquareError;

        private final double validationMeanAbsoluteError;

        private final double validationWeightedRootMeanSquareError;

        /**
         * Creates a result object.
         *
         * @param optimizerResult optimizer result
         * @param fittedParameters final fitted parameter values
         * @param parameterNames final fitted parameter names
         * @param calculatedValues model calculated values for each data point
         * @param residuals measured minus calculated residuals
         * @param weightedResiduals residuals divided by standard deviations
         * @param rootMeanSquareError unweighted root mean square error
         * @param meanAbsoluteError unweighted mean absolute error
         * @param weightedRootMeanSquareError weighted root mean square error
         * @param reducedChiSquare reduced chi-square using training residuals
         * @param objectiveFunctionType objective function type
         * @param objectiveValue final objective value
         * @param robustIterations number of robust reweighting passes
         * @param validationCalculatedValues validation calculated values
         * @param validationResiduals validation residuals
         * @param validationWeightedResiduals validation weighted residuals
         * @param validationRootMeanSquareError validation root mean square error
         * @param validationMeanAbsoluteError validation mean absolute error
         * @param validationWeightedRootMeanSquareError validation weighted root mean square error
         */
        private Result(LevenbergMarquardtResult optimizerResult, double[] fittedParameters, String[] parameterNames, double[] calculatedValues, double[] residuals, double[] weightedResiduals, double rootMeanSquareError, double meanAbsoluteError, double weightedRootMeanSquareError, double reducedChiSquare, ObjectiveFunctionType objectiveFunctionType, double objectiveValue, int robustIterations, double[] validationCalculatedValues, double[] validationResiduals, double[] validationWeightedResiduals, double validationRootMeanSquareError, double validationMeanAbsoluteError, double validationWeightedRootMeanSquareError) {
            this.optimizerResult = optimizerResult;
            this.fittedParameters = copyArray(fittedParameters);
            this.parameterNames = copyArray(parameterNames);
            this.calculatedValues = copyArray(calculatedValues);
            this.residuals = copyArray(residuals);
            this.weightedResiduals = copyArray(weightedResiduals);
            this.rootMeanSquareError = rootMeanSquareError;
            this.meanAbsoluteError = meanAbsoluteError;
            this.weightedRootMeanSquareError = weightedRootMeanSquareError;
            this.reducedChiSquare = reducedChiSquare;
            this.objectiveFunctionType = objectiveFunctionType;
            this.objectiveValue = objectiveValue;
            this.robustIterations = robustIterations;
            this.validationCalculatedValues = copyArray(validationCalculatedValues);
            this.validationResiduals = copyArray(validationResiduals);
            this.validationWeightedResiduals = copyArray(validationWeightedResiduals);
            this.validationRootMeanSquareError = validationRootMeanSquareError;
            this.validationMeanAbsoluteError = validationMeanAbsoluteError;
            this.validationWeightedRootMeanSquareError = validationWeightedRootMeanSquareError;
        }

        public LevenbergMarquardtResult getOptimizerResult() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isConverged() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getFittedParameters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFittedParameter(int index) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFittedParameter(String parameterName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String[] getParameterNames() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getCalculatedValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getResiduals() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getWeightedResiduals() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRootMeanSquareError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMeanAbsoluteError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWeightedRootMeanSquareError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReducedChiSquare() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ObjectiveFunctionType getObjectiveFunctionType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getObjectiveValue() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getRobustIterations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getValidationCalculatedValues() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getValidationResiduals() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getValidationWeightedResiduals() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getValidationRootMeanSquareError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getValidationMeanAbsoluteError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getValidationWeightedRootMeanSquareError() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
