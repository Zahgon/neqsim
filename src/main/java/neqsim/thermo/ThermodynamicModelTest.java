/*
 * ThermodynamicModelTest.java
 *
 * Created on 7. mai 2001, 19:20
 */
package neqsim.thermo;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * ThermodynamicModelTest class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ThermodynamicModelTest implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ThermodynamicModelTest.class);

    SystemInterface system;

    private double maxError = 1e-10;

    /**
     * Constructor for ThermodynamicModelTest.
     */
    public ThermodynamicModelTest() {
    }

    /**
     * Constructor for ThermodynamicModelTest.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ThermodynamicModelTest(SystemInterface system) {
        this.system = system;
    }

    public void runTest() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean checkFugacityCoefficients() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * checkFugacityCoefficientsDn.
     *
     * @return a boolean
     */
    // public boolean checkFugacityCoefficientsDn() {
    public boolean checkFugacityCoefficientsDn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean checkFugacityCoefficientsDn2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean checkFugacityCoefficientsDP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean checkFugacityCoefficientsDT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean checkNumerically() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxError(double maxErr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
