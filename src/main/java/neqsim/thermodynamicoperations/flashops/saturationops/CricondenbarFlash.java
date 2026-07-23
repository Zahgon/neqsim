package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * CricondenbarFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class CricondenbarFlash extends ConstantDutyPressureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ConstantDutyFlash.class);

    Matrix Jac;

    Matrix fvec;

    /**
     * Constructor for CricondenbarFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public CricondenbarFlash(SystemInterface system) {
        super(system);
        Jac = new Matrix(system.getPhase(0).getNumberOfComponents() + 1, system.getPhase(0).getNumberOfComponents() + 1);
        fvec = new Matrix(system.getPhase(0).getNumberOfComponents() + 1, 1);
    }

    public double calcx() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double initMoleFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void run2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setfvec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJac() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
