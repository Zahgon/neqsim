/*
 * LevenbergMarquardtBiasDev.java
 *
 * Created on 22. januar 2001, 23:00
 */
package neqsim.statistics.parameterfitting.nonlinearparameterfitting;

/**
 * LevenbergMarquardtBiasDev class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class LevenbergMarquardtBiasDev extends LevenbergMarquardt {

    /**
     * Constructor for LevenbergMarquardtBiasDev.
     */
    public LevenbergMarquardtBiasDev() {
    }

    @Override
    public LevenbergMarquardtBiasDev clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcChiSquare() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] calcAlphaMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] calcBetaMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
