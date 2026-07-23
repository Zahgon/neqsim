package neqsim.pvtsimulation.util.parameterfitting;

import neqsim.pvtsimulation.simulation.SaturationPressure;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;
import neqsim.thermo.system.SystemInterface;

/**
 * SaturationPressureFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SaturationPressureFunction extends LevenbergMarquardtFunction {

    double molarMass = 0.0;

    /**
     * Constructor for SaturationPressureFunction.
     */
    public SaturationPressureFunction() {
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
