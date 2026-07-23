package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.component.ComponentSrkCPA;

/**
 * Broyden quasi-Newton implicit CPA phase solver.
 *
 * <p>
 * Improves on the fully implicit coupled Newton-Raphson approach of Igben et al. (2026) by using Broyden's rank-1
 * update of the inverse Jacobian after the first full Newton step. This reduces the per-iteration cost from O(n_s^3)
 * (Gaussian elimination) to O(n_s^2) (rank-1 update via the Sherman-Morrison formula), while maintaining superlinear
 * convergence.
 * </p>
 *
 * <p>
 * Algorithm:
 * </p>
 * <ol>
 * <li>Iteration 1: Compute full analytic Jacobian J, invert to get H = J^{-1}, solve delta_x = -H * R</li>
 * <li>Iterations 2+: Update H via Broyden's "good" formula: H_{k+1} = H_k + (dx - H_k*df) * (dx^T * H_k) / (dx^T * H_k
 * * df)</li>
 * <li>Periodic refresh: Recompute full Jacobian when convergence stalls (||R_new||/||R_old|| &gt; 0.5 for 2 consecutive
 * steps)</li>
 * </ol>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>C.G. Broyden, A class of methods for solving nonlinear simultaneous equations, Math. Comput. 19 (1965)
 * 577-593.</li>
 * <li>O.N. Igben et al., Fully implicit algorithm for CPA EOS, Fluid Phase Equilib. 608 (2026) 114734.</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PhaseSrkCPABroydenImplicit extends PhaseSrkCPAs {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(PhaseSrkCPABroydenImplicit.class);

    /**
     * Maximum iterations for the coupled solver.
     */
    private static final int MAX_ITERATIONS = 100;

    /**
     * Convergence tolerance for the coupled system.
     */
    private static final double CONVERGENCE_TOL = 1.0e-12;

    /**
     * Maximum relative step size per iteration.
     */
    private static final double MAX_REL_STEP = 0.5;

    /**
     * Restart threshold parameter alpha.
     */
    private static final double RESTART_ALPHA = 0.1;

    /**
     * Minimum iterations before allowing Broyden updates.
     */
    private static final int MIN_NEWTON_STEPS = 2;

    /**
     * Residual threshold below which Broyden updates are allowed.
     */
    private static final double BROYDEN_SWITCH_TOL = 1.0e-4;

    /**
     * Stall detection: refresh Jacobian if ratio exceeds this for consecutive steps.
     */
    private static final double STALL_RATIO = 0.3;

    // --- Profiling counters ---
    /**
     * Total molarVolume calls.
     */
    private static volatile long callCount = 0;

    /**
     * Total iterations across all calls.
     */
    private static volatile long totalIters = 0;

    /**
     * Total Jacobian evaluations (full Newton steps).
     */
    private static volatile long jacobianEvals = 0;

    /**
     * Total Broyden updates (quasi-Newton steps).
     */
    private static volatile long broydenUpdates = 0;

    /**
     * Total fallbacks to nested solver.
     */
    private static volatile long fallbackCount = 0;

    public static void resetProfileCounters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String getProfileSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for PhaseSrkCPABroydenImplicit.
     */
    public PhaseSrkCPABroydenImplicit() {
        thermoPropertyModelName = "SRK-CPA-EoS-BroydenImplicit";
    }

    @Override
    public PhaseSrkCPABroydenImplicit clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Build the analytic Jacobian for the coupled (n_s+1)-dimensional system.
     *
     * @param jac the Jacobian matrix to populate (dim x dim)
     * @param xSite site fraction values
     * @param siteMoles moles per site
     * @param totalVol total volume V
     * @param gdv1 g'(V) - 1/V
     * @param zeta current B/(nV)
     * @param btemp co-volume B
     * @param dim system dimension (ns+1)
     * @param ns number of association sites
     */
    private void buildJacobian(double[][] jac, double[] xSite, double[] siteMoles, double totalVol, double gdv1, double zeta, double btemp, int dim, int ns) {
        // J_XX block
        for (int k = 0; k < ns; k++) {
            double xk2 = xSite[k] * xSite[k];
            for (int j = 0; j < ns; j++) {
                double dkj = (k == j) ? 1.0 : 0.0;
                jac[k][j] = dkj + xk2 * siteMoles[j] * delta[k][j] / totalVol;
            }
        }
        // j_X_zeta column
        double dVdZeta = -btemp / (numberOfMolesInPhase * zeta * zeta);
        for (int k = 0; k < ns; k++) {
            double xk2 = xSite[k] * xSite[k];
            double sumDeriv = 0.0;
            for (int j = 0; j < ns; j++) {
                double deltaKJ = delta[k][j];
                double dDeltadV = deltaKJ * gcpav;
                sumDeriv += siteMoles[j] * xSite[j] * (dDeltadV * totalVol - deltaKJ) / (totalVol * totalVol);
            }
            jac[k][ns] = xk2 * sumDeriv * dVdZeta;
        }
        // j_zeta_X row
        for (int k = 0; k < ns; k++) {
            double sumJ = 0.0;
            for (int j = 0; j < ns; j++) {
                sumJ += siteMoles[j] * delta[k][j] * xSite[j];
            }
            jac[ns][k] = btemp / numberOfMolesInPhase * cpaon * (siteMoles[k] / totalVol) * gdv1 * sumJ;
        }
        // J_zeta_zeta scalar
        double BonV2 = zeta * zeta;
        jac[ns][ns] = 1.0 + btemp / (BonV2) * (btemp / numberOfMolesInPhase * dFdVdV());
    }

    /**
     * Invert matrix A into Ainv using Gauss-Jordan elimination with partial pivoting.
     *
     * @param a input matrix (will be modified)
     * @param ainv output inverse matrix
     * @param n matrix dimension
     * @return true if successful, false if singular
     */
    private static boolean invertMatrix(double[][] a, double[][] ainv, int n) {
        // Set ainv = identity
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                ainv[i][j] = (i == j) ? 1.0 : 0.0;
            }
        }
        // Make copy of a (we'll modify it)
        double[][] work = new double[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(a[i], 0, work[i], 0, n);
        }
        // Forward elimination with partial pivoting
        for (int col = 0; col < n; col++) {
            int maxRow = col;
            double maxVal = Math.abs(work[col][col]);
            for (int row = col + 1; row < n; row++) {
                double val = Math.abs(work[row][col]);
                if (val > maxVal) {
                    maxVal = val;
                    maxRow = row;
                }
            }
            if (maxVal < 1.0e-30) {
                return false;
            }
            if (maxRow != col) {
                double[] tempRow = work[col];
                work[col] = work[maxRow];
                work[maxRow] = tempRow;
                tempRow = ainv[col];
                ainv[col] = ainv[maxRow];
                ainv[maxRow] = tempRow;
            }
            double pivot = work[col][col];
            for (int k = 0; k < n; k++) {
                work[col][k] /= pivot;
                ainv[col][k] /= pivot;
            }
            for (int row = 0; row < n; row++) {
                if (row == col) {
                    continue;
                }
                double factor = work[row][col];
                for (int k = 0; k < n; k++) {
                    work[row][k] -= factor * work[col][k];
                    ainv[row][k] -= factor * ainv[col][k];
                }
            }
        }
        return true;
    }

    /**
     * Broyden's "good" rank-1 update of the inverse Jacobian H.
     *
     * <p>
     * Updates H in-place using: H_new = H + (dx - H*df) * (dx^T * H) / (dx^T * H * df)
     * </p>
     *
     * <p>
     * This is the Sherman-Morrison formula applied to the secant condition. Cost: O(n^2).
     * </p>
     *
     * @param invJ inverse Jacobian matrix H (updated in-place)
     * @param dxVec step vector: x_{k+1} - x_k
     * @param dfVec residual change vector: R(x_{k+1}) - R(x_k)
     * @param n system dimension
     */
    private static void broydenUpdate(double[][] invJ, double[] dxVec, double[] dfVec, int n) {
        // Compute H * df
        double[] hdf = new double[n];
        for (int i = 0; i < n; i++) {
            double s = 0.0;
            for (int j = 0; j < n; j++) {
                s += invJ[i][j] * dfVec[j];
            }
            hdf[i] = s;
        }
        // Compute dx^T * H (row vector)
        double[] dxH = new double[n];
        for (int j = 0; j < n; j++) {
            double s = 0.0;
            for (int i = 0; i < n; i++) {
                s += dxVec[i] * invJ[i][j];
            }
            dxH[j] = s;
        }
        // Compute denominator: dx^T * H * df = dxH . df
        double denom = 0.0;
        for (int j = 0; j < n; j++) {
            denom += dxH[j] * dfVec[j];
        }
        // Guard against zero denominator
        if (Math.abs(denom) < 1.0e-30) {
            // Skip update if denominator is negligible
            return;
        }
        // Compute numerator vector: dx - H*df
        double[] numVec = new double[n];
        for (int i = 0; i < n; i++) {
            numVec[i] = dxVec[i] - hdf[i];
        }
        // Update: H += numVec * dxH^T / denom
        double invDenom = 1.0 / denom;
        for (int i = 0; i < n; i++) {
            double numI = numVec[i] * invDenom;
            for (int j = 0; j < n; j++) {
                invJ[i][j] += numI * dxH[j];
            }
        }
    }

    // --- Inherited helper methods (same as PhaseSrkCPAfullyImplicit) ---
    /**
     * Update delta = deltaNog * g.
     */
    private void updateDeltaWithG() {
        int ns = getTotalNumberOfAccociationSites();
        for (int i = 0; i < ns; i++) {
            for (int j = i; j < ns; j++) {
                delta[i][j] = deltaNog[i][j] * gcpa;
                delta[j][i] = delta[i][j];
            }
        }
    }

    /**
     * Set XA site fractions from flat array onto component objects.
     *
     * @param xSite array of site fractions
     */
    private void setXsiteOnComponents(double[] xSite) {
        int temp = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            for (int j = 0; j < componentArray[i].getNumberOfAssociationSites(); j++) {
                ((ComponentCPAInterface) componentArray[i]).setXsite(j, xSite[temp + j]);
            }
            temp += componentArray[i].getNumberOfAssociationSites();
        }
    }

    /**
     * Read XA site fractions from component objects into flat array.
     *
     * @param xSite array to fill
     */
    private void readXsiteFromComponents(double[] xSite) {
        int temp = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            for (int j = 0; j < componentArray[i].getNumberOfAssociationSites(); j++) {
                xSite[temp + j] = ((ComponentSrkCPA) componentArray[i]).getXsite()[j];
            }
            temp += componentArray[i].getNumberOfAssociationSites();
        }
    }

    // --- Work arrays for initCPAMatrix type 1 (same as fully implicit) ---
    private transient double[][] workKlk = null;

    private transient double[][] workHess = null;

    private transient double[] workKsi = null;

    private transient double[] workM = null;

    private transient double[] workKlkKsi = null;

    private transient double[] workXV = null;

    private transient int workNs = 0;

    /**
     * Ensure work arrays are allocated for the given association site count.
     *
     * @param ns number of association sites
     */
    private void ensureWorkArrays(int ns) {
        if (ns != workNs) {
            workKlk = new double[ns][ns];
            workHess = new double[ns][ns];
            workKsi = new double[ns];
            workM = new double[ns];
            workKlkKsi = new double[ns];
            workXV = new double[ns];
            workNs = ns;
        }
    }

    @Override
    public void initCPAMatrix(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolumeChangePhase(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Solve a linear system Ax = b in-place using Gaussian elimination with partial pivoting.
     *
     * @param a coefficient matrix (modified in place)
     * @param b right-hand side (solution on return)
     * @param n system dimension
     * @return true if solve succeeded
     */
    private static boolean solveLinearSystem(double[][] a, double[] b, int n) {
        for (int col = 0; col < n; col++) {
            int maxRow = col;
            double maxVal = Math.abs(a[col][col]);
            for (int row = col + 1; row < n; row++) {
                double val = Math.abs(a[row][col]);
                if (val > maxVal) {
                    maxVal = val;
                    maxRow = row;
                }
            }
            if (maxVal < 1.0e-30) {
                return false;
            }
            if (maxRow != col) {
                double[] tempRow = a[col];
                a[col] = a[maxRow];
                a[maxRow] = tempRow;
                double tempB = b[col];
                b[col] = b[maxRow];
                b[maxRow] = tempB;
            }
            double pivot = a[col][col];
            for (int row = col + 1; row < n; row++) {
                double factor = a[row][col] / pivot;
                for (int k = col + 1; k < n; k++) {
                    a[row][k] -= factor * a[col][k];
                }
                b[row] -= factor * b[col];
            }
        }
        for (int row = n - 1; row >= 0; row--) {
            double sum = b[row];
            for (int k = row + 1; k < n; k++) {
                sum -= a[row][k] * b[k];
            }
            b[row] = sum / a[row][row];
        }
        return true;
    }
}
