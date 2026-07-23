package neqsim.process.equipment.pipeline.twophasepipe;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flowsystem.FlowSystemInterface;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.pipeline.PipeLineInterface;
import neqsim.process.equipment.pipeline.twophasepipe.DriftFluxModel.DriftFluxParameters;
import neqsim.process.equipment.pipeline.twophasepipe.LiquidAccumulationTracker.SlugCharacteristics;
import neqsim.process.equipment.pipeline.twophasepipe.PipeSection.FlowRegime;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Transient multiphase pipe model using drift-flux formulation.
 *
 * <p>
 * Implements a 1D transient multiphase flow simulator for gas-liquid flow in pipelines. The model is suitable for
 * analyzing terrain-induced slugging, liquid accumulation, and transient pressure behavior in production pipelines,
 * risers, and flowlines.
 *
 * <b>Three-Phase Flow Support:</b> When both oil and aqueous (water) phases are present, the model automatically
 * calculates volume-weighted average liquid properties (density, viscosity, enthalpy, sound speed) based on the
 * individual phase volumes from the thermodynamic flash. This maintains the drift-flux framework while properly
 * accounting for oil-water mixtures.
 *
 * <h2>Features</h2>
 * <ul>
 * <li>Drift-flux model for gas-liquid slip (Zuber-Findlay formulation)</li>
 * <li>Mechanistic flow regime detection (Taitel-Dukler, Barnea)</li>
 * <li>Three-phase gas-oil-water flow with volume-weighted liquid property averaging</li>
 * <li>Liquid accumulation tracking at terrain low points</li>
 * <li>Lagrangian slug tracking for terrain-induced slugging</li>
 * <li>Integration with NeqSim thermodynamics (SRK, PR, CPA equations of state)</li>
 * <li>AUSM+ numerical flux scheme with adaptive CFL-based time stepping</li>
 * </ul>
 *
 * <h2>Basic Usage</h2>
 *
 * <pre>{@code
 * // Create two-phase fluid
 * SystemInterface fluid = new SystemSrkEos(300, 50);
 * fluid.addComponent("methane", 0.8);
 * fluid.addComponent("n-pentane", 0.2);
 * fluid.setMixingRule("classic");
 * fluid.setMultiPhaseCheck(true);
 *
 * // Create inlet stream
 * Stream inlet = new Stream("inlet", fluid);
 * inlet.setFlowRate(5, "kg/sec");
 * inlet.run();
 *
 * // Create and configure transient pipe
 * TransientPipe pipe = new TransientPipe("Pipeline", inlet);
 * pipe.setLength(1000); // 1000 m total length
 * pipe.setDiameter(0.2); // 200 mm inner diameter
 * pipe.setNumberOfSections(50); // 50 computational cells
 * pipe.setMaxSimulationTime(60); // 60 seconds simulation
 *
 * // Run simulation
 * pipe.run();
 *
 * // Access results
 * double[] pressures = pipe.getPressureProfile();
 * double[] holdups = pipe.getLiquidHoldupProfile();
 * }</pre>
 *
 * <h2>Terrain Pipeline Example</h2>
 *
 * <pre>{@code
 * TransientPipe pipe = new TransientPipe("TerrainPipe", inlet);
 * pipe.setLength(2000);
 * pipe.setDiameter(0.3);
 * pipe.setNumberOfSections(40);
 *
 * // Define elevation profile with low point
 * double[] elevations = new double[40];
 * for (int i = 0; i < 40; i++) {
 *   double x = i * 50.0;
 *   if (x < 500)
 *     elevations[i] = 0;
 *   else if (x < 1000)
 *     elevations[i] = -20 * (x - 500) / 500;
 *   else if (x < 1500)
 *     elevations[i] = -20 + 20 * (x - 1000) / 500;
 *   else
 *     elevations[i] = 0;
 * }
 * pipe.setElevationProfile(elevations);
 *
 * pipe.run();
 *
 * // Check liquid accumulation
 * LiquidAccumulationTracker accumTracker = pipe.getAccumulationTracker();
 * for (AccumulationZone zone : accumTracker.getAccumulationZones()) {
 *   System.out.println("Accumulation at: " + zone.getPosition() + " m");
 * }
 * }</pre>
 *
 * <h2>Physical Model</h2>
 *
 * <p>
 * The drift-flux model relates gas velocity to mixture velocity:
 *
 * <pre>
 * v_G = C₀ · v_m + v_d
 * </pre>
 *
 * <p>
 * where C₀ is the distribution coefficient (typically 1.0-1.2) and v_d is the drift velocity. Flow regime-dependent
 * correlations from Bendiksen (1984) and Harmathy (1960) provide closure.
 *
 * <h2>Numerical Method</h2>
 *
 * <p>
 * The model solves conservation equations using an explicit finite volume scheme with AUSM+ flux splitting. Time
 * stepping is adaptive based on CFL condition for numerical stability.
 *
 * <h2>References</h2>
 * <ul>
 * <li>Taitel, Y. and Dukler, A.E. (1976) - AIChE Journal 22(1)</li>
 * <li>Barnea, D. (1987) - Int. J. Multiphase Flow 13(1)</li>
 * <li>Bendiksen, K.H. (1984) - Int. J. Multiphase Flow 10(4)</li>
 * <li>Zuber, N. and Findlay, J.A. (1965) - J. Heat Transfer 87(4)</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 * @see FlowRegimeDetector
 * @see DriftFluxModel
 * @see SlugTracker
 * @see LiquidAccumulationTracker
 */
public class TransientPipe extends TwoPortEquipment implements PipeLineInterface {

    private static final long serialVersionUID = 1L;

    private static final Logger logger = LogManager.getLogger(TransientPipe.class);

    private static final double GRAVITY = 9.81;

    // Geometry
    // Total pipe length (m)
    private double length;

    // Pipe diameter (m)
    private double diameter;

    // Wall roughness (m)
    private double roughness = 0.0001;

    // Number of discretization cells
    private int numberOfSections = 50;

    // m
    private double wallThickness = 0.01;

    // Pa (steel)
    private double pipeElasticity = 2.1e11;

    // Profile geometry
    // Elevation at each node (m)
    private double[] elevationProfile;

    // Inclination at each segment (rad)
    private double[] inclinationProfile;

    // Discretization
    private PipeSection[] sections;

    // Spatial step (m)
    private double dx;

    // Transient state
    // Current simulation time (s)
    private double simulationTime = 0;

    // Max simulation time (s)
    private double maxSimulationTime = 3600;

    // Time step (s)
    private double dt = 0.1;

    // CFL number for stability
    private double cflNumber = 0.5;

    // Minimum time step (s)
    private double minTimeStep = 1e-4;

    // Maximum time step (s)
    private double maxTimeStep = 10.0;

    // Sub-models
    private FlowRegimeDetector flowRegimeDetector;

    private DriftFluxModel driftFluxModel;

    private LiquidAccumulationTracker accumulationTracker;

    private SlugTracker slugTracker;

    // Boundary conditions
    private BoundaryCondition inletBCType = BoundaryCondition.CONSTANT_FLOW;

    private BoundaryCondition outletBCType = BoundaryCondition.CONSTANT_PRESSURE;

    // Pa
    private double inletPressureValue;

    // Pa
    private double outletPressureValue;

    // Track if user set outlet pressure
    private boolean outletPressureExplicitlySet = false;

    // kg/s
    private double inletMassFlow;

    // kg/s
    private double outletMassFlow;

    // Heat transfer
    private boolean includeHeatTransfer = false;

    // K
    private double ambientTemperature = 288.15;

    // W/(m²·K)
    private double overallHeatTransferCoeff = 10.0;

    // K/Pa (calculated from fluid thermodynamics)
    private double jouleThomsonCoeff = 3e-6;

    // Thermodynamic coupling
    private SystemInterface referenceFluid;

    private boolean updateThermodynamics = true;

    // Update every N time steps
    private int thermodynamicUpdateInterval = 10;

    private int currentStep = 0;

    // Results storage
    private double[] pressureProfile;

    private double[] temperatureProfile;

    private double[] liquidHoldupProfile;

    private double[] gasVelocityProfile;

    private double[] liquidVelocityProfile;

    // [time][position]
    private double[][] pressureHistory;

    // Store every N steps
    private int historyInterval = 10;

    private int historyIndex = 0;

    // Convergence tracking
    private double massResidual;

    private double energyResidual;

    private boolean isConverged = false;

    private int totalTimeSteps = 0;

    // Mechanical design fields
    private transient neqsim.process.mechanicaldesign.pipeline.PipeMechanicalDesignCalculator mechanicalDesignCalculator;

    private double designPressure = 0.0;

    private double designTemperature = 273.15 + 50.0;

    private String materialGrade = "X65";

    private String designCode = "ASME_B31_8";

    private int locationClass = 1;

    private double corrosionAllowance = 0.003;

    /**
     * Boundary condition types for inlet and outlet.
     *
     * <p>
     * Specifies how the boundary conditions are handled at the pipe inlet and outlet.
     *
     * <ul>
     * <li>{@link #CONSTANT_PRESSURE} - Fixed pressure (typical for outlet)</li>
     * <li>{@link #CONSTANT_FLOW} - Fixed mass flow rate (typical for inlet)</li>
     * <li>{@link #CONSTANT_VELOCITY} - Fixed velocity</li>
     * <li>{@link #CLOSED} - No flow (wall boundary)</li>
     * <li>{@link #TRANSIENT_PRESSURE} - Time-varying pressure</li>
     * <li>{@link #TRANSIENT_FLOW} - Time-varying flow rate</li>
     * </ul>
     *
     * <b>Example:</b>
     *
     * <pre>{@code
     * pipe.setInletBoundaryCondition(BoundaryCondition.CONSTANT_FLOW);
     * pipe.setOutletBoundaryCondition(BoundaryCondition.CONSTANT_PRESSURE);
     * pipe.setInletMassFlow(5.0); // kg/s
     * pipe.setOutletPressure(30.0); // bara
     * }</pre>
     */
    public enum BoundaryCondition {

        /**
         * Constant pressure boundary.
         */
        CONSTANT_PRESSURE,
        /**
         * Constant mass flow boundary.
         */
        CONSTANT_FLOW,
        /**
         * Constant velocity boundary.
         */
        CONSTANT_VELOCITY,
        /**
         * Closed boundary (no flow).
         */
        CLOSED,
        /**
         * Time-varying pressure.
         */
        TRANSIENT_PRESSURE,
        /**
         * Time-varying flow.
         */
        TRANSIENT_FLOW
    }

    /**
     * Default constructor. Creates a TransientPipe with default name "TransientPipe".
     */
    public TransientPipe() {
        super("TransientPipe");
        initializeSubModels();
    }

    /**
     * Constructor with name.
     *
     * @param name Pipe name used for identification in process systems
     */
    public TransientPipe(String name) {
        super(name);
        initializeSubModels();
    }

    /**
     * Constructor with name and inlet stream.
     *
     * <p>
     * This is the recommended constructor for typical usage. The inlet stream provides initial conditions (composition,
     * temperature, pressure, flow rate) for the simulation.
     *
     * @param name Pipe name used for identification in process systems
     * @param inletStream Inlet stream containing fluid properties and flow conditions
     */
    public TransientPipe(String name, StreamInterface inletStream) {
        super(name, inletStream);
        initializeSubModels();
    }

    /**
     * Initialize sub-models for flow regime detection, drift-flux, and slug tracking.
     */
    private void initializeSubModels() {
        flowRegimeDetector = new FlowRegimeDetector();
        driftFluxModel = new DriftFluxModel();
        accumulationTracker = new LiquidAccumulationTracker();
        slugTracker = new SlugTracker();
    }

    public void initializePipe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initialize pipe state from inlet stream.
     */
    private void initializeFromStream() {
        if (inStream == null || inStream.getFluid() == null) {
            throw new IllegalStateException("Inlet stream must be set before running");
        }
        SystemInterface fluid = inStream.getFluid();
        referenceFluid = fluid.clone();
        // Get inlet conditions
        // bar to Pa
        inletPressureValue = fluid.getPressure() * 1e5;
        // K
        double T_inlet = fluid.getTemperature();
        // Flash to get phase properties
        ThermodynamicOperations ops = new ThermodynamicOperations(fluid);
        ops.TPflash();
        double rho_L = 0, rho_G = 0, mu_L = 0, mu_G = 0, sigma = 0;
        double H_L = 0, H_G = 0, c_L = 0, c_G = 0;
        double U_SL = 0, U_SG = 0;
        // Gas mass fraction
        double gasBeta = 0;
        if (fluid.hasPhaseType("gas")) {
            rho_G = fluid.getPhase("gas").getDensity("kg/m3");
            mu_G = fluid.getPhase("gas").getViscosity("kg/msec");
            H_G = fluid.getPhase("gas").getEnthalpy("J/mol") / fluid.getPhase("gas").getMolarMass() * 1000;
            c_G = fluid.getPhase("gas").getSoundSpeed();
            gasBeta = fluid.getPhase("gas").getBeta();
            double gasFlowRate = inStream.getFlowRate("kg/sec") * gasBeta;
            U_SG = gasFlowRate / (rho_G * Math.PI * diameter * diameter / 4.0);
            // Calculate Joule-Thomson coefficient from gas phase thermodynamics
            try {
                jouleThomsonCoeff = fluid.getPhase("gas").getJouleThomsonCoefficient("K/Pa");
                if (Double.isNaN(jouleThomsonCoeff) || Double.isInfinite(jouleThomsonCoeff)) {
                    // Fallback to typical natural gas value
                    jouleThomsonCoeff = 3e-6;
                }
            } catch (Exception ex) {
                // Fallback
                jouleThomsonCoeff = 3e-6;
            }
        } else {
            // No gas phase - use default values to avoid division by zero
            // Default gas density (kg/m3)
            rho_G = 1.0;
            // Default gas viscosity (Pa.s)
            mu_G = 1e-5;
            // Default enthalpy
            H_G = 0;
            // Default sound speed (m/s)
            c_G = 340;
            U_SG = 0;
            gasBeta = 0;
        }
        if (fluid.hasPhaseType("oil") || fluid.hasPhaseType("aqueous")) {
            // Three-phase handling: use volume-weighted average of liquid properties
            if (fluid.hasPhaseType("oil") && fluid.hasPhaseType("aqueous")) {
                double V_oil = fluid.getPhase("oil").getVolume();
                double V_aq = fluid.getPhase("aqueous").getVolume();
                double V_total = V_oil + V_aq;
                double w_oil = V_oil / V_total;
                double w_aq = V_aq / V_total;
                rho_L = w_oil * fluid.getPhase("oil").getDensity("kg/m3") + w_aq * fluid.getPhase("aqueous").getDensity("kg/m3");
                mu_L = w_oil * fluid.getPhase("oil").getViscosity("kg/msec") + w_aq * fluid.getPhase("aqueous").getViscosity("kg/msec");
                H_L = w_oil * (fluid.getPhase("oil").getEnthalpy("J/mol") / fluid.getPhase("oil").getMolarMass() * 1000) + w_aq * (fluid.getPhase("aqueous").getEnthalpy("J/mol") / fluid.getPhase("aqueous").getMolarMass() * 1000);
                c_L = w_oil * fluid.getPhase("oil").getSoundSpeed() + w_aq * fluid.getPhase("aqueous").getSoundSpeed();
            } else {
                // Two-phase: use the single liquid phase
                String liqPhase = fluid.hasPhaseType("oil") ? "oil" : "aqueous";
                rho_L = fluid.getPhase(liqPhase).getDensity("kg/m3");
                mu_L = fluid.getPhase(liqPhase).getViscosity("kg/msec");
                H_L = fluid.getPhase(liqPhase).getEnthalpy("J/mol") / fluid.getPhase(liqPhase).getMolarMass() * 1000;
                c_L = fluid.getPhase(liqPhase).getSoundSpeed();
            }
            double liqFlowRate = inStream.getFlowRate("kg/sec") * (1.0 - gasBeta);
            U_SL = liqFlowRate / (rho_L * Math.PI * diameter * diameter / 4.0);
        } else {
            // No liquid phase - use default values to avoid division by zero
            // Default liquid density (kg/m3)
            rho_L = 800.0;
            // Default liquid viscosity (Pa.s)
            mu_L = 0.001;
            // Default enthalpy
            H_L = 0;
            // Default sound speed (m/s)
            c_L = 1500;
            U_SL = 0;
        }
        // Initialize interface properties before getting surface tension
        // Determine liquid type for appropriate default IFT
        boolean hasWater = fluid.hasPhaseType("aqueous");
        boolean hasOil = fluid.hasPhaseType("oil");
        // Default IFT values: gas-water ~72 mN/m, gas-oil ~20 mN/m
        double defaultSigma = hasWater && !hasOil ? 0.072 : 0.020;
        try {
            fluid.getInterphaseProperties().init(fluid);
            // mN/m to N/m
            sigma = fluid.getInterphaseProperties().getSurfaceTension(0, 1) * 1e-3;
        } catch (Exception e) {
            // Will be set to default below
            sigma = 0;
        }
        if (sigma <= 0) {
            sigma = defaultSigma;
            logger.warn("Interfacial tension calculation returned invalid value. Using default IFT: {} N/m ({})", sigma, hasWater && !hasOil ? "gas-water" : "gas-oil");
        }
        // Calculate outlet pressure from hydrostatic and friction
        double totalElevationChange = 0;
        if (sections.length > 0) {
            totalElevationChange = sections[numberOfSections - 1].getElevation() - sections[0].getElevation();
        }
        // Calculate actual mixture density based on phase fractions
        double alpha_L_init = U_SL / (U_SL + U_SG + 1e-10);
        double alpha_G_init = 1.0 - alpha_L_init;
        double rho_m = alpha_L_init * rho_L + alpha_G_init * rho_G;
        if (rho_m < 1) {
            // Fallback for pure gas
            rho_m = rho_G;
        }
        double hydrostaticDrop = rho_m * GRAVITY * totalElevationChange;
        // Estimate friction using proper mixture viscosity
        double mu_m = alpha_L_init * mu_L + alpha_G_init * mu_G;
        if (mu_m <= 0) {
            mu_m = mu_G > 0 ? mu_G : 1e-5;
        }
        double U_M = U_SL + U_SG;
        double Re = rho_m * U_M * diameter / mu_m;
        double f = (Re > 2300) ? 0.316 * Math.pow(Re, -0.25) : 64.0 / Math.max(Re, 1);
        double frictionDrop = f * rho_m * U_M * U_M * length / (2 * diameter);
        outletPressureValue = inletPressureValue - hydrostaticDrop - frictionDrop;
        // Minimum 1 bar
        outletPressureValue = Math.max(outletPressureValue, 1e5);
        // Initialize sections with linear pressure profile
        for (int i = 0; i < numberOfSections; i++) {
            double frac = (double) i / (numberOfSections - 1);
            double P = inletPressureValue * (1 - frac) + outletPressureValue * frac;
            // Isothermal initial condition
            double T = T_inlet;
            sections[i].setPressure(P);
            sections[i].setTemperature(T);
            // Ideal gas approx for init
            sections[i].setGasDensity(rho_G * P / inletPressureValue);
            sections[i].setLiquidDensity(rho_L);
            sections[i].setGasViscosity(mu_G);
            sections[i].setLiquidViscosity(mu_L);
            sections[i].setSurfaceTension(sigma);
            sections[i].setGasEnthalpy(H_G);
            sections[i].setLiquidEnthalpy(H_L);
            sections[i].setGasSoundSpeed(c_G);
            sections[i].setLiquidSoundSpeed(c_L);
            // Initialize with estimated holdup
            double alpha_L = U_SL / (U_SL + U_SG + 1e-10);
            sections[i].setLiquidHoldup(alpha_L);
            sections[i].setGasHoldup(1.0 - alpha_L);
            sections[i].setLiquidVelocity(U_SL / Math.max(alpha_L, 0.01));
            sections[i].setGasVelocity(U_SG / Math.max(1 - alpha_L, 0.01));
            sections[i].updateDerivedQuantities();
            // Detect initial flow regime
            FlowRegime regime = flowRegimeDetector.detectFlowRegime(sections[i]);
            sections[i].setFlowRegime(regime);
        }
        // Store initial mass flow - initially outlet equals inlet (steady state
        // assumption)
        inletMassFlow = inStream.getFlowRate("kg/sec");
        // Initialize outlet flow to inlet flow
        outletMassFlow = inletMassFlow;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Update inlet boundary conditions from the current inlet stream state.
     *
     * <p>
     * This method is called during {@link #runTransient(double, UUID)} to capture any changes in the inlet stream
     * conditions (flow rate, pressure, composition) that may have occurred since the last time step.
     */
    private void updateInletFromStream() {
        if (inStream == null || inStream.getFluid() == null) {
            return;
        }
        // Update inlet mass flow from stream
        inletMassFlow = inStream.getFlowRate("kg/sec");
        // Update inlet pressure if using pressure BC
        if (inletBCType == BoundaryCondition.CONSTANT_PRESSURE) {
            // bar to Pa
            inletPressureValue = inStream.getFluid().getPressure() * 1e5;
        }
        // Update reference fluid if composition might have changed
        SystemInterface fluid = inStream.getFluid();
        ThermodynamicOperations ops = new ThermodynamicOperations(fluid);
        ops.TPflash();
        // Update inlet section properties
        if (sections != null && sections.length > 0) {
            PipeSection inletSection = sections[0];
            if (fluid.hasPhaseType("gas")) {
                inletSection.setGasDensity(fluid.getPhase("gas").getDensity("kg/m3"));
                inletSection.setGasViscosity(fluid.getPhase("gas").getViscosity("kg/msec"));
            }
            if (fluid.hasPhaseType("oil") || fluid.hasPhaseType("aqueous")) {
                if (fluid.hasPhaseType("oil") && fluid.hasPhaseType("aqueous")) {
                    double V_oil = fluid.getPhase("oil").getVolume();
                    double V_aq = fluid.getPhase("aqueous").getVolume();
                    double V_total = V_oil + V_aq;
                    double w_oil = V_oil / V_total;
                    double w_aq = V_aq / V_total;
                    inletSection.setLiquidDensity(w_oil * fluid.getPhase("oil").getDensity("kg/m3") + w_aq * fluid.getPhase("aqueous").getDensity("kg/m3"));
                    inletSection.setLiquidViscosity(w_oil * fluid.getPhase("oil").getViscosity("kg/msec") + w_aq * fluid.getPhase("aqueous").getViscosity("kg/msec"));
                } else {
                    String liqPhase = fluid.hasPhaseType("oil") ? "oil" : "aqueous";
                    inletSection.setLiquidDensity(fluid.getPhase(liqPhase).getDensity("kg/m3"));
                    inletSection.setLiquidViscosity(fluid.getPhase(liqPhase).getViscosity("kg/msec"));
                }
            }
        }
    }

    /**
     * Updates the outlet boundary conditions from the current outlet stream state.
     *
     * <p>
     * This method is called during {@link #runTransient(double, UUID)} to capture any changes in the outlet stream
     * conditions when using CONSTANT_FLOW outlet boundary condition. This allows external controllers or other process
     * equipment to set the outlet flow rate on the outlet stream, which is then read back into the pipe model.
     */
    private void updateOutletFromStream() {
        if (outStream == null || outStream.getFluid() == null) {
            return;
        }
        // Update outlet mass flow from stream when using constant flow BC
        if (outletBCType == BoundaryCondition.CONSTANT_FLOW) {
            double streamFlow = outStream.getFlowRate("kg/sec");
            if (streamFlow > 0) {
                outletMassFlow = streamFlow;
            }
        }
        // Update outlet pressure if using pressure BC, but only if not explicitly set
        // by user
        if (outletBCType == BoundaryCondition.CONSTANT_PRESSURE && !outletPressureExplicitlySet) {
            // bar to Pa
            outletPressureValue = outStream.getFluid().getPressure() * 1e5;
        }
    }

    /**
     * Calculate adaptive time step based on CFL condition.
     *
     * <p>
     * Uses the full eigenvalue structure for hyperbolic systems. The characteristic wave speeds for multiphase flow are
     * approximately |u ± c| where u is the mixture velocity and c is the mixture sound speed. We take the maximum of all
     * four wave speeds: |u_G + c|, |u_G - c|, |u_L + c|, |u_L - c| to ensure stability for both forward and backward
     * propagating waves.
     * </p>
     *
     * @return time step (s)
     */
    private double calculateTimeStep() {
        double maxWaveSpeed = 0;
        int nanCount = 0;
        for (PipeSection section : sections) {
            // Wave speeds: sound speed and characteristic velocities
            double c_mix = section.getWallisSoundSpeed();
            double v_gas = section.getGasVelocity();
            double v_liq = section.getLiquidVelocity();
            double pressure = section.getPressure();
            // Handle NaN velocities and detect unstable state
            if (Double.isNaN(v_gas) || Double.isNaN(v_liq) || Double.isNaN(pressure) || Double.isNaN(c_mix)) {
                nanCount++;
                // Skip this section for wave speed calculation
                continue;
            }
            // Limit velocities to physically reasonable range
            v_gas = Math.max(-500, Math.min(500, v_gas));
            v_liq = Math.max(-100, Math.min(100, v_liq));
            // Ensure sound speed is reasonable (at least 10 m/s, at most 1000 m/s)
            c_mix = Math.max(10, Math.min(1000, c_mix));
            // Full eigenvalue structure: |u + c| and |u - c| for both phases
            // This captures both forward and backward propagating acoustic waves
            double maxLocalGas = Math.max(Math.abs(v_gas + c_mix), Math.abs(v_gas - c_mix));
            double maxLocalLiq = Math.max(Math.abs(v_liq + c_mix), Math.abs(v_liq - c_mix));
            double maxLocal = Math.max(maxLocalGas, maxLocalLiq);
            if (!Double.isNaN(maxLocal) && !Double.isInfinite(maxLocal)) {
                maxWaveSpeed = Math.max(maxWaveSpeed, maxLocal);
            }
        }
        // If too many sections have NaN, reduce time step significantly
        if (nanCount > numberOfSections / 4) {
            // Use minimum time step when unstable
            return minTimeStep;
        }
        // Fallback if all wave speeds are invalid
        if (maxWaveSpeed <= 0) {
            // Default sound speed
            maxWaveSpeed = 100;
        }
        double dt_cfl = cflNumber * dx / maxWaveSpeed;
        dt_cfl = Math.max(minTimeStep, Math.min(maxTimeStep, dt_cfl));
        return dt_cfl;
    }

    /**
     * Advance solution by one time step using finite volume method.
     *
     * @param dt time step (s)
     */
    private void advanceTimeStep(double dt) {
        // Apply boundary conditions to current state before cloning
        applyBoundaryConditions();
        // Store old state
        PipeSection[] oldSections = new PipeSection[numberOfSections];
        for (int i = 0; i < numberOfSections; i++) {
            oldSections[i] = sections[i].clone();
        }
        // Calculate fluxes at cell faces
        double[][] fluxes = calculateFluxes(oldSections);
        // Update conservative variables
        for (int i = 0; i < numberOfSections; i++) {
            double[] U_old = oldSections[i].getConservativeVariables();
            double[] U_new = new double[4];
            // Finite volume update: U_new = U_old - dt/dx * (F_right - F_left)
            // F_left comes from face i, F_right comes from face i+1
            // fluxes array has numberOfSections+1 entries (faces 0 to numberOfSections)
            for (int k = 0; k < 4; k++) {
                double F_left = fluxes[i][k];
                double F_right = fluxes[i + 1][k];
                U_new[k] = U_old[k] - dt / dx * (F_right - F_left);
                // Check for NaN and recover from numerical issues
                if (Double.isNaN(U_new[k]) || Double.isInfinite(U_new[k])) {
                    // Fall back to old value
                    U_new[k] = U_old[k];
                }
            }
            // Add source terms (gravity, friction)
            addSourceTerms(U_new, sections[i], dt);
            // Convert back to primitive variables, passing flux info for pressure update
            double momentumFluxLeft = fluxes[i][2];
            double momentumFluxRight = fluxes[i + 1][2];
            updatePrimitiveVariables(sections[i], oldSections[i], U_new, i, dt, momentumFluxLeft, momentumFluxRight);
        }
        // Apply boundary conditions again to enforce them on the new state
        applyBoundaryConditions();
        // Update pressure profile only for boundary-adjacent sections to maintain
        // consistency
        // Interior pressure comes from momentum equation to preserve conservation
        updateBoundaryPressures();
    }

    /**
     * Get the controlling mass flow rate for pressure profile calculation.
     *
     * <p>
     * Returns the appropriate mass flow rate based on boundary conditions:
     * <ul>
     * <li>CONSTANT_FLOW inlet: use inlet mass flow</li>
     * <li>CONSTANT_FLOW outlet: use outlet mass flow</li>
     * <li>Both CONSTANT_PRESSURE: use inlet mass flow as fallback</li>
     * </ul>
     *
     * @return Mass flow rate in kg/s
     */
    private double getMassFlowForPressureProfile() {
        if (inletBCType == BoundaryCondition.CONSTANT_FLOW && inletMassFlow > 0) {
            return inletMassFlow;
        } else if (outletBCType == BoundaryCondition.CONSTANT_FLOW && outletMassFlow > 0) {
            return outletMassFlow;
        } else if (inletMassFlow > 0) {
            return inletMassFlow;
        } else if (outletMassFlow > 0) {
            return outletMassFlow;
        }
        // Fallback: estimate from inlet section velocity
        if (sections != null && sections.length > 0) {
            PipeSection inlet = sections[0];
            return inlet.getMixtureDensity() * inlet.getMixtureVelocity() * inlet.getArea();
        }
        // Default fallback
        return 1.0;
    }

    /**
     * Update pressure at boundary sections only to maintain boundary condition consistency.
     *
     * <p>
     * Interior section pressures are computed from the momentum equation to preserve momentum conservation. Only
     * boundary-adjacent sections are updated to ensure proper pressure gradient at boundaries.
     * </p>
     */
    private void updateBoundaryPressures() {
        // For CONSTANT_PRESSURE boundaries, pressure is already set by
        // applyBoundaryConditions
        // For CONSTANT_FLOW boundaries, update pressure in boundary section based on
        // neighbor
        if (inletBCType == BoundaryCondition.CONSTANT_FLOW && numberOfSections > 1) {
            // Update inlet pressure from adjacent section with gradient correction
            PipeSection inlet = sections[0];
            PipeSection next = sections[1];
            double rho_m = inlet.getEffectiveMixtureDensity();
            double theta = inlet.getInclination();
            double dP_gravity = rho_m * GRAVITY * Math.sin(theta) * dx;
            // Simple backward difference
            inlet.setPressure(next.getPressure() + dP_gravity);
        }
        if (outletBCType == BoundaryCondition.CONSTANT_FLOW && numberOfSections > 1) {
            // Update outlet pressure from adjacent section
            PipeSection outlet = sections[numberOfSections - 1];
            PipeSection prev = sections[numberOfSections - 2];
            double rho_m = outlet.getEffectiveMixtureDensity();
            double theta = outlet.getInclination();
            double dP_gravity = rho_m * GRAVITY * Math.sin(theta) * dx;
            outlet.setPressure(prev.getPressure() - dP_gravity);
        }
    }

    /**
     * Update pressure profile based on friction and gravity pressure gradients.
     *
     * <p>
     * <b>Legacy method:</b> Marches from inlet to outlet (or outlet to inlet), computing pressure drop in each cell based
     * on the local friction and gravity gradients. This ensures the pressure profile is consistent with the flow. For
     * single-phase flow, uses the direct Darcy-Weisbach calculation.
     * </p>
     *
     * <p>
     * <b>Note:</b> This method is preserved for compatibility but is no longer called in transient mode to avoid
     * overriding momentum-conserving pressure from the conservative solver.
     * </p>
     */
    private void updatePressureProfile() {
        // Determine the controlling mass flow rate based on boundary conditions
        double massFlow = getMassFlowForPressureProfile();
        // For CONSTANT_FLOW inlet + CONSTANT_PRESSURE outlet: march from outlet to
        // inlet
        if (inletBCType == BoundaryCondition.CONSTANT_FLOW && outletBCType == BoundaryCondition.CONSTANT_PRESSURE) {
            double P = outletPressureValue;
            sections[numberOfSections - 1].setPressure(P);
            // Calculate pressure gradient based on flow conditions
            for (int i = numberOfSections - 2; i >= 0; i--) {
                PipeSection section = sections[i + 1];
                // Get flow properties - use effective properties that account for slug presence
                double rho_m = section.getEffectiveMixtureDensity();
                double mu_m = section.getGasHoldup() * section.getGasViscosity() + section.getEffectiveLiquidHoldup() * section.getLiquidViscosity();
                // Calculate mixture velocity from mass flow
                double A = section.getArea();
                double u_m = massFlow / (rho_m * A);
                // Gravity contribution
                double theta = section.getInclination();
                double dP_gravity = -rho_m * GRAVITY * Math.sin(theta) * dx;
                // Friction contribution (Darcy-Weisbach)
                double Re = rho_m * Math.abs(u_m) * diameter / Math.max(mu_m, 1e-10);
                double f;
                if (Re < 10) {
                    f = 6.4;
                } else if (Re < 2300) {
                    f = 64.0 / Re;
                } else {
                    // Haaland correlation
                    double relRough = roughness / diameter;
                    double term = Math.pow(relRough / 3.7, 1.11) + 6.9 / Re;
                    f = Math.pow(-1.8 * Math.log10(term), -2);
                    f = Math.max(f, 0.001);
                }
                double dP_friction = -f * rho_m * u_m * Math.abs(u_m) / (2.0 * diameter) * dx;
                // Total pressure change for this cell
                double dP = dP_gravity + dP_friction;
                // Pressure increases going upstream (subtracting negative gradient)
                P -= dP;
                sections[i].setPressure(P);
            }
        } else if (inletBCType == BoundaryCondition.CONSTANT_PRESSURE && outletBCType == BoundaryCondition.CONSTANT_FLOW) {
            // CONSTANT_PRESSURE inlet + CONSTANT_FLOW outlet: march from inlet to outlet
            double P = inletPressureValue;
            sections[0].setPressure(P);
            for (int i = 1; i < numberOfSections; i++) {
                PipeSection section = sections[i - 1];
                // Use effective properties that account for slug presence
                double rho_m = section.getEffectiveMixtureDensity();
                double mu_m = section.getGasHoldup() * section.getGasViscosity() + section.getEffectiveLiquidHoldup() * section.getLiquidViscosity();
                double A = section.getArea();
                double u_m = massFlow / (rho_m * A);
                double theta = section.getInclination();
                double dP_gravity = -rho_m * GRAVITY * Math.sin(theta) * dx;
                double Re = rho_m * Math.abs(u_m) * diameter / Math.max(mu_m, 1e-10);
                double f;
                if (Re < 10) {
                    f = 6.4;
                } else if (Re < 2300) {
                    f = 64.0 / Re;
                } else {
                    double relRough = roughness / diameter;
                    double term = Math.pow(relRough / 3.7, 1.11) + 6.9 / Re;
                    f = Math.pow(-1.8 * Math.log10(term), -2);
                    f = Math.max(f, 0.001);
                }
                double dP_friction = -f * rho_m * u_m * Math.abs(u_m) / (2.0 * diameter) * dx;
                double dP = dP_gravity + dP_friction;
                // dP is negative, so pressure decreases
                P += dP;
                P = Math.max(P, 1e5);
                sections[i].setPressure(P);
            }
        } else if (inletBCType == BoundaryCondition.CONSTANT_PRESSURE) {
            // March from inlet to outlet (default for CONSTANT_PRESSURE inlet)
            double P = inletPressureValue;
            sections[0].setPressure(P);
            for (int i = 1; i < numberOfSections; i++) {
                PipeSection section = sections[i - 1];
                // Use effective properties that account for slug presence
                double rho_m = section.getEffectiveMixtureDensity();
                double mu_m = section.getGasHoldup() * section.getGasViscosity() + section.getEffectiveLiquidHoldup() * section.getLiquidViscosity();
                double A = section.getArea();
                double u_m = massFlow / (rho_m * A);
                double theta = section.getInclination();
                double dP_gravity = -rho_m * GRAVITY * Math.sin(theta) * dx;
                double Re = rho_m * Math.abs(u_m) * diameter / Math.max(mu_m, 1e-10);
                double f;
                if (Re < 10) {
                    f = 6.4;
                } else if (Re < 2300) {
                    f = 64.0 / Re;
                } else {
                    double relRough = roughness / diameter;
                    double term = Math.pow(relRough / 3.7, 1.11) + 6.9 / Re;
                    f = Math.pow(-1.8 * Math.log10(term), -2);
                    f = Math.max(f, 0.001);
                }
                double dP_friction = -f * rho_m * u_m * Math.abs(u_m) / (2.0 * diameter) * dx;
                double dP = dP_gravity + dP_friction;
                // dP is negative, so pressure decreases
                P += dP;
                P = Math.max(P, 1e5);
                sections[i].setPressure(P);
            }
        }
    }

    /**
     * Calculate fluxes at cell interfaces using AUSM+ scheme.
     *
     * <p>
     * For interior interfaces, the AUSM+ upwind scheme is used. For boundary interfaces, the fluxes are set according to
     * the boundary conditions to ensure mass and momentum conservation:
     * <ul>
     * <li>CONSTANT_FLOW: Flux is set to the specified mass flow rate</li>
     * <li>CONSTANT_PRESSURE: Flux is computed from the AUSM scheme</li>
     * <li>CLOSED: Zero flux</li>
     * </ul>
     *
     * @param oldSections array of pipe sections from the previous time step
     * @return 2D array of fluxes [section][conserved variable index]
     */
    private double[][] calculateFluxes(PipeSection[] oldSections) {
        double[][] fluxes = new double[numberOfSections + 1][4];
        // Inlet flux (i = 0)
        if (inletBCType == BoundaryCondition.CONSTANT_FLOW) {
            // Set inlet flux directly from specified mass flow for mass conservation
            // Use source stream properties to ensure correct energy influx
            SystemInterface fluid = inStream.getFluid();
            double rho_mix_in = fluid.getDensity("kg/m3");
            if (rho_mix_in < 1e-5)
                // Fallback
                rho_mix_in = oldSections[0].getMixtureDensity();
            double A = oldSections[0].getArea();
            double u_inlet = inletMassFlow / (rho_mix_in * A);
            // Use pipe pressure for momentum balance
            double p_inlet = oldSections[0].getPressure();
            double rho_G_in = 0;
            double rho_L_in = 0;
            double h_G_in = 0;
            double h_L_in = 0;
            double alpha_G_in = 0;
            double alpha_L_in = 0;
            if (fluid.hasPhaseType("gas")) {
                rho_G_in = fluid.getPhase("gas").getDensity("kg/m3");
                h_G_in = fluid.getPhase("gas").getEnthalpy("J/mol") / fluid.getPhase("gas").getMolarMass() * 1000;
                alpha_G_in = fluid.getPhase("gas").getVolume() / fluid.getVolume();
            }
            if (fluid.hasPhaseType("oil")) {
                rho_L_in = fluid.getPhase("oil").getDensity("kg/m3");
                h_L_in = fluid.getPhase("oil").getEnthalpy("J/mol") / fluid.getPhase("oil").getMolarMass() * 1000;
                alpha_L_in += fluid.getPhase("oil").getVolume() / fluid.getVolume();
            }
            if (fluid.hasPhaseType("aqueous")) {
                // Simplified: treat aqueous as liquid or mix with oil
                double rho_aq = fluid.getPhase("aqueous").getDensity("kg/m3");
                double h_aq = fluid.getPhase("aqueous").getEnthalpy("J/mol") / fluid.getPhase("aqueous").getMolarMass() * 1000;
                double alpha_aq = fluid.getPhase("aqueous").getVolume() / fluid.getVolume();
                // Weighted average for liquid properties if both exist
                if (alpha_L_in > 0) {
                    double total_L = alpha_L_in + alpha_aq;
                    rho_L_in = (rho_L_in * alpha_L_in + rho_aq * alpha_aq) / total_L;
                    h_L_in = (h_L_in * alpha_L_in + h_aq * alpha_aq) / total_L;
                    alpha_L_in = total_L;
                } else {
                    rho_L_in = rho_aq;
                    h_L_in = h_aq;
                    alpha_L_in = alpha_aq;
                }
            }
            // Mass fluxes proportional to phase holdups
            // Gas mass flux
            fluxes[0][0] = rho_G_in * alpha_G_in * u_inlet;
            // Liquid mass flux
            fluxes[0][1] = rho_L_in * alpha_L_in * u_inlet;
            // Momentum
            fluxes[0][2] = (rho_G_in * alpha_G_in + rho_L_in * alpha_L_in) * u_inlet * u_inlet + p_inlet;
            // Energy flux: (enthalpy + kinetic energy) * mass_flux + pressure_work
            double h_total_in = (rho_G_in * alpha_G_in * (h_G_in + 0.5 * u_inlet * u_inlet) + rho_L_in * alpha_L_in * (h_L_in + 0.5 * u_inlet * u_inlet));
            fluxes[0][3] = h_total_in * u_inlet + p_inlet * u_inlet;
        } else if (inletBCType == BoundaryCondition.CLOSED) {
            // Zero flux for closed boundary
            fluxes[0][0] = 0;
            fluxes[0][1] = 0;
            // Only pressure term
            fluxes[0][2] = oldSections[0].getPressure();
            fluxes[0][3] = 0;
        } else {
            // Use AUSM flux for constant pressure inlet
            fluxes[0] = calculateAUSMFlux(oldSections[0], oldSections[0]);
        }
        // Interior fluxes (i = 1 to numberOfSections - 1)
        for (int i = 1; i < numberOfSections; i++) {
            PipeSection left = oldSections[i - 1];
            PipeSection right = oldSections[i];
            fluxes[i] = calculateAUSMFlux(left, right);
        }
        // Outlet flux (i = numberOfSections)
        if (outletBCType == BoundaryCondition.CONSTANT_PRESSURE) {
            // Use AUSM flux - the pressure BC is already applied to the outlet section
            PipeSection outletSection = oldSections[numberOfSections - 1];
            fluxes[numberOfSections] = calculateAUSMFlux(outletSection, outletSection);
        } else if (outletBCType == BoundaryCondition.CLOSED) {
            // Zero flux for closed boundary
            fluxes[numberOfSections][0] = 0;
            fluxes[numberOfSections][1] = 0;
            fluxes[numberOfSections][2] = oldSections[numberOfSections - 1].getPressure();
            fluxes[numberOfSections][3] = 0;
        } else {
            // Constant flow outlet - set flux directly
            PipeSection outletSection = oldSections[numberOfSections - 1];
            double rho_G = outletSection.getGasDensity();
            double rho_L = outletSection.getLiquidDensity();
            double alpha_G = outletSection.getGasHoldup();
            double alpha_L = outletSection.getLiquidHoldup();
            double u_outlet = outletMassFlow / (outletSection.getMixtureDensity() * outletSection.getArea());
            double p_outlet = outletSection.getPressure();
            fluxes[numberOfSections][0] = rho_G * alpha_G * u_outlet;
            fluxes[numberOfSections][1] = rho_L * alpha_L * u_outlet;
            fluxes[numberOfSections][2] = (rho_G * alpha_G + rho_L * alpha_L) * u_outlet * u_outlet + p_outlet;
            // Energy flux with kinetic energy
            double h_G = outletSection.getGasEnthalpy();
            double h_L = outletSection.getLiquidEnthalpy();
            double h_total_out = (rho_G * alpha_G * (h_G + 0.5 * u_outlet * u_outlet) + rho_L * alpha_L * (h_L + 0.5 * u_outlet * u_outlet));
            fluxes[numberOfSections][3] = h_total_out * u_outlet + p_outlet * u_outlet;
        }
        return fluxes;
    }

    /**
     * Calculate AUSM+ numerical flux at interface.
     *
     * @param left left pipe section
     * @param right right pipe section
     * @return flux array [mass_L, mass_G, momentum_L, momentum_G]
     */
    private double[] calculateAUSMFlux(PipeSection left, PipeSection right) {
        double[] flux = new double[4];
        // Left state
        double rho_L_left = left.getLiquidDensity() * left.getLiquidHoldup();
        double rho_G_left = left.getGasDensity() * left.getGasHoldup();
        double u_L_left = left.getLiquidVelocity();
        double u_G_left = left.getGasVelocity();
        double u_mix_left = left.getMixtureVelocity();
        double p_left = left.getPressure();
        double c_left = left.getWallisSoundSpeed();
        // Right state
        double rho_L_right = right.getLiquidDensity() * right.getLiquidHoldup();
        double rho_G_right = right.getGasDensity() * right.getGasHoldup();
        double u_L_right = right.getLiquidVelocity();
        double u_G_right = right.getGasVelocity();
        double u_mix_right = right.getMixtureVelocity();
        double p_right = right.getPressure();
        double c_right = right.getWallisSoundSpeed();
        // Interface sound speed
        double c_face = 0.5 * (c_left + c_right);
        // 1. Mixture Mach numbers for Pressure Splitting
        double M_mix_left = u_mix_left / c_face;
        double M_mix_right = u_mix_right / c_face;
        // Pressure splitting
        double p_plus = splitPressurePlus(M_mix_left, p_left);
        double p_minus = splitPressureMinus(M_mix_right, p_right);
        double p_face = p_plus + p_minus;
        // 2. Gas Phase Fluxes
        double M_G_left = u_G_left / c_face;
        double M_G_right = u_G_right / c_face;
        double M_plus_G = splitMachPlus(M_G_left);
        double M_minus_G = splitMachMinus(M_G_right);
        double M_face_G = M_plus_G + M_minus_G;
        double mdot_G = (M_face_G > 0) ? M_face_G * c_face * rho_G_left : M_face_G * c_face * rho_G_right;
        // 3. Liquid Phase Fluxes
        double M_L_left = u_L_left / c_face;
        double M_L_right = u_L_right / c_face;
        double M_plus_L = splitMachPlus(M_L_left);
        double M_minus_L = splitMachMinus(M_L_right);
        double M_face_L = M_plus_L + M_minus_L;
        double mdot_L = (M_face_L > 0) ? M_face_L * c_face * rho_L_left : M_face_L * c_face * rho_L_right;
        // 4. Assemble Fluxes
        // Gas mass flux
        flux[0] = mdot_G;
        // Liquid mass flux
        flux[1] = mdot_L;
        // Momentum flux: sum of phase momentum fluxes + pressure
        double mom_G = mdot_G * ((M_face_G > 0) ? u_G_left : u_G_right);
        double mom_L = mdot_L * ((M_face_L > 0) ? u_L_left : u_L_right);
        flux[2] = mom_G + mom_L + p_face;
        // Energy flux: enthalpy + kinetic energy + pressure work
        double h_G_left = left.getGasEnthalpy();
        double h_G_right = right.getGasEnthalpy();
        double h_L_left = left.getLiquidEnthalpy();
        double h_L_right = right.getLiquidEnthalpy();
        // Total specific enthalpy including kinetic energy: h_total = h + 0.5*u^2
        double h_total_G_left = h_G_left + 0.5 * u_G_left * u_G_left;
        double h_total_G_right = h_G_right + 0.5 * u_G_right * u_G_right;
        double h_total_L_left = h_L_left + 0.5 * u_L_left * u_L_left;
        double h_total_L_right = h_L_right + 0.5 * u_L_right * u_L_right;
        double energy_G = mdot_G * ((M_face_G > 0) ? h_total_G_left : h_total_G_right);
        double energy_L = mdot_L * ((M_face_L > 0) ? h_total_L_left : h_total_L_right);
        // Add pressure work term: p * u
        double pressure_work = p_face * ((M_face_G + M_face_L > 0) ? u_mix_left : u_mix_right);
        flux[3] = energy_G + energy_L + pressure_work;
        return flux;
    }

    // Helper methods for AUSM+ splitting
    // Standard AUSM+ (Liou 1996): M± = ±(1/4)(M±1)² ± β(M²-1)² where β=1/8
    private double splitMachPlus(double M) {
        if (Math.abs(M) <= 1) {
            // M+ = (1/4)(M+1)² + β(M²-1)²
            double base = 0.25 * (M + 1) * (M + 1);
            // Note: the β term should vanish at M=±1, which (M²-1)² does
            return base;
        } else {
            return 0.5 * (M + Math.abs(M));
        }
    }

    private double splitMachMinus(double M) {
        if (Math.abs(M) <= 1) {
            // M- = -(1/4)(M-1)²
            double base = -0.25 * (M - 1) * (M - 1);
            return base;
        } else {
            return 0.5 * (M - Math.abs(M));
        }
    }

    private double splitPressurePlus(double M, double p) {
        if (Math.abs(M) <= 1) {
            return p * 0.25 * (M + 1) * (M + 1) * (2 - M);
        } else {
            return p * 0.5 * (1 + Math.signum(M));
        }
    }

    private double splitPressureMinus(double M, double p) {
        if (Math.abs(M) <= 1) {
            return p * 0.25 * (M - 1) * (M - 1) * (2 + M);
        } else {
            return p * 0.5 * (1 - Math.signum(M));
        }
    }

    /**
     * Add source terms (gravity and friction) to the momentum equation.
     *
     * <p>
     * The momentum equation in conservative form is:
     *
     * <pre>
     * ∂(ρu)/∂t + ∂(ρu² + p)/∂x = -ρg sin(θ) - τ_w/A
     * </pre>
     *
     * <p>
     * Where the source terms are:
     *
     * <ul>
     * <li>Gravity: S_g = -ρ_m · g · sin(θ) [kg/(m²·s²)]</li>
     * <li>Friction: S_f = -dP/dx_friction [kg/(m²·s²)]</li>
     * </ul>
     *
     * <p>
     * These are integrated as: U[2]_new = U[2]_old + S × dt
     *
     * @param U conserved variable array to be modified in-place
     * @param section pipe section for which to calculate source terms
     * @param dt time step size in seconds
     */
    private void addSourceTerms(double[] U, PipeSection section, double dt) {
        double rho_m = section.getMixtureDensity();
        double theta = section.getInclination();
        // Sanity check for density
        if (Double.isNaN(rho_m) || rho_m <= 0) {
            // Default fallback (gas-dominated mixture)
            rho_m = 100.0;
        }
        // Gravity source term for momentum equation: S_g = -ρ_m · g · sin(θ)
        // Units: kg/m³ × m/s² = kg/(m²·s²) = N/m³
        // Multiply by dt to get change in momentum: kg/(m²·s²) × s = kg/(m²·s)
        double S_gravity = -rho_m * GRAVITY * Math.sin(theta);
        if (!Double.isNaN(S_gravity)) {
            U[2] += S_gravity * dt;
        }
        // Friction source term: use only friction component (not gravity which is
        // already added above)
        // Use effective properties for friction if in slug to be consistent with
        // pressure profile
        PipeSection frictionSection = section;
        if (section.isInSlugBody()) {
            frictionSection = section.clone();
            frictionSection.setLiquidHoldup(section.getEffectiveLiquidHoldup());
            frictionSection.setGasHoldup(1.0 - frictionSection.getLiquidHoldup());
            frictionSection.updateDerivedQuantities();
        }
        DriftFluxParameters params = driftFluxModel.calculateDriftFlux(frictionSection);
        // Get friction gradient only (calculatePressureGradient returns total, so
        // subtract gravity)
        double dP_total = driftFluxModel.calculatePressureGradient(frictionSection, params);
        double dP_grav = frictionSection.getGravityPressureGradient();
        double dP_friction = dP_total - dP_grav;
        // Limit friction contribution to prevent runaway
        // Pa/m max friction gradient
        double maxFriction = 1000.0;
        if (Double.isNaN(dP_friction)) {
            dP_friction = 0;
        } else {
            dP_friction = Math.max(-maxFriction, Math.min(maxFriction, dP_friction));
        }
        // Friction decelerates the flow - add the negative pressure gradient
        U[2] += dP_friction * dt;
    }

    /**
     * Update primitive variables from conservative variables.
     *
     * <p>
     * This method converts from conservative variables (densities, momentum, energy) back to primitive variables
     * (holdups, velocities, temperature, pressure). Interior cell pressures are computed from the momentum equation
     * residual to properly capture acoustic wave propagation.
     * </p>
     *
     * @param section Current section to update
     * @param oldSection Previous time step section state
     * @param U Conservative variables [ρ_G·α_G, ρ_L·α_L, ρ_m·u, ρ_m·E]
     * @param sectionIndex Index of this section (0 to numberOfSections-1)
     * @param dt Time step (s)
     * @param momentumFluxLeft Momentum flux at left face (Pa)
     * @param momentumFluxRight Momentum flux at right face (Pa)
     */
    private void updatePrimitiveVariables(PipeSection section, PipeSection oldSection, double[] U, int sectionIndex, double dt, double momentumFluxLeft, double momentumFluxRight) {
        // U = [rho_G * alpha_G, rho_L * alpha_L, rho_m * u, rho_m * E]
        double massConc_G = Math.max(U[0], 1e-10);
        double massConc_L = Math.max(U[1], 1e-10);
        double momentum = U[2];
        double totalEnergy = U[3];
        // Get current densities (will be updated by thermo)
        double rho_G = section.getGasDensity();
        double rho_L = section.getLiquidDensity();
        // Sanity check for densities - use fallback if invalid
        if (Double.isNaN(rho_G) || rho_G <= 0) {
            rho_G = oldSection.getGasDensity();
        }
        if (Double.isNaN(rho_L) || rho_L <= 0) {
            rho_L = oldSection.getLiquidDensity();
        }
        // Calculate holdups
        double alpha_G = massConc_G / rho_G;
        double alpha_L = massConc_L / rho_L;
        // Normalize and enforce strict bounds [0.001, 0.999] to prevent single-phase
        // collapse
        double total = alpha_G + alpha_L;
        if (total > 0 && !Double.isNaN(total)) {
            alpha_G /= total;
            alpha_L /= total;
        } else {
            // Fallback to old values if calculation failed
            alpha_G = oldSection.getGasHoldup();
            alpha_L = oldSection.getLiquidHoldup();
        }
        // Enforce holdup bounds with relaxation toward old values for stability
        final double minHoldup = 0.0001;
        final double maxHoldup = 0.9999;
        alpha_G = Math.max(minHoldup, Math.min(maxHoldup, alpha_G));
        alpha_L = Math.max(minHoldup, Math.min(maxHoldup, alpha_L));
        // Re-normalize after bounds enforcement
        total = alpha_G + alpha_L;
        alpha_G /= total;
        alpha_L /= total;
        section.setGasHoldup(alpha_G);
        section.setLiquidHoldup(alpha_L);
        // Mixture velocity from momentum
        double rho_m = massConc_G + massConc_L;
        double u_m = momentum / Math.max(rho_m, 1e-10);
        // Limit mixture velocity to physically reasonable range
        // m/s - supersonic would be unrealistic
        final double maxVelocity = 200.0;
        if (Double.isNaN(u_m) || Math.abs(u_m) > maxVelocity) {
            // Fallback to old velocity
            u_m = oldSection.getMixtureVelocity();
        }
        u_m = Math.max(-maxVelocity, Math.min(maxVelocity, u_m));
        // For single-phase flow, assign all velocity to the present phase
        // For two-phase, use drift-flux to split velocities
        if (alpha_L < 0.001) {
            // Single-phase gas
            section.setGasVelocity(u_m);
            section.setLiquidVelocity(0);
        } else if (alpha_G < 0.001) {
            // Single-phase liquid
            section.setGasVelocity(0);
            section.setLiquidVelocity(u_m);
        } else {
            // Two-phase: temporarily set velocities for drift-flux calculation
            // Superficial velocities: U_SG ≈ alpha_G * u_m, U_SL ≈ alpha_L * u_m (as
            // initial estimate)
            section.setGasVelocity(u_m);
            section.setLiquidVelocity(u_m);
            section.updateDerivedQuantities();
            // Get drift flux parameters (C0 and drift velocity)
            DriftFluxParameters params = driftFluxModel.calculateDriftFlux(section);
            // Solve for velocities satisfying both momentum conservation and drift flux
            // relation
            // 1. Momentum: rho_G*alpha_G*v_G + rho_L*alpha_L*v_L = rho_m*u_m
            // 2. Drift flux: v_G = C0*(alpha_G*v_G + alpha_L*v_L) + v_d
            double C0 = params.C0;
            double v_d = params.driftVelocity;
            // Sanity check on drift-flux parameters
            if (Double.isNaN(C0) || C0 < 0.9 || C0 > 1.5) {
                // Default to no-slip
                C0 = 1.0;
            }
            if (Double.isNaN(v_d) || Math.abs(v_d) > 10.0) {
                // Default to no drift
                v_d = 0.0;
            }
            // Derived solution for v_G
            // v_G = (v_d + C0 * rho_m * u_m / rho_L) / (1 - C0 * alpha_G + C0 * rho_G *
            // alpha_G / rho_L)
            double numerator = v_d + C0 * rho_m * u_m / rho_L;
            double denominator = 1.0 - C0 * alpha_G + C0 * rho_G * alpha_G / rho_L;
            double v_G;
            if (Math.abs(denominator) > 1e-10) {
                v_G = numerator / denominator;
            } else {
                // Fallback
                v_G = u_m;
            }
            // Calculate v_L from momentum equation
            // v_L = (rho_m * u_m - rho_G * alpha_G * v_G) / (rho_L * alpha_L)
            double v_L;
            if (alpha_L > 1e-10) {
                v_L = (rho_m * u_m - rho_G * alpha_G * v_G) / (rho_L * alpha_L);
            } else {
                v_L = u_m;
            }
            // Limit phase velocities to physically reasonable range
            // m/s
            final double maxPhaseVelocity = 300.0;
            if (Double.isNaN(v_G) || Math.abs(v_G) > maxPhaseVelocity) {
                v_G = u_m;
            }
            if (Double.isNaN(v_L) || Math.abs(v_L) > maxPhaseVelocity) {
                v_L = u_m;
            }
            section.setGasVelocity(v_G);
            section.setLiquidVelocity(v_L);
        }
        // Temperature update using energy equation
        if (includeHeatTransfer) {
            DriftFluxParameters energyParams = driftFluxModel.calculateDriftFlux(section);
            // JT coefficient is calculated from gas phase thermodynamics
            DriftFluxModel.EnergyEquationResult energyResult = driftFluxModel.calculateEnergyEquation(section, energyParams, dt, dx, ambientTemperature, overallHeatTransferCoeff, jouleThomsonCoeff);
            section.setTemperature(energyResult.newTemperature);
        } else {
            // Keep isothermal when heat transfer is disabled
            section.setTemperature(oldSection.getTemperature());
        }
        // Pressure update: compute from momentum equation for interior cells
        // Boundary cells will be overridden by updateBoundaryPressures()
        //
        // The momentum flux contains pressure: F_mom = ρu² + p
        // For AUSM+, we can extract pressure contribution from the flux difference.
        // The pressure at cell center satisfies the momentum balance:
        // ∂(ρu)/∂t + ∂(ρu² + p)/∂x = S (gravity + friction)
        //
        // After the finite volume update, the momentum residual gives:
        // p_new ≈ p_old - c² × (ρ_new - ρ_old)
        // This is the acoustic relation for weakly compressible flow.
        //
        // For interior cells (not boundaries), use acoustic relation:
        boolean isBoundaryCell = (sectionIndex == 0 || sectionIndex == numberOfSections - 1);
        if (!isBoundaryCell) {
            double rho_m_old = oldSection.getMixtureDensity();
            double rho_m_new = massConc_G + massConc_L;
            double c_mix = section.getWallisSoundSpeed();
            // Sanity check for sound speed - use reasonable bounds
            if (Double.isNaN(c_mix) || c_mix < 10 || c_mix > 1000) {
                // Default to typical mixture sound speed
                c_mix = 200.0;
            }
            // Acoustic pressure-density relation: dp = c² × dρ
            double dRho = rho_m_new - rho_m_old;
            // Limit density change to avoid spurious pressure oscillations
            // Max 5% density change per step
            double maxDensityChange = 0.05 * rho_m_old;
            dRho = Math.max(-maxDensityChange, Math.min(maxDensityChange, dRho));
            double dP_acoustic = c_mix * c_mix * dRho;
            // Limit pressure change per time step for stability (relaxation)
            double oldPressure = oldSection.getPressure();
            if (Double.isNaN(oldPressure) || oldPressure <= 0) {
                // Default to 10 bar if invalid
                oldPressure = 1e6;
            }
            // Max 5% change per step (reduced from 10%)
            double maxDeltaP = 0.05 * oldPressure;
            dP_acoustic = Math.max(-maxDeltaP, Math.min(maxDeltaP, dP_acoustic));
            double newPressure = oldPressure + dP_acoustic;
            // Physical bounds (prevent negative or extreme pressure)
            // 1 bar to 500 bar
            newPressure = Math.max(1e5, Math.min(5e7, newPressure));
            section.setPressure(newPressure);
        } else {
            // Boundary cells: use old pressure, will be overridden by
            // updateBoundaryPressures()
            section.setPressure(oldSection.getPressure());
        }
        section.updateDerivedQuantities();
    }

    /**
     * Apply boundary conditions.
     */
    private void applyBoundaryConditions() {
        // Inlet temperature boundary condition (always maintain inlet stream
        // temperature)
        if (inStream != null && inStream.getFluid() != null) {
            sections[0].setTemperature(inStream.getFluid().getTemperature());
        }
        // Inlet boundary
        switch(inletBCType) {
            case CONSTANT_PRESSURE:
                sections[0].setPressure(inletPressureValue);
                break;
            case CONSTANT_FLOW:
                // Maintain inlet velocity based on mass flow using drift-flux relation
                PipeSection inlet = sections[0];
                double rho_m = inlet.getMixtureDensity();
                double A = inlet.getArea();
                double u_m = inletMassFlow / (rho_m * A);
                double alpha_G = inlet.getGasHoldup();
                double alpha_L = inlet.getLiquidHoldup();
                if (alpha_L < 0.001 || alpha_G < 0.001) {
                    // Single phase - both velocities equal mixture velocity
                    inlet.setGasVelocity(u_m);
                    inlet.setLiquidVelocity(u_m);
                } else {
                    // Two-phase: use drift-flux to split velocities properly
                    inlet.setGasVelocity(u_m);
                    inlet.setLiquidVelocity(u_m);
                    inlet.updateDerivedQuantities();
                    DriftFluxParameters params = driftFluxModel.calculateDriftFlux(inlet);
                    double C0 = params.C0;
                    double v_d = params.driftVelocity;
                    double rho_G = inlet.getGasDensity();
                    double rho_L = inlet.getLiquidDensity();
                    // Solve: v_G = C0*v_m + v_d and momentum conservation
                    double v_G = C0 * u_m + v_d;
                    double v_L = (rho_m * u_m - rho_G * alpha_G * v_G) / (rho_L * alpha_L);
                    inlet.setGasVelocity(v_G);
                    inlet.setLiquidVelocity(v_L);
                }
                break;
            case CLOSED:
                sections[0].setGasVelocity(0);
                sections[0].setLiquidVelocity(0);
                break;
            default:
                break;
        }
        // Outlet boundary
        switch(outletBCType) {
            case CONSTANT_PRESSURE:
                sections[numberOfSections - 1].setPressure(outletPressureValue);
                break;
            case CONSTANT_FLOW:
                // Set outlet velocity based on mass flow
                double rho_m = sections[numberOfSections - 1].getMixtureDensity();
                double A = sections[numberOfSections - 1].getArea();
                double u_outlet = outletMassFlow / (rho_m * A);
                sections[numberOfSections - 1].setGasVelocity(u_outlet);
                sections[numberOfSections - 1].setLiquidVelocity(u_outlet);
                break;
            case CLOSED:
                sections[numberOfSections - 1].setGasVelocity(0);
                sections[numberOfSections - 1].setLiquidVelocity(0);
                break;
            default:
                break;
        }
    }

    /**
     * Update flow regimes for all sections.
     */
    private void updateFlowRegimes() {
        for (PipeSection section : sections) {
            FlowRegime regime = flowRegimeDetector.detectFlowRegime(section);
            section.setFlowRegime(regime);
        }
    }

    /**
     * Check for terrain-induced slugging.
     */
    private void checkTerrainSlugging() {
        for (LiquidAccumulationTracker.AccumulationZone zone : accumulationTracker.getOverflowingZones()) {
            SlugCharacteristics slugChar = accumulationTracker.checkForSlugRelease(zone, sections);
            if (slugChar != null) {
                slugTracker.initializeTerrainSlug(slugChar, sections);
            }
        }
    }

    /**
     * Update thermodynamic properties using NeqSim flash.
     */
    private void updateThermodynamicProperties() {
        if (referenceFluid == null) {
            return;
        }
        for (int i = 0; i < sections.length; i++) {
            PipeSection section = sections[i];
            try {
                SystemInterface fluid = referenceFluid.clone();
                // Pa to bar
                fluid.setPressure(section.getPressure() / 1e5);
                fluid.setTemperature(section.getTemperature());
                ThermodynamicOperations ops = new ThermodynamicOperations(fluid);
                ops.TPflash();
                if (fluid.hasPhaseType("gas")) {
                    section.setGasDensity(fluid.getPhase("gas").getDensity("kg/m3"));
                    section.setGasViscosity(fluid.getPhase("gas").getViscosity("kg/msec"));
                    section.setGasEnthalpy(fluid.getPhase("gas").getEnthalpy("J/mol") / fluid.getPhase("gas").getMolarMass() * 1000);
                    section.setGasSoundSpeed(fluid.getPhase("gas").getSoundSpeed());
                    // Calculate Joule-Thomson coefficient from gas phase thermodynamics
                    try {
                        // Get JT coefficient directly in K/Pa from NeqSim thermodynamics
                        double calculatedJT = fluid.getPhase("gas").getJouleThomsonCoefficient("K/Pa");
                        // Ensure valid value for typical gases (cooling on expansion)
                        if (!Double.isNaN(calculatedJT) && !Double.isInfinite(calculatedJT)) {
                            jouleThomsonCoeff = calculatedJT;
                        }
                    } catch (Exception ex) {
                        // Keep previous value if calculation fails
                    }
                }
                if (fluid.hasPhaseType("oil") || fluid.hasPhaseType("aqueous")) {
                    // Three-phase handling: use volume-weighted average of liquid properties
                    if (fluid.hasPhaseType("oil") && fluid.hasPhaseType("aqueous")) {
                        double V_oil = fluid.getPhase("oil").getVolume();
                        double V_aq = fluid.getPhase("aqueous").getVolume();
                        double V_total = V_oil + V_aq;
                        double w_oil = V_oil / V_total;
                        double w_aq = V_aq / V_total;
                        section.setLiquidDensity(w_oil * fluid.getPhase("oil").getDensity("kg/m3") + w_aq * fluid.getPhase("aqueous").getDensity("kg/m3"));
                        section.setLiquidViscosity(w_oil * fluid.getPhase("oil").getViscosity("kg/msec") + w_aq * fluid.getPhase("aqueous").getViscosity("kg/msec"));
                        section.setLiquidEnthalpy(w_oil * (fluid.getPhase("oil").getEnthalpy("J/mol") / fluid.getPhase("oil").getMolarMass() * 1000) + w_aq * (fluid.getPhase("aqueous").getEnthalpy("J/mol") / fluid.getPhase("aqueous").getMolarMass() * 1000));
                        section.setLiquidSoundSpeed(w_oil * fluid.getPhase("oil").getSoundSpeed() + w_aq * fluid.getPhase("aqueous").getSoundSpeed());
                    } else {
                        // Two-phase: use the single liquid phase
                        String liqPhase = fluid.hasPhaseType("oil") ? "oil" : "aqueous";
                        section.setLiquidDensity(fluid.getPhase(liqPhase).getDensity("kg/m3"));
                        section.setLiquidViscosity(fluid.getPhase(liqPhase).getViscosity("kg/msec"));
                        section.setLiquidEnthalpy(fluid.getPhase(liqPhase).getEnthalpy("J/mol") / fluid.getPhase(liqPhase).getMolarMass() * 1000);
                        section.setLiquidSoundSpeed(fluid.getPhase(liqPhase).getSoundSpeed());
                    }
                }
                // Initialize interface properties before getting surface tension
                fluid.getInterphaseProperties().init(fluid);
                double sigmaCalc = fluid.getInterphaseProperties().getSurfaceTension(0, 1) * 1e-3;
                if (sigmaCalc > 1e-6) {
                    section.setSurfaceTension(sigmaCalc);
                } else {
                    // Use appropriate default based on liquid type
                    // Gas-water: ~72 mN/m, Gas-oil: ~20 mN/m
                    boolean isWaterOnly = fluid.hasPhaseType("aqueous") && !fluid.hasPhaseType("oil");
                    double defaultSigma = isWaterOnly ? 0.072 : 0.020;
                    section.setSurfaceTension(defaultSigma);
                    logger.warn("Interfacial tension calculation returned invalid value ({} N/m) in section {}. Using default: {} N/m", sigmaCalc, i, defaultSigma);
                }
                // Calculate mixture specific heat capacity (Cv)
                double totalMass = fluid.getTotalNumberOfMoles() * fluid.getMolarMass();
                if (totalMass > 1e-10) {
                    section.setMixtureHeatCapacity(fluid.getCv() / totalMass);
                } else {
                    // Default fallback
                    section.setMixtureHeatCapacity(1000.0);
                }
            } catch (Exception e) {
                // Keep previous properties if flash fails
            }
        }
    }

    /**
     * Check for steady-state convergence.
     */
    private void checkConvergence() {
        double totalMass = 0;
        double totalEnergy = 0;
        for (PipeSection section : sections) {
            totalMass += section.getMixtureDensity() * section.getArea() * dx;
            totalEnergy += section.getMixtureDensity() * section.getArea() * dx * (section.getGasHoldup() * section.getGasEnthalpy() + section.getLiquidHoldup() * section.getLiquidEnthalpy());
        }
        // Store residuals for convergence tracking
        // These are instantaneous values; proper residuals need previous time step
        // comparison
        this.massResidual = totalMass;
        this.energyResidual = totalEnergy;
        // Transient simulation, not looking for steady state by default
        isConverged = false;
    }

    /**
     * Store current results.
     */
    private void storeResults() {
        for (int i = 0; i < numberOfSections; i++) {
            pressureProfile[i] = sections[i].getPressure();
            temperatureProfile[i] = sections[i].getTemperature();
            liquidHoldupProfile[i] = sections[i].getLiquidHoldup();
            gasVelocityProfile[i] = sections[i].getGasVelocity();
            liquidVelocityProfile[i] = sections[i].getLiquidVelocity();
        }
    }

    /**
     * Store pressure history for time series analysis.
     */
    private void storeHistory() {
        if (historyIndex < pressureHistory.length) {
            for (int i = 0; i < numberOfSections; i++) {
                pressureHistory[historyIndex][i] = sections[i].getPressure();
            }
            historyIndex++;
        }
    }

    /**
     * Update outlet stream with final conditions including flow rate.
     *
     * <p>
     * This method updates the outlet stream with:
     *
     * <ul>
     * <li>Pressure from the outlet pipe section</li>
     * <li>Temperature from the outlet pipe section</li>
     * <li>Mass flow rate calculated from outlet section velocity and density</li>
     * </ul>
     *
     * <p>
     * The flow rate is computed directly from the conservation equations to maintain mass balance. During slug flow, the
     * increased liquid holdup naturally increases the outlet density, which is reflected in the mass flow calculation.
     */
    private void updateOutletStream() {
        if (outStream == null && inStream != null) {
            outStream = inStream.clone();
            outStream.setName(name + "_outlet");
        }
        if (outStream != null && sections != null && numberOfSections > 0) {
            PipeSection outletSection = sections[numberOfSections - 1];
            outStream.getFluid().setPressure(outletSection.getPressure() / 1e5);
            outStream.getFluid().setTemperature(outletSection.getTemperature());
            // Calculate outlet mass flow from section properties
            // This is computed from the solved conservation equations for mass balance
            double pipeArea = outletSection.getArea();
            double rhoL = outletSection.getLiquidDensity();
            double rhoG = outletSection.getGasDensity();
            double holdup = outletSection.getLiquidHoldup();
            double velocity = outletSection.getMixtureVelocity();
            // If section is in a slug body, use the higher slug holdup
            // This naturally increases the effective density and thus mass flow
            if (outletSection.isInSlugBody()) {
                double slugHoldup = outletSection.getSlugHoldup();
                if (slugHoldup > holdup && slugHoldup > 0) {
                    holdup = slugHoldup;
                }
            }
            // Calculate effective mixture density with current holdup
            double effectiveDensity;
            if (rhoL > 0 && rhoG > 0) {
                effectiveDensity = holdup * rhoL + (1.0 - holdup) * rhoG;
            } else if (rhoL > 0) {
                effectiveDensity = rhoL;
            } else if (rhoG > 0) {
                effectiveDensity = rhoG;
            } else {
                effectiveDensity = outletSection.getMixtureDensity();
            }
            // For CONSTANT_FLOW inlet BC, use inlet mass flow as primary source
            // The outlet mass flow should equal inlet mass flow for mass conservation
            // Local velocity may be low due to momentum solver behavior with
            // CONSTANT_PRESSURE outlet
            if (inletBCType == BoundaryCondition.CONSTANT_FLOW && inletMassFlow > 0) {
                // Use inlet mass flow - this ensures mass conservation
                // The outlet velocity can be derived: u_out = m_dot / (rho_eff * A)
                outletMassFlow = inletMassFlow;
                // Update outlet section velocity for consistency
                if (effectiveDensity > 0 && pipeArea > 0) {
                    double outletVelocity = inletMassFlow / (effectiveDensity * pipeArea);
                    outletSection.setGasVelocity(outletVelocity);
                    outletSection.setLiquidVelocity(outletVelocity);
                }
            } else if (outletBCType == BoundaryCondition.CONSTANT_FLOW && outletMassFlow > 0) {
                // CONSTANT_FLOW outlet BC: use specified outlet mass flow
                // Update outlet section velocity for consistency
                if (effectiveDensity > 0 && pipeArea > 0) {
                    double outletVelocity = outletMassFlow / (effectiveDensity * pipeArea);
                    outletSection.setGasVelocity(outletVelocity);
                    outletSection.setLiquidVelocity(outletVelocity);
                }
                // outletMassFlow is already set by setOutletMassFlow()
            } else if (effectiveDensity > 0 && pipeArea > 0 && Math.abs(velocity) > 0.01) {
                // Calculate mass flow rate (kg/s) from outlet section velocity
                outletMassFlow = effectiveDensity * Math.abs(velocity) * pipeArea;
            } else if (inletMassFlow > 0) {
                // Fallback to inlet mass flow
                outletMassFlow = inletMassFlow;
            }
            // Set flow rate on outlet stream
            if (outletMassFlow > 1e-10) {
                outStream.setFlowRate(outletMassFlow, "kg/sec");
            }
            outStream.run();
        }
    }

    // ========== Getters and Setters ==========
    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRoughness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPipeElasticity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeHeatTransfer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeHeatTransfer(boolean include) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAmbientTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAmbientTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallHeatTransferCoeff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOverallHeatTransferCoeff(double coeff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getJouleThomsonCoeff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnergyResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRoughness(double roughness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfSections(int n) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setElevationProfile(double[] profile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInclinationProfile(double[] profile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxSimulationTime(double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSimulationTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletBoundaryCondition(BoundaryCondition bc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletBoundaryCondition(BoundaryCondition bc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Set the inlet pressure value.
     *
     * @param pressure Inlet pressure in bara (bar absolute)
     * @deprecated Use {@link #setInletPressure(double)} instead
     */
    @Deprecated
    public void setinletPressureValue(double pressure) {
        // bara to Pa
        this.inletPressureValue = pressure * 1e5;
    }

    @Override
    public void setInletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Set the outlet pressure value.
     *
     * @param pressure Outlet pressure in bara (bar absolute)
     * @deprecated Use {@link #setOutletPressure(double)} instead
     */
    @Deprecated
    public void setoutletPressureValue(double pressure) {
        // bara to Pa
        this.outletPressureValue = pressure * 1e5;
        this.outletPressureExplicitlySet = true;
    }

    @Override
    public void setOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletMassFlow(double flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletMassFlow(double flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletMassFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getPressureProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getTemperatureProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getLiquidHoldupProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGasVelocityProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLiquidVelocityProfile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getPressureHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipeSection[] getSections() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SlugTracker getSlugTracker() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LiquidAccumulationTracker getAccumulationTracker() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTotalTimeSteps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCflNumber(double cfl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermodynamicUpdateInterval(int interval) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUpdateThermodynamics(boolean update) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public UUID getCalculationIdentifier() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCalculationIdentifier(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== PipeLineInterface required methods (stubs for compatibility)
    // ==========
    @Override
    public FlowSystemInterface getPipe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfLegs(int number) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeightProfile(double[] heights) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLegPositions(double[] positions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPipeDiameters(double[] diameters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPipeWallRoughness(double[] rough) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOuterTemperatures(double[] outerTemp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfNodesInLeg(int number) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutputFileName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInitialFlowPattern(String flowPattern) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getInletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ========== Additional PipeLineInterface methods ==========
    @Override
    public void setPipeWallRoughness(double roughness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPipeWallRoughness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setElevation(double elevation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getElevation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletElevation(double inletElevation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInletElevation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletElevation(double outletElevation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutletElevation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfLegs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfIncrements(int numberOfIncrements) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfIncrements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutletPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutletTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSuperficialVelocity(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFlowRegime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getLiquidHoldup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getReynoldsNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFrictionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeatTransferCoefficient(double coefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setConstantSurfaceTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isAdiabatic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAdiabatic(boolean adiabatic) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPipeSpecification(double nominalDiameter, String specification) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWallThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAngle() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAngle(double angle) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // MECHANICAL BUILDUP METHODS - Default implementations
    // ============================================================================
    /**
     * Pipe material.
     */
    private String pipeMaterial = "carbon steel";

    /**
     * Pipe schedule.
     */
    private String pipeSchedule = "STD";

    /**
     * Pipe wall thermal conductivity in W/(m·K).
     */
    private double pipeWallConductivity = 45.0;

    /**
     * Insulation thickness in meters.
     */
    private double insulationThickness = 0.0;

    /**
     * Insulation thermal conductivity in W/(m·K).
     */
    private double insulationConductivity = 0.04;

    /**
     * Insulation type.
     */
    private String insulationType = "none";

    /**
     * Coating thickness in meters.
     */
    private double coatingThickness = 0.0;

    /**
     * Coating thermal conductivity in W/(m·K).
     */
    private double coatingConductivity = 0.2;

    /**
     * Inner heat transfer coefficient.
     */
    private double innerHeatTransferCoefficient = 1000.0;

    /**
     * Outer heat transfer coefficient.
     */
    private double outerHeatTransferCoefficient = 10.0;

    /**
     * Burial depth in meters.
     */
    private double burialDepth = 0.0;

    /**
     * Soil thermal conductivity.
     */
    private double soilConductivity = 1.5;

    /**
     * Flag for buried pipe.
     */
    private boolean buried = false;

    @Override
    public void setPipeMaterial(String material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getPipeMaterial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPipeSchedule(String schedule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getPipeSchedule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInsulationThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInsulationThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInsulationConductivity(double conductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInsulationConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInsulationType(String insulationType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getInsulationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCoatingThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCoatingThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCoatingConductivity(double conductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCoatingConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPipeWallConductivity(double conductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPipeWallConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOuterHeatTransferCoefficient(double coefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOuterHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInnerHeatTransferCoefficient(double coefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInnerHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOuterHeatTransferCoefficients(double[] coefficients) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWallHeatTransferCoefficients(double[] coefficients) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAmbientTemperatures(double[] temperatures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateOverallHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBurialDepth(double depth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getBurialDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSoilConductivity(double conductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoilConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isBuried() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setBuried(boolean buried) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // MECHANICAL DESIGN
    // ============================================================================
    /**
     * Get or create the mechanical design calculator.
     *
     * @return the mechanical design calculator instance
     */
    private neqsim.process.mechanicaldesign.pipeline.PipeMechanicalDesignCalculator getOrCreateCalculator() {
        if (mechanicalDesignCalculator == null) {
            mechanicalDesignCalculator = new neqsim.process.mechanicaldesign.pipeline.PipeMechanicalDesignCalculator();
            mechanicalDesignCalculator.setOuterDiameter(diameter + 2 * wallThickness);
            // bar to MPa
            mechanicalDesignCalculator.setDesignPressure(designPressure / 10.0);
            // K to C
            mechanicalDesignCalculator.setDesignTemperature(designTemperature - 273.15);
            mechanicalDesignCalculator.setMaterialGrade(materialGrade);
            mechanicalDesignCalculator.setLocationClass(locationClass);
            mechanicalDesignCalculator.setCorrosionAllowance(corrosionAllowance);
        }
        return mechanicalDesignCalculator;
    }

    @Override
    public neqsim.process.mechanicaldesign.pipeline.PipeMechanicalDesignCalculator getMechanicalDesignCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDesignPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDesignPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDesignPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDesignTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDesignTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMaterialGrade(String grade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getMaterialGrade() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDesignCode(String code) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getDesignCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLocationClass(int locClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getLocationClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCorrosionAllowance(double allowance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCorrosionAllowance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateMinimumWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateMAOP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMAOP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateTestPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateHoopStress() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateVonMisesStress(double deltaT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isMechanicalDesignSafe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String generateMechanicalDesignReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
