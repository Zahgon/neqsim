package neqsim.chemicalreactions.chemicalequilibrium;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseDesmukhMather;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * ChemicalEquilibrium class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class ChemicalEquilibrium implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ChemicalEquilibrium.class);

    // ============ STABILITY CONSTANTS ============
    /**
     * Minimum moles to prevent log(0) and division by zero.
     */
    private static final double MIN_MOLES = 1e-60;

    /**
     * Maximum iterations allowed for chemical equilibrium solver.
     */
    private static final int MAX_ITERATIONS = 100;

    /**
     * Counter for consecutive non-improving iterations to detect stagnation.
     */
    private static final int STAGNATION_LIMIT = 10;

    /**
     * Iteration threshold to switch from simple to derivative-based iterations. First iterations use simple M_matrix
     * (cheap), then switch to derivatives for faster quadratic convergence near the solution.
     */
    private static final int DERIVATIVE_SWITCH_ITERATION = 5;

    /**
     * Error threshold to switch to derivative-based iterations. When relative error falls below this, use derivatives for
     * faster convergence.
     */
    private static final double DERIVATIVE_SWITCH_ERROR = 1e-3;

    /**
     * Flag to enable fugacity coefficient derivatives in M_matrix. When true, uses init(3) for derivative calculations
     * and includes dln(fugacity)/dN terms for more accurate Newton steps. Default is false for backward compatibility and
     * performance.
     */
    private boolean useFugacityDerivatives = false;

    /**
     * Flag to enable automatic switching to derivatives after initial iterations. When true, starts with simple
     * iterations then switches to derivatives for faster convergence.
     */
    private boolean useAdaptiveDerivatives = false;

    /**
     * Flag to enable the full Smith-Missen M-matrix with the -1/n_t coupling term. When true, uses M_ij = δ_ij/n_i -
     * 1/n_t instead of the simplified M_ij = δ_ij/n_i. The full form provides better quadratic convergence near the
     * solution but may be less stable for some systems. Default is false for backward compatibility and stability.
     */
    private boolean useFullMMatrix = false;

    // ============ CONFIGURABLE SOLVER PARAMETERS ============
    /**
     * Maximum iterations allowed (configurable). Default is MAX_ITERATIONS.
     */
    private int maxIterations = MAX_ITERATIONS;

    /**
     * Convergence tolerance for relative mole change. Default is 1e-8.
     */
    private double convergenceTolerance = 1e-8;

    // ============ SOLVER METRICS (from last solve) ============
    /**
     * Number of iterations from the last solve() call.
     */
    private int lastIterationCount = 0;

    /**
     * Final relative error from the last solve() call.
     */
    private double lastError = Double.NaN;

    /**
     * Whether the last solve() call converged successfully.
     */
    private boolean lastConverged = false;

    SystemInterface system;

    double[] nVector;

    double[] n_mol;

    double d_n_t = 0;

    int NSPEC = 2;

    int NELE = 2;

    double R = ThermodynamicConstantsInterface.R;

    Matrix x_solve;

    double y_solve;

    double n_t = 0.0;

    double agemo = 0;

    double kronDelt = 0;

    ComponentInterface[] components;

    double[][] M_matrix = new double[NSPEC][NSPEC];

    Matrix M_Jama_matrix;

    Matrix A_Jama_matrix;

    Matrix nmu;

    // = new double[NELE][NELE];
    Matrix AMA_matrix;

    Matrix dn_matrix;

    Matrix AMU_matrix;

    Matrix Alambda_matrix;

    double[] d_n = new double[NSPEC];

    double[] logactivityVec = new double[NSPEC];

    double[] n0;

    double[][] A_matrix;

    double[] chem_ref;

    int waterNumb = 0;

    int upMoles = 0;

    // double chem_pot_dilute[];
    // double chem_pot_pure[];
    double[] b_element;

    Matrix b_matrix;

    Matrix A_solve;

    Matrix b_solve;

    double[] chem_pot;

    Matrix chem_pot_Jama_Matrix;

    int phasenumb = 1;

    /**
     * Constructor for ChemicalEquilibrium.
     *
     * @param A_matrix an array of type double
     * @param b_element an array of type double
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param components an array of {@link neqsim.thermo.component.ComponentInterface} objects
     * @param phaseNum a int
     */
    public ChemicalEquilibrium(double[][] A_matrix, double[] b_element, SystemInterface system, ComponentInterface[] components, int phaseNum) {
        this.system = system;
        phasenumb = phaseNum;
        this.A_matrix = A_matrix;
        this.b_element = b_element;
        this.components = components;
        // Number of Species
        NSPEC = components.length;
        // Number of elements
        NELE = b_element.length;
        n_mol = new double[components.length];
        logactivityVec = new double[NSPEC];
        this.chem_ref = new double[components.length];
        A_solve = new Matrix(NELE + 1, NELE + 1);
        b_solve = new Matrix(NELE + 1, 1);
        chem_ref = new double[NSPEC];
        chem_pot = new double[NSPEC];
        // chem_pot_dilute = new double[NSPEC];
        // chem_pot_pure = new double[NSPEC];
        M_matrix = new double[NSPEC][NSPEC];
        d_n = new double[NSPEC];
        if (A_matrix != null) {
            A_Jama_matrix = new Matrix(A_matrix);
        }
        if (b_element != null) {
            b_matrix = new Matrix(b_element, 1);
        }
        for (int i = 0; i < components.length; i++) {
            if (components[i].getComponentName().equals("water")) {
                waterNumb = i;
                break;
            }
        }
        system.init(1, phasenumb);
        calcRefPot();
        for (int j = 0; j < NSPEC; j++) {
            d_n[j] = 0;
        }
    }

    public void calcRefPot() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void chemSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the logarithm of the activity term used by the chemical-equilibrium solver.
     *
     * <p>
     * The generic historical solver uses a mole-fraction standard state. Deshmukh-Mather amine reaction constants are
     * apparent aqueous constants and must instead use a molality/concentration-like standard state for non-water reactive
     * species.
     * </p>
     *
     * @param componentIndex index in the reactive component array
     * @param molesInPhase component moles in the reactive phase, lower bounded by {@link #MIN_MOLES}
     * @return logarithm of the activity contribution
     */
    private double getLogReactionActivity(int componentIndex, double molesInPhase) {
        PhaseInterface reactivePhase = system.getPhase(phasenumb);
        ComponentInterface component = components[componentIndex];
        if (reactivePhase instanceof PhaseDesmukhMather) {
            return getLogDesmukhMatherReactionActivity((PhaseDesmukhMather) reactivePhase, component);
        }
        return Math.log(molesInPhase) - Math.log(n_t) + logactivityVec[componentIndex];
    }

    /**
     * Calculates the Deshmukh-Mather aqueous reaction activity on a molality basis.
     *
     * @param phase Deshmukh-Mather aqueous phase
     * @param component reactive component
     * @return logarithm of the molality-basis activity term
     */
    private double getLogDesmukhMatherReactionActivity(PhaseDesmukhMather phase, ComponentInterface component) {
        int componentNumber = component.getComponentNumber();
        if ("water".equals(component.getComponentName())) {
            double waterActivity = Math.max(MIN_MOLES, component.getx() * phase.getActivityCoefficient(componentNumber));
            return Math.log(waterActivity);
        }
        double molality = Math.max(MIN_MOLES, component.getMolality(phase));
        double gammaMolality = getDesmukhMatherMolalityActivityCoefficient(phase, component, molality);
        return Math.log(molality) + Math.log(gammaMolality);
    }

    /**
     * Converts the Deshmukh-Mather stored mole-fraction activity coefficient back to the molality scale used by the
     * original correlation.
     *
     * @param phase Deshmukh-Mather aqueous phase
     * @param component reactive component
     * @param molality component molality in mol/kg solvent
     * @return molality-scale activity coefficient, lower bounded by {@link #MIN_MOLES}
     */
    private double getDesmukhMatherMolalityActivityCoefficient(PhaseDesmukhMather phase, ComponentInterface component, double molality) {
        double gammaMoleFraction = Math.max(MIN_MOLES, phase.getActivityCoefficient(component.getComponentNumber()));
        double moleFraction = Math.max(MIN_MOLES, component.getx());
        double solventMolarMass = Math.max(MIN_MOLES, phase.getSolventMolarMass());
        double gammaMolality = gammaMoleFraction * moleFraction / (molality * solventMolarMass);
        return Math.max(MIN_MOLES, gammaMolality);
    }

    public void updateMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Enforce minimum physically reasonable concentrations for ionic species.
     *
     * <p>
     * When the chemical equilibrium solver fails to converge, ionic species like H3O+ and OH- can be left at
     * unrealistically low values. This method checks the water auto-ionization equilibrium (Kw = [H3O+][OH-]) and
     * corrects unrealistic values while respecting legitimate acidic or alkaline conditions.
     * </p>
     *
     * <p>
     * The method only intervenes when both H3O+ and OH- are unrealistically low (violating Kw), not when the solution is
     * legitimately acidic (high H3O+, low OH-) or alkaline (low H3O+, high OH-).
     * </p>
     */
    private void enforceMinimumIonConcentrations() {
        // Find H3O+, OH-, and water indices
        int h3oIndex = -1;
        int ohIndex = -1;
        int waterIndex = -1;
        for (int i = 0; i < components.length; i++) {
            String name = components[i].getComponentName();
            if (name.equals("H3O+")) {
                h3oIndex = i;
            } else if (name.equals("OH-")) {
                ohIndex = i;
            } else if (name.equals("water")) {
                waterIndex = i;
            }
        }
        if (h3oIndex < 0 || waterIndex < 0) {
            // No H3O+ or water in system
            return;
        }
        double totalMoles = system.getPhase(phasenumb).getNumberOfMolesInPhase();
        if (totalMoles <= 0) {
            return;
        }
        double currentH3OMoles = system.getPhase(phasenumb).getComponents()[components[h3oIndex].getComponentNumber()].getNumberOfMolesInPhase();
        double currentH3OMoleFraction = currentH3OMoles / totalMoles;
        double currentOHMoles = 0;
        double currentOHMoleFraction = 0;
        if (ohIndex >= 0) {
            currentOHMoles = system.getPhase(phasenumb).getComponents()[components[ohIndex].getComponentNumber()].getNumberOfMolesInPhase();
            currentOHMoleFraction = currentOHMoles / totalMoles;
        }
        // Water auto-ionization: Kw = [H3O+][OH-] ≈ 10^-14 at 25°C
        // In mole fraction terms for aqueous phase (~55.5 mol/L water):
        // x(H3O+) * x(OH-) ≈ (10^-14) / (55.5)^2 ≈ 3.2e-18
        // Minimum physically reasonable: either x(H3O+) or x(OH-) should be > ~10^-15
        // for extreme pH cases (pH 0-1 or pH 13-14)
        // Absolute minimum for any ion
        double minIonMoleFraction = 1e-15;
        // ~pH 7 in mole fraction terms
        double neutralH3OMoleFraction = 1e-9;
        // Check if the water equilibrium is violated (both ions unrealistically low)
        boolean h3oTooLow = currentH3OMoleFraction < minIonMoleFraction;
        boolean ohTooLow = ohIndex >= 0 && currentOHMoleFraction < minIonMoleFraction;
        // Only intervene if BOTH are too low - this indicates solver failure
        // If only one is low, it could be a legitimate acidic/alkaline solution
        if (h3oTooLow && ohTooLow) {
            // Both are unrealistically low - solver failed to establish water equilibrium
            // Set to neutral pH as a reasonable default
            double targetH3OMoles = neutralH3OMoleFraction * totalMoles;
            double molesToAdd = targetH3OMoles - currentH3OMoles;
            if (molesToAdd > 0) {
                system.addComponent(components[h3oIndex].getComponentNumber(), molesToAdd, phasenumb);
                // Set OH- to maintain Kw ≈ 10^-14 (x_H3O * x_OH ≈ 3.2e-18)
                if (ohIndex >= 0) {
                    double targetOHMoleFraction = 3.2e-18 / neutralH3OMoleFraction;
                    double targetOHMoles = targetOHMoleFraction * totalMoles;
                    if (targetOHMoles > currentOHMoles) {
                        system.addComponent(components[ohIndex].getComponentNumber(), targetOHMoles - currentOHMoles, phasenumb);
                    }
                }
                reinitializeAfterIonAdjustment();
                logger.debug("Chemical equilibrium: enforced water equilibrium (both ions were too low)" + ", old x(H3O+)=" + currentH3OMoleFraction + ", new x(H3O+)=" + neutralH3OMoleFraction);
            }
        } else if (h3oTooLow && !ohTooLow) {
            // Only H3O+ is too low but OH- is reasonable - could be alkaline solution
            // Calculate what H3O+ should be based on Kw and current OH-
            // x_H3O = Kw_molfrac / x_OH ≈ 3.2e-18 / x_OH
            double targetH3OMoleFraction = 3.2e-18 / currentOHMoleFraction;
            // Only enforce if H3O+ is MUCH lower than what Kw predicts (factor of 1000)
            if (currentH3OMoleFraction < targetH3OMoleFraction * 1e-3) {
                double targetH3OMoles = targetH3OMoleFraction * totalMoles;
                double molesToAdd = targetH3OMoles - currentH3OMoles;
                if (molesToAdd > 0) {
                    system.addComponent(components[h3oIndex].getComponentNumber(), molesToAdd, phasenumb);
                    reinitializeAfterIonAdjustment();
                    logger.debug("Chemical equilibrium: adjusted H3O+ for alkaline solution" + ", old x(H3O+)=" + currentH3OMoleFraction + ", new x(H3O+)=" + targetH3OMoleFraction);
                }
            }
        }
        // If OH- is too low but H3O+ is reasonable (acidic solution), don't intervene
        // The solution is legitimately acidic
    }

    /**
     * Reinitialize the system after ion concentration adjustment.
     */
    private void reinitializeAfterIonAdjustment() {
        try {
            system.initBeta();
            system.init_x_y();
            system.init(1, phasenumb);
        } catch (Exception ex) {
            logger.debug("Chemical equilibrium: failed to reinitialize after ion adjustment: " + ex.getMessage());
        }
    }

    public boolean isUseFugacityDerivatives() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseFugacityDerivatives(boolean useFugacityDerivatives) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseAdaptiveDerivatives() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseAdaptiveDerivatives(boolean useAdaptiveDerivatives) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseFullMMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseFullMMatrix(boolean useFullMMatrix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ CONFIGURABLE SOLVER PARAMETERS GETTERS/SETTERS ============
    public int getMaxIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConvergenceTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConvergenceTolerance(double convergenceTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ SOLVER METRICS GETTERS ============
    public int getLastIterationCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isLastConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printComp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double step() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double innerStep(int i, double[] n_omega, int check, double step, boolean test) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Method added by Neeraj
    /*
   * public double step(){ double step=1.0; int i, check=0; double[] F = new double[NSPEC]; double[] F_omega = new
   * double[NSPEC]; double[] chem_pot = new double[NSPEC]; double[] n_omega = new double[NSPEC];
   *
   * Matrix F_matrix, F_omega_matrix, fs_matrix, f_matrix, f_omega_matrix; double fs,f,f_omega;
   *
   * for(i = 0;i<NSPEC;i++){ n_omega[i] = n_mol[i]+d_n[i]; if (n_omega[i]<0){ check = i; return step; } else {
   * if(system.getPhase(phasenumb).getComponents()[components[i].
   * getComponentNumber()].getReferenceStateType().equals("solvent")){ F[i] =
   * (chem_ref[i]/(R*system.getPhase(phasenumb).getTemperature()) +
   * Math.log(system.getPhase(phasenumb).getComponents()[components[i]. getComponentNumber()].getNumberOfMolesInPhase())
   * - Math.log(n_t) + Math.log(activityVec[i])); } else{ F[i] =
   * (chem_ref[i]/(R*system.getPhase(phasenumb).getTemperature()) +
   * Math.log(system.getPhase(phasenumb).getComponents()[components[i]. getComponentNumber()].getNumberOfMolesInPhase())
   * - Math.log(n_t) + Math.log(activityVec[i])); } double temp =
   * (chem_ref[i]/(R*system.getPhase(phasenumb).getTemperature()) + Math.log(n_omega[i]) - Math.log(n_t) +
   * Math.log(activityVec[i])); System.out.println("temp "+activityVec[i]);
   * system.addComponent(components[i].getComponentNumber(), d_n[i], phasenumb); calcRefPot(); F_omega[i] =
   * (chem_ref[i]/(R*system.getPhase(phasenumb).getTemperature()) + Math.log(n_omega[i]) - Math.log(n_t) +
   * Math.log(activityVec[i])); System.out.println("F "+activityVec[i]);
   * system.addComponent(components[i].getComponentNumber(), -d_n[i], phasenumb); calcRefPot(); } }
   *
   * F_matrix = new Matrix(F,1); //F_matrix.print(5,5); F_omega_matrix = new Matrix(F_omega,1);
   *
   * //F_matrix = F_matrix.minus((A_Jama_matrix.transpose().times(x_solve.getMatrix(0,NELE-1,0, 0))).transpose());
   * //F_omega_matrix = F_omega_matrix.minus((A_Jama_matrix.transpose().times(x_solve.getMatrix(0,
   * NELE-1,0,0))).transpose());
   *
   * fs_matrix = F_matrix.transpose().times(F_matrix); fs = (-1)*fs_matrix.get(0,0); f_matrix =
   * F_matrix.times(F_matrix.transpose()); f = 0.5*f_matrix.get(0,0); f_omega_matrix =
   * F_omega_matrix.times(F_omega_matrix.transpose()); f_omega = 0.5*f_omega_matrix.get(0,0);
   *
   * step = (-1)*fs/(2*(f_omega-f-fs)); //System.out.println("f "+f); //System.out.println("f_omega "+f_omega);
   * //System.out.println("fs "+fs); //System.out.println("step " + step); //if (step > 0.5) step = 0.5; return step; }
   */
    /**
     * Solve least-squares problem using SVD pseudo-inverse.
     *
     * <p>
     * For rank-deficient or ill-conditioned matrices, this provides a more robust solution than direct inversion. Uses
     * SVD decomposition: A = U * S * V^T, then x = V * S^(-1) * U^T * b.
     * </p>
     *
     * @param A the coefficient matrix
     * @param b the right-hand side vector
     * @return the least-squares solution x
     */
    private Matrix solveLeastSquares(Matrix A, Matrix b) {
        Jama.SingularValueDecomposition svd = A.svd();
        Matrix U = svd.getU();
        double[] singularValues = svd.getSingularValues();
        Matrix V = svd.getV();
        // Compute pseudo-inverse: A+ = V * S+ * U^T
        // S+ is the pseudo-inverse of the diagonal matrix of singular values
        int m = A.getRowDimension();
        int n = A.getColumnDimension();
        int minDim = Math.min(m, n);
        double tol = 1e-12 * (singularValues.length > 0 ? singularValues[0] : 1.0);
        // Create S+ with dimensions n x m (transpose of S dimensions)
        Matrix Sinv = new Matrix(n, m);
        for (int i = 0; i < minDim; i++) {
            if (Math.abs(singularValues[i]) > tol) {
                Sinv.set(i, i, 1.0 / singularValues[i]);
            }
        }
        // x = V * S+ * U^T * b
        return V.times(Sinv.times(U.transpose().times(b)));
    }
}
