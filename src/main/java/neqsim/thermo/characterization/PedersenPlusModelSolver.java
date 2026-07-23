package neqsim.thermo.characterization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.system.SystemInterface;

/**
 * PedersenPlusModelSolver class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class PedersenPlusModelSolver implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PedersenPlusModelSolver.class);

    int iter = 0;

    Matrix JacAB;

    Matrix JacCD;

    Matrix fvecAB;

    Matrix fvecCD;

    Matrix solAB;

    Matrix solCD;

    Matrix dx;

    int numberOfComponents = 0;

    PlusFractionModel.PedersenPlusModel characterizeClass;

    SystemInterface system = null;

    /**
     * Constructor for PedersenPlusModelSolver.
     */
    public PedersenPlusModelSolver() {
    }

    /**
     * Constructor for PedersenPlusModelSolver.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param characterizeClass a {@link neqsim.thermo.characterization.PlusFractionModel.PedersenPlusModel} object
     */
    public PedersenPlusModelSolver(SystemInterface system, PlusFractionModel.PedersenPlusModel characterizeClass) {
        this.system = system;
        this.characterizeClass = characterizeClass;
        numberOfComponents = system.getPhase(0).getNumberOfComponents();
        JacAB = new Matrix(2, 2);
        fvecAB = new Matrix(2, 1);
        solAB = new Matrix(2, 1);
        solAB.set(0, 0, characterizeClass.getCoef(0));
        solAB.set(1, 0, characterizeClass.getCoef(1));
        JacCD = new Matrix(2, 2);
        fvecCD = new Matrix(2, 1);
        solCD = new Matrix(2, 1);
        solCD.set(0, 0, characterizeClass.getCoef(2));
        solCD.set(1, 0, characterizeClass.getCoef(3));
    }

    public void setfvecAB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJacAB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setfvecCD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJacCD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
