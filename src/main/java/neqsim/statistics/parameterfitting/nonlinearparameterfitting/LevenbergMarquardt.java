/*
 * LevenbergMarquardt.java
 *
 * Created on 22. januar 2001, 23:00
 */
package neqsim.statistics.parameterfitting.nonlinearparameterfitting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.statistics.parameterfitting.StatisticsBaseClass;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardtResult.ConvergenceReason;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * LevenbergMarquardt class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class LevenbergMarquardt extends StatisticsBaseClass {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(LevenbergMarquardt.class);

    /**
     * Minimum number of LM iterations retained for backward-compatible solver behavior.
     */
    private static final int MINIMUM_NUMBER_OF_ITERATIONS = 5;

    /**
     * Chi-square convergence tolerance.
     */
    private static final double CHI_SQUARE_TOLERANCE = 1.0e-6;

    /**
     * Weighted gradient norm convergence tolerance.
     */
    private static final double GRADIENT_TOLERANCE = 1.0e-6;

    double oldChiSquare = 1e100;

    double newChiSquare = 0;

    Matrix parameterStdDevMatrix;

    Matrix parameterUncertaintyMatrix;

    boolean solved = false;

    private int maxNumberOfIterations = 50;

    private LevenbergMarquardtResult result = LevenbergMarquardtResult.notRun();

    /**
     * Constructor for LevenbergMarquardt.
     */
    public LevenbergMarquardt() {
        result = LevenbergMarquardtResult.notRun();
    }

    @Override
    public LevenbergMarquardt clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Updates covariance, correlation and standard-error fields from the final Jacobian.
     */
    private void updateParameterStatistics() {
        double oldMultiFactor = multiFactor;
        try {
            multiFactor = 0.0;
            alpha = calcAlphaMatrix();
            coVarianceMatrix = new Matrix(alpha).inverse();
            calcParameterStandardDeviation();
            calcCorrelationMatrix();
        } catch (RuntimeException ex) {
            coVarianceMatrix = null;
            parameterStandardDeviation = null;
            parameterCorrelationMatrix = null;
            logger.warn("Could not calculate Levenberg-Marquardt covariance information", ex);
        } finally {
            multiFactor = oldMultiFactor;
        }
    }

    /**
     * Returns the current weighted gradient norm.
     *
     * @return norm of the weighted gradient vector
     */
    private double getGradientNorm() {
        if (beta == null) {
            return Double.NaN;
        }
        return new Matrix(beta, 1).norm2();
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxNumberOfIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxNumberOfIterations(int maxNumberOfIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LevenbergMarquardtResult getResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSolved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
