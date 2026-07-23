package neqsim.pvtsimulation.util.parameterfitting;

import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;
import neqsim.thermo.system.SystemInterface;

/**
 * CMEFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class CMEFunction extends LevenbergMarquardtFunction {

    double molarMass = 0.0;

    double saturationVolume = 0;

    double saturationPressure = 0;

    double Zsaturation = 0;

    /**
     * Constructor for CMEFunction.
     */
    public CMEFunction() {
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
