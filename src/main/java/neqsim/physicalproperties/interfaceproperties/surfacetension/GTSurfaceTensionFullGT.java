package neqsim.physicalproperties.interfaceproperties.surfacetension;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import no.uib.cipr.matrix.BandMatrix;
import no.uib.cipr.matrix.DenseMatrix;

/**
 * GTSurfaceTensionFullGT class. Solving for the surface tension by direct Newton method. <br>
 * TODO: Make use of binary interaction parameter for the influence parameter \f$\beta_{ij}\f$ when this becomes
 * available in NeqSIM API.
 *
 * @author Olaf Trygve Berglihn olaf.trygve.berglihn@sintef.no
 * @author John C. Morud john.c.morud@sintef.no
 * @version $Id: $Id
 */
public class GTSurfaceTensionFullGT {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(GTSurfaceTensionFullGT.class);

    // Number of components.
    private int ncomp;

    // Local work copy of flashed system.
    private SystemInterface sys;

    // Influence parameter.
    private double[] ci;

    // Chemical potentials at equilibrium.
    private double[] mueq;

    // Density in bulk phase 1.
    private double[] rho_ph1;

    // Density in bulk phase 2.
    private double[] rho_ph2;

    // Temperature.
    private double t;

    // Bulk pressure [Pa]
    private double[] p0;

    // Scaling factor for NeqSIM conversion.
    private static final double Pa = 1e-5;

    // Scaling factor for NeqSIM conversion.
    private static final double m3 = 1e-5;

    public double normtol = 1e-11;

    public double reltol = 1e-6;

    public double abstol = 1e-6;

    public int maxit = 40;

    // Set to false for debug mode.
    private static final boolean NDEBUG = true;

    // Set to true for profile plot.
    private static final boolean DEBUGPLOT = false;

    /**
     * Constructor for GTSurfaceTensionFullGT.
     *
     * @param flashedSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param phase1 a int
     * @param phase2 a int
     */
    public GTSurfaceTensionFullGT(SystemInterface flashedSystem, int phase1, int phase2) {
        int i = 0;
        // Setup local system clone and some parameters.
        this.sys = flashedSystem.clone();
        this.ncomp = this.sys.getPhase(0).getNumberOfComponents();
        this.t = this.sys.getPhase(0).getTemperature();
        this.rho_ph1 = new double[this.ncomp];
        this.rho_ph2 = new double[this.ncomp];
        this.p0 = new double[1];
        this.ci = new double[this.ncomp];
        this.mueq = new double[this.ncomp];
        boolean hasAddedComp = false;
        for (i = 0; i < this.ncomp; i++) {
            if (this.sys.getPhase(phase1).getComponent(i).getx() < Double.MIN_VALUE) {
                this.sys.addComponent(i, this.sys.getTotalNumberOfMoles() / 1e10);
                hasAddedComp = true;
            }
        }
        if (hasAddedComp) {
            neqsim.thermodynamicoperations.ThermodynamicOperations ops = new neqsim.thermodynamicoperations.ThermodynamicOperations(this.sys);
            ops.TPflash();
        }
        /*
     * Get influence parameters and densities at phase equilibrium.
     */
        for (i = 0; i < this.ncomp; i++) {
            this.ci[i] = this.sys.getPhase(0).getComponent(i).getSurfaceTenisionInfluenceParameter(t);
            this.rho_ph1[i] = this.sys.getPhase(phase1).getComponent(i).getx() / this.sys.getPhase(phase1).getMolarVolume() / m3;
            this.rho_ph2[i] = this.sys.getPhase(phase2).getComponent(i).getx() / this.sys.getPhase(phase2).getMolarVolume() / m3;
        }
        this.sys.setBeta(1.0);
        this.sys.init(0);
        this.sys.setUseTVasIndependentVariables(true);
        this.sys.setNumberOfPhases(1);
        this.sys.getPhase(0).setTotalVolume(1.0);
        this.sys.useVolumeCorrection(false);
        this.sys.setEmptyFluid();
        double[] nv = new double[this.ncomp];
        for (i = 0; i < ncomp; i++) {
            nv[i] = this.rho_ph1[i] * Pa;
        }
        this.sys.setTotalFlowRate(1.0, "mol/sec");
        // added by Even S 18/02/2020 (can not set molar composition if total flow is zero
        this.sys.setMolarComposition(nv);
        this.sys.init_x_y();
        this.sys.setBeta(1.0);
        this.sys.init(3);
    }

    public double runcase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double Newton(double[][] cij, double L, int N_Newton, double allowedRelChange, boolean highOrder, boolean directMethod, double[][] rhomat, SystemInterface sys, int ncomp, double t, double[] mueq) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void directsolve(double[][] rres, double[][][] JJ, double[][] C, double H, int Ngrid, double[][] rhomat, int ncomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double sigmaCalc(double h, double[][] rrho, double[][] C, boolean highOrder, double[][] drhodz, int ncomp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_std_integral(double[] z, double[][] C, double[][] drhodz) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void delta_mu(SystemInterface sys, int ncomp, double t, double[] mueq, double[] rho, double[] delta_mu, double[][] dmu_drho) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double[] linspace(double a, double b, int N) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void debugPlot(double[] x, double[][] y) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void initmu(SystemInterface sys, int ncomp, double t, double[] rho_ph1, double[] rho_ph2, double[] mueq, double[] p0, double reltol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
