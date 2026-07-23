package neqsim.pvtsimulation.util.parameterfitting;

import neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity.FrictionTheoryViscosityMethod;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;

/**
 * ViscosityFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ViscosityFunction extends LevenbergMarquardtFunction {

    double molarMass = 0.0;

    boolean includeWaxEmulsionViscosity = true;

    /**
     * Constructor for ViscosityFunction.
     */
    public ViscosityFunction() {
        params = new double[1];
    }

    /**
     * Constructor for ViscosityFunction.
     *
     * @param includeWax a boolean
     */
    public ViscosityFunction(boolean includeWax) {
        params = new double[1];
        includeWaxEmulsionViscosity = includeWax;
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
