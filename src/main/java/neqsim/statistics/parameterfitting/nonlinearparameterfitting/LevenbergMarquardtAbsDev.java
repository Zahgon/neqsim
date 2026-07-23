/*
 * LevenbergMarquardtAbsDev.java
 *
 * Created on 22. januar 2001, 23:00
 */
package neqsim.statistics.parameterfitting.nonlinearparameterfitting;

/**
 * LevenbergMarquardtAbsDev class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class LevenbergMarquardtAbsDev extends LevenbergMarquardt {

    /**
     * Constructor for LevenbergMarquardtAbsDev.
     */
    public LevenbergMarquardtAbsDev() {
    }

    @Override
    public LevenbergMarquardtAbsDev clone() {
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
