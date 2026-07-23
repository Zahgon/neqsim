package neqsim.thermodynamicoperations.flashops;

import Jama.Matrix;
import neqsim.mathlib.nonlinearsolver.NewtonRhapson;
import neqsim.thermo.system.SystemInterface;

/**
 * sysNewtonRhapsonTPflashNew class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class SysNewtonRhapsonTPflashNew implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int neq = 0;

    int iter = 0;

    int ic02p = -100;

    int ic03p = -100;

    int testcrit = 0;

    int npCrit = 0;

    double beta = 0;

    double ds = 0;

    double dTmax = 1;

    double dPmax = 1;

    double avscp = 0.1;

    double TC1 = 0;

    double TC2 = 0;

    double PC1 = 0;

    double PC2 = 0;

    Matrix Jac;

    Matrix fvec;

    Matrix u;

    Matrix uold;

    Matrix Xgij;

    SystemInterface system;

    int numberOfComponents;

    int speceq = 0;

    Matrix a = new Matrix(4, 4);

    Matrix s = new Matrix(1, 4);

    Matrix xg;

    Matrix xcoef;

    NewtonRhapson solver;

    boolean etterCP = false;

    boolean etterCP2 = false;

    /**
     * Constructor for sysNewtonRhapsonTPflashNew.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param numberOfPhases a int
     * @param numberOfComponents a int
     */
    public SysNewtonRhapsonTPflashNew(SystemInterface system, int numberOfPhases, int numberOfComponents) {
        this.system = system;
        this.numberOfComponents = numberOfComponents;
        neq = numberOfComponents + 1;
        Jac = new Matrix(neq, neq);
        fvec = new Matrix(neq, 1);
        u = new Matrix(neq, 1);
        Xgij = new Matrix(neq, 4);
        setu();
        uold = u.copy();
        // System.out.println("Spec : " +speceq);
        solver = new NewtonRhapson();
        solver.setOrder(3);
    }

    public void setfvec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJac() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setu() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solve(int np) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
