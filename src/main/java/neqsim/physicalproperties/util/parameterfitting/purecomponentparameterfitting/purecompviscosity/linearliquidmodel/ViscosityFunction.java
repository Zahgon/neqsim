/*
 * ViscosityFunction.java
 *
 * Created on 24. januar 2001, 23:30
 */
package neqsim.physicalproperties.util.parameterfitting.purecomponentparameterfitting.purecompviscosity.linearliquidmodel;

import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtFunction;

/**
 * ViscosityFunction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ViscosityFunction extends LevenbergMarquardtFunction {

    /**
     * Constructor for ViscosityFunction.
     */
    public ViscosityFunction() {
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
