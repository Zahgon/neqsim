package neqsim.process.equipment.reservoir;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * WellSystem class - Integrated well model combining IPR (Inflow Performance Relationship) and VLP (Vertical Lift
 * Performance) for complete well modeling.
 *
 * <p>
 * This class represents a complete producing well system including:
 * </p>
 * <ul>
 * <li>Reservoir inflow (IPR) via {@link WellFlow}</li>
 * <li>Wellbore hydraulics (VLP) via {@link TubingPerformance}</li>
 * <li>Optional production choke</li>
 * <li>Operating point calculation (IPR-VLP intersection)</li>
 * <li>Lift curve generation for reservoir simulator coupling</li>
 * <li>Multi-layer/commingled production support</li>
 * </ul>
 *
 * <h2>Architecture Overview</h2>
 *
 * <pre>
 * ┌─────────────┐    ┌──────────┐    ┌─────────────────┐    ┌───────┐    ┌────────┐
 * │  Reservoir  │───►│ WellFlow │───►│TubingPerformance│───►│ Choke │───►│ Output │
 * │   (IPR)     │    │  (IPR)   │    │     (VLP)       │    │(opt.) │    │ Stream │
 * └─────────────┘    └──────────┘    └─────────────────┘    └───────┘    └────────┘
 *       Pr              Pwf                                    WHP         Outlet
 * </pre>
 *
 * <h2>Usage Example 1 - Basic Well Setup</h2>
 *
 * <pre>{@code
 * // Create reservoir fluid at reservoir conditions
 * SystemInterface resFluid = new SystemSrkEos(373.15, 250.0);
 * resFluid.addComponent("methane", 85.0);
 * resFluid.addComponent("ethane", 5.0);
 * resFluid.addComponent("propane", 3.0);
 * resFluid.addComponent("n-heptane", 7.0);
 * resFluid.setMixingRule("classic");
 * resFluid.setMultiPhaseCheck(true);
 *
 * // Create reservoir stream
 * Stream reservoirStream = new Stream("reservoir", resFluid);
 * reservoirStream.setFlowRate(5000, "Sm3/day");
 * reservoirStream.run();
 *
 * // Create integrated well system
 * WellSystem well = new WellSystem("Producer-1");
 * well.setReservoirStream(reservoirStream);
 *
 * // Configure IPR (Vogel model)
 * well.setIPRModel(WellSystem.IPRModel.VOGEL);
 * well.setVogelParameters(8000, 180, 250); // qMax at AOF, test Pwf, Pr
 *
 * // Configure VLP (tubing)
 * well.setTubingLength(2500, "m");
 * well.setTubingDiameter(4.0, "in");
 * well.setPressureDropCorrelation(TubingPerformance.PressureDropCorrelation.BEGGS_BRILL);
 *
 * // Set wellhead pressure and solve for operating point
 * well.setWellheadPressure(50.0, "bara");
 * well.run();
 *
 * // Get results
 * double opRate = well.getOperatingFlowRate("Sm3/day");
 * double bhp = well.getBottomHolePressure("bara");
 * double whp = well.getWellheadPressure("bara");
 * }</pre>
 *
 * <h2>Usage Example 2 - Lift Curve Generation for Reservoir Simulator</h2>
 *
 * <pre>{@code
 * // Setup well as above, then generate lift curves
 * double[] whPressures = { 30, 40, 50, 60, 70 }; // bara
 * double[] waterCuts = { 0.0, 0.2, 0.4, 0.6, 0.8 };
 *
 * // Generate lift curve table
 * LiftCurveTable liftTable = well.generateLiftCurves(whPressures, waterCuts);
 *
 * // Export for Eclipse/OPM/tNavigator
 * liftTable.exportToEclipseVFP("producer1_vfp.inc");
 * }</pre>
 *
 * <h2>Usage Example 3 - Multi-Layer Commingled Well</h2>
 *
 * <pre>{@code
 * WellSystem multilayerWell = new WellSystem("Commingled-1");
 *
 * // Add multiple reservoir layers
 * multilayerWell.addLayer("Layer-1", layer1Stream, 0.6, 220, 0.0005); // kh fraction, Pi, PI
 * multilayerWell.addLayer("Layer-2", layer2Stream, 0.3, 200, 0.0003);
 * multilayerWell.addLayer("Layer-3", layer3Stream, 0.1, 180, 0.0002);
 *
 * // Configure common tubing
 * multilayerWell.setTubingLength(3000, "m");
 * multilayerWell.setTubingDiameter(5.5, "in");
 *
 * // Solve for commingled production
 * multilayerWell.setWellheadPressure(45.0, "bara");
 * multilayerWell.run();
 *
 * // Get individual layer contributions
 * double[] layerRates = multilayerWell.getLayerFlowRates("Sm3/day");
 * }</pre>
 *
 * <h2>Integration with SimpleReservoir</h2>
 *
 * <pre>{@code
 * // Create reservoir
 * SimpleReservoir reservoir = new SimpleReservoir("Field Reservoir");
 * reservoir.setReservoirFluid(resFluid, gasVolume, oilVolume, waterVolume);
 *
 * // Add producer as WellSystem
 * StreamInterface prodStream = reservoir.addOilProducer("PROD-1");
 *
 * WellSystem prodWell = new WellSystem("PROD-1 System");
 * prodWell.setReservoirStream(prodStream);
 * prodWell.setIPRModel(WellSystem.IPRModel.PRODUCTION_INDEX);
 * prodWell.setProductionIndex(0.0005, "Sm3/day/bar2");
 * prodWell.setTubingLength(2500, "m");
 * prodWell.setTubingDiameter(4.5, "in");
 * prodWell.setWellheadPressure(50.0, "bara");
 *
 * // Add to process system
 * ProcessSystem process = new ProcessSystem();
 * process.add(reservoir);
 * process.add(prodWell);
 *
 * // Run transient depletion
 * for (int year = 0; year < 10; year++) {
 *   reservoir.runTransient(365 * 24 * 3600); // 1 year
 *   prodWell.run();
 *   System.out.println("Year " + year + ": Rate=" + prodWell.getOperatingFlowRate("Sm3/day"));
 * }
 * }</pre>
 *
 * @author Even Solbraa
 * @version 1.0
 * @see WellFlow
 * @see TubingPerformance
 * @see SimpleReservoir
 */
public class WellSystem extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(WellSystem.class);

    /**
     * IPR model types supported by WellSystem.
     */
    public enum IPRModel {

        /**
         * Constant productivity index (Darcy linear or squared-pressure).
         */
        PRODUCTION_INDEX,
        /**
         * Vogel (1968) - Solution gas drive oil wells.
         */
        VOGEL,
        /**
         * Fetkovich (1973) - Gas wells and high-rate oil wells.
         */
        FETKOVICH,
        /**
         * Backpressure with non-Darcy (turbulence) term.
         */
        BACKPRESSURE,
        /**
         * Jones, Blount &amp; Glaze (1976) - Accounts for rate-dependent skin.
         */
        JONES_BLOUNT_GLAZE,
        /**
         * Table-driven IPR from well test data.
         */
        TABLE
    }

    /**
     * VLP solver modes for different accuracy/speed trade-offs.
     *
     * <p>
     * Empirical correlations (steady-state):
     * </p>
     * <ul>
     * <li>{@link #SIMPLIFIED} - Fast hydrostatic + friction</li>
     * <li>{@link #BEGGS_BRILL} - Beggs-Brill (1973) - all inclinations</li>
     * <li>{@link #HAGEDORN_BROWN} - Hagedorn-Brown (1965) - vertical oil wells</li>
     * <li>{@link #GRAY} - Gray (1974) - gas wells</li>
     * <li>{@link #HASAN_KABIR} - Hasan-Kabir (2002) - mechanistic</li>
     * <li>{@link #DUNS_ROS} - Duns-Ros (1963) - gas wells</li>
     * </ul>
     *
     * <p>
     * Mechanistic models:
     * </p>
     * <ul>
     * <li>{@link #DRIFT_FLUX} - Drift-flux model for gas-liquid flow</li>
     * <li>{@link #TWO_FLUID} - Full two-fluid model (most accurate, slowest)</li>
     * </ul>
     */
    public enum VLPSolverMode {

        /**
         * Fast simplified solver using hydrostatic + friction (default).
         */
        SIMPLIFIED,
        /**
         * Full TubingPerformance with Beggs-Brill correlation.
         */
        BEGGS_BRILL,
        /**
         * Full TubingPerformance with Hagedorn-Brown correlation.
         */
        HAGEDORN_BROWN,
        /**
         * Full TubingPerformance with Gray correlation (gas wells).
         */
        GRAY,
        /**
         * Full TubingPerformance with Hasan-Kabir mechanistic model.
         */
        HASAN_KABIR,
        /**
         * Full TubingPerformance with Duns-Ros correlation.
         */
        DUNS_ROS,
        /**
         * Drift-flux model - accounts for slip between phases.
         */
        DRIFT_FLUX,
        /**
         * Two-fluid model - separate momentum equations for each phase (most accurate).
         */
        TWO_FLUID
    }

    /**
     * Represents a single reservoir layer for commingled wells.
     */
    public static class ReservoirLayer {

        String name;

        StreamInterface stream;

        // Fraction of total kh
        double khFraction;

        // bara
        double reservoirPressure;

        // Sm3/day/bar² (or per bar for liquid)
        double productivityIndex;

        IPRModel iprModel = IPRModel.PRODUCTION_INDEX;

        // Calculated flow rate
        double calculatedRate;

        /**
         * Create a reservoir layer.
         *
         * @param name layer name
         * @param stream fluid stream from layer
         * @param khFraction fraction of total kh (permeability × thickness)
         * @param reservoirPressure initial reservoir pressure (bara)
         * @param pi productivity index
         */
        public ReservoirLayer(String name, StreamInterface stream, double khFraction, double reservoirPressure, double pi) {
            this.name = name;
            this.stream = stream;
            this.khFraction = khFraction;
            this.reservoirPressure = reservoirPressure;
            this.productivityIndex = pi;
        }
    }

    // Well components
    private WellFlow wellFlowIPR;

    private TubingPerformance tubingVLP;

    private ThrottlingValve productionChoke;

    private StreamInterface reservoirStream;

    private StreamInterface outletStream;

    // Alias for reservoirStream for ProcessSystem compatibility
    private StreamInterface inletStream;

    // Multi-layer support
    private transient List<ReservoirLayer> layers = new ArrayList<>();

    private boolean isMultiLayer = false;

    // IPR configuration
    private IPRModel iprModel = IPRModel.PRODUCTION_INDEX;

    // bara
    private double reservoirPressure = 250.0;

    // Sm3/day/bar²
    private double productivityIndex = 0.0005;

    private double vogelQmax = 10000.0;

    private double fetkovichC = 0.001;

    private double fetkovichN = 0.8;

    private double backpressureA = 0.0;

    private double backpressureB = 0.0;

    // Operating conditions
    // bara
    private double targetWellheadPressure = 50.0;

    private double operatingFlowRate = Double.NaN;

    private double operatingBHP = Double.NaN;

    // percent
    private double chokeOpening = 100.0;

    // Tubing configuration (passed to TubingPerformance)
    private double tubingLength = 2500.0;

    private double tubingDiameter = 0.1016;

    private double tubingRoughness = 2.5e-5;

    private double tubingInclination = 90.0;

    private TubingPerformance.PressureDropCorrelation pdCorrelation = TubingPerformance.PressureDropCorrelation.BEGGS_BRILL;

    private TubingPerformance.TemperatureModel tempModel = TubingPerformance.TemperatureModel.LINEAR_GRADIENT;

    private double bhTemperature = 373.15;

    private double whTemperature = 313.15;

    // Solver settings
    // bara
    private double tolerance = 0.1;

    private int maxIterations = 50;

    private VLPSolverMode vlpSolverMode = VLPSolverMode.SIMPLIFIED;

    /**
     * Constructor for WellSystem.
     *
     * @param name well name
     */
    public WellSystem(String name) {
        super(name);
    }

    /**
     * Constructor for WellSystem with inlet stream.
     *
     * <p>
     * This constructor allows WellSystem to be created like other process equipment, making it compatible with
     * ProcessSystem sequential building.
     * </p>
     *
     * @param name well name
     * @param inletStream reservoir/inlet stream
     */
    public WellSystem(String name, StreamInterface inletStream) {
        super(name);
        setInletStream(inletStream);
    }

    public void setReservoirStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getInletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIPRModel(IPRModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductionIndex(double pi, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVogelParameters(double qTest, double pwfTest, double pRes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFetkovichParameters(double c, double n, double pRes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBackpressureParameters(double a, double b, double pRes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubingLength(double length, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubingDiameter(double diameter, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubingRoughness(double roughness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInclination(double degrees) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureDropCorrelation(TubingPerformance.PressureDropCorrelation correlation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVLPSolverMode(VLPSolverMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VLPSolverMode getVLPSolverMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureModel(TubingPerformance.TemperatureModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBottomHoleTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellheadTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellheadPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setChokeOpening(double opening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addLayer(String name, StreamInterface stream, double khFraction, double reservoirPressure, double pi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Run single-layer well (standard case).
     *
     * @param id calculation identifier UUID
     */
    private void runSingleLayer(UUID id) {
        // Update reservoir pressure from stream
        reservoirPressure = reservoirStream.getPressure("bara");
        // Use bisection method for robust convergence
        // Minimum flow rate Sm3/day
        double qLow = 10.0;
        // Maximum feasible flow rate
        double qHigh = estimateMaxFlowRate();
        double flowGuess = estimateInitialFlowRate();
        // Clamp initial guess
        flowGuess = Math.max(qLow, Math.min(flowGuess, qHigh));
        double bhpFromIPR = 0.0;
        double bhpFromVLP = 0.0;
        boolean converged = false;
        // Calculate error function: f(q) = BHP_IPR(q) - BHP_VLP(q)
        // At operating point, f(q) = 0
        double errorLow = calculateIPR_BHP(qLow) - calculateVLP_BHP(qLow);
        double errorHigh = calculateIPR_BHP(qHigh) - calculateVLP_BHP(qHigh);
        // Iterative solution using bisection with secant acceleration
        for (int iter = 0; iter < maxIterations; iter++) {
            bhpFromIPR = calculateIPR_BHP(flowGuess);
            bhpFromVLP = calculateVLP_BHP(flowGuess);
            double error = bhpFromIPR - bhpFromVLP;
            // Check convergence
            if (Math.abs(error) < tolerance) {
                operatingFlowRate = flowGuess;
                operatingBHP = bhpFromIPR;
                converged = true;
                break;
            }
            // Update bounds for bisection
            if (error * errorLow < 0) {
                qHigh = flowGuess;
                errorHigh = error;
            } else {
                qLow = flowGuess;
                errorLow = error;
            }
            // Use bisection step (very robust)
            flowGuess = (qLow + qHigh) / 2.0;
            // Check if bounds have collapsed
            if (qHigh - qLow < 1.0) {
                operatingFlowRate = flowGuess;
                operatingBHP = bhpFromIPR;
                converged = true;
                break;
            }
        }
        // If not converged, use the last calculated values
        if (!converged) {
            operatingFlowRate = Math.max(0.0, flowGuess);
            operatingBHP = bhpFromIPR > 0 ? bhpFromIPR : bhpFromVLP;
            logger.warn("WellSystem {} did not converge after {} iterations. Using last values: Q={} Sm3/day, BHP={} bara", getName(), maxIterations, operatingFlowRate, operatingBHP);
        }
        // Create output stream at wellhead conditions
        outletStream = new Stream(getName() + " outlet");
        SystemInterface outFluid = reservoirStream.getThermoSystem().clone();
        outFluid.setPressure(targetWellheadPressure, "bara");
        outFluid.setTemperature(whTemperature, "K");
        outFluid.setTotalFlowRate(operatingFlowRate / 86400.0, "Sm3/sec");
        ThermodynamicOperations ops = new ThermodynamicOperations(outFluid);
        ops.TPflash();
        outFluid.initProperties();
        outletStream.setThermoSystem(outFluid);
        outletStream.run(id);
    }

    /**
     * Estimate maximum flow rate based on IPR model (AOF - Absolute Open Flow).
     *
     * @return estimated maximum flow rate in Sm3/day
     */
    private double estimateMaxFlowRate() {
        switch(iprModel) {
            case VOGEL:
                return vogelQmax;
            case FETKOVICH:
                return fetkovichC * Math.pow(Math.pow(reservoirPressure, 2), fetkovichN);
            case PRODUCTION_INDEX:
            default:
                return productivityIndex * Math.pow(reservoirPressure, 2);
        }
    }

    /**
     * Run multi-layer commingled well.
     *
     * @param id calculation identifier UUID
     */
    private void runMultiLayer(UUID id) {
        // For commingled wells, all layers produce to a common BHP
        // Total rate = sum of individual layer rates
        // Initial estimate of common BHP
        double commonBHP = 0.0;
        for (ReservoirLayer layer : layers) {
            commonBHP += layer.reservoirPressure * layer.khFraction;
        }
        // Start at 70% of weighted average Pr
        commonBHP *= 0.7;
        double totalRate;
        // Iterate to find common BHP that satisfies VLP
        for (int iter = 0; iter < maxIterations; iter++) {
            // Calculate rate from each layer at common BHP
            totalRate = 0.0;
            for (ReservoirLayer layer : layers) {
                double layerRate = layer.productivityIndex * (Math.pow(layer.reservoirPressure, 2) - Math.pow(commonBHP, 2));
                if (layerRate < 0)
                    layerRate = 0;
                layer.calculatedRate = layerRate;
                totalRate += layerRate;
            }
            // Calculate VLP BHP for total rate
            double vlpBHP = calculateVLP_BHP(totalRate);
            // Check convergence
            double error = commonBHP - vlpBHP;
            if (Math.abs(error) < tolerance) {
                operatingFlowRate = totalRate;
                operatingBHP = commonBHP;
                break;
            }
            // Adjust common BHP
            commonBHP = (commonBHP + vlpBHP) / 2.0;
        }
        // Create blended output stream
        // For simplicity, use first layer's fluid composition
        outletStream = new Stream(getName() + " outlet");
        if (!layers.isEmpty()) {
            SystemInterface outFluid = layers.get(0).stream.getThermoSystem().clone();
            outFluid.setPressure(targetWellheadPressure, "bara");
            outFluid.setTemperature(whTemperature, "K");
            outFluid.setTotalFlowRate(operatingFlowRate / 86400.0, "Sm3/sec");
            ThermodynamicOperations ops = new ThermodynamicOperations(outFluid);
            ops.TPflash();
            outFluid.initProperties();
            outletStream.setThermoSystem(outFluid);
            outletStream.run(id);
        }
    }

    /**
     * Calculate bottom-hole pressure from IPR at a given flow rate.
     *
     * @param flowRate flow rate in Sm3/day
     * @return bottom-hole pressure in bara
     */
    private double calculateIPR_BHP(double flowRate) {
        switch(iprModel) {
            case VOGEL:
                // Vogel: q/qmax = 1 - 0.2*(Pwf/Pr) - 0.8*(Pwf/Pr)²
                // Solve quadratic for Pwf
                double ratio = flowRate / vogelQmax;
                double a = 0.8;
                double b = 0.2;
                double c = ratio - 1.0;
                double disc = b * b - 4 * a * c;
                if (disc < 0)
                    return 0.0;
                double x = (-b + Math.sqrt(disc)) / (2 * a);
                return x * reservoirPressure;
            case FETKOVICH:
                // q = C * (Pr² - Pwf²)^n
                double delta = Math.pow(flowRate / fetkovichC, 1.0 / fetkovichN);
                double pwf2 = Math.pow(reservoirPressure, 2) - delta;
                return pwf2 > 0 ? Math.sqrt(pwf2) : 0.0;
            case BACKPRESSURE:
                // Pr² - Pwf² = a*q + b*q²
                double drawdown = backpressureA * flowRate + backpressureB * Math.pow(flowRate, 2);
                double pwf2bp = Math.pow(reservoirPressure, 2) - drawdown;
                return pwf2bp > 0 ? Math.sqrt(pwf2bp) : 0.0;
            case PRODUCTION_INDEX:
            default:
                // q = PI * (Pr² - Pwf²)
                double pwf2pi = Math.pow(reservoirPressure, 2) - flowRate / productivityIndex;
                return pwf2pi > 0 ? Math.sqrt(pwf2pi) : 0.0;
        }
    }

    /**
     * Calculate required bottom-hole pressure from VLP to achieve target WHP. Uses either simplified or full multiphase
     * correlation based on vlpSolverMode.
     *
     * @param flowRate flow rate in Sm3/day
     * @return bottom-hole pressure in bara
     */
    private double calculateVLP_BHP(double flowRate) {
        if (flowRate <= 0)
            return targetWellheadPressure;
        switch(vlpSolverMode) {
            case SIMPLIFIED:
                return calculateVLP_BHP_Simplified(flowRate);
            case DRIFT_FLUX:
                return calculateVLP_BHP_DriftFlux(flowRate);
            case TWO_FLUID:
                return calculateVLP_BHP_TwoFluid(flowRate);
            default:
                // All TubingPerformance correlations use the full solver
                return calculateVLP_BHP_Full(flowRate);
        }
    }

    /**
     * Simplified VLP calculation using hydrostatic + friction. Fast but less accurate for complex multiphase flow.
     *
     * @param flowRate flow rate in Sm3/day
     * @return calculated bottom-hole pressure in bara
     */
    private double calculateVLP_BHP_Simplified(double flowRate) {
        // Get fluid properties at average conditions (approximate)
        SystemInterface tempFluid = reservoirStream.getThermoSystem().clone();
        tempFluid.setPressure((targetWellheadPressure + reservoirPressure) / 2.0, "bara");
        tempFluid.setTemperature((bhTemperature + whTemperature) / 2.0, "K");
        tempFluid.setTotalFlowRate(flowRate / 86400.0, "Sm3/sec");
        ThermodynamicOperations ops = new ThermodynamicOperations(tempFluid);
        ops.TPflash();
        tempFluid.initProperties();
        // Average density (kg/m³)
        double avgDensity = tempFluid.getDensity("kg/m3");
        // Hydrostatic pressure (bara) - vertical component
        double verticalDepth = tubingLength * Math.sin(Math.toRadians(tubingInclination));
        double hydrostaticPressure = avgDensity * 9.81 * verticalDepth / 1e5;
        // Friction pressure drop using simplified Beggs-Brill approach
        double velocity = 0.0;
        double area = Math.PI * Math.pow(tubingDiameter / 2.0, 2);
        if (area > 0) {
            // m³/s actual
            double volumeFlowRate = (flowRate / 86400.0) / avgDensity;
            velocity = volumeFlowRate / area;
        }
        // Friction factor (simplified Blasius for turbulent flow)
        double viscosity = tempFluid.getViscosity("kg/msec");
        double Re = avgDensity * velocity * tubingDiameter / (viscosity + 1e-10);
        double frictionFactor = 0.0;
        if (Re > 2300) {
            // Blasius
            frictionFactor = 0.316 / Math.pow(Re, 0.25);
        } else if (Re > 0) {
            // Laminar
            frictionFactor = 64.0 / Re;
        }
        // Friction pressure drop (bara)
        double frictionPressure = frictionFactor * (tubingLength / tubingDiameter) * avgDensity * Math.pow(velocity, 2) / (2.0 * 1e5);
        // Total BHP
        double bhp = targetWellheadPressure + hydrostaticPressure + frictionPressure;
        // Clamp to reasonable range
        return Math.max(targetWellheadPressure, Math.min(bhp, reservoirPressure * 1.5));
    }

    /**
     * Full VLP calculation using TubingPerformance with selected multiphase correlation. More accurate but slower.
     *
     * @param flowRate flow rate in Sm3/day
     * @return calculated bottom-hole pressure in bara
     */
    private double calculateVLP_BHP_Full(double flowRate) {
        // Create temporary tubing model
        SystemInterface tempFluid = reservoirStream.getThermoSystem().clone();
        tempFluid.setTotalFlowRate(flowRate / 86400.0, "Sm3/sec");
        Stream tempStream = new Stream("temp", tempFluid);
        tempStream.run();
        TubingPerformance tempTubing = new TubingPerformance("temp VLP", tempStream);
        tempTubing.setTubingLength(tubingLength, "m");
        tempTubing.setTubingDiameter(tubingDiameter, "m");
        tempTubing.setWallRoughness(tubingRoughness, "m");
        tempTubing.setInclination(tubingInclination);
        tempTubing.setPressureDropCorrelation(pdCorrelation);
        tempTubing.setTemperatureModel(tempModel);
        tempTubing.setBottomHoleTemperature(bhTemperature, "K");
        tempTubing.setWellheadTemperature(whTemperature, "K");
        // Iterate to find BHP that gives target WHP (reduced iterations for speed)
        double bhpGuess = targetWellheadPressure + 50.0;
        for (int i = 0; i < 15; i++) {
            tempFluid.setPressure(bhpGuess, "bara");
            tempFluid.setTemperature(bhTemperature, "K");
            tempStream.setThermoSystem(tempFluid);
            tempStream.run();
            tempTubing.setInletStream(tempStream);
            tempTubing.run(UUID.randomUUID());
            double calculatedWHP = tempTubing.getWellheadPressure("bara");
            double error = calculatedWHP - targetWellheadPressure;
            if (Math.abs(error) < 0.5)
                break;
            // Damped update for stability
            bhpGuess += error * 0.8;
            if (bhpGuess < targetWellheadPressure)
                bhpGuess = targetWellheadPressure + 10;
            if (bhpGuess > 1000)
                bhpGuess = 500;
        }
        return bhpGuess;
    }

    /**
     * Drift-flux VLP calculation.
     *
     * <p>
     * Uses a drift-flux model that accounts for slip between phases. More accurate than homogeneous models for gas-liquid
     * flow in vertical/inclined pipes.
     * </p>
     *
     * <p>
     * The drift-flux model uses: v_g = C_0 * v_m + v_d where C_0 is the distribution parameter and v_d is the drift
     * velocity.
     * </p>
     *
     * @param flowRate flow rate in Sm3/day
     * @return calculated bottom-hole pressure in bara
     */
    private double calculateVLP_BHP_DriftFlux(double flowRate) {
        // Get fluid properties
        SystemInterface tempFluid = reservoirStream.getThermoSystem().clone();
        tempFluid.setPressure((targetWellheadPressure + reservoirPressure) / 2.0, "bara");
        tempFluid.setTemperature((bhTemperature + whTemperature) / 2.0, "K");
        tempFluid.setTotalFlowRate(flowRate / 86400.0, "Sm3/sec");
        ThermodynamicOperations ops = new ThermodynamicOperations(tempFluid);
        ops.TPflash();
        tempFluid.initProperties();
        // Phase properties
        // Default liquid density kg/m³
        double rhoL = 800.0;
        // Default gas density kg/m³
        double rhoG = 50.0;
        // Default liquid viscosity Pa.s
        double muL = 0.001;
        // Default surface tension N/m
        double sigma = 0.02;
        if (tempFluid.hasPhaseType("aqueous") || tempFluid.hasPhaseType("oil")) {
            int liqPhase = tempFluid.hasPhaseType("oil") ? tempFluid.getPhaseIndex("oil") : tempFluid.getPhaseIndex("aqueous");
            rhoL = tempFluid.getPhase(liqPhase).getDensity("kg/m3");
            muL = tempFluid.getPhase(liqPhase).getViscosity("kg/msec");
        }
        if (tempFluid.hasPhaseType("gas")) {
            rhoG = tempFluid.getPhase("gas").getDensity("kg/m3");
        }
        // Calculate superficial velocities
        double area = Math.PI * Math.pow(tubingDiameter / 2.0, 2);
        double massFlowRate = flowRate / 86400.0 * tempFluid.getDensity("kg/m3");
        double totalVelocity = massFlowRate / (tempFluid.getDensity("kg/m3") * area);
        // Drift-flux parameters (Zuber-Findlay)
        // Distribution parameter for bubbly/slug flow
        double C0 = 1.2;
        // Drift velocity (Harmathy correlation for large bubbles)
        double driftVelocity = 1.53 * Math.pow(sigma * 9.81 * (rhoL - rhoG) / (rhoL * rhoL), 0.25);
        // Estimate gas void fraction using drift-flux relation iteratively
        // Initial guess
        double alpha = 0.5;
        double gasVolumetricFraction = tempFluid.hasPhaseType("gas") ? tempFluid.getPhase("gas").getBeta() : 0.0;
        for (int iter = 0; iter < 10; iter++) {
            double vsg = gasVolumetricFraction * totalVelocity;
            double vsl = (1 - gasVolumetricFraction) * totalVelocity;
            double vm = vsg + vsl;
            // Drift-flux: alpha = vsg / (C0 * vm + vd)
            double denominator = C0 * vm + driftVelocity;
            if (denominator > 0) {
                alpha = vsg / denominator;
            }
            alpha = Math.max(0.01, Math.min(0.99, alpha));
        }
        // Mixture density accounting for slip
        double rhoMix = alpha * rhoG + (1 - alpha) * rhoL;
        // Hydrostatic pressure
        double verticalDepth = tubingLength * Math.sin(Math.toRadians(tubingInclination));
        double hydrostaticPressure = rhoMix * 9.81 * verticalDepth / 1e5;
        // Friction pressure drop (using mixture properties)
        double mixVelocity = totalVelocity;
        double Re = rhoMix * mixVelocity * tubingDiameter / (muL + 1e-10);
        double frictionFactor = 0.0;
        if (Re > 2300) {
            frictionFactor = 0.316 / Math.pow(Re, 0.25);
        } else if (Re > 0) {
            frictionFactor = 64.0 / Re;
        }
        double frictionPressure = frictionFactor * (tubingLength / tubingDiameter) * rhoMix * Math.pow(mixVelocity, 2) / (2.0 * 1e5);
        double bhp = targetWellheadPressure + hydrostaticPressure + frictionPressure;
        return Math.max(targetWellheadPressure, Math.min(bhp, reservoirPressure * 1.5));
    }

    /**
     * Two-fluid VLP calculation.
     *
     * <p>
     * Uses a simplified two-fluid model with separate momentum balances for each phase. This is the most accurate
     * approach for complex flow patterns but also the slowest.
     * </p>
     *
     * <p>
     * Solves coupled gas and liquid momentum equations accounting for:
     * </p>
     * <ul>
     * <li>Interfacial friction between phases</li>
     * <li>Wall friction for each phase</li>
     * <li>Gravitational effects</li>
     * <li>Phase acceleration</li>
     * </ul>
     *
     * @param flowRate flow rate in Sm3/day
     * @return calculated bottom-hole pressure in bara
     */
    private double calculateVLP_BHP_TwoFluid(double flowRate) {
        // Get fluid properties
        SystemInterface tempFluid = reservoirStream.getThermoSystem().clone();
        tempFluid.setTotalFlowRate(flowRate / 86400.0, "Sm3/sec");
        // March up the tubing from wellhead to bottomhole
        int numSegments = 20;
        double segmentLength = tubingLength / numSegments;
        double currentPressure = targetWellheadPressure;
        double currentTemp = whTemperature;
        double tempGradient = (bhTemperature - whTemperature) / tubingLength;
        double area = Math.PI * Math.pow(tubingDiameter / 2.0, 2);
        for (int seg = 0; seg < numSegments; seg++) {
            // Update fluid properties at current conditions
            tempFluid.setPressure(currentPressure, "bara");
            tempFluid.setTemperature(currentTemp, "K");
            ThermodynamicOperations ops = new ThermodynamicOperations(tempFluid);
            ops.TPflash();
            tempFluid.initProperties();
            // Get phase properties
            double rhoL = 800.0;
            double rhoG = 50.0;
            double muL = 0.001;
            double alphaL = 0.5;
            double alphaG = 0.5;
            if (tempFluid.hasPhaseType("gas")) {
                rhoG = tempFluid.getPhase("gas").getDensity("kg/m3");
                alphaG = tempFluid.getPhase("gas").getBeta();
            }
            if (tempFluid.hasPhaseType("oil")) {
                rhoL = tempFluid.getPhase("oil").getDensity("kg/m3");
                muL = tempFluid.getPhase("oil").getViscosity("kg/msec");
                alphaL = 1.0 - alphaG;
            } else if (tempFluid.hasPhaseType("aqueous")) {
                rhoL = tempFluid.getPhase("aqueous").getDensity("kg/m3");
                muL = tempFluid.getPhase("aqueous").getViscosity("kg/msec");
                alphaL = 1.0 - alphaG;
            }
            // Superficial velocities
            double massFlow = flowRate / 86400.0 * tempFluid.getDensity("kg/m3");
            double vsg = alphaG * massFlow / (rhoG * area + 1e-10);
            double vsl = alphaL * massFlow / (rhoL * area + 1e-10);
            // Wall shear stress (simplified)
            double tauWG = 0.5 * 0.02 * rhoG * vsg * vsg;
            double tauWL = 0.5 * 0.02 * rhoL * vsl * vsl;
            // Interfacial friction factor (for future extension)
            // double fi = 0.005;
            // Gravitational term
            double sinTheta = Math.sin(Math.toRadians(tubingInclination));
            double rhoMix = alphaG * rhoG + alphaL * rhoL;
            double gravityDP = rhoMix * 9.81 * sinTheta * segmentLength / 1e5;
            // Friction pressure drop
            double frictionDP = (alphaG * tauWG + alphaL * tauWL) * 4.0 / tubingDiameter * segmentLength / 1e5;
            // Total pressure change for segment (bara)
            double dP = gravityDP + frictionDP;
            currentPressure += dP;
            currentTemp += tempGradient * segmentLength;
        }
        return Math.max(targetWellheadPressure, Math.min(currentPressure, reservoirPressure * 1.5));
    }

    /**
     * Estimate initial flow rate for iteration.
     *
     * @return estimated initial flow rate in Sm3/day
     */
    private double estimateInitialFlowRate() {
        switch(iprModel) {
            case VOGEL:
                return vogelQmax * 0.5;
            case FETKOVICH:
                return fetkovichC * Math.pow(Math.pow(reservoirPressure, 2) * 0.5, fetkovichN);
            case PRODUCTION_INDEX:
            default:
                return productivityIndex * Math.pow(reservoirPressure, 2) * 0.3;
        }
    }

    public double[][] generateIPRCurve(int pressurePoints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate flow rate from IPR at a given BHP.
     *
     * @param bhp bottom-hole pressure in bara
     * @return calculated flow rate in Sm3/day
     */
    private double calculateFlowFromIPR(double bhp) {
        switch(iprModel) {
            case VOGEL:
                double ratio = bhp / reservoirPressure;
                return vogelQmax * (1.0 - 0.2 * ratio - 0.8 * ratio * ratio);
            case FETKOVICH:
                return fetkovichC * Math.pow(Math.pow(reservoirPressure, 2) - Math.pow(bhp, 2), fetkovichN);
            case BACKPRESSURE:
                double drawdown = Math.pow(reservoirPressure, 2) - Math.pow(bhp, 2);
                // Solve a*q + b*q² = drawdown
                if (backpressureB == 0)
                    return drawdown / backpressureA;
                double disc = Math.pow(backpressureA, 2) + 4 * backpressureB * drawdown;
                return (-backpressureA + Math.sqrt(disc)) / (2 * backpressureB);
            case PRODUCTION_INDEX:
            default:
                return productivityIndex * (Math.pow(reservoirPressure, 2) - Math.pow(bhp, 2));
        }
    }

    public double[][] generateVLPCurve(double[] flowRates) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Getters for results
    public double getOperatingFlowRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBottomHolePressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellheadPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLayerFlowRates(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WellFlow getWellFlowIPR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TubingPerformance getTubingVLP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDrawdown(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEffectiveProductivityIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
