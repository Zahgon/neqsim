package neqsim.thermodynamicoperations.flashops.reactiveflash;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemFurstElectrolyteEos;
import neqsim.thermo.system.SystemInterface;

/**
 * Core solver for the Modified RAND method for simultaneous chemical and phase equilibrium.
 *
 * <p>
 * Implements the non-stoichiometric Gibbs energy minimization from Eriksson (1971) and Smith-Missen (1982), extended to
 * multiple phases. Works with moles n[j][i] (not mole fractions), correctly handling reactions where total moles change
 * (Delta-nu != 0).
 * </p>
 *
 * <p>
 * For multiple phases, the RAND optimality condition is: h[j][i] = g0_i + ln(x[j][i]) + ln(phi[j][i]) = sum_k lambda_k
 * * A_ki for ALL phases j. This simultaneously enforces chemical equilibrium (CE) and phase equilibrium (PE, equal
 * fugacities).
 * </p>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>White, Johnson, Dantzig (1958) J. Chem. Phys. 28, 751-755</li>
 * <li>Eriksson (1971) Acta Chem. Scand. 25, 2651-2658</li>
 * <li>Smith, Missen (1982) Chemical Reaction Equilibrium Analysis, Wiley, Ch. 12</li>
 * <li>Tsanas, Stenby, Yan (2017) Ind. Eng. Chem. Res. 56, 11983-11995</li>
 * <li>Paterson, Michelsen, Stenby, Yan (2018) SPE Journal 23, 609-622</li>
 * <li>Ascani, Sadowski, Held (2023) Molecules 28, 1768</li>
 * </ul>
 *
 * @author copilot
 * @version 5.0
 */
public class ModifiedRANDSolver implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1005;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(ModifiedRANDSolver.class);

    /**
     * Convergence tolerance.
     */
    private static final double TOL = 1.0e-9;

    /**
     * Maximum iterations.
     */
    private static final int MAX_ITER = 500;

    /**
     * Minimum moles floor.
     */
    private static final double EPS = 1.0e-30;

    /**
     * Gas constant (J/(mol*K)).
     */
    private static final double R_GAS = 8.314462;

    /**
     * Reference pressure (bar).
     */
    private static final double P_REF = 1.0;

    /**
     * The thermodynamic system.
     */
    private SystemInterface system;

    /**
     * The formula matrix.
     */
    private FormulaMatrix formulaMatrix;

    /**
     * Number of components.
     */
    private int nc;

    /**
     * Number of elements.
     */
    private int ne;

    /**
     * Number of phases.
     */
    private int np;

    /**
     * Moles per phase: n[phase][component].
     */
    private double[][] n;

    /**
     * Mole fractions: x[phase][component].
     */
    private double[][] x;

    /**
     * Moles per phase total: nPhase[j] = sum_i n[j][i].
     */
    private double[] nPhase;

    /**
     * Phase fractions: beta[j].
     */
    private double[] beta;

    /**
     * Total moles across all phases.
     */
    private double totalMoles;

    /**
     * Lagrange multipliers for element balance constraints.
     */
    private double[] lambda;

    /**
     * Element balance vector (total atoms).
     */
    private double[] b;

    /**
     * Formula matrix A[ne][nc].
     */
    private double[][] A;

    /**
     * Log fugacity coefficients: lnPhi[phase][component].
     */
    private double[][] lnPhi;

    /**
     * Standard chemical potential: g0[i].
     */
    private double[] g0;

    /**
     * Number of iterations used.
     */
    private int iterationsUsed;

    /**
     * Final residual.
     */
    private double finalResidual;

    /**
     * Whether converged.
     */
    private boolean converged;

    /**
     * DIIS acceleration depth (max stored iterates).
     */
    private static final int DIIS_DEPTH = 6;

    /**
     * Iteration at which DIIS extrapolation begins.
     */
    private static final int DIIS_START = 5;

    /**
     * Whether to use DIIS acceleration (default true).
     */
    private boolean useDIIS = true;

    /**
     * DIIS accelerator instance (transient, not serializable).
     */
    private transient DIISAccelerator diis;

    /**
     * Count of accepted DIIS steps.
     */
    private int diisStepsAccepted;

    /**
     * Whether this system contains ionic species.
     */
    private boolean hasIonicSpecies;

    /**
     * Flags: true if component i is ionic (charge != 0).
     */
    private boolean[] isIon;

    /**
     * Flags: true if phase j is a gas phase (ions cannot exist in gas).
     */
    private boolean[] isGasPhase;

    /**
     * Whether the system uses an electrolyte EOS (Born/MSA/CPA contributions).
     */
    private boolean isElectrolyteEOS;

    /**
     * Reference-state ln(phi) correction for ions with electrolyte EOS.
     */
    private double[] lnPhiRef;

    private transient double[][] errorWork;

    private transient double[][] correctionMatrixWork;

    private transient double[] rhsWork;

    private transient double[] matrixScaleWork;

    private transient double[][] oldMolesWork;

    private transient double[] oldLambdaWork;

    private transient double[][] diisMolesWork;

    private transient double[] diisLambdaWork;

    private transient double[] elementResidualWork;

    private transient double[][] linearAugWork;

    private transient double[] linearSolutionWork;

    /**
     * Constructor.
     *
     * @param system the thermodynamic system
     * @param formulaMatrix the formula matrix
     */
    public ModifiedRANDSolver(SystemInterface system, FormulaMatrix formulaMatrix) {
        this.system = system;
        this.formulaMatrix = formulaMatrix;
        this.nc = formulaMatrix.getNumberOfComponents();
        this.ne = formulaMatrix.getNumberOfElements();
        this.A = formulaMatrix.getMatrix();
        this.hasIonicSpecies = formulaMatrix.hasIonicSpecies();
        // Detect electrolyte EOS (Born/MSA/SR2/CPA contributions in fugacity coefficients)
        this.isElectrolyteEOS = (system instanceof SystemFurstElectrolyteEos);
        // Build ion flag array
        this.isIon = new boolean[nc];
        if (hasIonicSpecies) {
            double[] charges = formulaMatrix.getIonicCharges();
            for (int i = 0; i < nc; i++) {
                isIon[i] = (charges[i] != 0.0);
            }
        }
    }

    public boolean solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute element balance residual.
     *
     * @return normalized element balance residual
     */
    private double computeElementResidual() {
        double res = 0.0;
        // Use totalMoles-based floor for scaling to avoid amplification when b[k] ~ 0
        // (e.g., charge balance where b_charge ~ 0 would otherwise use scale ~ 1e-10,
        // making even perfect solutions report residual ~ 1.0)
        double scaleFloor = Math.max(totalMoles * 1.0e-6, 1.0e-10);
        for (int k = 0; k < ne; k++) {
            double es = 0.0;
            for (int j = 0; j < np; j++) {
                for (int i = 0; i < nc; i++) {
                    es += A[k][i] * n[j][i];
                }
            }
            double scale = Math.max(Math.abs(b[k]), scaleFloor);
            res += ((es - b[k]) / scale) * ((es - b[k]) / scale);
        }
        return Math.sqrt(res);
    }

    /**
     * Compute element balance residual vector for DIIS.
     *
     * <p>
     * Returns a vector of normalized element balance errors, one per element. This is the "residual" used by the DIIS
     * accelerator to find the optimal Lagrange multiplier extrapolation.
     * </p>
     *
     * @return vector of (A*n - b)/scale for each element
     */
    private double[] computeElementResidualVector() {
        double[] r = elementResidualWork;
        double scaleFloor = Math.max(totalMoles * 1.0e-6, 1.0e-10);
        for (int k = 0; k < ne; k++) {
            double es = 0.0;
            for (int j = 0; j < np; j++) {
                for (int i = 0; i < nc; i++) {
                    es += A[k][i] * n[j][i];
                }
            }
            double scale = Math.max(Math.abs(b[k]), scaleFloor);
            r[k] = (es - b[k]) / scale;
        }
        return r;
    }

    private void ensureIterationWorkArrays() {
        if (errorWork == null || errorWork.length != np || errorWork[0].length != nc) {
            errorWork = new double[np][nc];
            oldMolesWork = new double[np][nc];
            diisMolesWork = new double[np][nc];
        }
        if (correctionMatrixWork == null || correctionMatrixWork.length != ne) {
            correctionMatrixWork = new double[ne][ne];
            rhsWork = new double[ne];
            matrixScaleWork = new double[ne];
            oldLambdaWork = new double[ne];
            diisLambdaWork = new double[ne];
            elementResidualWork = new double[ne];
        }
    }

    private void clearMatrix(double[][] matrix, int rows, int columns) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                matrix[row][column] = 0.0;
            }
        }
    }

    /**
     * Recalculate phase totals, total moles, mole fractions, and phase fractions.
     */
    private void recalcTotals() {
        // Enforce ionic phase constraints before recalculating totals
        if (hasIonicSpecies) {
            enforceIonPhaseConstraints();
        }
        totalMoles = 0.0;
        for (int j = 0; j < np; j++) {
            nPhase[j] = 0.0;
            for (int i = 0; i < nc; i++) {
                nPhase[j] += n[j][i];
            }
            if (nPhase[j] < EPS) {
                nPhase[j] = EPS;
            }
            totalMoles += nPhase[j];
        }
        if (totalMoles < EPS) {
            totalMoles = EPS;
        }
        for (int j = 0; j < np; j++) {
            beta[j] = nPhase[j] / totalMoles;
            for (int i = 0; i < nc; i++) {
                x[j][i] = n[j][i] / nPhase[j];
            }
        }
    }

    /**
     * Enforce ionic phase constraints: ions can only exist in liquid/aqueous phases.
     *
     * <p>
     * In gas phases, ionic moles are pinned to the minimum floor value (EPS). This prevents the solver from placing ions
     * in the vapor phase, which is physically unrealistic for strong electrolytes in the condensed phase.
     * </p>
     */
    private void enforceIonPhaseConstraints() {
        if (!hasIonicSpecies || isGasPhase == null) {
            return;
        }
        for (int j = 0; j < np; j++) {
            if (isGasPhase[j]) {
                for (int i = 0; i < nc; i++) {
                    if (isIon[i]) {
                        n[j][i] = EPS;
                    }
                }
            }
        }
    }

    /**
     * Initialize arrays from system state.
     *
     * <p>
     * Sets up moles, mole fractions, phase fractions from the current system. For systems with ionic species, detects gas
     * phases and pins ionic moles to near-zero in non-aqueous phases (ions exist only in liquid/aqueous phases).
     * </p>
     */
    private void initialize() {
        n = new double[np][nc];
        x = new double[np][nc];
        nPhase = new double[np];
        beta = new double[np];
        lnPhi = new double[np][nc];
        lambda = new double[ne];
        // Detect gas phases for ion constraint enforcement
        isGasPhase = new boolean[np];
        if (hasIonicSpecies) {
            for (int j = 0; j < np; j++) {
                String phaseType = system.getPhase(j).getPhaseTypeName();
                isGasPhase[j] = "gas".equalsIgnoreCase(phaseType);
            }
        }
        for (int j = 0; j < np; j++) {
            PhaseInterface phase = system.getPhase(j);
            beta[j] = phase.getBeta();
            if (beta[j] < EPS) {
                beta[j] = EPS;
            }
            for (int i = 0; i < nc; i++) {
                x[j][i] = phase.getComponent(i).getx();
                n[j][i] = x[j][i] * beta[j];
                if (n[j][i] < EPS) {
                    n[j][i] = EPS;
                }
                // Pin ions to EPS in gas phases
                if (hasIonicSpecies && isIon[i] && isGasPhase[j]) {
                    n[j][i] = EPS;
                }
            }
            nPhase[j] = beta[j];
        }
        totalMoles = 0.0;
        for (int j = 0; j < np; j++) {
            totalMoles += nPhase[j];
        }
    }

    /**
     * Compute standard chemical potentials using temperature-dependent Cp polynomials.
     *
     * <p>
     * Uses the ideal gas heat capacity polynomial Cp = CpA + CpB*T + CpC*T^2 + CpD*T^3 + CpE*T^4 to compute
     * temperature-corrected Gibbs energy of formation:
     * </p>
     *
     * <p>
     * g0[i] = [dHf(298) + dH_heat - T*(S0(298) + dS_heat)] / (RT) + ln(P/Pref)
     * </p>
     *
     * <p>
     * where dH_heat = integral(298,T) Cp dT and dS_heat = integral(298,T) Cp/T dT. Falls back to constant approximation
     * if Cp data is unavailable.
     * </p>
     *
     * <p>
     * For ionic species, the standard chemical potential is the Gibbs energy of formation in aqueous solution (from the
     * component database). When using an electrolyte EOS (Born/MSA/SR2/CPA), the fugacity coefficient already captures
     * the solvation departure from the aqueous standard state. To avoid double-counting, an infinite-dilution reference
     * correction is applied: g0[i] = dGfAq/(RT) - ln(phi_inf[i]). For non-electrolyte EOS (e.g., plain SRK), ln(phi_inf)
     * is not meaningful for ions, so g0[i] = dGfAq/(RT) is used directly.
     * </p>
     */
    private void computeG0() {
        g0 = new double[nc];
        lnPhiRef = new double[nc];
        double TT = system.getTemperature();
        double PP = system.getPressure();
        double RT = R_GAS * TT;
        double lnPP = Math.log(PP / P_REF);
        double T0 = 298.15;
        PhaseInterface ph = system.getPhase(0);
        // For electrolyte EOS with ions, compute reference-state fugacity corrections
        // This is done once before the iteration loop begins
        if (hasIonicSpecies && isElectrolyteEOS) {
            computeLnPhiRef(ph);
        }
        for (int i = 0; i < nc; i++) {
            // For ionic species, use aqueous-state Gibbs energy
            if (hasIonicSpecies && isIon[i]) {
                double dGfAq = ph.getComponent(i).getGibbsEnergyOfFormation();
                // With electrolyte EOS: subtract the infinite-dilution log fugacity coefficient
                // so that g0 + ln(x) + ln(phi) gives the correct total chemical potential
                // relative to the aqueous standard state:
                // mu/RT = dGfAq/RT + ln(x * gamma*) = dGfAq/RT + ln(x) + ln(phi) - ln(phi_inf)
                // => g0 = dGfAq/RT - ln(phi_inf)
                g0[i] = dGfAq / RT - lnPhiRef[i];
                continue;
            }
            double dHf = ph.getComponent(i).getIdealGasEnthalpyOfFormation();
            double S0 = ph.getComponent(i).getIdealGasAbsoluteEntropy();
            double dGf298 = ph.getComponent(i).getGibbsEnergyOfFormation();
            double cpA = ph.getComponent(i).getCpA();
            double cpB = ph.getComponent(i).getCpB();
            double cpC = ph.getComponent(i).getCpC();
            double cpD = ph.getComponent(i).getCpD();
            double cpE = ph.getComponent(i).getCpE();
            boolean hasCpData = Math.abs(cpA) > 1.0e-10 || Math.abs(cpB) > 1.0e-10;
            boolean hasThermo = Math.abs(dHf) > 1.0e-10 || Math.abs(S0) > 1.0e-10;
            if (hasThermo && hasCpData) {
                // Temperature-corrected g0 using Cp polynomial integration
                double dT = TT - T0;
                double dT2 = TT * TT - T0 * T0;
                double dT3 = TT * TT * TT - T0 * T0 * T0;
                double dT4 = TT * TT * TT * TT - T0 * T0 * T0 * T0;
                double dT5 = TT * TT * TT * TT * TT - T0 * T0 * T0 * T0 * T0;
                double lnTratio = Math.log(TT / T0);
                // integral(T0,T) Cp dT
                double deltaH = cpA * dT + cpB / 2.0 * dT2 + cpC / 3.0 * dT3 + cpD / 4.0 * dT4 + cpE / 5.0 * dT5;
                // integral(T0,T) Cp/T dT
                double deltaS = cpA * lnTratio + cpB * dT + cpC / 2.0 * dT2 + cpD / 3.0 * dT3 + cpE / 4.0 * dT4;
                double hT = dHf + deltaH;
                double sT = S0 + deltaS;
                g0[i] = (hT - TT * sT) / RT + lnPP;
            } else if (hasThermo) {
                // Fallback: constant Cp approximation (no polynomial data)
                g0[i] = (dHf - TT * S0) / RT + lnPP;
            } else if (Math.abs(dGf298) > 1.0e-10) {
                g0[i] = dGf298 / RT + lnPP;
            } else {
                g0[i] = lnPP;
            }
        }
    }

    /**
     * Compute reference-state log fugacity coefficients for ionic species.
     *
     * <p>
     * For ions (solutes), the reference state is infinite dilution in the solvent (typically water). For solvents, the
     * reference state is the pure component. This correction ensures that the RAND decomposition g0 + ln(x) + ln(phi) is
     * thermodynamically consistent with the activity coefficient convention used by the electrolyte EOS.
     * </p>
     *
     * <p>
     * The correction is: g0_ion = dGf_aq/RT - ln(phi_inf). With this, the total chemical potential becomes h = dGf_aq/RT
     * + ln(x * gamma*), where gamma* is the activity coefficient in the unsymmetric (Henry's law) convention.
     * </p>
     *
     * @param ph the phase to compute reference fugacities from
     */
    private void computeLnPhiRef(PhaseInterface ph) {
        // Find water (or first solvent) index for binary reference phase
        int solventIdx = -1;
        for (int i = 0; i < nc; i++) {
            if (!isIon[i] && "solvent".equals(ph.getComponent(i).getReferenceStateType())) {
                solventIdx = i;
                break;
            }
        }
        // Fallback: use first non-ionic component as solvent
        if (solventIdx < 0) {
            for (int i = 0; i < nc; i++) {
                if (!isIon[i]) {
                    solventIdx = i;
                    break;
                }
            }
        }
        for (int i = 0; i < nc; i++) {
            if (isIon[i] && solventIdx >= 0) {
                try {
                    lnPhiRef[i] = ph.getLogInfiniteDiluteFugacity(i, solventIdx);
                } catch (Exception ex) {
                    logger.debug("Could not compute infinite-dilution fugacity for component " + i + ", using 0: " + ex.getMessage());
                    lnPhiRef[i] = 0.0;
                }
            } else {
                lnPhiRef[i] = 0.0;
            }
        }
    }

    /**
     * Initialize Lagrange multipliers from current compositions using least-squares fit.
     *
     * <p>
     * For systems with ions, uses a liquid/aqueous phase (not gas) for the initial h[i] values, since ions exist only in
     * solution.
     * </p>
     */
    private void initializeLambda() {
        // Choose the reference phase: prefer a non-gas phase when ions are present
        int refPhase = 0;
        if (hasIonicSpecies && isGasPhase != null) {
            for (int j = 0; j < np; j++) {
                if (!isGasPhase[j]) {
                    refPhase = j;
                    break;
                }
            }
        }
        double[] h = new double[nc];
        for (int i = 0; i < nc; i++) {
            double xi = x[refPhase][i] > EPS ? x[refPhase][i] : EPS;
            h[i] = g0[i] + Math.log(xi) + lnPhi[refPhase][i];
        }
        double[][] AtA = new double[ne][ne];
        double[] Ath = new double[ne];
        for (int k = 0; k < ne; k++) {
            for (int l = 0; l < ne; l++) {
                for (int i = 0; i < nc; i++) {
                    AtA[k][l] += A[k][i] * A[l][i];
                }
            }
            for (int i = 0; i < nc; i++) {
                Ath[k] += A[k][i] * h[i];
            }
        }
        double[] sol = solveLinear(AtA, Ath);
        if (sol != null) {
            System.arraycopy(sol, 0, lambda, 0, ne);
        }
    }

    /**
     * Update log fugacity coefficients from system state.
     */
    private void updateLnPhi() {
        for (int j = 0; j < np; j++) {
            PhaseInterface ph = system.getPhase(j);
            for (int i = 0; i < nc; i++) {
                double fc = ph.getComponent(i).getFugacityCoefficient();
                lnPhi[j][i] = (fc > 0 && Double.isFinite(fc)) ? Math.log(fc) : 0.0;
            }
        }
    }

    /**
     * Update the thermodynamic system from current mole fractions and phase fractions.
     */
    private void updateSystem() {
        for (int j = 0; j < np; j++) {
            PhaseInterface ph = system.getPhase(j);
            for (int i = 0; i < nc; i++) {
                ph.getComponent(i).setx(x[j][i]);
            }
            ph.setBeta(beta[j]);
        }
        system.init(1);
    }

    /**
     * Solve linear system Ax=b by Gaussian elimination with partial pivoting.
     *
     * @param aa coefficient matrix
     * @param bb right-hand side
     * @return solution vector or null if singular
     */
    private double[] solveLinear(double[][] aa, double[] bb) {
        int dim = bb.length;
        if (linearAugWork == null || linearAugWork.length != dim || linearAugWork[0].length != dim + 1) {
            linearAugWork = new double[dim][dim + 1];
            linearSolutionWork = new double[dim];
        }
        double[][] aug = linearAugWork;
        for (int i = 0; i < dim; i++) {
            for (int j = 0; j < dim; j++) {
                aug[i][j] = aa[i][j];
            }
            aug[i][dim] = bb[i];
        }
        for (int c = 0; c < dim; c++) {
            int pr = c;
            double mx = Math.abs(aug[c][c]);
            for (int r = c + 1; r < dim; r++) {
                if (Math.abs(aug[r][c]) > mx) {
                    mx = Math.abs(aug[r][c]);
                    pr = r;
                }
            }
            if (mx < 1e-30) {
                return null;
            }
            if (pr != c) {
                double[] tmp = aug[c];
                aug[c] = aug[pr];
                aug[pr] = tmp;
            }
            for (int r = c + 1; r < dim; r++) {
                double f = aug[r][c] / aug[c][c];
                for (int jj = c; jj <= dim; jj++) {
                    aug[r][jj] -= f * aug[c][jj];
                }
            }
        }
        double[] s = linearSolutionWork;
        for (int i = dim - 1; i >= 0; i--) {
            s[i] = aug[i][dim];
            for (int j = i + 1; j < dim; j++) {
                s[i] -= aug[i][j] * s[j];
            }
            if (Math.abs(aug[i][i]) < 1e-30) {
                return null;
            }
            s[i] /= aug[i][i];
        }
        return s;
    }

    public int getIterationsUsed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLagrangeMultipliers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getMoleFractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getPhaseAmounts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseDIIS(boolean useDIIS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseDIIS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getDiisStepsAccepted() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getG0() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isElectrolyteEOS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLnPhiRef() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
