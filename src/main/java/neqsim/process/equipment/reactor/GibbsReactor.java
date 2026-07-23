package neqsim.process.equipment.reactor;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.ejml.simple.SimpleMatrix;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.reactor.ReactorMechanicalDesign;
import neqsim.thermo.system.SystemInterface;

/**
 * Gibbs reactor for chemical equilibrium calculations using Gibbs free energy minimization.
 *
 * <p>
 * This reactor computes chemical equilibrium compositions by minimizing the total Gibbs free energy of the system
 * subject to elemental mass balance constraints. The implementation uses the Newton-Raphson method with Lagrange
 * multipliers to solve the constrained optimization problem.
 * </p>
 *
 * <h2>Key Features</h2>
 * <ul>
 * <li>Supports both isothermal and adiabatic operation modes</li>
 * <li>Handles multi-component systems with element balance constraints</li>
 * <li>Allows marking specific components as inert (excluded from reactions)</li>
 * <li>Provides detailed convergence diagnostics and mass balance verification</li>
 * </ul>
 *
 * <h2>Algorithm</h2>
 * <p>
 * The reactor minimizes the objective function:
 * </p>
 *
 * <pre>
 * G = Σ nᵢ(μᵢ⁰ + RT ln(φᵢyᵢP)) - Σ λⱼ(Σ aᵢⱼnᵢ - bⱼ)
 * </pre>
 * <p>
 * where nᵢ are molar amounts, μᵢ⁰ is standard chemical potential, φᵢ is fugacity coefficient, yᵢ is mole fraction, λⱼ
 * are Lagrange multipliers, aᵢⱼ are stoichiometric coefficients, and bⱼ are element totals.
 * </p>
 *
 * <h2>Usage Example</h2>
 *
 * <pre>
 * GibbsReactor reactor = new GibbsReactor("reactor", inletStream);
 * reactor.setEnergyMode(EnergyMode.ISOTHERMAL);
 * reactor.setMaxIterations(5000);
 * reactor.setConvergenceTolerance(1e-6);
 * reactor.setDampingComposition(0.01);
 * reactor.run();
 *
 * if (reactor.hasConverged()) {
 *   Stream outlet = reactor.getOutletStream();
 *   double enthalpyChange = reactor.getEnthalpyOfReactions();
 * }
 * </pre>
 *
 * @author Sviatoslav Eroshkin
 * @version $Id: $Id
 * @see GibbsReactorCO2
 */
public class GibbsReactor extends TwoPortEquipment {

    public double getMassBalanceError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean getMassBalanceConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Thread-local reusable system for fugacity calculations to minimize cloning
    private transient ThreadLocal<neqsim.thermo.system.SystemInterface> tempFugacitySystem = new ThreadLocal<>();

    /**
     * Ensures tempFugacitySystem is initialized (handles deserialization case).
     */
    private void ensureTempFugacitySystemInitialized() {
        if (tempFugacitySystem == null) {
            tempFugacitySystem = new ThreadLocal<>();
        }
    }

    public double getEnthalpyOfReactions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureChange() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPower(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMixtureEnthalpy(List<String> componentNames, List<Double> n, double T, Map<String, GibbsComponent> componentMap) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMixtureGibbsEnergy(List<String> componentNames, List<Double> n, Map<String, GibbsComponent> componentMap, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixtureEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixtureGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMixtureEnthalpyStandard(List<String> componentNames, List<Double> n, Map<String, GibbsComponent> componentMap) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMixtureEnthalpy(List<String> componentNames, List<Double> n, Map<String, GibbsComponent> componentMap, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reactor energy mode: isothermal (constant temperature) or adiabatic (no heat exchange).
     */
    public enum EnergyMode {

        /**
         * Isothermal mode: temperature remains constant during reaction.
         */
        ISOTHERMAL,
        /**
         * Adiabatic mode: no heat exchange, temperature changes with reaction enthalpy.
         */
        ADIABATIC
    }

    // ==================== Constants ====================
    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Reference temperature in Kelvin for thermodynamic calculations (298.15 K = 25°C).
     */
    private static final double REFERENCE_TEMPERATURE = 298.15;

    /**
     * Universal gas constant in kJ/(mol·K).
     */
    private static final double R_KJ = 8.314462618e-3;

    /**
     * Minimum mole amount to prevent numerical issues with log(0).
     */
    private static final double MIN_MOLES = 1e-6;

    /**
     * Minimum value for Jacobian calculations to avoid division by zero.
     */
    private static final double MIN_JACOBIAN_MOLES = 1e-6;

    /**
     * Small threshold for detecting zero element coefficients.
     */
    private static final double ELEMENT_ZERO_THRESHOLD = 1e-6;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(GibbsReactor.class);

    /**
     * Pattern to identify ionic species (names ending with + or -).
     */
    private static final Pattern ION_NAME_PATTERN = Pattern.compile(".*[+\\-]+$");

    /**
     * Mechanical design for reactor vessel sizing and screening cost estimation.
     */
    private ReactorMechanicalDesign mechanicalDesign;

    // ==================== Configuration Fields ====================
    private EnergyMode energyMode = EnergyMode.ISOTHERMAL;

    public void setEnergyMode(EnergyMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnergyMode(String mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EnergyMode getEnergyMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Method Selection ====================
    private static final Map<String, String> componentAliases = new HashMap<>();

    static {
        componentAliases.put("ic4", "i-butane");
        componentAliases.put("nc4", "n-butane");
        componentAliases.put("ic5", "i-pentane");
        componentAliases.put("nc5", "n-pentane");
        componentAliases.put("c1", "methane");
        componentAliases.put("c2", "ethane");
        componentAliases.put("c3", "propane");
    }

    private String method = "DirectGibbsMinimization";

    private boolean useAllDatabaseSpecies = false;

    private transient List<GibbsComponent> gibbsDatabase = new ArrayList<>();

    private transient Map<String, GibbsComponent> componentMap = new HashMap<>();

    // Results from the last calculation
    // O, N, C, H, S, Ar, Z
    private double[] lambda = new double[7];

    private Map<String, Double> lagrangeContributions = new HashMap<>();

    private String[] elementNames = { "O", "N", "C", "H", "S", "Ar", "Z" };

    private List<String> processedComponents = new ArrayList<>();

    private Map<String, Double> objectiveFunctionValues = new HashMap<>();

    // Set of inert components (names in lowercase). Inert components are present in the
    // system and contribute to total moles but are excluded from Jacobian and optimization
    // variables.
    private final java.util.Set<String> inertComponents = new java.util.HashSet<>();

    // Set of components (names in lowercase) automatically excluded from the optimization
    // matrix for the current run because at least one of their constituent elements is not
    // available in the feed (zero element mole balance in). Such species cannot physically
    // form, so they are frozen at their feed amount and removed as optimization variables.
    // This set is recomputed on every run() and is not user-controlled.
    private final java.util.Set<String> feedExcludedComponents = new java.util.HashSet<>();

    // Mole balance calculations
    private Map<String, Double> initialMoles = new HashMap<>();

    private Map<String, Double> finalMoles = new HashMap<>();

    // Total moles of each element in
    private double[] elementMoleBalanceIn = new double[7];

    // Total moles of each element out
    private double[] elementMoleBalanceOut = new double[7];

    // Difference (out - in) for each element
    private double[] elementMoleBalanceDiff = new double[7];

    // Mole lists for calculations
    private List<Double> inlet_mole = new ArrayList<>();

    private List<Double> outlet_mole = new ArrayList<>();

    // Precomputed index map for processedComponents
    private Map<String, Integer> processedComponentIndexMap = new HashMap<>();

    // Objective minimization vector
    private double[] objectiveMinimizationVector;

    private List<String> objectiveMinimizationVectorLabels = new ArrayList<>();

    // Jacobian matrix for Newton-Raphson method
    private double[][] jacobianMatrix;

    private double[][] jacobianInverse;

    private List<String> jacobianRowLabels = new ArrayList<>();

    private List<String> jacobianColLabels = new ArrayList<>();

    // Components used as optimization variables (processedComponents minus inert ones)
    private List<String> variableComponents = new ArrayList<>();

    public void setComponentAsInert(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComponentAsInert(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isComponentInert(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isComponentExcludedByFeed(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Determine which components must be excluded from the optimization matrix for the current run because at least one
     * of their constituent elements is not available in the feed.
     *
     * <p>
     * Uses the already-computed inlet element mole balance ({@link #elementMoleBalanceIn}). For each component, if it has
     * a non-zero coefficient for an element whose total feed availability is at or below {@link #ELEMENT_ZERO_THRESHOLD},
     * the component is added to {@link #feedExcludedComponents}. The result is recomputed on every run.
     * </p>
     *
     * @param system the thermodynamic system whose components are checked
     */
    private void determineFeedExcludedComponents(SystemInterface system) {
        feedExcludedComponents.clear();
        for (int i = 0; i < system.getNumberOfComponents(); i++) {
            String compName = system.getComponent(i).getComponentName();
            GibbsComponent comp = componentMap.get(compName.toLowerCase());
            if (comp == null) {
                continue;
            }
            double[] elements = comp.getElements();
            for (int j = 0; j < elementNames.length; j++) {
                if (Math.abs(elements[j]) > ELEMENT_ZERO_THRESHOLD && Math.abs(elementMoleBalanceIn[j]) <= ELEMENT_ZERO_THRESHOLD) {
                    feedExcludedComponents.add(compName.toLowerCase());
                    logger.debug("Excluding component '" + compName + "' from Gibbs matrix: element '" + elementNames[j] + "' not available in feed.");
                    break;
                }
            }
        }
    }

    // Newton-Raphson iteration control
    private int maxIterations = 5000;

    private double convergenceTolerance = 1e-3;

    // Default damping factor for composition updates
    private double dampingComposition = 0.05;

    private int actualIterations = 0;

    private boolean converged = false;

    private double finalConvergenceError = 0.0;

    private int minIterations = 100;

    private boolean useAdaptiveStepSize = false;

    // --- Algorithmic enhancement flags ---
    /**
     * Enable Armijo backtracking line search for guaranteed Gibbs energy decrease.
     *
     * <p>
     * When enabled, the Newton step is scaled by alpha in (0, 1] such that the Armijo sufficient decrease condition is
     * satisfied: G(n + alpha * dn) &lt;= G(n) + c1 * alpha * grad^T * dn. This replaces fixed damping with an adaptive,
     * globally convergent strategy.
     * </p>
     *
     * <p>
     * Reference: Nocedal &amp; Wright, Numerical Optimization (2006), Algorithm 3.1.
     * </p>
     */
    private boolean useArmijoLineSearch = false;

    /**
     * Armijo sufficient decrease parameter c1 in (0, 1). Typical value 1e-4.
     */
    private double armijoC1 = 1e-4;

    /**
     * Backtracking contraction factor rho in (0, 1). Step is multiplied by rho each backtrack.
     */
    private double armijoRho = 0.5;

    /**
     * Maximum number of backtracking steps in Armijo line search.
     */
    private int armijoMaxBacktracks = 20;

    /**
     * Enable Tikhonov regularization for ill-conditioned Jacobians.
     *
     * <p>
     * When the condition number of the Jacobian exceeds {@code regularizationThreshold}, a regularization term tau * I is
     * added to the Hessian block: H_reg = H + tau * I. This prevents divergence near phase boundaries where the Hessian
     * becomes singular.
     * </p>
     *
     * <p>
     * Reference: Tikhonov, A. N. (1963). Dokl. Akad. Nauk SSSR, 151, 501-504.
     * </p>
     */
    private boolean useRegularization = false;

    /**
     * Condition number threshold above which regularization is applied.
     */
    private double regularizationThreshold = 1e10;

    /**
     * Tikhonov regularization parameter tau. Added to Hessian diagonal.
     */
    private double regularizationTau = 1e-6;

    /**
     * Record of condition numbers during iterations for diagnostics.
     */
    private transient List<Double> conditionNumberHistory = new ArrayList<>();

    /**
     * Record of Gibbs energy values during iterations for diagnostics.
     */
    private transient List<Double> gibbsEnergyHistory = new ArrayList<>();

    /**
     * Record of step sizes used during iterations for diagnostics.
     */
    private transient List<Double> stepSizeHistory = new ArrayList<>();

    /**
     * Record of element balance errors during iterations for diagnostics.
     */
    private transient List<Double> elementBalanceErrorHistory = new ArrayList<>();

    /**
     * Column scaling factors from the NASA CEA log-mole transformation applied to the Jacobian. Each entry j stores the
     * factor by which Jacobian column j was multiplied. The Newton step deltaX_scaled must be divided by these factors to
     * obtain the true deltaX in mole units.
     */
    private transient double[] columnScaleFactors = null;

    /**
     * Maximum relative change per step in moles, following NASA CEA step limiting (Gordon &amp; McBride, 1994, NASA
     * RP-1311). Prevents overshooting in Newton-Raphson iterations:
     * {@code max |alpha * deltaX[i]| / n_i &lt; MAX_STEP_LIMIT}.
     */
    private static final double MAX_STEP_LIMIT = Math.log(5.0);

    private SystemInterface system;

    private double inletEnthalpy;

    private double outletEnthalpy;

    private double dT = 0.0;

    private int tempUpdateIter = 0;

    double enthalpyOld = 0.0;

    private double enthalpyOfReactions = 0.0;

    private double temperatureChange = 0.0;

    private double deltaNorm = 0.0;

    private double GOLD = 0.0;

    private double G = 0.0;

    private double dG = 0.0;

    private boolean isIonicComponent(String moleculeName) {
        return ION_NAME_PATTERN.matcher(moleculeName).matches();
    }

    /**
     * Constructor for GibbsReactor.
     *
     * @param name Name of GibbsReactor
     */
    public GibbsReactor(String name) {
        super(name);
        loadGibbsDatabase();
        initMechanicalDesign();
    }

    /**
     * Constructor for GibbsReactor.
     *
     * @param name Name of GibbsReactor
     * @param stream Stream to set as inlet Stream. A clone of stream is set as outlet stream.
     */
    public GibbsReactor(String name, StreamInterface stream) {
        super(name, stream);
        loadGibbsDatabase();
        initMechanicalDesign();
    }

    @Override
    public ReactorMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Inner class representing a component in the Gibbs reaction database.
     *
     * <p>
     * Each GibbsComponent stores thermodynamic properties needed for Gibbs energy calculations:
     * </p>
     * <ul>
     * <li>Elemental composition (O, N, C, H, S, Ar, Z)</li>
     * <li>Heat capacity polynomial coefficients (A, B, C, D)</li>
     * <li>Standard formation properties at 298.15 K (ΔHf°, ΔGf°, ΔSf°)</li>
     * <li>Optional polynomial coefficients for direct Gibbs/enthalpy calculations</li>
     * </ul>
     */
    public class GibbsComponent {

        private String molecule;

        // O, N, C, H, S, Ar, Z
        private double[] elements = new double[7];

        // A, B, C, D
        private double[] heatCapacityCoeffs = new double[4];

        // Enthalpy of formation at 298K
        private double deltaHf298;

        // Gibbs energy of formation at 298K
        private double deltaGf298;

        // Entropy of formation at 298K
        private double deltaSf298;

        // Extra coefficients for advanced Gibbs calculations
        private double coeffAg;

        private double coeffBg;

        private double coeffCg;

        private double coeffDg;

        private double coeffEg;

        private double coeffFg;

        private double coeffAh;

        private double coeffBh;

        private double coeffCh;

        private double coeffDh;

        private double coeffEh;

        private double coeffGh;

        /**
         * Constructs a GibbsComponent.
         *
         * @param molecule the molecule name
         * @param elements array of element counts
         * @param heatCapacityCoeffs array of heat capacity coefficients
         * @param deltaHf298 standard enthalpy of formation at 298 K
         * @param deltaGf298 standard Gibbs energy of formation at 298 K
         * @param deltaSf298 standard entropy at 298 K
         * @param coeffAg coefficient Ag for Gibbs calculations
         * @param coeffBg coefficient Bg for Gibbs calculations
         * @param coeffCg coefficient Cg for Gibbs calculations
         * @param coeffDg coefficient Dg for Gibbs calculations
         * @param coeffEg coefficient Eg for Gibbs calculations
         * @param coeffFg coefficient Fg for Gibbs calculations
         * @param coeffAh coefficient Ah for Gibbs calculations
         * @param coeffBh coefficient Bh for Gibbs calculations
         * @param coeffCh coefficient Ch for Gibbs calculations
         * @param coeffDh coefficient Dh for Gibbs calculations
         * @param coeffEh coefficient Eh for Gibbs calculations
         * @param coeffGh coefficient Gh for Gibbs calculations
         */
        public GibbsComponent(String molecule, double[] elements, double[] heatCapacityCoeffs, double deltaHf298, double deltaGf298, double deltaSf298, double coeffAg, double coeffBg, double coeffCg, double coeffDg, double coeffEg, double coeffFg, double coeffAh, double coeffBh, double coeffCh, double coeffDh, double coeffEh, double coeffGh) {
            this.molecule = molecule;
            this.elements = elements.clone();
            this.heatCapacityCoeffs = heatCapacityCoeffs.clone();
            this.deltaHf298 = deltaHf298;
            this.deltaGf298 = deltaGf298;
            this.deltaSf298 = deltaSf298;
            // Extra coefficients for advanced Gibbs calculations
            this.coeffAg = coeffAg;
            this.coeffBg = coeffBg;
            this.coeffCg = coeffCg;
            this.coeffDg = coeffDg;
            this.coeffEg = coeffEg;
            this.coeffFg = coeffFg;
            this.coeffAh = coeffAh;
            this.coeffBh = coeffBh;
            this.coeffCh = coeffCh;
            this.coeffDh = coeffDh;
            this.coeffEh = coeffEh;
            this.coeffGh = coeffGh;
        }

        public double getDeltaSf298() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getMolecule() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getElements() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getHeatCapacityCoeffs() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDeltaHf298() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDeltaGf298() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calculateGibbsEnergy(double temperature, int compNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] calculateCorrectedHeatCapacityCoeffs(int compNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calculateJ(int compNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calculateI(int compNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calculateEnthalpy(double temperature, int compNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calculateEntropy(double temperature, int compNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calculateHeatCapacity(double temperature, int compNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Load the Gibbs reaction database from resources.
     */
    private void loadGibbsDatabase() {
        try {
            // Load main Gibbs database
            InputStream inputStream = getClass().getResourceAsStream("/data/GibbsReactDatabase/GibbsReactDatabase.csv");
            if (inputStream == null) {
                inputStream = getClass().getResourceAsStream("/neqsim/data/GibbsReactDatabase/GibbsReactDatabase.csv");
            }
            if (inputStream == null) {
                inputStream = getClass().getResourceAsStream("/neqsim/data/GibbsReactDatabase.csv");
            }
            if (inputStream == null) {
                logger.warn("Could not find GibbsReactDatabase.csv in resources");
                return;
            }
            // Load extra coefficients from DatabaseGibbsFreeEnergyCoeff.csv
            Map<String, double[]> extraCoeffMap = new HashMap<>();
            try {
                InputStream coeffStream = getClass().getResourceAsStream("/data/GibbsReactDatabase/DatabaseGibbsFreeEnergyCoeff.csv");
                if (coeffStream != null) {
                    Scanner coeffScanner = new Scanner(coeffStream);
                    if (coeffScanner.hasNextLine()) {
                        // skip header
                        coeffScanner.nextLine();
                    }
                    while (coeffScanner.hasNextLine()) {
                        String line = coeffScanner.nextLine().trim();
                        if (line.isEmpty() || line.startsWith("#")) {
                            continue;
                        }
                        String[] parts = line.split(";");
                        if (parts.length == 13) {
                            String compName = parts[0].trim().toLowerCase();
                            double[] coeffs = new double[12];
                            // Initialize all coefficients with NaN
                            for (int j = 0; j < 12; j++) {
                                coeffs[j] = Double.NaN;
                            }
                            for (int i = 0; i < 12; i++) {
                                coeffs[i] = Double.parseDouble(parts[i + 1].replace(",", "."));
                            }
                            extraCoeffMap.put(compName, coeffs);
                        }
                    }
                    coeffScanner.close();
                }
            } catch (Exception e) {
                logger.warn("Could not load extra Gibbs coefficients: " + e.getMessage());
            }
            Scanner scanner = new Scanner(inputStream);
            if (scanner.hasNextLine()) {
                // skip header
                scanner.nextLine();
            }
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(";");
                // Handle actual format: molecule + 8 elements + 4 Cp + 3 thermo = 16 columns
                if (parts.length >= 16) {
                    try {
                        final String molecule = parts[0].trim();
                        double[] elements = new double[8];
                        for (int i = 0; i < 8; i++) {
                            elements[i] = Double.parseDouble(parts[i + 1].trim().replace(",", "."));
                        }
                        double[] heatCapCoeffs = new double[4];
                        // after 8 elements
                        int heatCapStartIndex = 9;
                        for (int i = 0; i < 4; i++) {
                            heatCapCoeffs[i] = Double.parseDouble(parts[i + heatCapStartIndex].trim().replace(",", "."));
                        }
                        // 13
                        int thermoStartIndex = heatCapStartIndex + 4;
                        String deltaHf298Str = parts[thermoStartIndex].trim().replace(",", ".");
                        String deltaGf298Str = parts[thermoStartIndex + 1].trim().replace(",", ".");
                        String deltaSf298Str = parts[thermoStartIndex + 2].trim().replace(",", ".");
                        double deltaHf298 = Double.parseDouble(deltaHf298Str);
                        double deltaGf298 = Double.parseDouble(deltaGf298Str);
                        double deltaSf298 = Double.parseDouble(deltaSf298Str);
                        // Get extra coefficients if available, default to NaN array if not
                        // found
                        double[] defaultCoeffs = new double[12];
                        for (int k = 0; k < 12; k++) {
                            defaultCoeffs[k] = Double.NaN;
                        }
                        double[] coeffs = extraCoeffMap.getOrDefault(molecule.toLowerCase(), defaultCoeffs);
                        GibbsComponent component = new GibbsComponent(molecule, elements, heatCapCoeffs, deltaHf298, deltaGf298, deltaSf298, coeffs.length > 0 ? coeffs[0] : Double.NaN, coeffs.length > 1 ? coeffs[1] : Double.NaN, coeffs.length > 2 ? coeffs[2] : Double.NaN, coeffs.length > 3 ? coeffs[3] : Double.NaN, coeffs.length > 4 ? coeffs[4] : Double.NaN, coeffs.length > 5 ? coeffs[5] : Double.NaN, coeffs.length > 6 ? coeffs[6] : Double.NaN, coeffs.length > 7 ? coeffs[7] : Double.NaN, coeffs.length > 8 ? coeffs[8] : Double.NaN, coeffs.length > 9 ? coeffs[9] : Double.NaN, coeffs.length > 10 ? coeffs[10] : Double.NaN, coeffs.length > 11 ? coeffs[11] : Double.NaN);
                        gibbsDatabase.add(component);
                        componentMap.put(molecule.toLowerCase(), component);
                        componentMap.put(molecule.trim().toLowerCase(), component);
                        logger.debug("Loaded component: " + molecule);
                    } catch (NumberFormatException e) {
                        logger.warn("Error parsing line: " + line + " - " + e.getMessage());
                    }
                }
            }
            scanner.close();
            // Add aliases to componentMap
            for (Map.Entry<String, String> entry : componentAliases.entrySet()) {
                String alias = entry.getKey();
                String target = entry.getValue();
                if (componentMap.containsKey(target)) {
                    componentMap.put(alias, componentMap.get(target));
                }
            }
            logger.info("Loaded " + gibbsDatabase.size() + " components from Gibbs database");
        } catch (Exception e) {
            logger.error("Error loading Gibbs database: " + e.getMessage());
        }
    }

    public void setUseAllDatabaseSpecies(boolean useAllDatabaseSpecies) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean getUseAllDatabaseSpecies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMethod(String method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getLagrangeContributions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Perform Gibbs free energy minimization.
     *
     * @param system The thermodynamic system
     */
    private void performGibbsMinimization(SystemInterface system) {
        // Set iteration to 1
        final int iteration = 1;
        // Create initial guess for moles
        final Map<String, Double> initialGuess = new HashMap<>();
        for (int i = 0; i < system.getNumberOfComponents(); i++) {
            String compName = system.getComponent(i).getComponentName();
            initialGuess.put(compName, system.getComponent(i).getNumberOfMolesInPhase());
        }
        // Check if component is in system
        for (int i = 0; i < system.getNumberOfComponents(); i++) {
            String compName = system.getComponent(i).getComponentName();
            // Do not seed a minimum amount for species that cannot form (a required element is absent
            // from the feed). They must stay at their feed amount.
            if (feedExcludedComponents.contains(compName.toLowerCase())) {
                continue;
            }
            if (initialGuess.containsKey(compName)) {
                double currentMoles = system.getComponent(i).getNumberOfMolesInPhase();
                if (currentMoles < 1E-6) {
                    system.addComponent(i, 1E-6 - currentMoles, 0);
                }
            }
        }
        logger.info("Gibbs minimization completed for iteration " + iteration);
    }

    /**
     * Calculate element mole balance for a system.
     *
     * @param system The thermodynamic system
     * @param elementBalance Array to store the element balance
     * @param isInput true if this is input balance, false if output balance
     */
    private void calculateElementMoleBalance(SystemInterface system, double[] elementBalance, boolean isInput) {
        // Reset balance
        for (int i = 0; i < elementBalance.length; i++) {
            elementBalance[i] = 0.0;
        }
        // Process each component using appropriate mole list
        for (int i = 0; i < system.getNumberOfComponents(); i++) {
            String compName = system.getComponent(i).getComponentName();
            // Use inlet_mole for input, outlet_mole for output
            double moles;
            if (isInput) {
                moles = (i < inlet_mole.size()) ? inlet_mole.get(i) : 0.0;
            } else {
                moles = (i < outlet_mole.size()) ? outlet_mole.get(i) : 0.0;
            }
            // Get element composition from database
            GibbsComponent comp = componentMap.get(compName.toLowerCase());
            if (comp == null) {
                logger.debug("WARNING: Component '" + compName + "' not found in gibbsReactDatabase. Skipping element balance for this component.");
                continue;
            }
            double[] elements = comp.getElements();
            logger.debug("Component " + compName + " elements: O=" + elements[0] + ", N=" + elements[1] + ", C=" + elements[2] + ", H=" + elements[3] + ", S=" + elements[4] + ", Ar=" + elements[5] + ", Z=" + elements[6]);
            for (int j = 0; j < elementNames.length; j++) {
                elementBalance[j] += elements[j] * moles;
            }
        }
    }

    /**
     * Calculate objective function values for each component.
     *
     * @param system The thermodynamic system
     */
    private void calculateObjectiveFunctionValues(SystemInterface system) {
        objectiveFunctionValues.clear();
        double T = system.getTemperature();
        double RT = R_KJ * T;
        // Calculate total moles from outlet_mole list
        double totalMoles = 0.0;
        for (Double moles : outlet_mole) {
            totalMoles += moles;
        }
        // Calculate for each component
        for (int i = 0; i < system.getNumberOfComponents(); i++) {
            String compName = system.getComponent(i).getComponentName();
            // Use outlet_mole for formulas
            double moles = (i < outlet_mole.size()) ? outlet_mole.get(i) : MIN_MOLES;
            // Get Gibbs component
            GibbsComponent comp = componentMap.get(compName.toLowerCase());
            if (comp == null) {
                // System.err.println("WARNING: Component '" + compName
                // + "' not found in gibbsReactDatabase. Skipping objective function value for this
                // component.");
                continue;
            }
            // Calculate Gibbs energy of formation
            double Gf0 = comp.calculateGibbsEnergy(T, i);
            // Calculate fugacity coefficient (assume 1 for now)
            double[] phi = getFugacityCoefficient(0);
            // Calculate mole fraction
            double yi = moles / totalMoles;
            // Calculate Lagrange multiplier contribution
            double lagrangeSum = 0.0;
            double[] elements = comp.getElements();
            for (int j = 0; j < lambda.length; j++) {
                lagrangeSum += lambda[j] * elements[j];
            }
            // Calculate objective function: F = Gf0 + RT*ln(phi) + RT*ln(yi) + RT*ln(P/Pref) -
            // lagrangeSum
            double F = Gf0 + RT * Math.log(phi[i]) + RT * Math.log(yi) + RT * Math.log(system.getPressure("bara") / 1.0) - lagrangeSum;
            objectiveFunctionValues.put(compName, F);
        }
    }

    public void setLagrangeMultiplier(int index, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLagrangianMultipliers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getElementNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, Double>> getLagrangeMultiplierContributions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getObjectiveFunctionValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getElementMoleBalanceIn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getElementMoleBalanceOut() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getElementMoleBalanceDiff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, Double>> getDetailedMoleBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate the objective minimization vector. This vector contains the F values for each component and the mass
     * balance constraints. The system is in equilibrium when this vector is zero. Only includes elements that are
     * actually present in the system.
     */
    private void calculateObjectiveMinimizationVector() {
        // Find which elements are actually present in the system
        List<Integer> activeElements = findActiveElements();
        int numComponents = variableComponents.size();
        int numActiveElements = activeElements.size();
        // Create vector: [F_values, mass_balance_constraints]
        objectiveMinimizationVector = new double[numComponents + numActiveElements];
        objectiveMinimizationVectorLabels.clear();
        // First part: F values for each optimization variable (exclude inert components)
        for (int i = 0; i < numComponents; i++) {
            String compName = variableComponents.get(i);
            Double fValue = objectiveFunctionValues.get(compName);
            objectiveMinimizationVector[i] = (fValue != null) ? fValue : 0.0;
            objectiveMinimizationVectorLabels.add("F_" + compName);
        }
        // Second part: Mass balance constraints (only for active elements)
        for (int i = 0; i < numActiveElements; i++) {
            int elementIndex = activeElements.get(i);
            objectiveMinimizationVector[numComponents + i] = elementMoleBalanceDiff[elementIndex];
            objectiveMinimizationVectorLabels.add("Balance_" + elementNames[elementIndex]);
        }
    }

    public double[] getObjectiveMinimizationVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Build objective vector matching the optimization variables (variableComponents) and active element balances. This
     * excludes inert components from the variable part but keeps balances.
     *
     * @return the objective vector for optimization variables
     */
    private double[] getObjectiveVectorForVariables() {
        List<Integer> activeElements = findActiveElements();
        int numVars = variableComponents.size();
        int numActiveElements = activeElements.size();
        double[] vec = new double[numVars + numActiveElements];
        for (int i = 0; i < numVars; i++) {
            String compName = variableComponents.get(i);
            Double fVal = objectiveFunctionValues.get(compName);
            vec[i] = (fVal != null) ? fVal : 0.0;
        }
        for (int i = 0; i < numActiveElements; i++) {
            int elementIndex = activeElements.get(i);
            vec[numVars + i] = elementMoleBalanceDiff[elementIndex];
        }
        return vec;
    }

    public List<String> getObjectiveMinimizationVectorLabels() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate the Jacobian matrix for the Newton-Raphson method. The Jacobian represents the derivatives of the
     * objective function with respect to the variables. Only includes elements that are actually present in the system to
     * avoid singular matrices.
     */
    private void calculateJacobian() {
        // If there are no optimization variables (all components inert or none present), nothing to do
        if (variableComponents.isEmpty()) {
            return;
        }
        // Find which elements are actually present in the system
        List<Integer> activeElements = findActiveElements();
        int numComponents = variableComponents.size();
        int numActiveElements = activeElements.size();
        // variables + active Lagrange multipliers
        int totalVars = numComponents + numActiveElements;
        jacobianMatrix = new double[totalVars][totalVars];
        jacobianRowLabels.clear();
        jacobianColLabels.clear();
        // Set up labels for variables (only variableComponents are optimization variables)
        for (int i = 0; i < numComponents; i++) {
            jacobianRowLabels.add("F_" + variableComponents.get(i));
            jacobianColLabels.add("n_" + variableComponents.get(i));
        }
        for (int i = 0; i < numActiveElements; i++) {
            int elementIndex = activeElements.get(i);
            jacobianRowLabels.add("Balance_" + elementNames[elementIndex]);
            jacobianColLabels.add("lambda_" + elementNames[elementIndex]);
        }
        SystemInterface system = getOutletStream().getThermoSystem();
        double T = system.getTemperature();
        double RT = R_KJ * T;
        // Calculate total moles for mole fraction derivatives using outlet_mole
        double totalMoles = 0.0;
        for (Double moles : outlet_mole) {
            totalMoles += moles;
        }
        // Initialize thermodynamic properties (fugacity coefficient derivatives)
        system.init(3);
        // Fill Jacobian matrix
        for (int i = 0; i < numComponents; i++) {
            String compI = variableComponents.get(i);
            // Use outlet_mole for calculations, but with a minimum value to avoid numerical issues
            // Find outlet mole corresponding to this variable component (use processedComponentIndexMap)
            int globalIdx = processedComponentIndexMap.getOrDefault(compI, -1);
            double ni = (globalIdx >= 0 && globalIdx < outlet_mole.size()) ? outlet_mole.get(globalIdx) : MIN_MOLES;
            // Use minimum of 1e-6 for Jacobian
            double niForJacobian = Math.max(ni, MIN_JACOBIAN_MOLES);
            // calculation
            for (int j = 0; j < numComponents; j++) {
                String compJ = variableComponents.get(j);
                int globalJ = processedComponentIndexMap.getOrDefault(compJ, -1);
                double dfugdn = (globalIdx >= 0 && globalJ >= 0) ? system.getPhase(0).getComponent(globalIdx).getdfugdn(globalJ) : 0.0;
                if (i == j) {
                    // Diagonal: ∂F_i/∂n_i = RT * (1/n_i - 1/N + ∂ln(φ_i)/∂n_i)
                    jacobianMatrix[i][j] = RT * (1.0 / niForJacobian - 1.0 / totalMoles + dfugdn);
                } else {
                    // Off-diagonal: ∂F_i/∂n_j = RT * (-1/N + ∂ln(φ_i)/∂n_j)
                    jacobianMatrix[i][j] = RT * (-1.0 / totalMoles + dfugdn);
                }
            }
            // Derivatives with respect to Lagrange multipliers (only active elements)
            GibbsComponent gibbsComp = componentMap.get(compI.toLowerCase());
            if (gibbsComp != null) {
                double[] elements = gibbsComp.getElements();
                for (int k = 0; k < numActiveElements; k++) {
                    int elementIndex = activeElements.get(k);
                    jacobianMatrix[i][numComponents + k] = -elements[elementIndex];
                }
            }
        }
        // Mass balance constraint derivatives (only for active elements)
        for (int i = 0; i < numActiveElements; i++) {
            int elementIndex = activeElements.get(i);
            for (int j = 0; j < numComponents; j++) {
                String compName = variableComponents.get(j);
                GibbsComponent gibbsComp = componentMap.get(compName.toLowerCase());
                if (gibbsComp != null) {
                    double[] elements = gibbsComp.getElements();
                    jacobianMatrix[numComponents + i][j] = elements[elementIndex];
                }
            }
            // Derivatives with respect to Lagrange multipliers are zero
            for (int k = 0; k < numActiveElements; k++) {
                jacobianMatrix[numComponents + i][numComponents + k] = 0.0;
            }
        }
        // Initialize column scale factors to identity (no scaling).
        // NASA CEA-style log-mole column scaling can be enabled via setUseLogMoleScaling(true).
        columnScaleFactors = new double[totalVars];
        for (int j = 0; j < totalVars; j++) {
            columnScaleFactors[j] = 1.0;
        }
        // Inverse is calculated lazily by getJacobianInverse() for diagnostics only.
        jacobianInverse = null;
    }

    public double[][] getJacobianMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getJacobianRowLabels() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getJacobianColLabels() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getJacobianInverse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate the inverse of the Jacobian matrix using EJML.
     *
     * @return Inverse matrix, or null if matrix is singular
     */
    private double[][] calculateJacobianInverse() {
        if (jacobianMatrix == null) {
            return null;
        }
        try {
            // First try standard inversion
            SimpleMatrix ejmlMatrix = new SimpleMatrix(jacobianMatrix);
            // Standard inversion for well-conditioned matrices
            SimpleMatrix inverseMatrix = ejmlMatrix.invert();
            int nRows = inverseMatrix.numRows();
            int nCols = inverseMatrix.numCols();
            double[][] result = new double[nRows][nCols];
            double[] data = inverseMatrix.getDDRM().getData();
            for (int i = 0; i < nRows; i++) {
                for (int j = 0; j < nCols; j++) {
                    result[i][j] = data[i * nCols + j];
                }
            }
            return result;
        } catch (RuntimeException e) {
            logger.warn("Jacobian matrix inversion failed: " + e.getMessage() + ". Trying pseudo-inverse...");
            // Fallback to pseudo-inverse
            try {
                SimpleMatrix ejmlMatrix = new SimpleMatrix(jacobianMatrix);
                SimpleMatrix inverseMatrix = ejmlMatrix.pseudoInverse();
                int nRows = inverseMatrix.numRows();
                int nCols = inverseMatrix.numCols();
                double[][] result = new double[nRows][nCols];
                double[] data = inverseMatrix.getDDRM().getData();
                for (int i = 0; i < nRows; i++) {
                    for (int j = 0; j < nCols; j++) {
                        result[i][j] = data[i * nCols + j];
                    }
                }
                logger.info("Successfully computed pseudo-inverse");
                return result;
            } catch (RuntimeException e2) {
                logger.error("Pseudo-inverse also failed: " + e2.getMessage());
                return null;
            }
        }
    }

    /**
     * Solve the Newton-Raphson linear system J_scaled * deltaX_scaled = -F using LU decomposition, then unscale using the
     * column scaling factors from the NASA CEA log-mole transformation.
     *
     * <p>
     * The Jacobian was column-scaled: J_scaled[:,j] = J[:,j] * n_j. Solving gives deltaX_scaled, and the true step is
     * deltaX[j] = deltaX_scaled[j] / n_j. Falls back to pseudo-inverse if LU solve fails (e.g., singular matrix).
     * </p>
     *
     * @param objectiveVector the right-hand side vector F
     * @return the Newton step deltaX = -J^{-1} F (unscaled), or null if solve fails
     */
    private double[] solveNewtonSystem(double[] objectiveVector) {
        if (jacobianMatrix == null || objectiveVector == null) {
            return null;
        }
        try {
            SimpleMatrix jMatrix = new SimpleMatrix(jacobianMatrix);
            SimpleMatrix fVector = new SimpleMatrix(objectiveVector.length, 1, true, objectiveVector).scale(-1.0);
            // Use EJML's solve() which internally uses LU decomposition — O(n^3/3) vs O(n^3) for
            // explicit inverse. See Nocedal & Wright, Numerical Optimization (2000), Ch. 3.
            SimpleMatrix deltaX = jMatrix.solve(fVector);
            int nRows = deltaX.numRows();
            double[] result = new double[nRows];
            double[] data = deltaX.getDDRM().getData();
            for (int i = 0; i < nRows; i++) {
                result[i] = data[i];
            }
            // Unscale: deltaX_true[j] = deltaX_scaled[j] / columnScaleFactors[j]
            unscaleNewtonStep(result);
            return result;
        } catch (RuntimeException e) {
            logger.warn("LU solve failed: " + e.getMessage() + ". Trying pseudo-inverse fallback...");
            try {
                SimpleMatrix jMatrix = new SimpleMatrix(jacobianMatrix);
                SimpleMatrix fVector = new SimpleMatrix(objectiveVector.length, 1, true, objectiveVector);
                SimpleMatrix jInv = jMatrix.pseudoInverse();
                SimpleMatrix deltaX = jInv.mult(fVector).scale(-1.0);
                int nRows = deltaX.numRows();
                double[] result = new double[nRows];
                double[] data = deltaX.getDDRM().getData();
                for (int i = 0; i < nRows; i++) {
                    result[i] = data[i];
                }
                unscaleNewtonStep(result);
                return result;
            } catch (RuntimeException e2) {
                logger.error("Pseudo-inverse fallback also failed: " + e2.getMessage());
                return null;
            }
        }
    }

    /**
     * Unscale a Newton step vector using the column scaling factors from the log-mole transformation. The scaled system
     * solves J_s * Δξ = -F where J_s = J * D (D = diag(n_j)). Recovering the original step: Δn = D * Δξ, so Δn_j = n_j *
     * Δξ_j. Lagrange multiplier entries have scale factor 1.0 (no change).
     *
     * @param deltaX the Newton step vector to unscale in place
     */
    private void unscaleNewtonStep(double[] deltaX) {
        if (columnScaleFactors == null || deltaX == null) {
            return;
        }
        for (int j = 0; j < deltaX.length && j < columnScaleFactors.length; j++) {
            deltaX[j] *= columnScaleFactors[j];
        }
    }

    /**
     * Enforce minimum concentration threshold to prevent numerical issues. If any component has moles less than
     * MIN_MOLES, it will be set to MIN_MOLES.
     *
     * @param system The thermodynamic system to check and modify
     */
    private void enforceMinimumConcentrations(SystemInterface system) {
        boolean modified = false;
        for (int i = 0; i < system.getNumberOfComponents(); i++) {
            String compName = system.getComponent(i).getComponentName();
            // Only enforce minimum if component is in the Gibbs database
            if (componentMap.get(compName.toLowerCase()) == null) {
                continue;
            }
            // Do not enforce a minimum for species that cannot form (a required element is absent from
            // the feed); they must stay at their feed amount (typically zero).
            if (feedExcludedComponents.contains(compName.toLowerCase())) {
                continue;
            }
            double currentMoles = system.getComponent(i).getNumberOfMolesInPhase();
            if (currentMoles < MIN_MOLES) {
                logger.info("Component {} has very low concentration ({}), setting to minimum: {}", compName, currentMoles, MIN_MOLES);
                system.addComponent(i, MIN_MOLES - currentMoles, 0);
                modified = true;
            }
        }
        if (modified) {
            // Reinitialize the system after modifying concentrations
            logger.info("System reinitialized after enforcing minimum concentrations");
        }
    }

    public List<Double> getInletMole() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getOutletMole() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getInletMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getOutletMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printDatabaseComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Find which elements are actually present in the system (have non-zero coefficients).
     *
     * @return List of indices of active elements
     */
    private List<Integer> findActiveElements() {
        List<Integer> activeElements = new ArrayList<>();
        // Check each element to see if any component has a non-zero coefficient
        for (int elementIndex = 0; elementIndex < elementNames.length; elementIndex++) {
            // Skip elements that are not available in the feed: their mass-balance constraint row is
            // degenerate (zero "determinator"), so the corresponding Lagrange multiplier and constraint
            // are dropped until the element is actually present.
            if (Math.abs(elementMoleBalanceIn[elementIndex]) <= ELEMENT_ZERO_THRESHOLD) {
                continue;
            }
            boolean elementPresent = false;
            for (String compName : processedComponents) {
                GibbsComponent comp = componentMap.get(compName.toLowerCase());
                if (comp == null) {
                    continue;
                }
                double[] elements = comp.getElements();
                if (Math.abs(elements[elementIndex]) > ELEMENT_ZERO_THRESHOLD) {
                    elementPresent = true;
                    break;
                }
            }
            if (elementPresent) {
                activeElements.add(elementIndex);
            }
        }
        return activeElements;
    }

    /**
     * Get the indices of active elements (elements that have non-zero coefficients in any component).
     *
     * @return List of active element indices
     */
    private List<Integer> getActiveElementIndices() {
        List<Integer> activeIndices = new ArrayList<>();
        for (int elementIndex = 0; elementIndex < elementNames.length; elementIndex++) {
            // Skip elements absent from the feed (degenerate constraint row / zero "determinator").
            if (Math.abs(elementMoleBalanceIn[elementIndex]) <= ELEMENT_ZERO_THRESHOLD) {
                continue;
            }
            boolean hasNonZero = false;
            for (String compName : processedComponents) {
                GibbsComponent comp = componentMap.get(compName.toLowerCase());
                if (comp == null) {
                    // System.err.println("WARNING: Component '" + compName
                    // + "' not found in gibbsReactDatabase. Skipping active element index check for
                    // this
                    // component.");
                    continue;
                }
                double[] elements = comp.getElements();
                if (Math.abs(elements[elementIndex]) > 1e-10) {
                    hasNonZero = true;
                    break;
                }
            }
            if (hasNonZero) {
                activeIndices.add(elementIndex);
            }
        }
        return activeIndices;
    }

    public boolean verifyJacobianInverse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] performNewtonRaphsonIteration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean performIterationUpdate(double[] deltaX, double alphaComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Update the thermodynamic system with the new outlet compositions.
     *
     * @return True if update was successful, false otherwise
     */
    private boolean updateSystemWithNewCompositions() {
        try {
            // SystemInterface system = getInletStream().getThermoSystem();
            // Update component moles in the system
            for (int i = 0; i < processedComponents.size(); i++) {
                String compName = processedComponents.get(i);
                // Only update if component is in the Gibbs database
                if (componentMap.get(compName.toLowerCase()) == null) {
                    // Not in database, skip update to keep moles unchanged
                    continue;
                }
                double newMoles = outlet_mole.get(i);
                // Find component index in system
                int compIndex = -1;
                for (int j = 0; j < system.getNumberOfComponents(); j++) {
                    if (compName.equals(system.getComponent(j).getComponentName())) {
                        compIndex = j;
                        break;
                    }
                }
                if (compIndex >= 0) {
                    // Set new moles
                    double currentMoles = system.getComponent(compIndex).getNumberOfMolesInPhase();
                    double molesToAdd = newMoles - currentMoles;
                    if ((molesToAdd < 0.0) && (Math.abs(Math.abs(molesToAdd) - currentMoles)) < 1e-6) {
                        // Prevent removing more moles than present
                        // leave a tiny amount to avoid zero
                        molesToAdd = -currentMoles + 1e-6;
                    }
                    if (Math.abs(molesToAdd) > 1e-15) {
                        system.addComponent(compIndex, molesToAdd, 0);
                    }
                }
                getOutletStream().setThermoSystem(system);
            }
            // Recalculate objective function values with new compositions and Lagrange multipliers
            calculateObjectiveFunctionValues(system);
            // Recalculate element mole balances
            calculateElementMoleBalance(system, elementMoleBalanceOut, false);
            for (int i = 0; i < elementNames.length; i++) {
                elementMoleBalanceDiff[i] = elementMoleBalanceOut[i] - elementMoleBalanceIn[i];
            }
            // Debug logging for element balance during iterations
            logger.debug("--- Element Balance During Iteration ---");
            for (int i = 0; i < elementNames.length; i++) {
                // Always show Z element, and others only if significant differences
                if (elementNames[i].equals("Z") || Math.abs(elementMoleBalanceDiff[i]) > 1e-10) {
                    logger.debug(String.format("%s: IN=%.6e, OUT=%.6e, DIFF=%.6e", elementNames[i], elementMoleBalanceIn[i], elementMoleBalanceOut[i], elementMoleBalanceDiff[i]));
                }
            }
            return true;
        } catch (Exception e) {
            logger.error("Error updating system with new compositions: " + e.getMessage());
            return false;
        }
    }

    public double[] getFugacityCoefficient(Object phaseNameOrIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConvergenceTolerance(double convergenceTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConvergenceTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDampingComposition(double dampingComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDampingComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Enable the mathematically consistent off-diagonal Jacobian formulation. This is now always enabled (the
     * RT-corrected formulation is the only implementation). This method is retained for backward compatibility but has no
     * effect.
     *
     * @param useConsistent ignored — consistent formulation is always active
     * @deprecated The consistent off-diagonal formulation is now always enabled. This setter is a no-op.
     */
    @Deprecated
    public void setUseConsistentOffDiagonal(boolean useConsistent) {
        // No-op: consistent formulation is now always enabled
    }

    /**
     * Check if the consistent off-diagonal Jacobian formulation is enabled. Always returns true.
     *
     * @return always true
     * @deprecated The consistent off-diagonal formulation is now always enabled.
     */
    @Deprecated
    public boolean isUseConsistentOffDiagonal() {
        return true;
    }

    public int getActualIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalConvergenceError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinIterations(int minIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMinIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseAdaptiveStepSize(boolean useAdaptive) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseAdaptiveStepSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseArmijoLineSearch(boolean useArmijo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseArmijoLineSearch() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setArmijoC1(double c1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setArmijoRho(double rho) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setArmijoMaxBacktracks(int maxBacktracks) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseRegularization(boolean useReg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseRegularization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRegularizationThreshold(double threshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRegularizationTau(double tau) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getConditionNumberHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getGibbsEnergyHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getStepSizeHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getElementBalanceErrorHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute the total Gibbs free energy including mixing terms for the current outlet composition.
     *
     * <p>
     * G_total = sum_i n_i * [Gf0_i(T) + RT*ln(phi_i) + RT*ln(y_i) + RT*ln(P/Pref)]
     * </p>
     *
     * <p>
     * This method evaluates the actual objective function for line search, distinct from
     * {@code calculateMixtureGibbsEnergy} which only uses standard Gibbs energies.
     * </p>
     *
     * @return total Gibbs free energy (kJ) including mixing and non-ideality contributions
     */
    private double evaluateTotalGibbsEnergy() {
        SystemInterface sys = getOutletStream().getThermoSystem();
        double T = sys.getTemperature();
        double RT = R_KJ * T;
        double totalMoles = 0.0;
        for (int i = 0; i < outlet_mole.size(); i++) {
            totalMoles += outlet_mole.get(i);
        }
        double[] phi = getFugacityCoefficient(0);
        double Gtotal = 0.0;
        for (int i = 0; i < processedComponents.size(); i++) {
            String compName = processedComponents.get(i);
            GibbsComponent comp = componentMap.get(compName.toLowerCase());
            if (comp == null) {
                continue;
            }
            double ni = outlet_mole.get(i);
            if (ni < 1e-30) {
                continue;
            }
            double yi = ni / totalMoles;
            double Gf0 = comp.calculateGibbsEnergy(T, i);
            int sysIdx = -1;
            for (int j = 0; j < sys.getNumberOfComponents(); j++) {
                if (compName.equals(sys.getComponent(j).getComponentName())) {
                    sysIdx = j;
                    break;
                }
            }
            double lnPhi = (sysIdx >= 0 && sysIdx < phi.length) ? Math.log(phi[sysIdx]) : 0.0;
            double lnP = Math.log(sys.getPressure("bara") / 1.0);
            Gtotal += ni * (Gf0 + RT * lnPhi + RT * Math.log(yi) + RT * lnP);
        }
        return Gtotal;
    }

    /**
     * Perform Armijo backtracking line search to find a step size that guarantees sufficient decrease in the total Gibbs
     * free energy.
     *
     * <p>
     * Starting from alpha = alpha_max, the step is contracted by factor rho until the Armijo condition is satisfied: G(n
     * + alpha*dn) &lt;= G(n) + c1*alpha*grad^T*dn.
     * </p>
     *
     * <p>
     * Reference: Nocedal &amp; Wright, Numerical Optimization (2006), Algorithm 3.1.
     * </p>
     *
     * @param deltaX the full Newton step vector (composition components only, not Lagrange portion)
     * @param alphaMax the maximum step size (from adaptive step or fixed damping)
     * @param currentG current total Gibbs energy
     * @return the accepted step size satisfying the Armijo condition
     */
    private double armijoLineSearch(double[] deltaX, double alphaMax, double currentG) {
        // Compute directional derivative: grad^T * dn (for composition variables only)
        int numComponents = variableComponents.size();
        double directionalDerivative = 0.0;
        Map<String, Double> fValues = getObjectiveFunctionValues();
        for (int i = 0; i < numComponents; i++) {
            String compName = variableComponents.get(i);
            Double fi = fValues.get(compName);
            if (fi != null) {
                directionalDerivative += fi * deltaX[i];
            }
        }
        // If directional derivative is non-negative, Newton direction is not a descent direction;
        // fall back to the max alpha (steepest descent would be needed, but we just use the step)
        if (directionalDerivative >= 0.0) {
            logger.debug("Armijo: directional derivative non-negative ({}), using alphaMax={}", directionalDerivative, alphaMax);
            return alphaMax;
        }
        // Save current state
        List<Double> savedMoles = new ArrayList<>(outlet_mole);
        double[] savedLambda = lambda.clone();
        double alpha = alphaMax;
        for (int k = 0; k < armijoMaxBacktracks; k++) {
            // Trial update: n_trial = n + alpha * dn (composition only)
            for (int i = 0; i < numComponents; i++) {
                String compName = variableComponents.get(i);
                int globalIdx = processedComponentIndexMap.getOrDefault(compName, -1);
                if (globalIdx >= 0 && globalIdx < outlet_mole.size()) {
                    double trialValue = savedMoles.get(globalIdx) + alpha * deltaX[i];
                    outlet_mole.set(globalIdx, Math.max(trialValue, 1e-15));
                }
            }
            // Update system and evaluate Gibbs energy at trial point
            updateSystemWithNewCompositions();
            system.init(3);
            double trialG = evaluateTotalGibbsEnergy();
            // Armijo condition: G(trial) <= G(current) + c1 * alpha * grad^T * dn
            double sufficientDecrease = currentG + armijoC1 * alpha * directionalDerivative;
            if (trialG <= sufficientDecrease) {
                logger.debug("Armijo accepted: alpha={}, G={} -> {}, backtracks={}", alpha, currentG, trialG, k);
                // Restore moles (the actual update will happen in performIterationUpdate)
                for (int i = 0; i < outlet_mole.size(); i++) {
                    outlet_mole.set(i, savedMoles.get(i));
                }
                System.arraycopy(savedLambda, 0, lambda, 0, lambda.length);
                updateSystemWithNewCompositions();
                return alpha;
            }
            // Contract step
            alpha *= armijoRho;
        }
        // Exhausted backtracks — restore and use minimum alpha
        logger.debug("Armijo: max backtracks reached, using alpha={}", alpha);
        for (int i = 0; i < outlet_mole.size(); i++) {
            outlet_mole.set(i, savedMoles.get(i));
        }
        System.arraycopy(savedLambda, 0, lambda, 0, lambda.length);
        updateSystemWithNewCompositions();
        return Math.max(alpha, 1e-6);
    }

    /**
     * Apply Tikhonov regularization to the Jacobian matrix if the condition number exceeds the threshold. Adds tau*I to
     * the Hessian (composition-composition) block of the Jacobian.
     *
     * <p>
     * This converts the saddle-point system into a positive-definite system when the Hessian is nearly singular, ensuring
     * the Newton direction remains well-defined.
     * </p>
     *
     * @return the condition number of the (possibly regularized) Jacobian
     */
    private double applyRegularization() {
        if (jacobianMatrix == null || jacobianMatrix.length == 0) {
            return Double.NaN;
        }
        SimpleMatrix jMat = new SimpleMatrix(jacobianMatrix);
        double condNum = jMat.conditionP2();
        if (useRegularization && condNum > regularizationThreshold) {
            int numComp = variableComponents.size();
            double tau = regularizationTau;
            // Scale tau to the magnitude of the diagonal
            double maxDiag = 0.0;
            for (int i = 0; i < numComp; i++) {
                maxDiag = Math.max(maxDiag, Math.abs(jacobianMatrix[i][i]));
            }
            if (maxDiag > 0.0) {
                tau = Math.max(tau, maxDiag * 1e-8);
            }
            logger.info("Applying Tikhonov regularization: condNum={}, tau={}", condNum, tau);
            for (int i = 0; i < numComp; i++) {
                jacobianMatrix[i][i] += tau;
            }
            // Recompute condition number after regularization
            jMat = new SimpleMatrix(jacobianMatrix);
            condNum = jMat.conditionP2();
            logger.info("After regularization: condNum={}", condNum);
        }
        return condNum;
    }

    /**
     * Calculate adaptive step size using NASA CEA-style step limiting (Gordon &amp; McBride, 1994). Limits the maximum
     * relative mole change so that no <em>major</em> component changes by more than a factor of {@code e^MAX_STEP_LIMIT}
     * (~5x) in a single step. Components with moles below a significance threshold are excluded from the limiting (they
     * are growing from near-zero and need large relative steps).
     *
     * @param deltaX The raw Newton step vector
     * @param requestedAlpha The starting step size (typically 1.0)
     * @return The step size bounded to prevent overshooting (clamped to [1e-4, requestedAlpha])
     */
    private double calculateAdaptiveAlpha(double[] deltaX, double requestedAlpha) {
        double alpha = requestedAlpha;
        int numComponents = variableComponents.size();
        // Find the total moles to define a significance threshold
        double totalMoles = 0.0;
        for (int i = 0; i < outlet_mole.size(); i++) {
            totalMoles += outlet_mole.get(i);
        }
        // Only limit based on components with > 0.1% of total moles
        double significanceThreshold = totalMoles * 1e-3;
        for (int i = 0; i < numComponents; i++) {
            String compName = variableComponents.get(i);
            int globalIdx = processedComponentIndexMap.getOrDefault(compName, -1);
            if (globalIdx < 0 || globalIdx >= outlet_mole.size()) {
                continue;
            }
            double currentMole = outlet_mole.get(globalIdx);
            // Skip near-zero components — they need large relative steps to grow
            if (currentMole < significanceThreshold) {
                continue;
            }
            double absDelta = Math.abs(deltaX[i]);
            if (absDelta < 1e-30) {
                continue;
            }
            // Limit: |alpha * deltaX[i]| / currentMole < MAX_STEP_LIMIT
            double maxAlphaForComp = MAX_STEP_LIMIT * currentMole / absDelta;
            alpha = Math.min(alpha, maxAlphaForComp);
        }
        // Also prevent any component from going negative
        for (int i = 0; i < numComponents; i++) {
            String compName = variableComponents.get(i);
            int globalIdx = processedComponentIndexMap.getOrDefault(compName, -1);
            if (globalIdx < 0 || globalIdx >= outlet_mole.size()) {
                continue;
            }
            double currentMole = outlet_mole.get(globalIdx);
            double delta = deltaX[i];
            // If step would make moles negative, limit alpha
            if (delta < 0 && currentMole > 1e-15) {
                double maxAlpha = 0.9 * currentMole / (-delta);
                alpha = Math.min(alpha, maxAlpha);
            }
        }
        // Floor to prevent vanishingly small steps
        return Math.max(alpha, 1e-4);
    }

    public boolean solveGibbsEquilibrium(double alphaComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // --- Formula alias mapping for user-friendly reaction input ---
    private static final Map<String, String> formulaToComponent = new HashMap<>();

    static {
        formulaToComponent.put("O2", "oxygen");
        formulaToComponent.put("H2SO4", "sulfuric acid");
        formulaToComponent.put("SO2", "SO2");
        formulaToComponent.put("H2O", "water");
        // Add more mappings as needed
    }

    public boolean solveGibbsEquilibrium() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
