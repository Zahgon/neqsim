package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentCPAInterface;
import neqsim.thermo.component.ComponentSrkCPA;

/**
 * Fully implicit CPA phase with site type reduction.
 *
 * <p>
 * Combines two acceleration strategies:
 * </p>
 * <ul>
 * <li><b>Fully implicit coupled Newton-Raphson</b> from Igben et al. (2026): simultaneous solution of molar volume and
 * association site fractions, eliminating inner iterations.</li>
 * <li><b>Site type reduction</b>: groups equivalent association sites (same deltaNog row on same component) into types
 * with multiplicities, reducing the system dimension from (n_s + 1) to (p + 1).</li>
 * </ul>
 *
 * <p>
 * The Newton Jacobian is built analytically on the reduced (p+1)-dimensional system at every iteration (no Broyden
 * approximation), solved via Gaussian elimination O(p^3). This gives both the per-iteration cost reduction of dimension
 * reduction AND the quadratic convergence of full Newton.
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
 * <th>Jacobian speedup</th>
 * </tr>
 * <tr>
 * <td>Pure water (4C)</td>
 * <td>4</td>
 * <td>2</td>
 * <td>4.6x</td>
 * </tr>
 * <tr>
 * <td>Water + methanol (4C+2B)</td>
 * <td>6</td>
 * <td>4</td>
 * <td>2.7x</td>
 * </tr>
 * <tr>
 * <td>Water + MEG (4C+4C)</td>
 * <td>8</td>
 * <td>4</td>
 * <td>5.8x</td>
 * </tr>
 * <tr>
 * <td>NG + water + TEG</td>
 * <td>8</td>
 * <td>4</td>
 * <td>5.8x</td>
 * </tr>
 * </table>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PhaseSrkCPAfullyImplicitReduced extends PhaseSrkCPAs {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1003L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(PhaseSrkCPAfullyImplicitReduced.class);

    // --- Solver constants ---
    /**
     * Maximum iterations for the coupled Newton solver.
     */
    static final int MAX_ITERATIONS = 100;

    /**
     * Convergence tolerance for the max residual.
     */
    static final double CONVERGENCE_TOL = 1.0e-12;

    /**
     * Maximum relative step size per iteration to prevent divergence.
     */
    static final double MAX_REL_STEP = 0.5;

    /**
     * Restart threshold parameter alpha (supercritical detection).
     */
    static final double RESTART_ALPHA = 0.1;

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

    // --- Per-iteration work arrays for the reduced Newton solver (cached) ---
    private transient double[] workRedSum = null;

    private transient double[] workXSiteFullRead = null;

    private transient double[] workXType = null;

    private transient double[] workTMoles = null;

    private transient double[] workResidual = null;

    private transient double[][] workJacobian = null;

    private transient double[] workDx = null;

    private transient int workNewtonP = 0;

    private transient int workNewtonNs = 0;

    // --- Profiling counters ---
    /**
     * Number of molarVolume calls.
     */
    long callCount = 0;

    /**
     * Total iterations across all calls.
     */
    long totalIters = 0;

    /**
     * Number of Jacobian evaluations (full Newton, no Broyden).
     */
    long jacobianEvals = 0;

    /**
     * Number of solver fallbacks to the base class.
     */
    long fallbackCount = 0;

    /**
     * Number of site types (last call).
     */
    int lastNumTypes = 0;

    /**
     * Number of full sites (last call).
     */
    int lastFullSites = 0;

    // --- Work arrays for initCPAMatrix(1) ---
    private transient double[][] workKlk = null;

    private transient double[][] workHess = null;

    private transient double[] workKsi = null;

    private transient double[] workM = null;

    private transient double[] workKlkKsi = null;

    private transient double[] workXV = null;

    private transient int workP = 0;

    /**
     * Construct a PhaseSrkCPAfullyImplicitReduced phase.
     */
    public PhaseSrkCPAfullyImplicitReduced() {
        super();
        thermoPropertyModelName = "SRK-CPA-EoS-FullyImplicit-Reduced";
    }

    @Override
    public PhaseSrkCPAfullyImplicitReduced clone() {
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
    // Reduced-dimension Jacobian
    // ===========================================================================
    /**
     * Build the analytic Jacobian for the reduced (p+1)-dimensional system.
     *
     * <p>
     * Block structure:
     * </p>
     * <ul>
     * <li>J_XX[a][b]: site fraction block with multiplicity weighting</li>
     * <li>j_X_zeta[a]: site fraction sensitivity to volume (via zeta)</li>
     * <li>j_zeta_X[a]: volume equation sensitivity to site fractions</li>
     * <li>j_zeta_zeta: volume equation self-sensitivity</li>
     * </ul>
     *
     * @param jac Jacobian matrix to populate (dim x dim)
     * @param xType reduced site fraction values (length p)
     * @param tMoles moles per type (length p)
     * @param redSum precomputed reduced summation for each type (length p)
     * @param totalVol total volume V
     * @param gdv1 g'(V) - 1/V
     * @param zeta current B/(nV)
     * @param btemp co-volume B
     * @param dim system dimension (p+1)
     * @param p number of unique site types
     */
    private void buildReducedJacobian(double[][] jac, double[] xType, double[] tMoles, double[] redSum, double totalVol, double gdv1, double zeta, double btemp, int dim, int p) {
        // J_XX block: dR_a/dX_b = delta_ab + X_a^2 * mult_b * n_b * delta(rep_a,rep_b)
        // / V
        for (int a = 0; a < p; a++) {
            double xa2 = xType[a] * xType[a];
            for (int b = 0; b < p; b++) {
                double dab = (a == b) ? 1.0 : 0.0;
                double dlt = delta[typeRepSite[a]][typeRepSite[b]];
                jac[a][b] = dab + xa2 * typeMult[b] * tMoles[b] * dlt / totalVol;
            }
        }
        // j_X_zeta column: dR_a/dzeta
        double dVdZeta = -btemp / (numberOfMolesInPhase * zeta * zeta);
        double totalVol2 = totalVol * totalVol;
        for (int a = 0; a < p; a++) {
            double xa2 = xType[a] * xType[a];
            double sumDeriv = 0.0;
            for (int b = 0; b < p; b++) {
                double dlt = delta[typeRepSite[a]][typeRepSite[b]];
                double dDeltadV = dlt * gcpav;
                sumDeriv += typeMult[b] * tMoles[b] * xType[b] * (dDeltadV * totalVol - dlt) / totalVol2;
            }
            jac[a][p] = xa2 * sumDeriv * dVdZeta;
        }
        // j_zeta_X row: dR_zeta/dX_a
        for (int a = 0; a < p; a++) {
            jac[p][a] = btemp / numberOfMolesInPhase * cpaon * typeMult[a] * (tMoles[a] / totalVol) * gdv1 * redSum[a];
        }
        // j_zeta_zeta scalar
        double BonV2 = zeta * zeta;
        jac[p][p] = 1.0 + btemp / BonV2 * (btemp / numberOfMolesInPhase * dFdVdV());
    }

    /**
     * Multiply delta by g-function for all individual sites.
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

    /**
     * Solve a linear system A*x = b in-place (b overwritten with solution) using Gaussian elimination with partial
     * pivoting.
     *
     * @param a coefficient matrix (modified in-place)
     * @param b right-hand side vector (overwritten with solution)
     * @param n system dimension
     * @return true if successful, false if singular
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

    @Override
    public double molarVolumeChangePhase(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===========================================================================
    // Profiling accessors
    // ===========================================================================
    public long getCallCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getTotalIters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getJacobianEvals() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getFallbackCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLastNumTypes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLastFullSites() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
