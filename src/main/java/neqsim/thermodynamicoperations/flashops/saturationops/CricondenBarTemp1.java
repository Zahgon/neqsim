package neqsim.thermodynamicoperations.flashops.saturationops;

import Jama.Matrix;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * cricondenBarTemp1 class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class CricondenBarTemp1 implements java.io.Serializable {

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

    Matrix dx;

    Matrix xcoef;

    /**
     * Constructor for cricondenBarTemp1.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public CricondenBarTemp1(SystemInterface system) {
        this.system = system;
        this.numberOfComponents = system.getPhase(0).getNumberOfComponents();
        neq = numberOfComponents;
        Jac = new Matrix(neq + 2, neq + 2);
        fvec = new Matrix(neq + 2, 1);
        u = new Matrix(neq + 2, 1);
        Xgij = new Matrix(neq + 2, 4);
        setu();
        uold = u.copy();
        // System.out.println("Spec : " +speceq);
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

    public double solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] get(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getPoints(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
