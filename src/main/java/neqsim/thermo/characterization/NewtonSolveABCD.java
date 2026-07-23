package neqsim.thermo.characterization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.system.SystemInterface;

/**
 * NewtonSolveABCD class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class NewtonSolveABCD implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(NewtonSolveABCD.class);

    int iter = 0;

    Matrix Jac;

    Matrix fvec;

    Matrix sol;

    Matrix dx;

    int numberOfComponents = 0;

    TBPCharacterize characterizeClass;

    double[] calcTPBfraction = null;

    /**
     * Constructor for NewtonSolveABCD.
     */
    public NewtonSolveABCD() {
    }

    /**
     * Constructor for NewtonSolveABCD.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param characterizeClass a {@link neqsim.thermo.characterization.TBPCharacterize} object
     */
    public NewtonSolveABCD(SystemInterface system, TBPCharacterize characterizeClass) {
        // this.system = system;
        this.characterizeClass = characterizeClass;
        numberOfComponents = system.getPhase(0).getNumberOfComponents();
        Jac = new Matrix(2 * characterizeClass.getLength(), 4);
        fvec = new Matrix(2 * characterizeClass.getLength(), 1);
        sol = new Matrix(4, 1);
        sol.set(0, 0, characterizeClass.getCoef(0));
        sol.set(1, 0, characterizeClass.getCoef(1));
        sol.set(2, 0, characterizeClass.getCoef(2));
        sol.set(3, 0, characterizeClass.getCoef(3));
        calcTPBfraction = new double[characterizeClass.getLength()];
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
