package neqsim.pvtsimulation.util.parameterfitting;

import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;

/**
 * WaxFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class WaxFunction extends LevenbergMarquardtFunction {

    double molarMass = 0.0;

    /**
     * Constructor for WaxFunction.
     */
    public WaxFunction() {
        params = new double[3];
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
