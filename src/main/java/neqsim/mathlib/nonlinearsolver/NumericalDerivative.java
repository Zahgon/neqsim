/*
 * NumericalDerivative.java
 *
 * Created on 28. juli 2000, 15:39
 */
package neqsim.mathlib.nonlinearsolver;

import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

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

    static final double BIG = 1 * Math.pow(10, 30);

    static final int NTAB = 100;

    static final double SAFE = 2;

    /**
     * Dummy constructor, not for use. Class is to be considered static.
     */
    private NumericalDerivative() {
    }

    public static double fugcoefDiffPres(ComponentInterface component, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fugcoefDiffTemp(ComponentInterface component, PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
