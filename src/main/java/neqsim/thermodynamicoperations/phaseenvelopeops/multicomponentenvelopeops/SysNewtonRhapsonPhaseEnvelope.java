package neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.mathlib.nonlinearsolver.NewtonRhapson;
import neqsim.thermo.system.SystemInterface;

/**
 * sysNewtonRhapsonPhaseEnvelope class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class SysNewtonRhapsonPhaseEnvelope implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SysNewtonRhapsonPhaseEnvelope.class);

    double sumx = 0;

    double sumy = 0;

    int neq = 0;

    int iter = 0;

    int iter2 = 0;

    int ic02p = -100;

    int ic03p = -100;

    int testcrit = 0;

    int npCrit = 0;

    double beta = 0;

    double ds = 0;

    double dTmax = 10;

    double dPmax = 10;

    double TC1 = 0;

    double TC2 = 0;

    double PC1 = 0;

    double PC2 = 0;

    double specVal = 0.0;

    int lc = 0;

    int hc = 0;

    double sumlnKvals;

    Matrix Jac;

    Matrix fvec;

    Matrix u;

    Matrix uold;

    Matrix uolder;

    Matrix ucrit;

    Matrix ucritold;

    Matrix Xgij;

    SystemInterface system;

    int numberOfComponents;

    int speceq = 0;

    Matrix a = new Matrix(4, 4);

    Matrix dxds = null;

    Matrix s = new Matrix(1, 4);

    Matrix xg;

    Matrix xcoef;

    NewtonRhapson solver;

    boolean etterCP = false;

    boolean etterCP2 = false;

    boolean calcCP = false;

    boolean ettercricoT = false;

    Matrix xcoefOld;

    double sign = 1.0;

    double dt;

    double dp;

    double norm;

    double vol = Math.pow(10, 5);

    double volold = Math.pow(10, 5);

    double volold2 = Math.pow(10, 5);

    /**
     * Constructor for sysNewtonRhapsonPhaseEnvelope.
     */
    public SysNewtonRhapsonPhaseEnvelope() {
    }

    /**
     * Constructor for sysNewtonRhapsonPhaseEnvelope.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param numberOfPhases a int
     * @param numberOfComponents a int
     */
    public SysNewtonRhapsonPhaseEnvelope(SystemInterface system, int numberOfPhases, int numberOfComponents) {
        this.system = system;
        this.numberOfComponents = numberOfComponents;
        neq = numberOfComponents + 2;
        // this is the jacobian of the system of equations
        Jac = new Matrix(neq, neq);
        // this is the system of equations
        fvec = new Matrix(neq, 1);
        // this is the vector of variables
        u = new Matrix(neq, 1);
        Xgij = new Matrix(neq, 4);
        setu();
        uold = u.copy();
        findSpecEqInit();
        solver = new NewtonRhapson();
        solver.setOrder(3);
    }

    public void setfvec22() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setfvec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void findSpecEqInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void findSpecEq() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useAsSpecEq(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public final void calc_x_y() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJac2() {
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

    public void calcInc(int np) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcInc2(int np) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcCrit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNpCrit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double sign(double a, double b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solve(int np) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
