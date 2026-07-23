package neqsim.thermo.characterization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.system.SystemInterface;

/**
 * NewtonSolveAB class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class NewtonSolveAB implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(NewtonSolveAB.class);

    int iter = 0;

    Matrix Jac;

    Matrix fvec;

    Matrix sol;

    Matrix dx;

    int numberOfComponents = 0;

    TBPCharacterize characterizeClass;

    SystemInterface system = null;

    /**
     * Constructor for NewtonSolveAB.
     */
    public NewtonSolveAB() {
    }

    /**
     * Constructor for NewtonSolveAB.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param characterizeClass a {@link neqsim.thermo.characterization.TBPCharacterize} object
     */
    public NewtonSolveAB(SystemInterface system, TBPCharacterize characterizeClass) {
        this.system = system;
        this.characterizeClass = characterizeClass;
        numberOfComponents = system.getPhase(0).getNumberOfComponents();
        Jac = new Matrix(2, 2);
        fvec = new Matrix(2, 1);
        sol = new Matrix(2, 1);
        sol.set(0, 0, characterizeClass.getPlusCoefs(0));
        sol.set(1, 0, characterizeClass.getPlusCoefs(1));
    }

    public void setfvec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJac() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
