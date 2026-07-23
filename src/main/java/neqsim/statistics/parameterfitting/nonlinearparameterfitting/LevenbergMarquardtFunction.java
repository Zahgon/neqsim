package neqsim.statistics.parameterfitting.nonlinearparameterfitting;

import neqsim.statistics.parameterfitting.BaseFunction;

/**
 * LevenbergMarquardtFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class LevenbergMarquardtFunction extends BaseFunction {

    /**
     * Constructor for LevenbergMarquardtFunction.
     */
    public LevenbergMarquardtFunction() {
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
    public double getFittingParams(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getFittingParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfFittingParams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFittingParams(double[] value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFittingParam(int parameterNumber, double parameterVal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
