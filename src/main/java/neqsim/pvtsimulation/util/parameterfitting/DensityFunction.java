package neqsim.pvtsimulation.util.parameterfitting;

import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;

/**
 * DensityFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class DensityFunction extends LevenbergMarquardtFunction {

    double molarMass = 0.0;

    /**
     * Constructor for DensityFunction.
     */
    public DensityFunction() {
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
