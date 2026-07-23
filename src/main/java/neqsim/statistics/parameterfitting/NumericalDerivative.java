/*
 * NumericalDerivative.java
 *
 * Created on 28. juli 2000, 15:39
 */
package neqsim.statistics.parameterfitting;

/**
 * NumericalDerivative class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public final class NumericalDerivative implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    static final double CON = 1.4;

    static final double CON2 = CON * CON;

    static final double BIG = 1.0e30;

    static final int NTAB = 10;

    static final double SAFE = 2.0;

    /**
     * Dummy constructor, not for use. Class is to be considered static.
     */
    private NumericalDerivative() {
    }

    public static double calcDerivative(StatisticsBaseClass system, int sampleNumber, int parameterNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
