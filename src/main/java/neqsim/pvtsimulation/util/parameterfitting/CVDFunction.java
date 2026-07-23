package neqsim.pvtsimulation.util.parameterfitting;

import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;
import neqsim.thermo.system.SystemInterface;

/**
 * CVDFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class CVDFunction extends LevenbergMarquardtFunction {

    double molarMass = 0.0;

    double saturationVolume = 0;

    double saturationPressure = 0;

    double Zsaturation = 0;

    /**
     * Constructor for CVDFunction.
     */
    public CVDFunction() {
        params = new double[3];
    }

    public void calcSaturationConditions(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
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
