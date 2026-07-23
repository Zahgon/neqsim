package neqsim.thermodynamicoperations.flashops.reactiveflash;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.BaseOperation;

/**
 * Multiphase TP flash with simultaneous chemical and phase equilibrium using the modified RAND method.
 *
 * <p>
 * This class is the main entry point for the reactive flash algorithm. It implements a state-of- the-art
 * non-stoichiometric approach that minimizes the total Gibbs energy subject to element balance constraints, without
 * requiring explicit specification of reaction stoichiometry.
 * </p>
 *
 * <p>
 * The algorithm:
 * <ol>
 * <li><b>Initialization:</b> Build the formula matrix A from component elemental composition.</li>
 * <li><b>Reactive stability analysis:</b> Check if the single-phase (chemically equilibrated) feed is stable with
 * respect to phase splitting. Uses tangent plane distance analysis on the equilibrated feed.</li>
 * <li><b>Phase addition:</b> If unstable, add one or more trial phases to the system.</li>
 * <li><b>Modified RAND iteration:</b> Solve the simultaneous CPE problem using Newton iteration on the Lagrangian
 * formulation. Variables are moles of each component in each phase plus Lagrange multipliers for element balance
 * constraints.</li>
 * <li><b>Phase removal:</b> Remove phases with negligible phase fractions.</li>
 * <li><b>Convergence check:</b> Verify all equilibrium conditions are satisfied.</li>
 * </ol>
 *
 * <p>
 * The approach is non-stoichiometric: no explicit reactions or reaction extents are needed. Instead chemical
 * equilibrium is enforced through element balance constraints A * n_total = b, where A is the formula matrix and b is
 * the total element abundance vector.
 * </p>
 *
 * <p>
 * The algorithm can handle:
 * <ul>
 * <li>Multiple liquid phases (LLE, VLLE, etc.)</li>
 * <li>Multiple simultaneous chemical reactions</li>
 * <li>Reactive azeotropes</li>
 * <li>Solid precipitation with reactions</li>
 * </ul>
 *
 * <p>
 * References:
 * <ul>
 * <li>White, Johnson, Dantzig (1958) J. Chem. Phys. 28, 751</li>
 * <li>Smith, Missen (1982) Chemical Reaction Equilibrium Analysis, Wiley</li>
 * <li>Michelsen (1982) Fluid Phase Equilib. 9, 1-19 and 9, 21-40</li>
 * <li>Tsanas, Stenby, Yan (2017) Ind. Eng. Chem. Res. 56, 11983-11995</li>
 * <li>Tsanas, Stenby, Yan (2017) Chem. Eng. Sci. 174, 112-126</li>
 * <li>Paterson, Michelsen, Stenby, Yan (2018) SPE Journal 23(03), 609-622</li>
 * <li>Ascani, Sadowski, Held (2023) Molecules 28, 1768</li>
 * </ul>
 *
 * @author copilot
 * @version 1.0
 */
public class ReactiveMultiphaseTPflash extends BaseOperation {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(ReactiveMultiphaseTPflash.class);

    /**
     * Maximum outer loop iterations.
     */
    private static final int MAX_OUTER_ITER = 20;

    /**
     * Minimum phase fraction to keep a phase.
     */
    private static final double MIN_PHASE_FRACTION = 1.0e-12;

    /**
     * Minimum moles.
     */
    private static final double MIN_MOLES = 1.0e-30;

    /**
     * The thermodynamic system.
     */
    private SystemInterface system;

    /**
     * The formula matrix (element-component mapping).
     */
    private FormulaMatrix formulaMatrix;

    /**
     * Number of independent reactions found.
     */
    private int numberOfReactions;

    /**
     * Whether the flash converged.
     */
    private boolean converged;

    /**
     * Total iterations used.
     */
    private int totalIterations;

    /**
     * Final Gibbs energy.
     */
    private double finalGibbsEnergy;

    /**
     * Equilibrium total moles (may differ from 1 when reactions change total moles).
     */
    private double equilibriumTotalMoles = 1.0;

    /**
     * Reference to the last solver used (transient, not serializable).
     */
    private transient ModifiedRANDSolver solver;

    /**
     * Whether to use DIIS acceleration in the RAND solver.
     */
    private boolean useDIIS = true;

    /**
     * Whether to auto-discover reactions via chemicalReactionInit.
     */
    private boolean useChemicalReactionInit = false;

    /**
     * User-specified maximum number of phases. When positive, overrides system.getMaxNumberOfPhases() (which may be reset
     * by init calls). A value of -1 means use the system's value.
     */
    private int userMaxPhases = -1;

    /**
     * Constructor for ReactiveMultiphaseTPflash.
     *
     * @param system the thermodynamic system
     */
    public ReactiveMultiphaseTPflash(SystemInterface system) {
        this.system = system;
        this.converged = false;
        this.totalIterations = 0;
    }

    /**
     * Constructor with solid phase check option.
     *
     * @param system the thermodynamic system
     * @param checkForSolidPhase whether to check for solid phase formation
     */
    public ReactiveMultiphaseTPflash(SystemInterface system, boolean checkForSolidPhase) {
        this(system);
        // solidCheck not used in this implementation
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Run a non-reactive flash when no independent reactions exist.
     *
     * <p>
     * Uses successive substitution on K-values followed by a Newton step if needed.
     * </p>
     */
    private void runNonReactiveFlash() {
        int nc = system.getPhase(0).getNumberOfComponents();
        // Check trivial stability first using Wilson K-values
        double T = system.getTemperature();
        double P = system.getPressure();
        boolean allSupercritical = true;
        for (int i = 0; i < nc; i++) {
            double tc = system.getPhase(0).getComponent(i).getTC();
            if (T < tc) {
                allSupercritical = false;
                break;
            }
        }
        if (allSupercritical) {
            converged = true;
            return;
        }
        if (system.getNumberOfPhases() < 2) {
            system.addPhase();
        }
        // Determine which logical phase index is liquid vs gas.
        // After init(0), NeqSim defaults to phase 0 = GAS, phase 1 = LIQUID.
        // After init(2)/reOrderPhases(), this may be rearranged.
        // The SS VLE requires correct EOS root assignment: K = fugCoef_liq / fugCoef_vap.
        int liqIdx = 0;
        int gasIdx = 1;
        if (system.getPhase(0).getType() == neqsim.thermo.phase.PhaseType.GAS) {
            liqIdx = 1;
            gasIdx = 0;
        }
        // Initialize K-values from Wilson correlation
        double[] lnK = new double[nc];
        for (int i = 0; i < nc; i++) {
            double tc = system.getPhase(0).getComponent(i).getTC();
            double pc = system.getPhase(0).getComponent(i).getPC();
            double omega = system.getPhase(0).getComponent(i).getAcentricFactor();
            if (pc > 0 && tc > 0) {
                lnK[i] = Math.log(pc / P) + 5.373 * (1.0 + omega) * (1.0 - tc / T);
            } else {
                lnK[i] = 0.0;
            }
        }
        // Use Wilson K-values to compute initial phase split BEFORE calling init(1).
        // This breaks the trivial K=1 fixed point when both phases start with identical
        // compositions (which happens after init(0) duplicates z to both phases).
        double beta = solveRachfordRice(lnK, 0.5);
        beta = Math.max(1e-15, Math.min(1.0 - 1e-15, beta));
        double[] z = new double[nc];
        for (int i = 0; i < nc; i++) {
            z[i] = system.getPhase(0).getComponent(i).getz();
            double Ki = Math.exp(lnK[i]);
            double xi = z[i] / (1.0 + beta * (Ki - 1.0));
            double yi = Ki * xi;
            system.getPhase(liqIdx).getComponent(i).setx(Math.max(xi, MIN_MOLES));
            system.getPhase(gasIdx).getComponent(i).setx(Math.max(yi, MIN_MOLES));
        }
        system.getPhase(liqIdx).normalize();
        system.getPhase(gasIdx).normalize();
        system.setBeta(liqIdx, 1.0 - beta);
        system.setBeta(gasIdx, beta);
        // Successive substitution with fugacity-based K-values
        for (int iter = 0; iter < 200; iter++) {
            double err = 0.0;
            system.init(1);
            for (int i = 0; i < nc; i++) {
                double lnPhiL = system.getPhase(liqIdx).getComponent(i).getLogFugacityCoefficient();
                double lnPhiV = system.getPhase(gasIdx).getComponent(i).getLogFugacityCoefficient();
                double lnKnew = lnPhiL - lnPhiV;
                err += Math.abs(lnKnew - lnK[i]);
                lnK[i] = lnKnew;
            }
            beta = system.getBeta(gasIdx);
            beta = solveRachfordRice(lnK, beta);
            beta = Math.max(1e-15, Math.min(1.0 - 1e-15, beta));
            for (int i = 0; i < nc; i++) {
                z[i] = system.getPhase(0).getComponent(i).getz();
                double Ki = Math.exp(lnK[i]);
                double xi = z[i] / (1.0 + beta * (Ki - 1.0));
                double yi = Ki * xi;
                system.getPhase(liqIdx).getComponent(i).setx(Math.max(xi, MIN_MOLES));
                system.getPhase(gasIdx).getComponent(i).setx(Math.max(yi, MIN_MOLES));
            }
            system.getPhase(liqIdx).normalize();
            system.getPhase(gasIdx).normalize();
            system.setBeta(liqIdx, 1.0 - beta);
            system.setBeta(gasIdx, beta);
            if (err < 1e-10) {
                converged = true;
                break;
            }
        }
        system.init(1);
    }

    /**
     * Solve the Rachford-Rice equation using Newton-Raphson.
     *
     * @param lnK log K-values
     * @param betaInit initial guess for vapor fraction
     * @return converged vapor fraction
     */
    private double solveRachfordRice(double[] lnK, double betaInit) {
        int nc = lnK.length;
        double beta = betaInit;
        for (int iter = 0; iter < 50; iter++) {
            double f = 0.0;
            double df = 0.0;
            for (int i = 0; i < nc; i++) {
                double zi = system.getPhase(0).getComponent(i).getz();
                double Ki = Math.exp(lnK[i]);
                double denom = 1.0 + beta * (Ki - 1.0);
                if (Math.abs(denom) < 1e-30) {
                    continue;
                }
                f += zi * (Ki - 1.0) / denom;
                df -= zi * (Ki - 1.0) * (Ki - 1.0) / (denom * denom);
            }
            if (Math.abs(df) < 1e-30) {
                break;
            }
            double step = f / df;
            beta -= step;
            beta = Math.max(1e-15, Math.min(1.0 - 1e-15, beta));
            if (Math.abs(step) < 1e-12) {
                break;
            }
        }
        return beta;
    }

    /**
     * Initialize the phase split using a conventional (non-reactive) VLE flash.
     *
     * <p>
     * Uses Wilson K-values and successive substitution on the Rachford-Rice equation to determine if the system splits
     * into two phases. If VLE instability is detected, the system is initialized with the two-phase split, providing a
     * much better starting point for the reactive RAND solver.
     * </p>
     */
    private void initializeWithVLEFlash() {
        // If system already has 2+ phases (e.g. from a prior TPflash), skip Wilson
        // K-value initialization — the existing phase split is better than Wilson estimates.
        if (system.getNumberOfPhases() >= 2) {
            logger.debug("VLE initialization skipped: system already has " + system.getNumberOfPhases() + " phases");
            return;
        }
        int nc = system.getPhase(0).getNumberOfComponents();
        double T = system.getTemperature();
        double P = system.getPressure();
        // Compute Wilson K-values
        double[] lnK = new double[nc];
        boolean hasVolatile = false;
        for (int i = 0; i < nc; i++) {
            double tc = system.getPhase(0).getComponent(i).getTC();
            double pc = system.getPhase(0).getComponent(i).getPC();
            double omega = system.getPhase(0).getComponent(i).getAcentricFactor();
            if (pc > 0 && tc > 0) {
                lnK[i] = Math.log(pc / P) + 5.373 * (1.0 + omega) * (1.0 - tc / T);
                if (Math.abs(lnK[i]) > 0.1) {
                    hasVolatile = true;
                }
            }
        }
        if (!hasVolatile) {
            // No VLE split expected
            return;
        }
        // Get overall composition
        double[] z = new double[nc];
        for (int i = 0; i < nc; i++) {
            z[i] = system.getPhase(0).getComponent(i).getz();
        }
        // Solve Rachford-Rice for vapor fraction
        double V = 0.5;
        for (int iter = 0; iter < 100; iter++) {
            double f = 0.0;
            double df = 0.0;
            for (int i = 0; i < nc; i++) {
                double Ki = Math.exp(lnK[i]);
                double denom = 1.0 + V * (Ki - 1.0);
                if (Math.abs(denom) < 1e-30) {
                    continue;
                }
                f += z[i] * (Ki - 1.0) / denom;
                df -= z[i] * (Ki - 1.0) * (Ki - 1.0) / (denom * denom);
            }
            if (Math.abs(f) < 1e-10) {
                break;
            }
            if (Math.abs(df) > 1e-30) {
                V -= f / df;
            }
            V = Math.max(0.0, Math.min(1.0, V));
        }
        // Check if valid two-phase solution
        if (V < 1e-10 || V > 1.0 - 1e-10) {
            // Single phase - no VLE initialization needed
            return;
        }
        // Set up 2-phase system
        if (system.getNumberOfPhases() < 2) {
            system.addPhase();
            int newIdx = system.getNumberOfPhases() - 1;
            try {
                neqsim.thermo.phase.PhaseInterface newPhase = system.getPhase(0).clone();
                system.setPhase(newPhase, newIdx);
            } catch (Exception ex) {
                logger.warn("Failed to create VLE trial phase: " + ex.getMessage());
                return;
            }
        }
        // Set compositions for both phases
        for (int i = 0; i < nc; i++) {
            double Ki = Math.exp(lnK[i]);
            // liquid composition
            double xi = z[i] / (1.0 + V * (Ki - 1.0));
            // vapor composition
            double yi = Ki * xi;
            system.getPhase(0).getComponent(i).setx(Math.max(xi, 1e-30));
            if (system.getNumberOfPhases() > 1) {
                system.getPhase(1).getComponent(i).setx(Math.max(yi, 1e-30));
            }
        }
        system.getPhase(0).normalize();
        if (system.getNumberOfPhases() > 1) {
            system.getPhase(1).normalize();
        }
        // Set phase fractions
        // liquid
        system.setBeta(0, 1.0 - V);
        if (system.getNumberOfPhases() > 1) {
            // vapor
            system.setBeta(1, V);
        }
        system.init(1);
        logger.debug("VLE initialization: V=" + V + " phases=" + system.getNumberOfPhases());
    }

    /**
     * Detect multiphase electrolyte cases where all ionic species are only trace products. In this limit the
     * chemical-equilibrium correction has negligible effect on the phase split, while the full RAND solve can spend
     * thousands of iterations polishing near-zero ion amounts.
     *
     * @param effectiveMaxPhases maximum phases allowed for this flash
     * @return true when the current VLE state is already sufficient
     */
    private boolean isTraceIonMultiphaseCase(int effectiveMaxPhases) {
        if (effectiveMaxPhases < 2 || system.getNumberOfPhases() < 2 || formulaMatrix == null || !formulaMatrix.hasIonicSpecies()) {
            return false;
        }
        double ionZTotal = 0.0;
        for (int i = 0; i < system.getPhase(0).getNumberOfComponents(); i++) {
            if (system.getPhase(0).getComponent(i).getIonicCharge() != 0 || system.getPhase(0).getComponent(i).isIsIon()) {
                ionZTotal += Math.abs(system.getPhase(0).getComponent(i).getz());
            }
        }
        return ionZTotal < 1.0e-8;
    }

    /**
     * Solve single-phase chemical equilibrium using the modified RAND method.
     */
    private void solveSinglePhaseChemicalEquilibrium() {
        while (system.getNumberOfPhases() > 1) {
            system.removePhaseKeepTotalComposition(system.getNumberOfPhases() - 1);
        }
        system.init(1);
        ModifiedRANDSolver ceSolver = new ModifiedRANDSolver(system, formulaMatrix);
        ceSolver.setUseDIIS(this.useDIIS);
        converged = ceSolver.solve();
        totalIterations += ceSolver.getIterationsUsed();
        equilibriumTotalMoles = ceSolver.getTotalMoles();
        this.solver = ceSolver;
    }

    /**
     * Add trial phases from stability analysis to the system.
     *
     * <p>
     * Creates a proper phase object by cloning an existing phase and setting the trial composition. The standard
     * {@code system.addPhase()} only increments the phase counter without creating phase objects, which would cause null
     * pointer errors. This method clones phase 0 to ensure all component, mixing rule, and EOS data are properly
     * initialized for the new phase.
     * </p>
     *
     * @param trialCompositions list of trial phase compositions (mole fractions)
     */
    private void addTrialPhases(List<double[]> trialCompositions) {
        int nc = system.getPhase(0).getNumberOfComponents();
        // Add at most one new phase at a time (safer convergence)
        // Use the most unstable trial
        if (trialCompositions.isEmpty()) {
            return;
        }
        // Check if we can add more phases
        int currentPhases = system.getNumberOfPhases();
        if (currentPhases >= system.getMaxNumberOfPhases()) {
            logger.debug("Cannot add trial phase: already at max phases (" + currentPhases + ")");
            return;
        }
        // most unstable already sorted
        double[] trial = trialCompositions.get(0);
        // Increment phase count and set the new phase as a clone of phase 0
        // Note: system.addPhase() only increments the counter — it does NOT
        // create a phase object. We must clone an existing phase.
        system.addPhase();
        int newPhaseIdx = system.getNumberOfPhases() - 1;
        try {
            // Clone phase 0 to create the new phase with proper EOS/mixing rule setup
            neqsim.thermo.phase.PhaseInterface newPhase = system.getPhase(0).clone();
            // Set the composition of the new phase
            for (int i = 0; i < nc; i++) {
                newPhase.getComponent(i).setx(trial[i]);
            }
            newPhase.normalize();
            // Install the cloned phase into the system's phase array
            system.setPhase(newPhase, newPhaseIdx);
            // Set initial phase fraction (small)
            double initialBeta = 0.01;
            system.setBeta(newPhaseIdx, initialBeta);
            system.normalizeBeta();
            system.init(1);
        } catch (Exception ex) {
            logger.warn("Failed to initialize new trial phase: " + ex.getMessage());
            // Revert the phase addition
            system.setNumberOfPhases(currentPhases);
        }
    }

    /**
     * Remove phases with negligible phase fractions.
     *
     * @return true if any phase was removed
     */
    private boolean removeNegligiblePhases() {
        boolean removed = false;
        for (int j = system.getNumberOfPhases() - 1; j >= 0; j--) {
            if (system.getNumberOfPhases() <= 1) {
                // Keep at least one phase
                break;
            }
            if (system.getBeta(j) < MIN_PHASE_FRACTION) {
                system.removePhaseKeepTotalComposition(j);
                removed = true;
                logger.debug("Removed phase " + j + " (negligible fraction)");
            }
        }
        if (removed) {
            system.normalizeBeta();
            system.init(1);
        }
        return removed;
    }

    /**
     * Compute the total Gibbs energy of the current phase distribution.
     *
     * @return total Gibbs energy (J/mol)
     */
    private double computeGibbsEnergy() {
        double G = 0.0;
        for (int j = 0; j < system.getNumberOfPhases(); j++) {
            PhaseInterface phase = system.getPhase(j);
            double beta = phase.getBeta();
            for (int i = 0; i < phase.getNumberOfComponents(); i++) {
                double xi = phase.getComponent(i).getx();
                if (xi > MIN_MOLES) {
                    double lnPhi = phase.getComponent(i).getLogFugacityCoefficient();
                    G += beta * xi * (Math.log(xi) + lnPhi);
                }
            }
        }
        return G;
    }

    public boolean isConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTotalIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfReactions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEquilibriumTotalMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FormulaMatrix getFormulaMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLagrangeMultipliers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getEquilibriumMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addData(String name, double[][] data) {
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

    public void setUseChemicalReactionInit(boolean useChemReacInit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseChemicalReactionInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxNumberOfPhases(int maxPhases) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
