package neqsim.process.equipment.tank;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.util.fire.TransientWallHeatTransfer;
import neqsim.process.util.fire.VesselHeatTransferCalculator;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * VesselDepressurization models dynamic filling and depressurization of pressure vessels.
 *
 * <p>
 * This class provides a comprehensive model for vessel dynamics including:
 * <ul>
 * <li>Isothermal process (constant temperature)</li>
 * <li>Isenthalpic/Adiabatic process (constant enthalpy)</li>
 * <li>Isentropic process (constant entropy, with PV work)</li>
 * <li>Isenergetic process (constant internal energy)</li>
 * <li>Energy balance (full heat transfer modeling)</li>
 * </ul>
 *
 * <p>
 * The implementation follows the approach of HydDown for hydrogen vessel calculations but extends it to support
 * multi-component mixtures using NeqSim's thermodynamic backend.
 * </p>
 *
 * <p>
 * Reference: Andreasen, A. (2021). HydDown: A Python package for calculation of hydrogen (or other gas) pressure vessel
 * filling and discharge. Journal of Open Source Software, 6(66), 3695.
 * </p>
 *
 * @see <a href="https://doi.org/10.21105/joss.03695">HydDown - JOSS Paper</a>
 *
 * Usage example:
 *
 * <pre>
 * SystemInterface gas = new SystemSrkEos(298.0, 100.0);
 * gas.addComponent("hydrogen", 1.0);
 * gas.setMixingRule("classic");
 *
 * Stream feed = new Stream("feed", gas);
 * feed.setFlowRate(0.0, "kg/hr"); // Closed vessel
 * feed.run();
 *
 * VesselDepressurization vessel = new VesselDepressurization("HP Vessel", feed);
 * vessel.setVolume(0.1); // 100 liters
 * vessel.setCalculationType(CalculationType.ENERGY_BALANCE);
 * vessel.setVesselProperties(0.01, 7800.0, 500.0, 45.0); // Steel vessel
 * vessel.setOrificeDiameter(0.005); // 5mm orifice
 * vessel.setBackPressure(1.0); // 1 bara
 * vessel.run();
 *
 * // Transient simulation
 * for (double t = 0; t &lt;= 100; t += 0.5) {
 *   vessel.runTransient(0.5, UUID.randomUUID());
 *   System.out.println(vessel.getPressure() + " " + vessel.getTemperature());
 * }
 * </pre>
 *
 * @author ESOL
 * @see <a href="https://github.com/andr1976/HydDown">HydDown</a>
 */
public class VesselDepressurization extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(VesselDepressurization.class);

    /**
     * Calculation type for vessel thermodynamics.
     */
    public enum CalculationType {

        /**
         * Constant temperature process.
         */
        ISOTHERMAL,
        /**
         * Constant enthalpy process (adiabatic, no PV work).
         */
        ISENTHALPIC,
        /**
         * Constant entropy process (adiabatic, with PV work).
         */
        ISENTROPIC,
        /**
         * Constant internal energy process.
         */
        ISENERGETIC,
        /**
         * Full energy balance with heat transfer.
         */
        ENERGY_BALANCE
    }

    /**
     * Heat transfer type for energy balance calculations.
     */
    public enum HeatTransferType {

        /**
         * No heat transfer (adiabatic).
         */
        ADIABATIC,
        /**
         * Fixed overall U-value.
         */
        FIXED_U,
        /**
         * Fixed heat rate.
         */
        FIXED_Q,
        /**
         * Calculated natural/mixed convection.
         */
        CALCULATED,
        /**
         * Transient wall temperature with 1-D conduction.
         */
        TRANSIENT_WALL
    }

    /**
     * Vessel orientation.
     */
    public enum VesselOrientation {

        /**
         * Vertical vessel (height is characteristic length).
         */
        VERTICAL,
        /**
         * Horizontal vessel (diameter is characteristic length).
         */
        HORIZONTAL
    }

    /**
     * Flow direction.
     */
    public enum FlowDirection {

        /**
         * Discharge (blowdown).
         */
        DISCHARGE,
        /**
         * Filling (pressurization).
         */
        FILLING,
        /**
         * Idle (no flow). The vessel holds its contents with zero mass flow while still exchanging heat with the ambient
         * environment. Use this mode to simulate transport or storage phases where the tank is disconnected from supply and
         * delivery lines.
         */
        IDLE
    }

    /**
     * Fire model type for external fire heat transfer.
     */
    public enum FireModelType {

        /**
         * No fire model.
         */
        NONE,
        /**
         * Constant heat flux applied directly to gas (legacy API 521 approach).
         */
        CONSTANT_FLUX,
        /**
         * Stefan-Boltzmann radiation model applied to outer wall boundary.
         *
         * <p>
         * Net fire flux as function of outer wall temperature: q_fire = absorptivity * flameEmissivity * sigma * T_flame^4
         * + fireConvectionCoeff * (T_flame - T_wall) - surfaceEmissivity * sigma * T_wall^4
         * </p>
         */
        STEFAN_BOLTZMANN
    }

    /**
     * Preset fire type configurations per industry standards.
     *
     * <p>
     * Parameters based on Scandpower (Gexcon) guidelines and API 521.
     * </p>
     */
    public enum FireType {

        /**
         * Scandpower jet fire: high convection, full flame emissivity.
         */
        SCANDPOWER_JET(0.85, 1.0, 0.85, 100.0, 100000.0),
        /**
         * Scandpower pool fire: lower convection coefficient.
         */
        SCANDPOWER_POOL(0.85, 1.0, 0.85, 30.0, 100000.0),
        /**
         * API 521 jet fire.
         */
        API_JET(0.75, 0.33, 0.75, 40.0, 100000.0),
        /**
         * API 521 pool fire.
         */
        API_POOL(0.75, 0.3, 0.75, 15.0, 43200.0),
        /**
         * Custom parameters set by user.
         */
        CUSTOM(0.85, 1.0, 0.85, 100.0, 100000.0);

        private final double absorptivity;

        private final double flameEmissivity;

        private final double surfaceEmissivity;

        private final double convectionCoeff;

        private final double incidentFlux;

        FireType(double absorptivity, double flameEmissivity, double surfaceEmissivity, double convectionCoeff, double incidentFlux) {
            this.absorptivity = absorptivity;
            this.flameEmissivity = flameEmissivity;
            this.surfaceEmissivity = surfaceEmissivity;
            this.convectionCoeff = convectionCoeff;
            this.incidentFlux = incidentFlux;
        }

        public double getAbsorptivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFlameEmissivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSurfaceEmissivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getConvectionCoeff() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIncidentFlux() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Preset material properties for common vessel constructions.
     *
     * <p>
     * Usage:
     *
     * <pre>
     * vessel.setVesselMaterial(VesselMaterial.CARBON_STEEL);
     * </pre>
     */
    public enum VesselMaterial {

        /**
         * Carbon steel (SA-516 Gr. 70).
         */
        CARBON_STEEL(7850.0, 490.0, 45.0),
        /**
         * Stainless steel 304.
         */
        STAINLESS_304(8000.0, 500.0, 16.2),
        /**
         * Stainless steel 316.
         */
        STAINLESS_316(8000.0, 500.0, 16.3),
        /**
         * Duplex stainless steel (22Cr).
         */
        DUPLEX_22CR(7800.0, 500.0, 19.0),
        /**
         * Aluminum 6061-T6.
         */
        ALUMINUM_6061(2700.0, 896.0, 167.0),
        /**
         * Titanium Grade 2.
         */
        TITANIUM_GR2(4510.0, 520.0, 16.4),
        /**
         * CFRP (Carbon Fiber Reinforced Polymer) for Type IV vessels.
         */
        CFRP(1600.0, 1000.0, 1.0),
        /**
         * Fiberglass/GRP.
         */
        FIBERGLASS(1900.0, 900.0, 0.3);

        // kg/m³
        private final double density;

        // J/(kg·K)
        private final double heatCapacity;

        // W/(m·K)
        private final double thermalConductivity;

        VesselMaterial(double density, double heatCapacity, double thermalConductivity) {
            this.density = density;
            this.heatCapacity = heatCapacity;
            this.thermalConductivity = thermalConductivity;
        }

        public double getDensity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHeatCapacity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getThermalConductivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Preset liner materials for Type III/IV composite vessels.
     */
    public enum LinerMaterial {

        /**
         * High-density polyethylene (HDPE).
         */
        HDPE(945.0, 1584.0, 0.385),
        /**
         * Nylon (PA6).
         */
        NYLON(1130.0, 1700.0, 0.25),
        /**
         * Aluminum liner for Type III.
         */
        ALUMINUM(2700.0, 896.0, 167.0);

        private final double density;

        private final double heatCapacity;

        private final double thermalConductivity;

        LinerMaterial(double density, double heatCapacity, double thermalConductivity) {
            this.density = density;
            this.heatCapacity = heatCapacity;
            this.thermalConductivity = thermalConductivity;
        }

        public double getDensity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHeatCapacity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getThermalConductivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // Vessel geometry
    // m³
    private double volume = 1.0;

    // m
    private double vesselLength = 2.0;

    // m
    private double vesselDiameter = 0.8;

    private VesselOrientation orientation = VesselOrientation.VERTICAL;

    // Vessel wall properties
    // m
    private double wallThickness = 0.015;

    // kg/m³ (steel)
    private double wallDensity = 7800.0;

    // J/(kg*K)
    private double wallHeatCapacity = 500.0;

    // W/(m*K) (carbon steel)
    private double wallThermalConductivity = 45.0;

    // Composite wall (liner + shell for Type III/IV vessels)
    private boolean hasLiner = false;

    // m
    private double linerThickness = 0.005;

    // kg/m³ (HDPE)
    private double linerDensity = 950.0;

    // J/(kg*K)
    private double linerHeatCapacity = 1800.0;

    // W/(m*K)
    private double linerThermalConductivity = 0.4;

    // Operating conditions
    // Pa (atmospheric)
    private double backPressure = 101325.0;

    // K
    private double ambientTemperature = 298.15;

    // W/(m²*K) (natural convection in air)
    private double externalHeatTransferCoeff = 10.0;

    // Fire case (API 521)
    private boolean fireCase = false;

    // W/m² incident heat flux
    private double fireHeatFlux = 0.0;

    // Fraction of surface wetted (for fire relief)
    private double wetSurfaceFraction = 1.0;

    // Stefan-Boltzmann fire model
    private FireModelType fireModelType = FireModelType.NONE;

    private FireType fireType = FireType.SCANDPOWER_JET;

    /**
     * Stefan-Boltzmann constant [W/(m^2*K^4)].
     */
    private static final double STEFAN_BOLTZMANN = 5.670374419e-8;

    private double surfaceAbsorptivity = 0.85;

    private double flameEmissivity = 1.0;

    private double surfaceEmissivity = 0.85;

    // W/(m²*K)
    private double fireConvectionCoeff = 100.0;

    // K, calculated from incident flux
    private double flameTemperature = Double.NaN;

    // W/m² (100 kW/m²)
    private double incidentHeatFlux = 100000.0;

    // Orifice/valve parameters
    // m
    private double orificeDiameter = 0.01;

    // Sharp-edge orifice
    private double dischargeCoefficient = 0.61;

    // s, time for valve to fully open (0 = instant)
    private double valveOpeningTime = 0.0;

    // Current valve opening (0-1)
    private double valveOpeningFraction = 1.0;

    // Fixed flow rate parameters (overrides orifice calculation when set)
    private boolean useFixedFlowRate = false;

    // kg/s (positive value, sign applied by flow direction)
    private double fixedMassFlowRate = 0.0;

    // Filling parameters
    // K, temperature of incoming gas during filling
    private double inletTemperature = Double.NaN;

    // Clone of feed fluid for computing inlet enthalpy
    private SystemInterface inletFluid = null;

    // Target pressure for filling stop condition
    // Pa, simulation stops when reached
    private double targetPressure = Double.NaN;

    private boolean targetPressureReached = false;

    // External HTC calculation
    private boolean calculateExternalHTC = false;

    // Calculation settings
    private CalculationType calculationType = CalculationType.ENERGY_BALANCE;

    private HeatTransferType heatTransferType = HeatTransferType.CALCULATED;

    private FlowDirection flowDirection = FlowDirection.DISCHARGE;

    // Fixed heat transfer parameters
    // W/(m²*K)
    private double fixedU = 10.0;

    // W
    private double fixedQ = 0.0;

    // W/(m²*K), NaN = auto-calculate
    private double fixedInternalHTC = Double.NaN;

    // State variables
    private SystemInterface thermoSystem;

    private StreamInterface outletStream;

    private double wallTemperature;

    private transient TransientWallHeatTransfer wallModel;

    private double currentTime = 0.0;

    // Two-phase modeling support
    private boolean twoPhaseHeatTransfer = false;

    // fraction of vessel height (0-1)
    private double initialLiquidLevel = 0.0;

    // Initial vapor fraction from feed stream
    private double initialBeta = 1.0;

    private double gasWallTemperature;

    private double liquidWallTemperature;

    private transient TransientWallHeatTransfer gasWallModel;

    private transient TransientWallHeatTransfer liquidWallModel;

    private double liquidVolumeFraction = 0.0;

    // History for output
    private List<Double> timeHistory = new ArrayList<>();

    private List<Double> pressureHistory = new ArrayList<>();

    private List<Double> temperatureHistory = new ArrayList<>();

    private List<Double> massHistory = new ArrayList<>();

    private List<Double> wallTemperatureHistory = new ArrayList<>();

    private List<Double> massFlowHistory = new ArrayList<>();

    private List<Double> heatRateHistory = new ArrayList<>();

    private List<Double> gasWallTemperatureHistory = new ArrayList<>();

    private List<Double> liquidWallTemperatureHistory = new ArrayList<>();

    private List<Double> liquidLevelHistory = new ArrayList<>();

    /**
     * Constructor for VesselDepressurization.
     *
     * @param name Name of the vessel
     */
    public VesselDepressurization(String name) {
        super(name);
        setCalculateSteadyState(false);
    }

    /**
     * Constructor for VesselDepressurization with inlet stream.
     *
     * @param name Name of the vessel
     * @param inletStream Initial fluid stream
     */
    public VesselDepressurization(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
    }

    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initializes the transient wall heat transfer model.
     */
    private void initializeWallModel() {
        if (hasLiner) {
            wallModel = new TransientWallHeatTransfer(linerThickness, linerThermalConductivity, linerDensity, linerHeatCapacity, wallThickness, wallThermalConductivity, wallDensity, wallHeatCapacity, wallTemperature, 11);
        } else {
            wallModel = new TransientWallHeatTransfer(wallThickness, wallThermalConductivity, wallDensity, wallHeatCapacity, wallTemperature, 11);
        }
        // Initialize two-phase wall models if enabled
        if (twoPhaseHeatTransfer) {
            gasWallTemperature = wallTemperature;
            liquidWallTemperature = wallTemperature;
            if (hasLiner) {
                gasWallModel = new TransientWallHeatTransfer(linerThickness, linerThermalConductivity, linerDensity, linerHeatCapacity, wallThickness, wallThermalConductivity, wallDensity, wallHeatCapacity, gasWallTemperature, 11);
                liquidWallModel = new TransientWallHeatTransfer(linerThickness, linerThermalConductivity, linerDensity, linerHeatCapacity, wallThickness, wallThermalConductivity, wallDensity, wallHeatCapacity, liquidWallTemperature, 11);
            } else {
                gasWallModel = new TransientWallHeatTransfer(wallThickness, wallThermalConductivity, wallDensity, wallHeatCapacity, gasWallTemperature, 11);
                liquidWallModel = new TransientWallHeatTransfer(wallThickness, wallThermalConductivity, wallDensity, wallHeatCapacity, liquidWallTemperature, 11);
            }
        }
    }

    public void setTwoPhaseHeatTransfer(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialLiquidLevel(double level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasWallTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidWallTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getGasWallTemperatureHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getLiquidWallTemperatureHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getLiquidLevelHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the current liquid level based on phase volumes.
     *
     * @return Liquid level fraction (0-1)
     */
    private double calculateLiquidLevel() {
        if (thermoSystem.getNumberOfPhases() < 2) {
            // Single phase
            if (thermoSystem.getPhase(0).getType().equals(neqsim.thermo.phase.PhaseType.GAS)) {
                return 0.0;
            } else {
                return 1.0;
            }
        }
        // Two-phase: calculate liquid volume fraction
        double liquidMoles = 0.0;
        double gasMoles = 0.0;
        for (int i = 0; i < thermoSystem.getNumberOfPhases(); i++) {
            if (thermoSystem.getPhase(i).getType().equals(neqsim.thermo.phase.PhaseType.GAS)) {
                gasMoles = thermoSystem.getPhase(i).getNumberOfMolesInPhase();
            } else {
                liquidMoles = thermoSystem.getPhase(i).getNumberOfMolesInPhase();
            }
        }
        if (liquidMoles + gasMoles == 0) {
            return 0.0;
        }
        // Calculate liquid volume fraction
        double liquidVolume = 0.0;
        double totalVolume = 0.0;
        for (int i = 0; i < thermoSystem.getNumberOfPhases(); i++) {
            // L to m³
            double phaseVolume = thermoSystem.getPhase(i).getVolume() * 1e-5;
            totalVolume += phaseVolume;
            if (!thermoSystem.getPhase(i).getType().equals(neqsim.thermo.phase.PhaseType.GAS)) {
                liquidVolume += phaseVolume;
            }
        }
        this.liquidVolumeFraction = liquidVolume / totalVolume;
        // Convert volume fraction to level (height fraction)
        // For vertical vessel: level ≈ volume fraction
        // For horizontal vessel: need to solve for level given volume fraction in a cylinder
        if (orientation == VesselOrientation.VERTICAL) {
            return liquidVolumeFraction;
        } else {
            // Horizontal cylinder: solve V/V_total = f(h/D) where h is liquid height
            // Using iterative approximation
            return calculateHorizontalLiquidLevel(liquidVolumeFraction);
        }
    }

    /**
     * Calculates liquid level for horizontal cylinder given volume fraction.
     *
     * @param volumeFraction Liquid volume fraction (0-1)
     * @return Liquid level fraction (0-1) based on height
     */
    private double calculateHorizontalLiquidLevel(double volumeFraction) {
        // For a horizontal cylinder, liquid level (h/D) relates to volume fraction through:
        // V_liquid / V_total = (1/pi) * [arccos(1-2*x) - (1-2*x)*sqrt(4*x - 4*x^2)]
        // where x = h/D (level fraction)
        // Use Newton-Raphson iteration to solve for x given V_liquid/V_total
        if (volumeFraction <= 0.0) {
            return 0.0;
        }
        if (volumeFraction >= 1.0) {
            return 1.0;
        }
        // Initial guess
        double x = volumeFraction;
        for (int i = 0; i < 20; i++) {
            double term1 = 1.0 - 2.0 * x;
            double sqrtTerm = Math.sqrt(Math.max(0, 4.0 * x - 4.0 * x * x));
            double f = (Math.acos(term1) - term1 * sqrtTerm) / Math.PI - volumeFraction;
            // Derivative df/dx
            double dfNum = 2.0 / Math.sqrt(1.0 - term1 * term1) + 2.0 * sqrtTerm + term1 * (4.0 - 8.0 * x) / (2.0 * sqrtTerm);
            double df = dfNum / Math.PI;
            if (Math.abs(df) < 1e-10) {
                break;
            }
            double xNew = x - f / df;
            if (Math.abs(xNew - x) < 1e-8) {
                break;
            }
            x = Math.max(0.0, Math.min(1.0, xNew));
        }
        return x;
    }

    /**
     * Calculates the wetted (liquid contact) wall area.
     *
     * @return Wetted wall area [m²]
     */
    private double getWettedWallArea() {
        double level = calculateLiquidLevel();
        if (level <= 0.0) {
            return 0.0;
        }
        if (level >= 1.0) {
            return getWallArea();
        }
        if (orientation == VesselOrientation.VERTICAL) {
            // Vertical cylinder: wetted area is proportional to level
            double cylinderArea = Math.PI * vesselDiameter * vesselLength * level;
            // Bottom end is always wetted if there's liquid
            double bottomArea = Math.PI * vesselDiameter * vesselDiameter / 4.0;
            return cylinderArea + bottomArea;
        } else {
            // Horizontal cylinder: wetted perimeter * length
            // Wetted angle theta where cos(theta/2) = 1 - 2*level
            double theta = 2.0 * Math.acos(1.0 - 2.0 * level);
            double wettedPerimeter = vesselDiameter * theta / 2.0;
            return wettedPerimeter * vesselLength;
        }
    }

    /**
     * Calculates the unwetted (gas contact) wall area.
     *
     * @return Unwetted wall area [m²]
     */
    private double getUnwettedWallArea() {
        return getWallArea() - getWettedWallArea();
    }

    public void setVolume(double volume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVesselGeometry(double length, double diameter, VesselOrientation orientation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVesselProperties(double thickness, double density, double heatCapacity, double thermalConductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVesselMaterial(double thickness, VesselMaterial material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLinerProperties(double thickness, double density, double heatCapacity, double thermalConductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLinerMaterial(double thickness, LinerMaterial material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOrificeDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDischargeCoefficient(double cd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBackPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAmbientTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExternalHeatTransferCoefficient(double h) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFireCase(boolean enable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFireHeatFlux(double heatFlux) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFireHeatFlux(double heatFlux, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWettedSurfaceFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFireCase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFireHeatInput(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFireModelType(FireModelType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireModelType getFireModelType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFireType(FireType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FireType getFireType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncidentHeatFlux(double flux) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncidentHeatFlux(double flux, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSBFireParameters(double absorptivity, double flameEmissivity, double surfaceEmissivity, double convCoeff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlameTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlameTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateSBFireFlux(double outerWallTemperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the flame temperature from the incident heat flux.
     *
     * <p>
     * Uses Newton-Raphson iteration to solve: q_incident = alpha_s * epsilon_f * sigma * T_f^4 + h_f * (T_f - T_ref) for
     * T_f, where T_ref is the ambient temperature.
     * </p>
     */
    private void calculateFlameTemperature() {
        double Tref = ambientTemperature;
        // Initial guess [K]
        double Tf = 900.0;
        for (int iter = 0; iter < 100; iter++) {
            double f = surfaceAbsorptivity * flameEmissivity * STEFAN_BOLTZMANN * Math.pow(Tf, 4) + fireConvectionCoeff * (Tf - Tref) - incidentHeatFlux;
            double df = 4.0 * surfaceAbsorptivity * flameEmissivity * STEFAN_BOLTZMANN * Math.pow(Tf, 3) + fireConvectionCoeff;
            double dT = f / df;
            Tf -= dT;
            if (Math.abs(dT) < 0.01) {
                break;
            }
        }
        this.flameTemperature = Tf;
    }

    public void setValveOpeningTime(double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalculationType(CalculationType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatTransferType(HeatTransferType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowDirection(FlowDirection direction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFixedMassFlowRate(double rate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFixedVolumetricFlowRate(double rate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearFixedFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTargetPressureReached() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalculateExternalHTC(boolean calculate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFixedU(double u) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFixedInternalHTC(double h) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFixedQ(double q) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWallTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialWallTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDischargeRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakDischargeRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalMassDischarged(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTimeToReachPressure(double targetPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumTemperatureReached(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumWallTemperatureReached(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getTimeHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getPressureHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getTemperatureHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Double> getMassHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearHistory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the mass flow rate through the orifice.
     *
     * @return Mass flow rate [kg/s] (positive for discharge)
     */
    private double calculateMassFlowRate() {
        // IDLE mode: no mass flow, only heat exchange with ambient
        if (flowDirection == FlowDirection.IDLE) {
            return 0.0;
        }
        // If a fixed flow rate is specified, use it directly
        if (useFixedFlowRate) {
            return (flowDirection == FlowDirection.DISCHARGE) ? fixedMassFlowRate : -fixedMassFlowRate;
        }
        // Pa
        double P1 = thermoSystem.getPressure() * 1e5;
        // Pa
        double P2 = backPressure;
        double T = thermoSystem.getTemperature();
        double Z = thermoSystem.getZ();
        // kg/mol
        double MW = thermoSystem.getMolarMass();
        // Cp/Cv
        double gamma = thermoSystem.getGamma();
        // No flow if pressure difference is negligible
        if (Math.abs(P1 - P2) < 1.0) {
            return 0.0;
        }
        double pUpstream, pDownstream;
        if (flowDirection == FlowDirection.DISCHARGE) {
            pUpstream = P1;
            pDownstream = P2;
        } else {
            pUpstream = P2;
            pDownstream = P1;
        }
        // No flow if upstream <= downstream
        if (pUpstream <= pDownstream) {
            return 0.0;
        }
        // Critical pressure ratio
        double criticalRatio = Math.pow(2.0 / (gamma + 1.0), gamma / (gamma - 1.0));
        double pressureRatio = pDownstream / pUpstream;
        double orificeArea = Math.PI * orificeDiameter * orificeDiameter / 4.0;
        double massFlowRate;
        // Gas constant R = 8.314 J/(mol·K) - MW is in kg/mol from NeqSim
        // J/(mol·K)
        double R = 8.314;
        if (pressureRatio <= criticalRatio) {
            // Choked (sonic) flow
            double factor = Math.sqrt(gamma * (2.0 / (gamma + 1.0)) * Math.pow(2.0 / (gamma + 1.0), 2.0 / (gamma - 1.0)));
            massFlowRate = dischargeCoefficient * orificeArea * pUpstream * Math.sqrt(MW / (Z * R * T)) * factor;
        } else {
            // Subsonic flow
            double factor = Math.sqrt(2.0 * gamma / (gamma - 1.0) * (Math.pow(pressureRatio, 2.0 / gamma) - Math.pow(pressureRatio, (gamma + 1.0) / gamma)));
            massFlowRate = dischargeCoefficient * orificeArea * pUpstream * Math.sqrt(MW / (Z * R * T)) * factor;
        }
        // Apply valve opening dynamics (if opening time is specified)
        if (valveOpeningTime > 0 && currentTime < valveOpeningTime) {
            // Linear ramp from 0 to full opening
            valveOpeningFraction = currentTime / valveOpeningTime;
            massFlowRate *= valveOpeningFraction;
        } else {
            valveOpeningFraction = 1.0;
        }
        return (flowDirection == FlowDirection.DISCHARGE) ? massFlowRate : -massFlowRate;
    }

    /**
     * Computes the volumetric thermal expansion coefficient from the equation of state.
     *
     * <p>
     * The real-gas thermal expansion coefficient is defined as:
     * </p>
     *
     * <pre>
     * beta = -(1 / rho) * (drho / dT)_P
     * </pre>
     *
     * <p>
     * At high pressures this can deviate significantly from the ideal-gas value 1/T, which directly affects the Grashof
     * number used in natural-convection correlations.
     * </p>
     *
     * @param phase The thermodynamic phase to evaluate
     * @param density Phase density [kg/m^3]
     * @param temperatureK Phase temperature [K]
     * @return Thermal expansion coefficient [1/K], falls back to 1/T if EoS derivative is unavailable
     */
    private double computeThermalExpansionCoeff(neqsim.thermo.phase.PhaseInterface phase, double density, double temperatureK) {
        try {
            // kg/(m^3 * K)
            double drhodT = phase.getdrhodT();
            if (Double.isFinite(drhodT) && density > 0.0) {
                double beta = -drhodT / density;
                // Sanity: beta should be positive for normal fluids and not excessively large
                if (beta > 0.0 && beta < 1.0) {
                    return beta;
                }
            }
        } catch (Exception e) {
            // EoS derivative not available; use ideal-gas approximation
        }
        return 1.0 / temperatureK;
    }

    /**
     * Calculates the internal heat transfer coefficient.
     *
     * @return Internal film coefficient [W/(m²*K)]
     */
    private double calculateInternalHeatTransferCoeff() {
        if (heatTransferType == HeatTransferType.ADIABATIC) {
            return 0.0;
        }
        if (!Double.isNaN(fixedInternalHTC)) {
            return fixedInternalHTC;
        }
        double L = (orientation == VesselOrientation.VERTICAL) ? vesselLength : vesselDiameter;
        double Twall = getWallTemperature();
        double Tfluid = thermoSystem.getTemperature();
        // Guard against non-physical temperatures from flash convergence issues
        if (Twall <= 0.0 || Tfluid <= 0.0 || !Double.isFinite(Twall) || !Double.isFinite(Tfluid)) {
            // Reasonable fallback [W/(m2*K)]
            return 5.0;
        }
        // Get fluid properties
        double k, Cp, mu, rho;
        try {
            // Assuming gas phase dominates
            k = thermoSystem.getPhase(0).getThermalConductivity();
            Cp = thermoSystem.getPhase(0).getCp() / thermoSystem.getPhase(0).getNumberOfMolesInPhase() / // J/(kg*K)
            thermoSystem.getPhase(0).getMolarMass();
            mu = thermoSystem.getPhase(0).getViscosity();
            rho = thermoSystem.getPhase(0).getDensity("kg/m3");
        } catch (Exception e) {
            // Fallback to typical gas values
            k = 0.02;
            Cp = 1000.0;
            mu = 1e-5;
            rho = 10.0;
        }
        // Guard against non-physical fluid properties
        if (k <= 0.0 || mu <= 0.0 || rho <= 0.0 || !Double.isFinite(k) || !Double.isFinite(mu) || !Double.isFinite(rho)) {
            return 5.0;
        }
        boolean isVertical = (orientation == VesselOrientation.VERTICAL);
        // Compute real-gas thermal expansion coefficient: beta = -(1/rho)*(drho/dT)_P
        double beta = computeThermalExpansionCoeff(thermoSystem.getPhase(0), rho, Tfluid);
        // Maximum physically reasonable HTC for gas [W/(m2*K)]
        double maxGasHtc = 500.0;
        try {
            double h;
            if (flowDirection == FlowDirection.FILLING) {
                double massFlowRate = Math.abs(calculateMassFlowRate());
                h = VesselHeatTransferCalculator.calculateMixedConvectionCoefficient(L, Twall, Tfluid, massFlowRate, orificeDiameter, vesselDiameter, k, Cp, mu, rho, isVertical, beta);
            } else {
                // During discharge the outflow jet creates internal circulation
                double massFlowRate = Math.abs(calculateMassFlowRate());
                h = VesselHeatTransferCalculator.calculateDischargeConvectionCoefficient(L, Twall, Tfluid, massFlowRate, orificeDiameter, vesselDiameter, k, Cp, mu, rho, isVertical, beta);
            }
            return Math.min(h, maxGasHtc);
        } catch (Exception e) {
            logger.warn("Internal HTC calculation failed, using fallback: " + e.getMessage());
            // Reasonable fallback [W/(m2*K)]
            return 5.0;
        }
    }

    /**
     * Calculates the gas phase heat transfer coefficient.
     *
     * @return Gas phase film coefficient [W/(m²*K)]
     */
    private double calculateGasHeatTransferCoeff() {
        if (heatTransferType == HeatTransferType.ADIABATIC) {
            return 0.0;
        }
        double L = (orientation == VesselOrientation.VERTICAL) ? vesselLength : vesselDiameter;
        double Twall = twoPhaseHeatTransfer ? gasWallTemperature : getWallTemperature();
        double Tfluid = thermoSystem.getTemperature();
        // Guard against non-physical temperatures
        if (Twall <= 0.0 || Tfluid <= 0.0 || !Double.isFinite(Twall) || !Double.isFinite(Tfluid)) {
            return 5.0;
        }
        // Get gas phase properties
        double k = 0.02, Cp = 1000.0, mu = 1e-5, rho = 10.0;
        try {
            for (int i = 0; i < thermoSystem.getNumberOfPhases(); i++) {
                if (thermoSystem.getPhase(i).getType().equals(neqsim.thermo.phase.PhaseType.GAS)) {
                    k = thermoSystem.getPhase(i).getThermalConductivity();
                    Cp = thermoSystem.getPhase(i).getCp() / thermoSystem.getPhase(i).getNumberOfMolesInPhase() / // J/(kg*K)
                    thermoSystem.getPhase(i).getMolarMass();
                    mu = thermoSystem.getPhase(i).getViscosity();
                    rho = thermoSystem.getPhase(i).getDensity("kg/m3");
                    break;
                }
            }
        } catch (Exception e) {
            // Use fallback values
        }
        // Guard against non-physical fluid properties
        if (k <= 0.0 || mu <= 0.0 || rho <= 0.0 || !Double.isFinite(k) || !Double.isFinite(mu) || !Double.isFinite(rho)) {
            return 5.0;
        }
        boolean isVertical = (orientation == VesselOrientation.VERTICAL);
        // Compute real-gas thermal expansion coefficient from gas phase
        // default ideal-gas fallback
        double beta = 1.0 / Tfluid;
        try {
            for (int i = 0; i < thermoSystem.getNumberOfPhases(); i++) {
                if (thermoSystem.getPhase(i).getType().equals(neqsim.thermo.phase.PhaseType.GAS)) {
                    beta = computeThermalExpansionCoeff(thermoSystem.getPhase(i), rho, Tfluid);
                    break;
                }
            }
        } catch (Exception e) {
            // Keep ideal-gas fallback
        }
        // Maximum physically reasonable HTC for gas [W/(m2*K)]
        double maxGasHtc = 500.0;
        try {
            double h;
            if (flowDirection == FlowDirection.FILLING) {
                double massFlowRate = Math.abs(calculateMassFlowRate());
                h = VesselHeatTransferCalculator.calculateMixedConvectionCoefficient(L, Twall, Tfluid, massFlowRate, orificeDiameter, vesselDiameter, k, Cp, mu, rho, isVertical, beta);
            } else {
                double massFlowRate = Math.abs(calculateMassFlowRate());
                h = VesselHeatTransferCalculator.calculateDischargeConvectionCoefficient(L, Twall, Tfluid, massFlowRate, orificeDiameter, vesselDiameter, k, Cp, mu, rho, isVertical, beta);
            }
            return Math.min(h, maxGasHtc);
        } catch (Exception e) {
            logger.warn("Gas HTC calculation failed, using fallback: " + e.getMessage());
            return 5.0;
        }
    }

    /**
     * Calculates the liquid phase heat transfer coefficient.
     *
     * <p>
     * Uses natural convection or nucleate boiling correlation depending on wall superheat.
     * </p>
     *
     * @return Liquid phase film coefficient [W/(m²*K)]
     */
    private double calculateLiquidHeatTransferCoeff() {
        if (heatTransferType == HeatTransferType.ADIABATIC) {
            return 0.0;
        }
        double L = (orientation == VesselOrientation.VERTICAL) ? vesselLength * calculateLiquidLevel() : vesselDiameter;
        if (L <= 0.01) {
            // Minimum characteristic length
            L = 0.01;
        }
        double Twall = twoPhaseHeatTransfer ? liquidWallTemperature : getWallTemperature();
        double Tfluid = thermoSystem.getTemperature();
        // Get liquid phase properties
        double k = 0.1, Cp = 2000.0, mu = 1e-3, rho = 500.0;
        // Assume at saturation for two-phase
        double satTemp = Tfluid;
        try {
            for (int i = 0; i < thermoSystem.getNumberOfPhases(); i++) {
                if (!thermoSystem.getPhase(i).getType().equals(neqsim.thermo.phase.PhaseType.GAS)) {
                    k = thermoSystem.getPhase(i).getThermalConductivity();
                    Cp = thermoSystem.getPhase(i).getCp() / thermoSystem.getPhase(i).getNumberOfMolesInPhase() / // J/(kg*K)
                    thermoSystem.getPhase(i).getMolarMass();
                    mu = thermoSystem.getPhase(i).getViscosity();
                    rho = thermoSystem.getPhase(i).getDensity("kg/m3");
                    break;
                }
            }
        } catch (Exception e) {
            // Use fallback values
        }
        boolean isVertical = (orientation == VesselOrientation.VERTICAL);
        // Use natural convection for liquid, potentially enhanced by boiling
        double hConv = VesselHeatTransferCalculator.calculateInternalFilmCoefficient(L, Twall, Tfluid, k, Cp, mu, rho, isVertical);
        // Check for boiling conditions (wall above saturation)
        if (Twall > satTemp + 1.0) {
            // Use wetted wall correlation (includes boiling)
            return VesselHeatTransferCalculator.calculateWettedWallFilmCoefficient(Twall, Tfluid, satTemp, L, k, Cp, mu, rho, isVertical);
        }
        return hConv;
    }

    /**
     * Calculates the specific enthalpy of the incoming gas during filling.
     *
     * <p>
     * If an inlet temperature is set, the enthalpy is computed at the inlet temperature and the current vessel pressure
     * using a clone of the feed fluid. Otherwise, the vessel gas enthalpy is used as a fallback.
     * </p>
     *
     * @return Specific enthalpy of incoming gas [J/kg]
     */
    private double calculateInletSpecificEnthalpy() {
        if (!Double.isNaN(inletTemperature) && inletFluid != null) {
            try {
                SystemInterface inletCalc = inletFluid.clone();
                inletCalc.setTemperature(inletTemperature);
                inletCalc.setPressure(thermoSystem.getPressure());
                inletCalc.init(0);
                inletCalc.init(1);
                ThermodynamicOperations opsInlet = new ThermodynamicOperations(inletCalc);
                opsInlet.TPflash();
                inletCalc.init(3);
                inletCalc.initPhysicalProperties(PhysicalPropertyType.MASS_DENSITY);
                // J
                double inletH = inletCalc.getEnthalpy();
                // kg
                double inletMass = inletCalc.getTotalNumberOfMoles() * inletCalc.getMolarMass();
                // J/kg
                return inletH / inletMass;
            } catch (Exception e) {
                logger.warn("Failed to compute inlet enthalpy at inlet temperature, " + "using vessel gas enthalpy: " + e.getMessage());
            }
        }
        // Fallback: use vessel gas specific enthalpy
        double mass = thermoSystem.getTotalNumberOfMoles() * thermoSystem.getMolarMass();
        if (mass > 0.0) {
            return thermoSystem.getEnthalpy() / mass;
        }
        return 0.0;
    }

    /**
     * Calculates the external heat transfer coefficient using natural convection correlations.
     *
     * <p>
     * Uses Churchill-Chu correlation for natural convection on a vertical or horizontal cylinder in still air. Air
     * properties are evaluated at the film temperature (average of outer wall and ambient temperatures).
     * </p>
     *
     * @return External heat transfer coefficient [W/(m2*K)]
     */
    private double calculateExternalHeatTransferCoefficient() {
        if (!calculateExternalHTC) {
            return externalHeatTransferCoeff;
        }
        double Twall_outer;
        if (wallModel != null && heatTransferType == HeatTransferType.TRANSIENT_WALL) {
            Twall_outer = wallModel.getOuterWallTemperature();
        } else {
            Twall_outer = wallTemperature;
        }
        // Guard against non-physical wall temperatures
        if (Twall_outer <= 0.0 || !Double.isFinite(Twall_outer) || ambientTemperature <= 0.0) {
            // Reasonable fallback for external natural convection
            return 5.0;
        }
        double deltaT = Math.abs(Twall_outer - ambientTemperature);
        if (deltaT < 0.1) {
            // Minimum natural convection in still air
            return 3.0;
        }
        double Tfilm = (Twall_outer + ambientTemperature) / 2.0;
        // Air properties at film temperature (approximate correlations)
        // Density from ideal gas law at 1 atm
        // kg/m3
        double rhoAir = 101325.0 * 0.0289 / (8.314 * Tfilm);
        // Dynamic viscosity (Sutherland's law approximation)
        double muAir = 1.716e-5 * Math.pow(Tfilm / 273.15, 1.5) * (273.15 + 110.4) / (Tfilm + 110.4);
        // Thermal conductivity of air
        double kAir = 0.0241 * Math.pow(Tfilm / 273.15, 0.81);
        // Specific heat of air
        // J/(kg*K), roughly constant
        double CpAir = 1005.0;
        // Thermal expansion coefficient (ideal gas)
        double beta = 1.0 / Tfilm;
        double L = (orientation == VesselOrientation.VERTICAL) ? vesselLength : vesselDiameter;
        boolean isVertical = (orientation == VesselOrientation.VERTICAL);
        // kinematic viscosity [m2/s]
        double nuAir = muAir / rhoAir;
        double Pr = VesselHeatTransferCalculator.calculatePrandtlNumber(CpAir, muAir, kAir);
        double Gr = VesselHeatTransferCalculator.calculateGrashofNumber(L, ambientTemperature, Twall_outer, beta, nuAir);
        double Ra = VesselHeatTransferCalculator.calculateRayleighNumber(Gr, Pr);
        double Nu;
        if (isVertical) {
            Nu = VesselHeatTransferCalculator.calculateNusseltVerticalSurface(Ra, Pr);
        } else {
            Nu = VesselHeatTransferCalculator.calculateNusseltHorizontalCylinder(Ra, Pr);
        }
        double hExt = Nu * kAir / L;
        // Clamp to reasonable range
        return Math.max(2.0, Math.min(hExt, 50.0));
    }

    /**
     * Calculates the heat transfer rate to the fluid.
     *
     * @return Heat rate [W] (positive = heat into fluid)
     */
    private double calculateHeatRate() {
        // Update external HTC if auto-calculation is enabled
        double hExternal = calculateExternalHeatTransferCoefficient();
        double Q = 0.0;
        switch(heatTransferType) {
            case ADIABATIC:
                Q = 0.0;
                break;
            case FIXED_Q:
                Q = fixedQ;
                break;
            case FIXED_U:
                double area = getWallArea();
                Q = fixedU * area * (ambientTemperature - thermoSystem.getTemperature());
                break;
            case CALCULATED:
            case TRANSIENT_WALL:
                if (twoPhaseHeatTransfer && thermoSystem.getNumberOfPhases() > 1) {
                    Q = calculateTwoPhaseHeatRate();
                } else {
                    double hInner = calculateInternalHeatTransferCoeff();
                    double wallArea = getWallArea();
                    double Twall = getWallTemperature();
                    Q = hInner * wallArea * (Twall - thermoSystem.getTemperature());
                }
                break;
            default:
                Q = 0.0;
        }
        // Add fire heat input if fire case is enabled (API 521)
        // Only for CONSTANT_FLUX mode (legacy). STEFAN_BOLTZMANN mode routes heat through the wall.
        if (fireCase && fireHeatFlux > 0 && fireModelType != FireModelType.STEFAN_BOLTZMANN) {
            double fireHeat = fireHeatFlux * wetSurfaceFraction * getWallArea();
            Q += fireHeat;
        }
        return Q;
    }

    /**
     * Calculates heat transfer rate for two-phase conditions.
     *
     * <p>
     * Computes separate heat transfer rates for the gas-wetted and liquid-wetted wall areas, using appropriate
     * correlations for each phase.
     * </p>
     *
     * @return Total heat rate [W] (positive = heat into fluid)
     */
    private double calculateTwoPhaseHeatRate() {
        double Tfluid = thermoSystem.getTemperature();
        // Heat from gas-wetted wall
        double hGas = calculateGasHeatTransferCoeff();
        double gasArea = getUnwettedWallArea();
        double TwallGas = twoPhaseHeatTransfer ? gasWallTemperature : getWallTemperature();
        double Qgas = hGas * gasArea * (TwallGas - Tfluid);
        // Heat from liquid-wetted wall
        double hLiquid = calculateLiquidHeatTransferCoeff();
        double liquidArea = getWettedWallArea();
        double TwallLiquid = twoPhaseHeatTransfer ? liquidWallTemperature : getWallTemperature();
        double Qliquid = hLiquid * liquidArea * (TwallLiquid - Tfluid);
        return Qgas + Qliquid;
    }

    /**
     * Gets the total inner wall surface area.
     *
     * @return Wall area [m²]
     */
    private double getWallArea() {
        // Cylindrical vessel with hemispherical ends
        // Cylinder lateral area = pi * D * L
        // Two hemispheres = one complete sphere = pi * D^2
        double cylinderArea = Math.PI * vesselDiameter * vesselLength;
        double hemisphereArea = Math.PI * vesselDiameter * vesselDiameter;
        return cylinderArea + hemisphereArea;
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initializes the vessel with the specified initial liquid level.
     *
     * <p>
     * This method adjusts the moles in each phase to match the target liquid and gas volumes based on the specified
     * initial liquid level fraction. Similar to the approach used in Separator.
     * </p>
     */
    private void initializeWithLiquidLevel() {
        // Calculate target liquid and gas volumes based on level
        double targetLiquidVolume = calculateLiquidVolumeFromLevel(initialLiquidLevel);
        double targetGasVolume = volume - targetLiquidVolume;
        if (targetLiquidVolume <= 0.0 || targetGasVolume <= 0.0) {
            // Can't have valid two-phase with specified level
            return;
        }
        thermoSystem.initPhysicalProperties(PhysicalPropertyType.MASS_DENSITY);
        // Scale moles in each phase to match target volumes
        for (int j = 0; j < thermoSystem.getNumberOfPhases(); j++) {
            // L to m³
            double currentPhaseVolume = thermoSystem.getPhase(j).getVolume() * 1e-5;
            double targetVolume;
            if (thermoSystem.getPhase(j).getType().equals(neqsim.thermo.phase.PhaseType.GAS)) {
                targetVolume = targetGasVolume;
            } else {
                targetVolume = targetLiquidVolume;
            }
            if (currentPhaseVolume > 0.0) {
                double relFact = targetVolume / currentPhaseVolume;
                for (int i = 0; i < thermoSystem.getPhase(j).getNumberOfComponents(); i++) {
                    double molesInPhase = thermoSystem.getPhase(j).getComponent(i).getNumberOfMolesInPhase();
                    thermoSystem.addComponent(i, (relFact - 1.0) * molesInPhase, j);
                }
            }
        }
        // Re-flash at constant T, P to equilibrate phases
        ThermodynamicOperations ops = new ThermodynamicOperations(thermoSystem);
        if (thermoSystem.getNumberOfComponents() > 1) {
            ops.TPflash();
        } else {
            // For pure components, preserve the vapor fraction from the feed
            // TPflash won't change phase distribution for pure components at saturation
            thermoSystem.setBeta(initialBeta);
        }
        thermoSystem.init(3);
        thermoSystem.initPhysicalProperties(PhysicalPropertyType.MASS_DENSITY);
    }

    /**
     * Calculates the liquid volume corresponding to a given liquid level fraction.
     *
     * @param levelFraction Liquid level fraction (0-1)
     * @return Liquid volume [m³]
     */
    private double calculateLiquidVolumeFromLevel(double levelFraction) {
        if (levelFraction <= 0.0) {
            return 0.0;
        }
        if (levelFraction >= 1.0) {
            return volume;
        }
        if (orientation == VesselOrientation.VERTICAL) {
            // Vertical cylinder: liquid volume is proportional to level
            return volume * levelFraction;
        } else {
            // Horizontal cylinder: liquid volume from segment formula
            // V_liquid / V_total = (1/pi) * [arccos(1-2*h) - (1-2*h)*sqrt(4*h - 4*h^2)]
            // where h is the level fraction (height/diameter)
            double h = levelFraction;
            double term1 = 1.0 - 2.0 * h;
            double sqrtTerm = Math.sqrt(Math.max(0, 4.0 * h - 4.0 * h * h));
            double volumeFraction = (Math.acos(term1) - term1 * sqrtTerm) / Math.PI;
            return volume * volumeFraction;
        }
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Records the current state to history arrays.
     *
     * @param massFlowRate Current mass flow rate [kg/s]
     * @param heatRate Current heat rate [W]
     */
    private void recordState(double massFlowRate, double heatRate) {
        timeHistory.add(currentTime);
        pressureHistory.add(getPressure());
        temperatureHistory.add(getTemperature());
        massHistory.add(getMass());
        wallTemperatureHistory.add(getWallTemperature());
        massFlowHistory.add(massFlowRate);
        heatRateHistory.add(heatRate);
        // Two-phase specific data
        if (twoPhaseHeatTransfer) {
            gasWallTemperatureHistory.add(getGasWallTemperature());
            liquidWallTemperatureHistory.add(getLiquidWallTemperature());
            liquidLevelHistory.add(calculateLiquidLevel());
        }
    }

    /**
     * Updates the outlet stream with current conditions.
     */
    private void updateOutletStream() {
        SystemInterface outSystem = thermoSystem.clone();
        outSystem.setPressure(backPressure / 1e5);
        ThermodynamicOperations ops = new ThermodynamicOperations(outSystem);
        try {
            // Isenthalpic expansion through orifice
            ops.PHflash(thermoSystem.getEnthalpy() / thermoSystem.getTotalNumberOfMoles(), 0);
        } catch (Exception e) {
            logger.warn("Outlet flash failed: " + e.getMessage());
        }
        outletStream.setThermoSystem(outSystem);
        outletStream.setFlowRate(Math.abs(calculateMassFlowRate()), "kg/sec");
    }

    public double getVentTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVaporFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInternalEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // SIMULATION HELPERS AND VALIDATION
    // ============================================================================
    /**
     * Result object containing simulation history data.
     *
     * <p>
     * This provides a structured way to access all simulation results after running
     * {@link #runSimulation(double, double)}.
     * </p>
     */
    public static class SimulationResult {

        private final List<Double> time;

        private final List<Double> pressure;

        private final List<Double> temperature;

        private final List<Double> mass;

        private final List<Double> wallTemperature;

        private final List<Double> massFlowRate;

        private final List<Double> gasWallTemperature;

        private final List<Double> liquidWallTemperature;

        private final List<Double> liquidLevel;

        private final double endTime;

        private final double timeStep;

        SimulationResult(List<Double> time, List<Double> pressure, List<Double> temperature, List<Double> mass, List<Double> wallTemperature, List<Double> massFlowRate, List<Double> gasWallTemperature, List<Double> liquidWallTemperature, List<Double> liquidLevel, double endTime, double timeStep) {
            this.time = time;
            this.pressure = pressure;
            this.temperature = temperature;
            this.mass = mass;
            this.wallTemperature = wallTemperature;
            this.massFlowRate = massFlowRate;
            this.gasWallTemperature = gasWallTemperature;
            this.liquidWallTemperature = liquidWallTemperature;
            this.liquidLevel = liquidLevel;
            this.endTime = endTime;
            this.timeStep = timeStep;
        }

        public List<Double> getTime() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getMass() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getWallTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getMassFlowRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getGasWallTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getLiquidWallTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Double> getLiquidLevel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEndTime() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTimeStep() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int size() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInitialPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFinalPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInitialTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFinalTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMassDischarged() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMassDischargedFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMinTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMinWallTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public SimulationResult runSimulation(double endTime, double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationResult runSimulation(double endTime, double dt, int recordInterval) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void validate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> validateWithWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface createTwoPhaseFluid(String componentName, double temperature, double vaporFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface createTwoPhaseFluidAtPressure(String componentName, double pressure, double vaporFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================================
    // Export and Analysis Methods
    // ================================================================================
    public String exportToCSV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String exportToJSON() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================================
    // Orifice Sizing and Optimization Methods
    // ================================================================================
    public double calculateRequiredOrificeDiameter(double targetTime, double pressureReduction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] runOrificeSensitivity(double[] orificeSizes, double targetPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================================
    // Two-Phase Flow Analysis
    // ================================================================================
    public boolean hasLiquidRainout() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletLiquidFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakOutletLiquidFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlareHeaderVelocity(double headerDiameter, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlareHeaderMach(double headerDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================================
    // Hydrate and CO2 Freezing Risk Assessment
    // ================================================================================
    public double getHydrateFormationTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrateFormationTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasHydrateRisk() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydrateSubcooling(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxHydrateSubcoolingDuringBlowdown() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2FreezingTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2FreezingTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasCO2FreezingRisk() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2FreezingSubcooling() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.Map<String, String> assessFlowAssuranceRisks() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
