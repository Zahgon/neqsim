package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.mathlib.nonlinearsolver.NewtonRhapson;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * sysNewtonRhapsonPHflash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class SysNewtonRhapsonPHflash implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SysNewtonRhapsonPHflash.class);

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

    double specVar = 0;

    Matrix Jac;

    Matrix fvec;

    Matrix gTvec;

    Matrix gPvec;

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

    double dVdT = 0;

    int type = 0;

    double dPdT = 0;

    /**
     * Constructor for sysNewtonRhapsonPHflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param numberOfPhases a int
     * @param numberOfComponents a int
     */
    public SysNewtonRhapsonPHflash(SystemInterface system, int numberOfPhases, int numberOfComponents) {
        this.system = system;
        this.numberOfComponents = numberOfComponents;
        neq = numberOfComponents;
        Jac = new Matrix(neq + 2, neq + 2);
        fvec = new Matrix(neq + 2, 1);
        gTvec = new Matrix(neq, 1);
        gPvec = new Matrix(neq, 1);
        u = new Matrix(neq + 2, 1);
        Xgij = new Matrix(neq + 2, 4);
        setu();
        uold = u.copy();
        // logger.info("Spec : " +speceq);
        solver = new NewtonRhapson();
        solver.setOrder(3);
    }

    /**
     * Constructor for sysNewtonRhapsonPHflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param numberOfPhases a int
     * @param numberOfComponents a int
     * @param type a int
     */
    public SysNewtonRhapsonPHflash(SystemInterface system, int numberOfPhases, int numberOfComponents, int type) {
        this(system, numberOfPhases, numberOfComponents);
        this.type = type;
    }

    public void setSpec(double spec) {
        throw new UnsupportedOperationException("STUB: not implemented");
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

    public int solve(int np) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
