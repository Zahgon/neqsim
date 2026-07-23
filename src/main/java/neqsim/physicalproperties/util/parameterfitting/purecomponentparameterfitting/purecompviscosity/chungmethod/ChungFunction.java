package neqsim.physicalproperties.util.parameterfitting.purecomponentparameterfitting.purecompviscosity.chungmethod;

import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;

/**
 * ChungFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ChungFunction extends LevenbergMarquardtFunction {

    /**
     * Constructor for ChungFunction.
     */
    public ChungFunction() {
        params = new double[1];
    }

    @Override
    public double calcValue(double[] dependentValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFittingParams(int i, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
