package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.component.ComponentSrkCPA;

/**
 * Anderson-accelerated nested CPA phase solver.
 *
 * <p>
 * Retains the outer Halley iteration for molar volume from Michelsen's nested approach but replaces the inner
 * successive substitution (SS) loop with Anderson acceleration (mixing depth m=3). For the site fraction equations X_k
 * = 1 / (1 + sum_j n_j Delta_kj X_j / V), Anderson mixing achieves superlinear convergence (equivalent to GMRES for
 * linear problems), typically converging in 3-5 iterations compared to 5-15 for plain SS.
 * </p>
 *
 * <p>
 * The outer loop and derivative computation (initCPAMatrix) follow the standard nested approach, using the implicit
 * function theorem to compute dF_CPA/dV from the converged X and Hessian.
 * </p>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>D.G.M. Anderson, Iterative procedures for nonlinear integral equations, J. ACM 12 (1965) 547-560.</li>
 * <li>H.F. Walker and P. Ni, Anderson acceleration for fixed-point iterations, SIAM J. Numer. Anal. 49 (2011)
 * 1715-1735.</li>
 * <li>M.L. Michelsen, Robust and efficient solution procedures for association models, Ind. Eng. Chem. Res. 45 (2006)
 * 8449-8453.</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PhaseSrkCPAandersonMixing extends PhaseSrkCPAs {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1002;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(PhaseSrkCPAandersonMixing.class);

    /**
     * Anderson mixing depth (number of history vectors).
     */
    private static final int ANDERSON_M = 3;

    /**
     * Maximum inner (site fraction) iterations per outer step.
     */
    private static final int MAX_INNER_ITERS = 30;

    /**
     * Inner loop convergence tolerance.
     */
    private static final double INNER_TOL = 1.0e-12;

    /**
     * Maximum outer (volume) iterations.
     */
    private static final int MAX_OUTER_ITERS = 300;

    /**
     * Outer loop convergence tolerance.
     */
    private static final double OUTER_TOL = 1.0e-10;

    // --- Profiling counters ---
    /**
     * Total molarVolume calls.
     */
    private static volatile long callCount = 0;

    /**
     * Total outer iterations across all calls.
     */
    private static volatile long totalOuterIters = 0;

    /**
     * Total inner iterations across all calls.
     */
    private static volatile long totalInnerIters = 0;

    /**
     * Calls where Anderson converged vs needed Newton fallback.
     */
    private static volatile long andersonConvergedCount = 0;

    /**
     * Fallbacks to Newton in inner loop.
     */
    private static volatile long newtonFallbackCount = 0;

    public static void resetProfileCounters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String getProfileSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for PhaseSrkCPAandersonMixing.
     */
    public PhaseSrkCPAandersonMixing() {
        thermoPropertyModelName = "SRK-CPA-EoS-AndersonMixing";
    }

    @Override
    public PhaseSrkCPAandersonMixing clone() {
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
     * Solve the site fraction equations using Anderson-accelerated successive substitution.
     *
     * <p>
     * The fixed-point map is: f_k(X) = 1 / (1 + sum_j n_j Delta_kj X_j / V). Anderson acceleration (mixing depth m=3) is
     * applied to this map to achieve superlinear convergence. The algorithm uses QR-based least-squares for the mixing
     * coefficients.
     * </p>
     *
     * @param ns number of association sites
     * @return number of inner iterations used
     */
    private int solveXAnderson(int ns) {
        if (ns == 0) {
            return 0;
        }
        double totalVol = getTotalVolume();
        // Read current site fractions
        double[] xCurr = new double[ns];
        readXsiteFromComponents(xCurr);
        // Moles per site
        double[] siteMoles = new double[ns];
        int temp = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            double ni = componentArray[i].getNumberOfMolesInPhase();
            for (int j = 0; j < componentArray[i].getNumberOfAssociationSites(); j++) {
                siteMoles[temp + j] = ni;
            }
            temp += componentArray[i].getNumberOfAssociationSites();
        }
        // Pre-compute n_j * delta_kj / V
        double[][] klk = new double[ns][ns];
        double invV = 1.0 / totalVol;
        for (int k = 0; k < ns; k++) {
            for (int j = 0; j < ns; j++) {
                klk[k][j] = siteMoles[j] * delta[k][j] * invV;
            }
        }
        // Anderson history storage
        int m = ANDERSON_M;
        // residual differences g_{k} - g_{k-1}
        double[][] gHist = new double[m][ns];
        // iterate differences x_{k} - x_{k-1}
        double[][] xHist = new double[m][ns];
        // previous residual
        double[] gPrev = new double[ns];
        // previous iterate
        double[] xPrev = new double[ns];
        int histLen = 0;
        boolean hasPrev = false;
        int iterations = 0;
        for (int iter = 0; iter < MAX_INNER_ITERS; iter++) {
            iterations++;
            // One SS step: compute f(x)
            double[] fX = new double[ns];
            for (int k = 0; k < ns; k++) {
                double sumKJ = 0.0;
                for (int j = 0; j < ns; j++) {
                    sumKJ += klk[k][j] * xCurr[j];
                }
                fX[k] = 1.0 / (1.0 + sumKJ);
            }
            // Residual: g = f(x) - x
            double[] gCurr = new double[ns];
            double maxG = 0.0;
            for (int k = 0; k < ns; k++) {
                gCurr[k] = fX[k] - xCurr[k];
                maxG = Math.max(maxG, Math.abs(gCurr[k]));
            }
            if (maxG < INNER_TOL) {
                andersonConvergedCount++;
                setXsiteOnComponents(xCurr);
                return iterations;
            }
            // Anderson mixing
            double[] xNew;
            if (hasPrev) {
                // Store history (circular buffer)
                int slot = histLen < m ? histLen : (histLen % m);
                for (int k = 0; k < ns; k++) {
                    gHist[slot][k] = gCurr[k] - gPrev[k];
                    xHist[slot][k] = xCurr[k] - xPrev[k];
                }
                if (histLen < m) {
                    histLen++;
                }
                // Solve least-squares: min ||g_curr - G * gamma||^2
                // G = [gHist[0], ..., gHist[histLen-1]] is ns x histLen
                // This is a small least-squares problem (histLen <= m = 3)
                double[] gamma = solveAndersonLeastSquares(gHist, gCurr, ns, histLen);
                // x_{k+1} = (x_curr + g_curr) - sum_i gamma_i * (xHist[i] + gHist[i])
                xNew = new double[ns];
                for (int k = 0; k < ns; k++) {
                    xNew[k] = xCurr[k] + gCurr[k];
                    for (int i = 0; i < histLen; i++) {
                        xNew[k] -= gamma[i] * (xHist[i][k] + gHist[i][k]);
                    }
                    // Clamp to valid range
                    xNew[k] = Math.max(1.0e-15, Math.min(1.0, xNew[k]));
                }
            } else {
                // First iteration: plain SS step
                xNew = fX;
            }
            // Save current as previous
            System.arraycopy(gCurr, 0, gPrev, 0, ns);
            System.arraycopy(xCurr, 0, xPrev, 0, ns);
            hasPrev = true;
            // Update xCurr
            System.arraycopy(xNew, 0, xCurr, 0, ns);
        }
        // If Anderson didn't converge, do a few Newton steps
        newtonFallbackCount++;
        setXsiteOnComponents(xCurr);
        solveX();
        readXsiteFromComponents(xCurr);
        return iterations;
    }

    /**
     * Solve the Anderson least-squares problem: min ||g - G * gamma||^2.
     *
     * <p>
     * Uses the normal equations: (G^T G) gamma = G^T g. The system is at most m x m (typically 3x3) so a direct solve via
     * Gaussian elimination is efficient and stable.
     * </p>
     *
     * @param gMatrix history of residual differences (m x ns, using rows 0..histLen-1)
     * @param gVec current residual vector (length ns)
     * @param ns number of association sites
     * @param histLen number of stored history vectors
     * @return mixing coefficients gamma (length histLen)
     */
    private static double[] solveAndersonLeastSquares(double[][] gMatrix, double[] gVec, int ns, int histLen) {
        // Build G^T G (histLen x histLen)
        double[][] gtg = new double[histLen][histLen];
        for (int i = 0; i < histLen; i++) {
            for (int j = i; j < histLen; j++) {
                double dot = 0.0;
                for (int k = 0; k < ns; k++) {
                    dot += gMatrix[i][k] * gMatrix[j][k];
                }
                gtg[i][j] = dot;
                gtg[j][i] = dot;
            }
        }
        // Build G^T g (histLen x 1)
        double[] gtgVec = new double[histLen];
        for (int i = 0; i < histLen; i++) {
            double dot = 0.0;
            for (int k = 0; k < ns; k++) {
                dot += gMatrix[i][k] * gVec[k];
            }
            gtgVec[i] = dot;
        }
        // Tikhonov regularization for numerical stability
        for (int i = 0; i < histLen; i++) {
            gtg[i][i] += 1.0e-10;
        }
        // Solve (G^T G) gamma = G^T g using GE with partial pivoting
        for (int col = 0; col < histLen; col++) {
            int maxRow = col;
            double maxVal = Math.abs(gtg[col][col]);
            for (int row = col + 1; row < histLen; row++) {
                double val = Math.abs(gtg[row][col]);
                if (val > maxVal) {
                    maxVal = val;
                    maxRow = row;
                }
            }
            if (maxVal < 1.0e-30) {
                // Degenerate: return zero mixing
                return new double[histLen];
            }
            if (maxRow != col) {
                double[] tempRow = gtg[col];
                gtg[col] = gtg[maxRow];
                gtg[maxRow] = tempRow;
                double tempB = gtgVec[col];
                gtgVec[col] = gtgVec[maxRow];
                gtgVec[maxRow] = tempB;
            }
            double pivot = gtg[col][col];
            for (int row = col + 1; row < histLen; row++) {
                double factor = gtg[row][col] / pivot;
                for (int k = col + 1; k < histLen; k++) {
                    gtg[row][k] -= factor * gtg[col][k];
                }
                gtgVec[row] -= factor * gtgVec[col];
            }
        }
        // Back substitution
        double[] gamma = new double[histLen];
        for (int row = histLen - 1; row >= 0; row--) {
            double sum = gtgVec[row];
            for (int k = row + 1; k < histLen; k++) {
                sum -= gtg[row][k] * gamma[k];
            }
            gamma[row] = sum / gtg[row][row];
        }
        return gamma;
    }

    // --- Work arrays for initCPAMatrix type 1 (GE-based, avoids EJML dependency) ---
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

    // --- Helper methods ---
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

    @Override
    public double molarVolumeChangePhase(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
