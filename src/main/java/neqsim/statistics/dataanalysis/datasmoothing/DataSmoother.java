/*
 * DataSmoother.java
 *
 * Created on 31. januar 2001, 21:27
 */
package neqsim.statistics.dataanalysis.datasmoothing;

import Jama.Matrix;

/**
 * DataSmoothor class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class DataSmoother {

    double[] nonSmoothedNumbers;

    double[] smoothedNumbers;

    double[] cCoef;

    int nl = 0;

    int nr = 0;

    int ld = 0;

    int m = 0;

    int mm = 0;

    int imj = 0;

    int kk = 0;

    int[] index;

    double[][] a;

    double[] b;

    double sum = 0;

    double fac = 0;

    /**
     * Constructor for DataSmoothor.
     *
     * @param nonSmoothedNumbers an array of type double
     * @param nl a int
     * @param nr a int
     * @param ld a int
     * @param m a int
     */
    public DataSmoother(double[] nonSmoothedNumbers, int nl, int nr, int ld, int m) {
        this.nonSmoothedNumbers = new double[nonSmoothedNumbers.length];
        this.smoothedNumbers = new double[nonSmoothedNumbers.length];
        this.cCoef = new double[nonSmoothedNumbers.length];
        this.nonSmoothedNumbers = nonSmoothedNumbers;
        System.arraycopy(nonSmoothedNumbers, 0, smoothedNumbers, 0, nonSmoothedNumbers.length);
        this.nl = nl;
        this.nr = nr;
        this.ld = ld;
        this.m = m;
    }

    public void runSmoothing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void findCoefs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSmoothedNumbers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getSmoothedNumbers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
