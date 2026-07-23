package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.component.ComponentSrkCPA;

/**
 * Anderson-accelerated nested CPA phase solver with site symmetry reduction.
 *
 * <p>
 * Combines two orthogonal acceleration strategies:
 * </p>
 * <ol>
 * <li><b>Site symmetry reduction</b>: groups equivalent association sites (same bonding pattern on the same component)
 * into unique site types, reducing the inner loop dimension from n_s to p.</li>
 * <li><b>Anderson acceleration</b>: replaces successive substitution with Anderson mixing (depth m=3) on the reduced
 * p-dimensional site fraction vector, achieving superlinear convergence.</li>
 * </ol>
 *
 * <p>
 * The outer Halley iteration for molar volume and the volume derivative computation ({@code initCPAMatrix(1)}) also use
 * the reduced dimension p, reducing the Hessian linear system from O(n_s^3) to O(p^3).
 * </p>
 *
 * <p>
 * This is a <b>nested-family</b> solver: site fractions are fully converged at each volume step before computing exact
 * volume derivatives via the implicit function theorem. It therefore avoids the coupled-family equilibrium sensitivity
 * documented for the Broyden and fully implicit solvers.
 * </p>
 *
 * <p>
 * Dimension reduction examples:
 * </p>
 *
 * <table>
 * <caption>Dimension reduction for common CPA systems</caption>
 * <tr>
 * <th>System</th>
 * <th>n_s (full)</th>
 * <th>p (reduced)</th>
 * <th>Reduction</th>
 * </tr>
 * <tr>
 * <td>Pure water (4C)</td>
 * <td>4</td>
 * <td>2</td>
 * <td>50%</td>
 * </tr>
 * <tr>
 * <td>Water + methanol (4C+2B)</td>
 * <td>6</td>
 * <td>4</td>
 * <td>33%</td>
 * </tr>
 * <tr>
 * <td>Water + MEG (4C+4C)</td>
 * <td>8</td>
 * <td>4</td>
 * <td>50%</td>
 * </tr>
 * <tr>
 * <td>NG + water + TEG (4C+4C)</td>
 * <td>8</td>
 * <td>4</td>
 * <td>50%</td>
 * </tr>
 * </table>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PhaseSrkCPAandersonReduced extends PhaseSrkCPAs {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1003L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(PhaseSrkCPAandersonReduced.class);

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

    // --- Site type mapping (transient, cached across molarVolume calls;
    // rebuilt only when the number of association sites changes) ---
    /**
     * Number of unique site types for the current system.
     */
    private transient int numTypes = -1;

    /**
     * Cached ns used to build the current map (-1 = invalid).
     */
    private transient int cachedNs = -1;

    /**
     * Maps individual site index to type index.
     */
    private transient int[] siteToType;

    /**
     * Representative individual site index for each type.
     */
    private transient int[] typeRepSite;

    /**
     * Multiplicity (count of equivalent sites) for each type.
     */
    private transient int[] typeMult;

    /**
     * Component index for each type.
     */
    private transient int[] typeCompIdx;

    // --- Work arrays for initCPAMatrix(1) ---
    private transient double[][] workKlk = null;

    private transient double[][] workHess = null;

    private transient double[] workKsi = null;

    private transient double[] workM = null;

    private transient double[] workKlkKsi = null;

    private transient double[] workXV = null;

    private transient int workP = 0;

    // --- Work arrays for outer molarVolume + inner Anderson loop (cached) ---
    private transient double[] workXSiteFull = null;

    private transient double[] workXTypeOuter = null;

    private transient double[] workTMolesOuter = null;

    private transient double[][] workInnerKlk = null;

    private transient double[] workInnerXCurr = null;

    private transient double[] workInnerFX = null;

    private transient double[] workInnerGCurr = null;

    private transient double[] workInnerXNew = null;

    private transient double[] workInnerGPrev = null;

    private transient double[] workInnerXPrev = null;

    private transient double[][] workInnerGHist = null;

    private transient double[][] workInnerXHist = null;

    private transient int workOuterP = 0;

    private transient int workOuterNs = 0;

    /**
     * When true, {@code initCPAMatrix(1)} skips the {@code updateDeltaWithG(ns)} call. Set by the Halley outer loop where
     * delta has just been refreshed; cleared on exit.
     */
    private transient boolean skipDeltaUpdateInInitCPA = false;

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

    public static long getCallCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static long getAndersonConvergedCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static long getNewtonFallbackCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for PhaseSrkCPAandersonReduced.
     */
    public PhaseSrkCPAandersonReduced() {
        thermoPropertyModelName = "SRK-CPA-EoS-AndersonReduced";
    }

    @Override
    public PhaseSrkCPAandersonReduced clone() {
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

    // ===========================================================================
    // Inner loop: Anderson acceleration on reduced site types
    // ===========================================================================
    /**
     * Solve the reduced site fraction equations using Anderson-accelerated successive substitution.
     *
     * <p>
     * The fixed-point map operates on p site type fractions instead of n_s individual fractions:
     * </p>
     *
     * <pre>
     * f_alpha(X) = 1 / (1 + sum_beta m_beta * n_beta * Delta(rep_a,rep_b) * X_beta / V)
     * </pre>
     *
     * <p>
     * Anderson acceleration (mixing depth m=3) is applied to this reduced map. After convergence, the p type fractions
     * are expanded back to all n_s individual site fractions.
     * </p>
     *
     * @param p number of unique site types
     * @param tMoles moles per site type
     * @param ns total number of individual association sites
     * @return number of inner iterations used
     */
    private int solveXAndersonReduced(int p, double[] tMoles, int ns) {
        if (p == 0) {
            return 0;
        }
        double totalVol = getTotalVolume();
        double invV = 1.0 / totalVol;
        // Read current reduced site fractions (use cached buffers)
        double[] xSiteFull = workXSiteFull;
        readXsiteFromComponents(xSiteFull, ns);
        double[] xCurr = workInnerXCurr;
        for (int t = 0; t < p; t++) {
            xCurr[t] = xSiteFull[typeRepSite[t]];
            if (xCurr[t] <= 1.0e-15 || xCurr[t] >= 1.0 || Double.isNaN(xCurr[t])) {
                xCurr[t] = 0.5;
            }
        }
        // Pre-compute reduced interaction kernel: klk[a][b] = m_b * n_b * delta(rep_a,rep_b) / V
        double[][] klk = workInnerKlk;
        for (int a = 0; a < p; a++) {
            for (int b = 0; b < p; b++) {
                klk[a][b] = typeMult[b] * tMoles[b] * delta[typeRepSite[a]][typeRepSite[b]] * invV;
            }
        }
        // Anderson history storage (cached, dimension p)
        int m = ANDERSON_M;
        double[][] gHist = workInnerGHist;
        double[][] xHist = workInnerXHist;
        double[] gPrev = workInnerGPrev;
        double[] xPrev = workInnerXPrev;
        double[] fX = workInnerFX;
        double[] gCurr = workInnerGCurr;
        double[] xNewBuf = workInnerXNew;
        int histLen = 0;
        boolean hasPrev = false;
        int iterations = 0;
        for (int iter = 0; iter < MAX_INNER_ITERS; iter++) {
            iterations++;
            // One SS step on reduced types: compute f(x)
            for (int a = 0; a < p; a++) {
                double sumAB = 0.0;
                for (int b = 0; b < p; b++) {
                    sumAB += klk[a][b] * xCurr[b];
                }
                fX[a] = 1.0 / (1.0 + sumAB);
            }
            // Residual: g = f(x) - x
            double maxG = 0.0;
            for (int a = 0; a < p; a++) {
                gCurr[a] = fX[a] - xCurr[a];
                maxG = Math.max(maxG, Math.abs(gCurr[a]));
            }
            if (maxG < INNER_TOL) {
                andersonConvergedCount++;
                expandAndSetSiteFractions(xCurr, ns);
                return iterations;
            }
            // Anderson mixing
            double[] xNew;
            if (hasPrev) {
                // Store history (circular buffer)
                int slot = histLen < m ? histLen : (histLen % m);
                for (int a = 0; a < p; a++) {
                    gHist[slot][a] = gCurr[a] - gPrev[a];
                    xHist[slot][a] = xCurr[a] - xPrev[a];
                }
                if (histLen < m) {
                    histLen++;
                }
                // Solve least-squares: min ||g_curr - G * gamma||^2
                double[] gamma = solveAndersonLeastSquares(gHist, gCurr, p, histLen);
                // x_{k+1} = (x_curr + g_curr) - sum_i gamma_i * (xHist[i] + gHist[i])
                for (int a = 0; a < p; a++) {
                    xNewBuf[a] = xCurr[a] + gCurr[a];
                    for (int i = 0; i < histLen; i++) {
                        xNewBuf[a] -= gamma[i] * (xHist[i][a] + gHist[i][a]);
                    }
                    // Clamp to valid range
                    xNewBuf[a] = Math.max(1.0e-15, Math.min(1.0, xNewBuf[a]));
                }
                xNew = xNewBuf;
            } else {
                // First iteration: plain SS step
                xNew = fX;
            }
            // Save current as previous
            System.arraycopy(gCurr, 0, gPrev, 0, p);
            System.arraycopy(xCurr, 0, xPrev, 0, p);
            hasPrev = true;
            // Update xCurr
            System.arraycopy(xNew, 0, xCurr, 0, p);
        }
        // If Anderson didn't converge, expand and do Newton fallback in full space
        newtonFallbackCount++;
        expandAndSetSiteFractions(xCurr, ns);
        solveX();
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
     * @param gMatrix history of residual differences (m x p, using rows 0..histLen-1)
     * @param gVec current residual vector (length p)
     * @param p dimension of the vectors (number of site types)
     * @param histLen number of stored history vectors
     * @return mixing coefficients gamma (length histLen)
     */
    private static double[] solveAndersonLeastSquares(double[][] gMatrix, double[] gVec, int p, int histLen) {
        // Build G^T G (histLen x histLen)
        double[][] gtg = new double[histLen][histLen];
        for (int i = 0; i < histLen; i++) {
            for (int j = i; j < histLen; j++) {
                double dot = 0.0;
                for (int k = 0; k < p; k++) {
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
            for (int k = 0; k < p; k++) {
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

    // ===========================================================================
    // Site type mapping
    // ===========================================================================
    /**
     * Build the site type map by grouping equivalent association sites.
     *
     * <p>
     * Two individual sites are equivalent if they belong to the same component and have identical deltaNog rows (same
     * bonding pattern to all other sites). This corresponds to sites with the same charge in the CPA association scheme.
     * </p>
     *
     * @param ns total number of individual association sites
     */
    private void buildSiteTypeMap(int ns) {
        siteToType = new int[ns];
        typeRepSite = new int[ns];
        typeMult = new int[ns];
        typeCompIdx = new int[ns];
        numTypes = 0;
        for (int i = 0; i < ns; i++) {
            boolean matched = false;
            for (int t = 0; t < numTypes; t++) {
                if (moleculeNumber[i] != moleculeNumber[typeRepSite[t]]) {
                    continue;
                }
                // Same component — check if deltaNog rows are identical
                boolean identical = true;
                for (int j = 0; j < ns; j++) {
                    if (Math.abs(deltaNog[i][j] - deltaNog[typeRepSite[t]][j]) > 1.0e-30) {
                        identical = false;
                        break;
                    }
                }
                if (identical) {
                    siteToType[i] = t;
                    typeMult[t]++;
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                typeRepSite[numTypes] = i;
                siteToType[i] = numTypes;
                typeMult[numTypes] = 1;
                typeCompIdx[numTypes] = moleculeNumber[i];
                numTypes++;
            }
        }
    }

    /**
     * Expand reduced site fraction values to all individual sites on components.
     *
     * @param xType reduced site fraction array (length p)
     * @param ns total number of individual sites
     */
    private void expandAndSetSiteFractions(double[] xType, int ns) {
        int idx = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            for (int j = 0; j < componentArray[i].getNumberOfAssociationSites(); j++) {
                int typeIdx = siteToType[idx];
                ((ComponentCPAInterface) componentArray[i]).setXsite(j, xType[typeIdx]);
                idx++;
            }
        }
    }

    /**
     * Read individual site fractions from component objects into a flat array.
     *
     * @param xSite array to fill (length ns)
     * @param ns total number of individual sites
     */
    private void readXsiteFromComponents(double[] xSite, int ns) {
        int idx = 0;
        for (int i = 0; i < numberOfComponents; i++) {
            for (int j = 0; j < componentArray[i].getNumberOfAssociationSites(); j++) {
                xSite[idx] = ((ComponentSrkCPA) componentArray[i]).getXsite()[j];
                idx++;
            }
        }
    }

    // ===========================================================================
    // initCPAMatrix override for reduced-dimension volume derivatives
    // ===========================================================================
    /**
     * Ensure reduced work arrays are allocated.
     *
     * @param p number of unique site types
     */
    private void ensureWorkArrays(int p) {
        if (p != workP) {
            workKlk = new double[p][p];
            workHess = new double[p][p];
            workKsi = new double[p];
            workM = new double[p];
            workKlkKsi = new double[p];
            workXV = new double[p];
            workP = p;
        }
    }

    @Override
    public void initCPAMatrix(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===========================================================================
    // Linear algebra utilities
    // ===========================================================================
    /**
     * Solve the linear system A*x = b in-place (b overwritten with solution) using Gaussian elimination with partial
     * pivoting.
     *
     * @param a coefficient matrix (modified in-place)
     * @param b right-hand side vector (overwritten with solution)
     * @param n system dimension
     */
    private static void solveLinearSystem(double[][] a, double[] b, int n) {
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
            if (maxRow != col) {
                double[] tmpRow = a[col];
                a[col] = a[maxRow];
                a[maxRow] = tmpRow;
                double tmpVal = b[col];
                b[col] = b[maxRow];
                b[maxRow] = tmpVal;
            }
            double pivot = a[col][col];
            if (Math.abs(pivot) < 1.0e-30) {
                continue;
            }
            for (int row = col + 1; row < n; row++) {
                double factor = a[row][col] / pivot;
                for (int k = col + 1; k < n; k++) {
                    a[row][k] -= factor * a[col][k];
                }
                b[row] -= factor * b[col];
            }
        }
        for (int row = n - 1; row >= 0; row--) {
            double s = b[row];
            for (int k = row + 1; k < n; k++) {
                s -= a[row][k] * b[k];
            }
            b[row] = s / a[row][row];
        }
    }

    // --- Helper methods ---
    /**
     * Update delta = deltaNog * g for all individual sites.
     *
     * @param ns total number of individual sites
     */
    private void updateDeltaWithG(int ns) {
        for (int i = 0; i < ns; i++) {
            for (int j = i; j < ns; j++) {
                delta[i][j] = deltaNog[i][j] * gcpa;
                delta[j][i] = delta[i][j];
            }
        }
    }

    @Override
    public double molarVolumeChangePhase(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
