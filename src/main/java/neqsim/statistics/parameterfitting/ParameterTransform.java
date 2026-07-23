package neqsim.statistics.parameterfitting;

import java.io.Serializable;

/**
 * Parameter-space transform used by parameter fitting specifications.
 *
 * @author Even Solbraa
 * @version 1.0
 */
public enum ParameterTransform implements Serializable {

    /**
     * Linear physical parameter space.
     */
    LINEAR,
    /**
     * Natural-log transformed parameter space for positive parameters.
     */
    LOG,
    /**
     * Base-10-log transformed parameter space for positive parameters.
     */
    LOG10,
    /**
     * Logistic transformed space for parameters bounded by finite lower and upper limits.
     */
    LOGISTIC;

    /**
     * Numerical guard for open bounded transforms.
     */
    private static final double BOUND_EPSILON = 1.0e-12;

    public double toInternal(double value, double lowerBound, double upperBound) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double toExternal(double value, double lowerBound, double upperBound) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] toInternalBounds(double lowerBound, double upperBound) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTransformed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Validates that a value is finite.
     *
     * @param name value name used in the exception message
     * @param value value to validate
     * @throws IllegalArgumentException if value is NaN or infinite
     */
    private static void validateFinite(String name, double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be finite");
        }
    }

    /**
     * Validates finite bounds for logistic transforms.
     *
     * @param lowerBound lower physical bound
     * @param upperBound upper physical bound
     * @throws IllegalArgumentException if bounds are not finite or ordered
     */
    private static void validateLogisticBounds(double lowerBound, double upperBound) {
        validateFinite("lowerBound", lowerBound);
        validateFinite("upperBound", upperBound);
        if (lowerBound >= upperBound) {
            throw new IllegalArgumentException("lowerBound must be smaller than upperBound");
        }
    }
}
