/*
 * newtonRhapson.java
 *
 * Created on 15. juli 2000, 17:43
 */
package neqsim.mathlib.nonlinearsolver;

import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * newtonRhapson class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class NewtonRhapson implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int order;

    double[] polyConstants;

    double funkVal = 0;

    /**
     * Convergence tolerance.
     */
    private static final double EPS = 1e-10;

    double derivVal = 0;

    double dubDerivVal = 0;

    private int maxIterations = 500;

    double xNew = 0;

    double xNew2;

    double x = 0;

    /**
     * Constructor for newtonRhapson.
     */
    public NewtonRhapson() {
    }

    public void setOrder(int o) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConstants(double[] constants) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double funkValue(double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double derivValue(double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dubDerivValue(double x) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solve(double xin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solve1order(double xin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
