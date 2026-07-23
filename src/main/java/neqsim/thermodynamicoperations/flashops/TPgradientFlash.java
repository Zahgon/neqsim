/*
 * TPgradientFlash.java
 *
 * Created on 8. mars 2001, 10:56
 */
package neqsim.thermodynamicoperations.flashops;

import Jama.Matrix;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * TPgradientFlash class handles thermodynamic calculations with temperature and pressure gradients.
 *
 * @author ESOL
 */
public class TPgradientFlash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private SystemInterface system;

    private double temperature;

    private double height;

    private Matrix Jac;

    private Matrix fvec;

    private Matrix dx;

    private SystemInterface localSystem;

    private SystemInterface tempSystem;

    private double deltaHeight;

    private double deltaT;

    /**
     * Default constructor for TPgradientFlash.
     */
    public TPgradientFlash() {
    }

    /**
     * Constructor for TPgradientFlash with system, height, and temperature.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param height a double representing the height
     * @param temperature a double representing the temperature
     */
    public TPgradientFlash(SystemInterface system, double height, double temperature) {
        this.system = system;
        this.temperature = temperature;
        this.height = height;
        int numComponents = system.getPhase(0).getNumberOfComponents();
        Jac = new Matrix(numComponents + 1, numComponents + 1);
        fvec = new Matrix(numComponents + 1, 1);
    }

    public void setfvec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJac() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNewX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
