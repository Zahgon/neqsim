package neqsim.pvtsimulation.regression;

/**
 * Configuration for a regression parameter including bounds and initial guess.
 *
 * @author ESOL
 * @version 1.0
 */
public class RegressionParameterConfig {

    private RegressionParameter parameter;

    private double lowerBound;

    private double upperBound;

    private double initialGuess;

    private double optimizedValue = Double.NaN;

    /**
     * Create a regression parameter configuration.
     *
     * @param parameter the parameter type
     * @param lowerBound lower bound
     * @param upperBound upper bound
     * @param initialGuess initial guess
     */
    public RegressionParameterConfig(RegressionParameter parameter, double lowerBound, double upperBound, double initialGuess) {
        this.parameter = parameter;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.initialGuess = initialGuess;
    }

    public RegressionParameter getParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLowerBound() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLowerBound(double lowerBound) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUpperBound() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUpperBound(double upperBound) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInitialGuess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialGuess(double initialGuess) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOptimizedValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOptimizedValue(double optimizedValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
