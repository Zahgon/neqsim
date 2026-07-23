package neqsim.pvtsimulation.util.parameterfitting;

import neqsim.pvtsimulation.simulation.SaturationPressure;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;

/**
 * FunctionJohanSverderup class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class FunctionJohanSverderup extends LevenbergMarquardtFunction {

    double molarMass = 0.0;

    /**
     * Constructor for FunctionJohanSverderup.
     */
    public FunctionJohanSverderup() {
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
