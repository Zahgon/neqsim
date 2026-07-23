package neqsim.process.equipment.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.compressor.CompressorChartInterface;
import neqsim.process.equipment.pipeline.AdiabaticPipe;
import neqsim.process.equipment.pipeline.PipeBeggsAndBrills;
import neqsim.process.equipment.reservoir.SimpleReservoir;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.standards.gasquality.Standard_ISO6976;
import neqsim.standards.oilquality.Standard_ASTM_D6377;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Pipeline network supporting looped topologies with Hardy Cross solver.
 *
 * <p>
 * This class extends the basic pipeline network concept to support looped configurations commonly found in water
 * distribution systems, oil and gas gathering networks, and gas transmission systems. The Hardy Cross method is used to
 * iteratively solve for flow distribution in networks with loops.
 * </p>
 *
 * <h2>Hardy Cross Method</h2>
 * <p>
 * The Hardy Cross method is an iterative technique for solving networks with loops:
 * </p>
 * <ol>
 * <li>Initial flow estimates are made for each pipe</li>
 * <li>Independent loops are identified using DFS spanning tree algorithm</li>
 * <li>For each loop, calculate head loss imbalance: &Delta;H = &sum;(h&middot;sign)</li>
 * <li>Calculate flow correction: &Delta;Q = -&Delta;H / &sum;(|dh/dQ|)</li>
 * <li>Apply corrections to all pipes in each loop</li>
 * <li>Repeat until convergence (&Delta;H &lt; tolerance for all loops)</li>
 * </ol>
 *
 * <h2>Network Topology</h2>
 * <p>
 * The network supports:
 * </p>
 * <ul>
 * <li>Multiple source nodes (wells, compressor stations)</li>
 * <li>Multiple sink nodes (customers, export terminals)</li>
 * <li>Junction nodes where pipes connect</li>
 * <li>Looped configurations for redundancy</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>
 * {@code
 * // Create a simple ring main network
 * SystemInterface gas = new SystemSrkEos(298.15, 50.0);
 * gas.addComponent("methane", 0.9);
 * gas.addComponent("ethane", 0.1);
 * gas.setMixingRule("classic");
 *
 * LoopedPipeNetwork network = new LoopedPipeNetwork("ring main");
 * network.setFluidTemplate(gas);
 *
 * // Add nodes
 * network.addSourceNode("supply", 50.0, 1000.0); // 50 bar, 1000 kg/hr
 * network.addJunctionNode("A");
 * network.addJunctionNode("B");
 * network.addJunctionNode("C");
 * network.addSinkNode("customer1", 100.0); // 100 kg/hr demand
 * network.addSinkNode("customer2", 200.0);
 *
 * // Connect with pipes (creates loops)
 * network.addPipe("supply", "A", "pipe1", 1000.0, 0.3);
 * network.addPipe("A", "B", "pipe2", 500.0, 0.2);
 * network.addPipe("B", "C", "pipe3", 500.0, 0.2);
 * network.addPipe("C", "A", "pipe4", 500.0, 0.2); // Creates a loop
 * network.addPipe("B", "customer1", "pipe5", 200.0, 0.15);
 * network.addPipe("C", "customer2", "pipe6", 200.0, 0.15);
 *
 * // Solve using Hardy Cross
 * network.setSolverType(SolverType.HARDY_CROSS);
 * network.setTolerance(1e-6);
 * network.run();
 *
 * // Get results
 * System.out.println("Converged in " + network.getIterationCount() + " iterations");
 * for (String pipeName : network.getPipeNames()) {
 *   System.out.println(pipeName + ": " + network.getPipeFlowRate(pipeName) + " kg/hr");
 * }
 * }
 * </pre>
 *
 * @author Even Solbraa
 * @version 1.0
 * @see NetworkLoop
 * @see LoopDetector
 */
public class LoopedPipeNetwork extends ProcessEquipmentBaseClass {

    private static final long serialVersionUID = 1001L;

    /**
     * Logger for this class.
     */
    private static final Logger logger = LogManager.getLogger(LoopedPipeNetwork.class);

    /**
     * Solver type for network analysis.
     */
    public enum SolverType {

        /**
         * Hardy Cross iterative method for looped networks.
         */
        HARDY_CROSS,
        /**
         * Sequential modular solver for tree networks.
         */
        SEQUENTIAL,
        /**
         * Newton-Raphson Global Gradient Algorithm (Todini-Pilati). Solves nodal pressure and pipe flow simultaneously.
         * Converges faster than Hardy Cross for large networks.
         */
        NEWTON_RAPHSON
    }

    /**
     * Pipe flow model type.
     */
    public enum PipeModelType {

        /**
         * Darcy-Weisbach equation for single-phase flow (default).
         */
        DARCY_WEISBACH,
        /**
         * Beggs-Brill correlation for multiphase oil/gas/water flow.
         */
        BEGGS_BRILL
    }

    /**
     * Network element type for generalized resistance elements.
     *
     * <p>
     * Each "pipe" in the network can represent different physical elements. The NR-GGA solver uses custom &Delta;P(Q) and
     * d&Delta;P/dQ functions for each element type, enabling production network modeling with wells, chokes, tubing, and
     * multiphase pipelines.
     * </p>
     */
    public enum NetworkElementType {

        /**
         * Standard single-phase pipe using Darcy-Weisbach equation (default).
         */
        PIPE,
        /**
         * Reservoir inflow performance relationship (IPR). Models flow from reservoir to wellbore using PI, Vogel, or
         * Fetkovich correlations. The pressure drop across this element is &Delta;P = P_reservoir - P_wellbore = f(Q) per
         * the selected IPR model.
         */
        WELL_IPR,
        /**
         * Production choke or control valve. Uses simplified valve equation: Q = Kv * opening * sqrt(&Delta;P / SG) for
         * subcritical flow.
         */
        CHOKE,
        /**
         * Wellbore tubing using simplified multiphase vertical lift performance. Pressure drop includes gravity
         * (hydrostatic head), friction, and acceleration terms.
         */
        TUBING,
        /**
         * Multiphase pipeline using Beggs-Brill correlation. Wraps NeqSim's PipeBeggsAndBrills for accurate pressure drop
         * in two-phase and three-phase systems.
         */
        MULTIPHASE_PIPE,
        /**
         * Compressor or booster station. Wraps NeqSim's {@link Compressor} with optional {@link CompressorChartInterface}
         * for head-flow performance curves, surge/stonewall detection, and power calculation. Adds energy (negative head
         * loss) to the flow.
         */
        COMPRESSOR,
        /**
         * Pressure regulator or PRV (Pressure Reducing Valve). Maintains a fixed downstream pressure set-point regardless
         * of upstream pressure, as long as upstream pressure exceeds the set-point. Models pressure let-down stations in
         * gas distribution networks.
         */
        REGULATOR
    }

    /**
     * IPR model type for well inflow performance.
     */
    public enum IPRType {

        /**
         * Constant productivity index: q = PI * (P_r - P_wf) for liquid, q = PI * (P_r^2 - P_wf^2) for gas.
         */
        PRODUCTIVITY_INDEX,
        /**
         * Vogel correlation for solution-gas-drive oil wells: q/q_max = 1 - 0.2*(P_wf/P_r) - 0.8*(P_wf/P_r)^2.
         */
        VOGEL,
        /**
         * Fetkovich correlation for gas wells: q = C * (P_r^2 - P_wf^2)^n.
         */
        FETKOVICH
    }

    /**
     * Artificial lift type for wells.
     */
    public enum ArtificialLiftType {

        /**
         * No artificial lift (natural flow).
         */
        NONE,
        /**
         * Gas lift — gas injected into tubing to reduce hydrostatic head.
         */
        GAS_LIFT,
        /**
         * Electrical submersible pump.
         */
        ESP,
        /**
         * Jet pump (hydraulic lift).
         */
        JET_PUMP,
        /**
         * Sucker rod pump.
         */
        ROD_PUMP
    }

    /**
     * Node type in the network.
     */
    public enum NodeType {

        /**
         * Source node with fixed pressure and/or flow.
         */
        SOURCE,
        /**
         * Sink node with specified demand.
         */
        SINK,
        /**
         * Junction node where pipes connect.
         */
        JUNCTION
    }

    /**
     * Represents a node in the pipe network.
     */
    public static class NetworkNode {

        private final String name;

        private final NodeType type;

        // Pa
        private double pressure;

        // kg/s (positive = demand/outflow, negative = supply/inflow)
        private double demand;

        // K
        private double temperature = 288.15;

        // m
        private double elevation = 0.0;

        private boolean pressureFixed = false;

        private StreamInterface stream;

        /**
         * Constructor for network node.
         *
         * @param name node name
         * @param type node type
         */
        public NetworkNode(String name, NodeType type) {
            this.name = name;
            this.type = type;
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public NodeType getType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPressure(double pressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDemand() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setDemand(double demand) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTemperature(double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getElevation() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setElevation(double elevation) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isPressureFixed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPressureFixed(boolean fixed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public StreamInterface getStream() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setStream(StreamInterface stream) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Represents a pipe in the network.
     */
    public static class NetworkPipe {

        private final String name;

        private final String fromNode;

        private final String toNode;

        // m
        private double length;

        // m
        private double diameter;

        // m (default: commercial steel)
        private double roughness = 4.5e-5;

        // kg/s (positive = from->to)
        private double flowRate = 0.0;

        // Pa
        private double headLoss = 0.0;

        // m/s
        private double velocity = 0.0;

        private double reynoldsNumber = 0.0;

        private double frictionFactor = 0.0;

        private String flowRegime = "";

        private double liquidHoldup = 0.0;

        // K
        private double outletTemperature = 288.15;

        // m (default 0.5 inch)
        private double wallThickness = 0.0127;

        // m
        private double insulationThickness = 0.0;

        // W/m2K (0 = adiabatic)
        private double overallHeatTransferCoeff = 0.0;

        // K
        private double ambientTemperature = 288.15;

        private AdiabaticPipe pipeModel;

        private PipeBeggsAndBrills bbModel;

        // Element type and production parameters
        private NetworkElementType elementType = NetworkElementType.PIPE;

        // IPR parameters (for WELL_IPR element type)
        private IPRType iprType = IPRType.PRODUCTIVITY_INDEX;

        // Pa
        private double reservoirPressure = 0.0;

        // kg/s/Pa (for gas: kg/s/Pa^2)
        private double productivityIndex = 0.0;

        // kg/s (AOF)
        private double vogelQmax = 0.0;

        // kg/s/Pa^(2n)
        private double fetkovichC = 0.0;

        // exponent (0.5-1.0)
        private double fetkovichN = 1.0;

        // true: use P^2 formulation for gas wells
        private boolean gasIPR = false;

        // Choke parameters (for CHOKE element type)
        // m3/hr/sqrt(bar) - valve flow coefficient
        private double chokeKv = 0.0;

        // percent (0-100)
        private double chokeOpening = 100.0;

        // xt for critical flow
        private double chokeCriticalPressureRatio = 0.5;

        // use NeqSim ThrottlingValve delegate
        private boolean chokeUseValveModel = false;

        // Tubing parameters (for TUBING element type)
        // degrees from horizontal (90 = vertical)
        private double tubingInclination = 90.0;

        // number of discretization segments
        private int tubingSegments = 10;

        // Multiphase pipe parameters (for MULTIPHASE_PIPE element type)
        // number of calculation segments
        private int multiphaseSegments = 10;

        // Compressor parameters (for COMPRESSOR element type)
        // RPM
        private double compressorSpeed = 3000.0;

        // polytropic efficiency (0-1)
        private double compressorEfficiency = 0.75;

        // kW (calculated)
        private double compressorPower = 0.0;

        private boolean compressorHasChart = false;

        private transient Compressor compressorModel;

        // Regulator parameters (for REGULATOR element type)
        // Pa — target downstream pressure
        private double regulatorSetPoint = 0.0;

        // Pipe efficiency factor for aging/fouling (1.0 = new pipe, < 1.0 = degraded)
        private double pipeEfficiency = 1.0;

        // Erosional velocity results (API RP 14E)
        // m/s — allowable erosional velocity
        private double erosionalVelocity = 0.0;

        // actual/allowable (> 1.0 = exceeded)
        private double erosionalVelocityRatio = 0.0;

        // API RP 14E C-factor (100-150)
        private double erosionalC = 125.0;

        // Artificial lift parameters (for GAS_LIFT element type)
        // kg/s of lift gas injected
        private double gasLiftRate = 0.0;

        // m3/m3 gas-liquid ratio target
        private double gasLiftGLR = 0.0;

        // kW — ESP rated power
        private double espPower = 0.0;

        // Hz — ESP motor frequency
        private double espFrequency = 60.0;

        // ESP pump efficiency
        private double espEfficiency = 0.55;

        // Pa — calculated head rise
        private double espHeadRise = 0.0;

        private ArtificialLiftType artificialLiftType = ArtificialLiftType.NONE;

        // Water handling parameters
        // volume fraction of water in liquid (0-1)
        private double waterCut = 0.0;

        // kg/s — produced water flow
        private double waterFlowRate = 0.0;

        // kg/s — injected water rate
        private double waterInjectionRate = 0.0;

        // Sand / solids parameters
        // kg/s — sand production rate
        private double sandRate = 0.0;

        // kg/m3 — sand concentration in fluid
        private double sandConcentration = 0.0;

        // mm/yr — calculated pipe erosion rate
        private double erosionRate = 0.0;

        // kg/m/yr — solids deposition per meter
        private double depositionRate = 0.0;

        // Corrosion parameters
        // mol fraction of CO2 in gas
        private double co2MoleFraction = 0.0;

        // mol fraction of H2S in gas
        private double h2sMoleFraction = 0.0;

        // mm/yr — calculated corrosion rate
        private double corrosionRate = 0.0;

        // years until min wall thickness
        private double remainingWallLife = 0.0;

        // "deWaard" or "norsokM506"
        private String corrosionModel = "deWaard";

        /**
         * Constructor for network pipe.
         *
         * @param name pipe name
         * @param fromNode source node name
         * @param toNode target node name
         */
        public NetworkPipe(String name, String fromNode, String toNode) {
            this.name = name;
            this.fromNode = fromNode;
            this.toNode = toNode;
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFromNode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getToNode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setLength(double length) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDiameter() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setDiameter(double diameter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRoughness() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setRoughness(double roughness) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFlowRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRate(double flowRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHeadLoss() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setHeadLoss(double headLoss) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AdiabaticPipe getPipeModel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPipeModel(AdiabaticPipe model) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public PipeBeggsAndBrills getBBModel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setBBModel(PipeBeggsAndBrills model) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getVelocity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setVelocity(double velocity) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReynoldsNumber() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setReynoldsNumber(double re) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFrictionFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFrictionFactor(double ff) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRegime() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRegime(String regime) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLiquidHoldup() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setLiquidHoldup(double holdup) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOutletTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setOutletTemperature(double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWallThickness() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWallThickness(double thickness) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOverallHeatTransferCoeff() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setOverallHeatTransferCoeff(double uValue) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAmbientTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setAmbientTemperature(double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public NetworkElementType getElementType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setElementType(NetworkElementType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public IPRType getIprType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setIprType(IPRType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReservoirPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setReservoirPressure(double pressure) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProductivityIndex() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setProductivityIndex(double pi) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getVogelQmax() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setVogelQmax(double qmax) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFetkovichC() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFetkovichC(double c) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFetkovichN() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFetkovichN(double n) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isGasIPR() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setGasIPR(boolean gas) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getChokeKv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setChokeKv(double kv) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getChokeOpening() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setChokeOpening(double opening) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getChokeCriticalPressureRatio() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setChokeCriticalPressureRatio(double ratio) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isChokeUseValveModel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setChokeUseValveModel(boolean useValveModel) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTubingInclination() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTubingInclination(double degrees) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getTubingSegments() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setTubingSegments(int segments) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMultiphaseSegments() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setMultiphaseSegments(int segments) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCompressorSpeed() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCompressorSpeed(double speed) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCompressorEfficiency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCompressorEfficiency(double efficiency) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCompressorPower() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCompressorPower(double power) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isCompressorHasChart() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCompressorHasChart(boolean hasChart) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Compressor getCompressorModel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCompressorModel(Compressor model) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRegulatorSetPoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setRegulatorSetPoint(double setPointPa) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPipeEfficiency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPipeEfficiency(double efficiency) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getErosionalC() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setErosionalC(double cFactor) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getErosionalVelocity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setErosionalVelocity(double vel) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getErosionalVelocityRatio() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setErosionalVelocityRatio(double ratio) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getGasLiftRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setGasLiftRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getGasLiftGLR() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setGasLiftGLR(double glr) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEspPower() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEspPower(double power) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEspFrequency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEspFrequency(double freq) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEspEfficiency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEspEfficiency(double eff) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEspHeadRise() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setEspHeadRise(double head) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ArtificialLiftType getArtificialLiftType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setArtificialLiftType(ArtificialLiftType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWaterCut() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWaterCut(double wc) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWaterFlowRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWaterFlowRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWaterInjectionRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWaterInjectionRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSandRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setSandRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSandConcentration() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setSandConcentration(double conc) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getErosionRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setErosionRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDepositionRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setDepositionRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCo2MoleFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCo2MoleFraction(double moleFrac) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getH2sMoleFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setH2sMoleFraction(double moleFrac) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCorrosionRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCorrosionRate(double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRemainingWallLife() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setRemainingWallLife(double years) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getCorrosionModel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCorrosionModel(String model) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // Network topology
    private final transient Map<String, NetworkNode> nodes = new HashMap<>();

    private final transient Map<String, NetworkPipe> pipes = new HashMap<>();

    private final List<String> pipeNames = new ArrayList<>();

    // Solver settings
    private SolverType solverType = SolverType.HARDY_CROSS;

    private PipeModelType pipeModelType = PipeModelType.DARCY_WEISBACH;

    // Pa for head loss balance
    private double tolerance = 1e-6;

    private int maxIterations = 100;

    private double relaxationFactor = 1.0;

    // Solution state
    private List<NetworkLoop> loops;

    private int iterationCount = 0;

    private double maxResidual = 0.0;

    private boolean converged = false;

    private SystemInterface fluidTemplate;

    private double massBalanceError = 0.0;

    // Stream integration for ProcessSystem connectivity
    private final transient Map<String, StreamInterface> feedStreams = new LinkedHashMap<>();

    private final transient Map<String, StreamInterface> outletStreams = new LinkedHashMap<>();

    // Per-node fluid composition for compositional tracking
    private final transient Map<String, SystemInterface> nodeFluidMap = new LinkedHashMap<>();

    // Erosional velocity tracking
    private final transient List<String> erosionalViolations = new ArrayList<>();

    // Gas quality at each node (ISO 6976): Wobbe index, HHV, relative density
    private final transient Map<String, double[]> nodeGasQuality = new LinkedHashMap<>();

    // Oil quality at each node: TVP and RVP (ASTM D6377)
    private final transient Map<String, double[]> nodeOilQuality = new LinkedHashMap<>();

    // Constraint envelope: per-node and per-element limits
    private final transient Map<String, double[]> nodePressureLimits = new LinkedHashMap<>();

    private final transient Map<String, double[]> elementFlowLimits = new LinkedHashMap<>();

    private final transient List<String> constraintViolations = new ArrayList<>();

    // Compressor fuel gas tracking
    // kJ/kWh (typical gas turbine ~10000)
    private double fuelGasHeatRate = 10000.0;

    // kg/s
    private double totalFuelGasRate = 0.0;

    // Water handling tracking
    private final transient Map<String, double[]> nodeWaterBalance = new LinkedHashMap<>();

    // kg/s
    private double totalWaterProduction = 0.0;

    // kg/s
    private double totalWaterInjection = 0.0;

    // Sand and solids tracking
    private final transient Map<String, double[]> pipeSandResults = new LinkedHashMap<>();

    private final transient List<String> sandViolations = new ArrayList<>();

    // kg/s (0 = not checked)
    private double maxAllowableSandRate = 0.0;

    // mm/yr default limit
    private double maxAllowableErosionRate = 5.0;

    // Corrosion integrity tracking
    private final transient Map<String, double[]> pipeCorrosionResults = new LinkedHashMap<>();

    private final transient List<String> corrosionViolations = new ArrayList<>();

    // years — minimum remaining life before alarm
    private double minAllowableWallLife = 5.0;

    // Emissions tracking
    private final transient Map<String, double[]> emissionsResults = new LinkedHashMap<>();

    // kgCO2/kg fuel gas (natural gas default)
    private double co2EmissionFactor = 2.75;

    // kg/hr
    private double totalCO2Emissions = 0.0;

    // fraction — unburned CH4 slip (typical 2%)
    private double methaneSlipFactor = 0.02;

    /**
     * Create a new looped pipe network.
     *
     * @param name network name
     */
    public LoopedPipeNetwork(String name) {
        super(name);
    }

    /**
     * Create a new looped pipe network with a single feed stream.
     *
     * <p>
     * The feed stream's fluid is used as the network fluid template. The stream is associated with the first source node
     * added to the network. Call {@link #setFeedStream(String, StreamInterface)} to explicitly bind a stream to a named
     * source node.
     * </p>
     *
     * @param name network name
     * @param feedStream inlet stream providing fluid composition, temperature and pressure
     */
    public LoopedPipeNetwork(String name, StreamInterface feedStream) {
        super(name);
        if (feedStream != null) {
            this.fluidTemplate = feedStream.getFluid().clone();
            this.feedStreams.put("__default__", feedStream);
        }
    }

    public void setFeedStream(String sourceNodeName, StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutletStream(String sinkNodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getSourceNodeStream(String sourceNodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFluidTemplate(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getFluidTemplate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPipeModelType(PipeModelType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipeModelType getPipeModelType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSourceNode(String name, double pressureBar, double flowRateKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSourceNode(String name, double pressureBar, double flowRateKgHr, double elevationM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSinkNode(String name, double demandKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSinkNode(String name, double demandKgHr, double elevationM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addFixedPressureSinkNode(String name, double pressureBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addFixedPressureSinkNode(String name, double pressureBar, double elevationM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addJunctionNode(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addJunctionNode(String name, double elevationM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addPipe(String fromNode, String toNode, String pipeName, double lengthM, double diameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addPipe(String fromNode, String toNode, String pipeName, double lengthM, double diameterM, double roughnessM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addWellIPR(String reservoirNode, String wellboreNode, String elementName, double productivityIndexSI, boolean isGas) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addWellIPRVogel(String reservoirNode, String wellboreNode, String elementName, double qmaxKgS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addWellIPRFetkovich(String reservoirNode, String wellboreNode, String elementName, double cCoeff, double nExp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addChoke(String fromNode, String toNode, String elementName, double kv, double openingPercent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addTubing(String bottomNode, String topNode, String elementName, double lengthM, double diameterM, double inclinationDeg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addMultiphasePipe(String fromNode, String toNode, String elementName, double lengthM, double diameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addCompressor(String fromNode, String toNode, String elementName, double polytropicEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addCompressorWithChart(String fromNode, String toNode, String elementName, Compressor compressor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addRegulator(String fromNode, String toNode, String elementName, double setPointBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Artificial Lift Methods
    // =====================================================================
    public void setGasLift(String elementName, double gasLiftRateKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setESP(String elementName, double ratedPowerKW, double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJetPump(String elementName, double equivalentPowerKW, double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRodPump(String elementName, double equivalentPowerKW, double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalGasLiftRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalESPPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Water Handling Methods
    // =====================================================================
    public void setWaterCut(String elementName, double waterCut) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe addWaterInjection(String sourceNode, String reservoirNode, String elementName, double injectionRateKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> calculateWaterBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalWaterProduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalWaterInjection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterBreakthrough(String elementName, double breakthroughWC, double finalWC, double currentWC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Sand and Solids Tracking Methods
    // =====================================================================
    public void setSandRate(String elementName, double sandRateKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxAllowableSandRate(double maxRateKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxAllowableErosionRate(double maxRateMmYr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> calculateSandTransport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getSandViolations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Corrosion and Integrity Methods
    // =====================================================================
    public void setCorrosiveGas(String elementName, double co2MoleFrac, double h2sMoleFrac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCorrosionModel(String elementName, String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinAllowableWallLife(double years) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> calculateCorrosion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getCorrosionViolations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Emissions Tracking Methods
    // =====================================================================
    public void setCO2EmissionFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2EmissionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMethaneSlipFactor(double slipFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> calculateEmissions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCO2Emissions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAnnualCO2EmissionsTonnes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEmissionsIntensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNodeFluid(String sourceNodeName, SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getNodeFluid(String nodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getErosionalVelocityViolations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPipeEfficiency(String pipeName, double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkNode getNode(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkPipe getPipe(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassBalanceError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolverType(SolverType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SolverType getSolverType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTolerance(double tol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int max) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRelaxationFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRelaxationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getIterationCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<NetworkLoop> getLoops() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfLoops() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getPipeNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPipeFlowRate(String pipeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNodePressure(String nodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNodeFlowRate(String nodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initialize pipe flow estimates using BFS spanning tree to satisfy mass balance.
     *
     * <p>
     * Builds a spanning tree from source nodes using BFS. Tree-edge flows are set to satisfy mass balance at every node
     * (required for Hardy Cross). Non-tree edges (loop closers) are initialized to zero — the loop solver will correct
     * them.
     * </p>
     */
    private void initializeFlowEstimates() {
        // Step 1: BFS spanning tree from source nodes
        java.util.Set<String> visited = new java.util.HashSet<>();
        List<String> bfsOrder = new ArrayList<>();
        // child -> tree pipe name
        Map<String, String> parentPipeName = new HashMap<>();
        // child -> true if pipe from->to
        Map<String, Boolean> parentPipeForward = new HashMap<>();
        java.util.Set<String> treeEdges = new java.util.HashSet<>();
        java.util.Queue<String> queue = new java.util.LinkedList<>();
        for (NetworkNode node : nodes.values()) {
            if (node.getType() == NodeType.SOURCE) {
                queue.add(node.getName());
                visited.add(node.getName());
            }
        }
        while (!queue.isEmpty()) {
            String current = queue.poll();
            bfsOrder.add(current);
            for (NetworkPipe pipe : pipes.values()) {
                String neighbor = null;
                boolean forward = false;
                if (pipe.getFromNode().equals(current) && !visited.contains(pipe.getToNode())) {
                    neighbor = pipe.getToNode();
                    // parent->child follows pipe from->to
                    forward = true;
                } else if (pipe.getToNode().equals(current) && !visited.contains(pipe.getFromNode())) {
                    neighbor = pipe.getFromNode();
                    // parent->child opposes pipe direction
                    forward = false;
                }
                if (neighbor != null) {
                    visited.add(neighbor);
                    parentPipeName.put(neighbor, pipe.getName());
                    parentPipeForward.put(neighbor, forward);
                    treeEdges.add(pipe.getName());
                    queue.add(neighbor);
                }
            }
        }
        // Step 2: Initialize all pipe flows to zero
        for (NetworkPipe pipe : pipes.values()) {
            pipe.setFlowRate(0.0);
        }
        // Step 3: Bottom-up: compute subtree demand and set tree-pipe flows
        // subtreeDemand[node] = node's local demand + sum of children's subtree demands
        Map<String, Double> subtreeDemand = new HashMap<>();
        for (int i = bfsOrder.size() - 1; i >= 0; i--) {
            String nodeName = bfsOrder.get(i);
            NetworkNode node = nodes.get(nodeName);
            // Start with local demand (kg/s; positive = outflow/demand, negative = supply)
            double demand = node.getDemand();
            // Add subtree demands of all BFS children of this node
            for (String child : bfsOrder) {
                if (parentPipeName.containsKey(child)) {
                    // Find the parent of 'child' - it's the other end of the parent pipe
                    String pipeName = parentPipeName.get(child);
                    boolean fwd = parentPipeForward.get(child);
                    NetworkPipe pipe = pipes.get(pipeName);
                    String parent = fwd ? pipe.getFromNode() : pipe.getToNode();
                    if (parent.equals(nodeName)) {
                        demand += subtreeDemand.getOrDefault(child, 0.0);
                    }
                }
            }
            subtreeDemand.put(nodeName, demand);
            // Set tree pipe flow from parent to this node
            if (parentPipeName.containsKey(nodeName)) {
                String pipeName = parentPipeName.get(nodeName);
                boolean forward = parentPipeForward.get(nodeName);
                NetworkPipe pipe = pipes.get(pipeName);
                // The pipe must deliver 'demand' kg/s into this node's subtree
                // forward=true: pipe from->to = parent->child, so positive flow = delivery
                // forward=false: pipe to->from = parent->child, so negative flow = delivery
                pipe.setFlowRate(forward ? demand : -demand);
            }
        }
        // Non-tree pipes remain at 0 — loop solver will correct them
        // For pressure-driven mode (all nodes fixed-pressure, all demands zero):
        // BFS gives zero flows everywhere. Use pressure-difference initial estimate instead.
        boolean allFlowsZero = true;
        for (NetworkPipe pipe : pipes.values()) {
            if (Math.abs(pipe.getFlowRate()) > 1e-15) {
                allFlowsZero = false;
                break;
            }
        }
        if (allFlowsZero) {
            // Estimate initial flows from pressure differences using simplified resistance
            SystemInterface fluid = fluidTemplate.clone();
            try {
                neqsim.thermodynamicoperations.ThermodynamicOperations ops = new neqsim.thermodynamicoperations.ThermodynamicOperations(fluid);
                ops.TPflash();
            } catch (Exception ex) {
                logger.warn("TP flash failed during flow init: " + ex.getMessage());
            }
            fluid.initProperties();
            double density = fluid.getDensity("kg/m3");
            double viscosity = fluid.getViscosity("kg/msec");
            for (NetworkPipe pipe : pipes.values()) {
                NetworkNode fromNode = nodes.get(pipe.getFromNode());
                NetworkNode toNode = nodes.get(pipe.getToNode());
                double dP = fromNode.getPressure() - toNode.getPressure() - density * 9.81 * (toNode.getElevation() - fromNode.getElevation());
                if (Math.abs(dP) < 1.0) {
                    // Small default if pressures are equal
                    dP = 100.0;
                }
                double qEstimate;
                switch(pipe.getElementType()) {
                    case WELL_IPR:
                        // Use IPR equation for initial flow estimate
                        double absDp = Math.abs(dP);
                        switch(pipe.getIprType()) {
                            case VOGEL:
                                // q/qmax = 1 - 0.2*(Pwf/Pr) - 0.8*(Pwf/Pr)^2
                                // Rough: assume 50% drawdown ratio -> q ~ 0.65*qmax
                                qEstimate = 0.3 * pipe.getVogelQmax() * Math.signum(dP);
                                break;
                            case FETKOVICH:
                                double pRes = pipe.getReservoirPressure();
                                if (pRes < 1.0) {
                                    pRes = fromNode.getPressure();
                                }
                                double pWf = Math.max(pRes - absDp, pRes * 0.5);
                                double p2d = pRes * pRes - pWf * pWf;
                                qEstimate = pipe.getFetkovichC() * Math.pow(Math.max(p2d, 0.0), pipe.getFetkovichN()) * Math.signum(dP);
                                break;
                            case PRODUCTIVITY_INDEX:
                            default:
                                if (pipe.isGasIPR()) {
                                    double pResPI = pipe.getReservoirPressure();
                                    if (pResPI < 1.0) {
                                        pResPI = fromNode.getPressure();
                                    }
                                    double pWfPI = Math.max(pResPI - absDp, pResPI * 0.5);
                                    qEstimate = pipe.getProductivityIndex() * (pResPI * pResPI - pWfPI * pWfPI) * Math.signum(dP);
                                } else {
                                    qEstimate = pipe.getProductivityIndex() * dP;
                                }
                                break;
                        }
                        break;
                    case CHOKE:
                        // Q = Kv * opening * sqrt(dP * rho) -> Use valve equation
                        double kvEff = pipe.getChokeKv() * pipe.getChokeOpening() / 100.0;
                        if (kvEff > 1e-10) {
                            // Kv is in m3/hr per sqrt(bar), dP is in Pa
                            double dPbar = Math.abs(dP) / 1e5;
                            double qVolM3hr = kvEff * Math.sqrt(dPbar);
                            double qMassKgs = qVolM3hr * density / 3600.0;
                            qEstimate = qMassKgs * Math.signum(dP);
                        } else {
                            qEstimate = 0.001 * Math.signum(dP);
                        }
                        break;
                    case COMPRESSOR:
                        // Compressor: estimate from polytropic head equation
                        // Start with a moderate flow based on pipe area if available
                        double compDia = pipe.getDiameter();
                        if (compDia > 0.01) {
                            double compArea = Math.PI * compDia * compDia / 4.0;
                            // ~20 m/s
                            qEstimate = compArea * 20.0 * density * Math.signum(dP);
                        } else {
                            // 10 kg/s default
                            qEstimate = 10.0 * Math.signum(dP);
                        }
                        break;
                    case REGULATOR:
                        // Regulator: treat as short pipe with Cv sizing
                        // Use Kv-like approximation: Q = Cv * sqrt(dP * rho)
                        double regDia = pipe.getDiameter();
                        if (regDia > 0.01) {
                            double regArea = Math.PI * regDia * regDia / 4.0;
                            // ~10 m/s
                            qEstimate = regArea * 10.0 * density * Math.signum(dP);
                        } else {
                            // 5 kg/s default
                            qEstimate = 5.0 * Math.signum(dP);
                        }
                        break;
                    default:
                        // Standard Darcy-Weisbach estimate for pipes and tubing
                        double area = Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0;
                        double ff = 0.02;
                        double denom = ff * pipe.getLength() / (pipe.getDiameter() * 2.0 * density * area * area);
                        qEstimate = Math.sqrt(Math.abs(dP) / denom) * Math.signum(dP);
                        break;
                }
                pipe.setFlowRate(qEstimate);
                // Cap maximum initial flow to prevent divergence from unrealistic estimates
                // kg/s (~1800 t/hr) - generous upper bound
                double maxInitFlowKgs = 500.0;
                if (Math.abs(pipe.getFlowRate()) > maxInitFlowKgs) {
                    pipe.setFlowRate(maxInitFlowKgs * Math.signum(pipe.getFlowRate()));
                }
            }
            // For serial element paths (source -> IPR -> junction -> choke -> junction -> pipe -> sink),
            // independent estimates often violate mass balance wildly. Equalize flows by setting each
            // junction's connected element flows to the minimum magnitude estimate (most restrictive).
            for (int pass = 0; pass < 3; pass++) {
                for (NetworkNode node : nodes.values()) {
                    if (node.getType() != NodeType.JUNCTION) {
                        continue;
                    }
                    // Find all elements connected to this junction
                    List<NetworkPipe> connected = new ArrayList<>();
                    for (NetworkPipe pp : pipes.values()) {
                        if (pp.getFromNode().equals(node.getName()) || pp.getToNode().equals(node.getName())) {
                            connected.add(pp);
                        }
                    }
                    if (connected.size() == 2) {
                        // Serial connection: equalize flows to the minimum magnitude
                        double minMag = Math.min(Math.abs(connected.get(0).getFlowRate()), Math.abs(connected.get(1).getFlowRate()));
                        if (minMag < 1e-10) {
                            // Ensure nonzero
                            minMag = 0.1;
                        }
                        for (NetworkPipe pp : connected) {
                            pp.setFlowRate(minMag * Math.signum(pp.getFlowRate()));
                        }
                    }
                }
            }
        }
    }

    /**
     * Calculate head loss for a network element based on its type.
     *
     * <p>
     * Dispatches to the appropriate head loss model depending on the element type: Darcy-Weisbach pipe, well IPR,
     * production choke, tubing VLP, or multiphase pipe.
     * </p>
     *
     * @param pipe the network element
     * @param fluid fluid properties
     * @return head loss in Pa (positive = pressure drop from-to direction)
     */
    private double calculateHeadLoss(NetworkPipe pipe, SystemInterface fluid) {
        double baseHeadLoss;
        switch(pipe.getElementType()) {
            case WELL_IPR:
                baseHeadLoss = calculateHeadLossIPR(pipe, fluid);
                break;
            case CHOKE:
                baseHeadLoss = calculateHeadLossChoke(pipe, fluid);
                break;
            case TUBING:
                baseHeadLoss = calculateHeadLossTubing(pipe, fluid);
                break;
            case MULTIPHASE_PIPE:
                baseHeadLoss = calculateHeadLossMultiphase(pipe, fluid);
                break;
            case COMPRESSOR:
                baseHeadLoss = calculateHeadLossCompressor(pipe, fluid);
                break;
            case REGULATOR:
                baseHeadLoss = calculateHeadLossRegulator(pipe, fluid);
                break;
            case PIPE:
            default:
                baseHeadLoss = calculateHeadLossDarcyWeisbach(pipe, fluid);
                break;
        }
        // Apply artificial lift pressure boost (reduces effective head loss)
        ArtificialLiftType liftType = pipe.getArtificialLiftType();
        if (liftType != ArtificialLiftType.NONE) {
            double boostPa = 0.0;
            double flowKgs = Math.abs(pipe.getFlowRate());
            double density = fluid.getDensity("kg/m3");
            if (liftType == ArtificialLiftType.GAS_LIFT && pipe.getGasLiftRate() > 0) {
                // Gas lift reduces hydrostatic head by lightening the fluid column
                // Effective: reduces head loss by ~20-50% depending on GLR
                double glr = pipe.getGasLiftRate() / Math.max(flowKgs, 1e-6);
                // up to 50% reduction
                double reductionFactor = Math.min(0.5, glr * 2.0);
                boostPa = Math.abs(baseHeadLoss) * reductionFactor;
            } else if (pipe.getEspPower() > 0 && pipe.getEspEfficiency() > 0) {
                // ESP/jet pump/rod pump: dP_boost = Power * efficiency / Q_volumetric
                double area = Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0;
                double velocity = flowKgs / (density * Math.max(area, 1e-6));
                double volumeFlowM3s = velocity * area;
                if (volumeFlowM3s > 1e-10) {
                    boostPa = pipe.getEspPower() * 1000.0 * pipe.getEspEfficiency() / volumeFlowM3s;
                }
                // store in bar for reporting
                pipe.setEspHeadRise(boostPa / 1e5);
            }
            // Subtract boost from head loss (boost acts against the natural pressure drop)
            baseHeadLoss -= Math.signum(baseHeadLoss) * boostPa;
        }
        return baseHeadLoss;
    }

    /**
     * Calculate head loss for a standard pipe using Darcy-Weisbach equation with elevation.
     *
     * @param pipe the pipe
     * @param fluid fluid properties
     * @return head loss in Pa
     */
    private double calculateHeadLossDarcyWeisbach(NetworkPipe pipe, SystemInterface fluid) {
        // kg/s (internal unit)
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            // Still include hydrostatic head even at zero flow
            NetworkNode fromNode = nodes.get(pipe.getFromNode());
            NetworkNode toNode = nodes.get(pipe.getToNode());
            double density = fluid.getDensity("kg/m3");
            return density * 9.81 * (toNode.getElevation() - fromNode.getElevation());
        }
        // Get fluid properties
        double density = fluid.getDensity("kg/m3");
        double viscosity = fluid.getViscosity("kg/msec");
        // Calculate velocity from mass flow (kg/s)
        double area = Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0;
        double velocity = flowKgs / (density * area);
        // Reynolds number
        double reynolds = density * velocity * pipe.getDiameter() / viscosity;
        // Friction factor (Colebrook-White, explicit approximation by Swamee-Jain)
        double relRoughness = pipe.getRoughness() / pipe.getDiameter();
        double frictionFactor;
        if (reynolds < 2300) {
            frictionFactor = 64.0 / reynolds;
        } else {
            double term1 = relRoughness / 3.7;
            double term2 = 5.74 / Math.pow(reynolds, 0.9);
            frictionFactor = 0.25 / Math.pow(Math.log10(term1 + term2), 2);
        }
        // Darcy-Weisbach: dP_friction = f * (L/D) * (rho * v^2 / 2)
        double frictionLoss = frictionFactor * (pipe.getLength() / pipe.getDiameter()) * (density * velocity * velocity / 2.0);
        // Hydrostatic head
        NetworkNode fromNode = nodes.get(pipe.getFromNode());
        NetworkNode toNode = nodes.get(pipe.getToNode());
        double elevationLoss = density * 9.81 * (toNode.getElevation() - fromNode.getElevation());
        // Store hydraulic parameters
        pipe.setVelocity(velocity);
        pipe.setReynoldsNumber(reynolds);
        pipe.setFrictionFactor(frictionFactor);
        pipe.setFlowRegime(reynolds < 2300 ? "Laminar" : reynolds < 4000 ? "Transition" : "Turbulent");
        // Apply pipe efficiency factor (aging/fouling): effective loss = loss / efficiency
        double effFactor = pipe.getPipeEfficiency();
        if (effFactor > 0.01 && effFactor < 1.0) {
            frictionLoss = frictionLoss / effFactor;
        }
        double totalLoss = frictionLoss + elevationLoss;
        return Math.signum(pipe.getFlowRate()) * totalLoss;
    }

    /**
     * Calculate head loss for a well IPR element.
     *
     * <p>
     * Models the reservoir-to-wellbore pressure relationship. For a given flow rate Q:
     * </p>
     * <ul>
     * <li>PI model (oil): dP = Q / PI</li>
     * <li>PI model (gas): Pr^2 - Pwf^2 = Q / PI, so dP = Pr - sqrt(Pr^2 - Q/PI)</li>
     * <li>Vogel: q/qmax = 1 - 0.2*(Pwf/Pr) - 0.8*(Pwf/Pr)^2</li>
     * <li>Fetkovich: q = C * (Pr^2 - Pwf^2)^n</li>
     * </ul>
     *
     * @param pipe the IPR element
     * @param fluid fluid properties (not used directly, IPR is empirical)
     * @return head loss in Pa
     */
    private double calculateHeadLossIPR(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        // Pa
        double pRes = pipe.getReservoirPressure();
        if (flowKgs < 1e-10) {
            // No flow, no drawdown
            return 0.0;
        }
        double dP;
        switch(pipe.getIprType()) {
            case VOGEL:
                // Vogel: q/qmax = 1 - 0.2*(Pwf/Pr) - 0.8*(Pwf/Pr)^2
                // Solving for Pwf given q: quadratic in (Pwf/Pr)
                // 0.8*x^2 + 0.2*x + (q/qmax - 1) = 0 where x = Pwf/Pr
                double qRatio = Math.min(flowKgs / pipe.getVogelQmax(), 0.999);
                // 0.2^2 + 4*0.8*(1-qRatio)
                double disc = 0.04 + 3.2 * (1.0 - qRatio);
                // Positive root
                double pRatio = (-0.2 + Math.sqrt(disc)) / 1.6;
                pRatio = Math.max(0.0, Math.min(1.0, pRatio));
                dP = pRes * (1.0 - pRatio);
                break;
            case FETKOVICH:
                // q = C * (Pr^2 - Pwf^2)^n => (Pr^2 - Pwf^2) = (q/C)^(1/n)
                double cCoeff = pipe.getFetkovichC();
                double nExp = pipe.getFetkovichN();
                if (cCoeff < 1e-20) {
                    return 0.0;
                }
                double p2diff = Math.pow(flowKgs / cCoeff, 1.0 / nExp);
                double pwf2 = pRes * pRes - p2diff;
                if (pwf2 < 0) {
                    // Beyond AOF
                    pwf2 = 0.0;
                }
                dP = pRes - Math.sqrt(pwf2);
                break;
            case PRODUCTIVITY_INDEX:
            default:
                if (pipe.isGasIPR()) {
                    // Gas: q = PI * (Pr^2 - Pwf^2) => Pwf = sqrt(Pr^2 - q/PI)
                    double pi = pipe.getProductivityIndex();
                    if (pi < 1e-20) {
                        return 0.0;
                    }
                    double pwf2Gas = pRes * pRes - flowKgs / pi;
                    if (pwf2Gas < 0) {
                        // Beyond AOF
                        pwf2Gas = 0.0;
                    }
                    dP = pRes - Math.sqrt(pwf2Gas);
                } else {
                    // Oil: q = PI * (Pr - Pwf) => dP = q / PI
                    dP = flowKgs / Math.max(pipe.getProductivityIndex(), 1e-20);
                }
                break;
        }
        pipe.setFlowRegime("IPR-" + pipe.getIprType().name());
        return Math.signum(pipe.getFlowRate()) * dP;
    }

    /**
     * Calculate head loss for a production choke element.
     *
     * <p>
     * Uses a simplified valve equation: Q = Kv * (opening/100) * sqrt(dP * rho / SG_ref). Inverting: dP = (Q /
     * (Kv_eff))^2 / rho where Kv_eff = Kv * (opening/100) converted to SI.
     * </p>
     *
     * <p>
     * For critical (choked) flow, the effective dP is limited by the critical pressure ratio.
     * </p>
     *
     * @param pipe the choke element
     * @param fluid fluid properties
     * @return head loss in Pa
     */
    private double calculateHeadLossChoke(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            return 0.0;
        }
        double density = fluid.getDensity("kg/m3");
        // Try using real NeqSim ThrottlingValve for Cv/Kv-based sizing with choked flow detection
        // Only when explicitly enabled via setChokeUseValveModel(true) — slower but more accurate
        if (pipe.isChokeUseValveModel()) {
            try {
                SystemInterface chokeFluid = fluid.clone();
                Stream chokeInlet = new Stream("chokeIn", chokeFluid);
                chokeInlet.setFlowRate(flowKgs, "kg/sec");
                // Set upstream pressure from the from-node
                NetworkNode fromNode = nodes.get(pipe.getFromNode());
                double upstreamP = fromNode.getPressure();
                chokeInlet.setPressure(upstreamP / 1e5, "bara");
                chokeInlet.setTemperature(fromNode.getTemperature(), "K");
                chokeInlet.run();
                ThrottlingValve valve = new ThrottlingValve("networkChoke", chokeInlet);
                double kvEff = pipe.getChokeKv() * pipe.getChokeOpening() / 100.0;
                if (kvEff > 0.01) {
                    valve.setCv(kvEff, "Kv");
                }
                valve.run();
                // bara
                double outP = valve.getOutletPressure();
                // Pa
                double dP = (upstreamP / 1e5 - outP) * 1e5;
                if (dP < 0.0) {
                    dP = 0.0;
                }
                // Update pipe hydraulic info
                double qVolM3s = flowKgs / density;
                double area = Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0;
                if (area > 1e-10) {
                    pipe.setVelocity(qVolM3s / area);
                }
                // Check if choked
                double xt = pipe.getChokeCriticalPressureRatio();
                double maxDp = upstreamP * xt;
                pipe.setFlowRegime(dP >= maxDp * 0.95 ? "Choked" : "Subcritical");
                return Math.signum(pipe.getFlowRate()) * dP;
            } catch (Exception ex) {
                logger.debug("ThrottlingValve delegate failed, using simplified: " + ex.getMessage());
            }
        }
        // end if chokeUseValveModel
        // Fallback: simplified Kv equation
        double kv = pipe.getChokeKv();
        double opening = pipe.getChokeOpening() / 100.0;
        double kvEff = kv * opening;
        if (kvEff < 1e-10) {
            return 1e7;
        }
        double qVolM3s = flowKgs / density;
        double qVolM3hr = qVolM3s * 3600.0;
        double dP = 1e5 * Math.pow(qVolM3hr / kvEff, 2);
        NetworkNode fromNode = nodes.get(pipe.getFromNode());
        double upstreamP = fromNode.getPressure();
        double xt = pipe.getChokeCriticalPressureRatio();
        double maxDp = upstreamP * xt;
        if (dP > maxDp) {
            dP = maxDp;
        }
        pipe.setVelocity(qVolM3s / (Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0));
        pipe.setFlowRegime(dP >= maxDp ? "Choked" : "Subcritical");
        return Math.signum(pipe.getFlowRate()) * dP;
    }

    /**
     * Calculate head loss for wellbore tubing (VLP) element.
     *
     * <p>
     * Simplified multiphase vertical lift model with gravity and friction components: dP = dP_gravity + dP_friction = rho
     * * g * L * sin(theta) + f * (L/D) * (rho * v^2 / 2)
     * </p>
     *
     * @param pipe the tubing element
     * @param fluid fluid properties
     * @return head loss in Pa (positive = pressure drop bottom-to-top)
     */
    private double calculateHeadLossTubing(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        double density = fluid.getDensity("kg/m3");
        double viscosity = fluid.getViscosity("kg/msec");
        // Gravity component
        double sinTheta = Math.sin(Math.toRadians(pipe.getTubingInclination()));
        double gravityLoss = density * 9.81 * pipe.getLength() * sinTheta;
        if (flowKgs < 1e-10) {
            // Hydrostatic head only
            return gravityLoss;
        }
        // Friction component (using Darcy-Weisbach)
        double area = Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0;
        double velocity = flowKgs / (density * area);
        double reynolds = density * velocity * pipe.getDiameter() / viscosity;
        double relRoughness = pipe.getRoughness() / pipe.getDiameter();
        double ff;
        if (reynolds < 2300) {
            ff = 64.0 / Math.max(reynolds, 1.0);
        } else {
            double e = relRoughness / 3.7;
            double t = 5.74 / Math.pow(reynolds, 0.9);
            ff = 0.25 / Math.pow(Math.log10(e + t), 2);
        }
        double frictionLoss = ff * (pipe.getLength() / pipe.getDiameter()) * (density * velocity * velocity / 2.0);
        pipe.setVelocity(velocity);
        pipe.setReynoldsNumber(reynolds);
        pipe.setFrictionFactor(ff);
        pipe.setFlowRegime("Tubing-" + (reynolds < 2300 ? "Laminar" : "Turbulent"));
        double totalLoss = gravityLoss + frictionLoss;
        return Math.signum(pipe.getFlowRate()) * totalLoss;
    }

    /**
     * Calculate head loss for a multiphase pipe using simplified Beggs-Brill approach.
     *
     * <p>
     * When the fluid template has multiple phases, this uses a mixture density and viscosity for the pressure drop
     * calculation. For single-phase conditions, it degenerates to Darcy-Weisbach. Elevation is incorporated via
     * sin(angle) where angle is calculated from pipe-level elevation difference.
     * </p>
     *
     * @param pipe the multiphase pipe element
     * @param fluid fluid properties
     * @return head loss in Pa
     */
    private double calculateHeadLossMultiphase(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            return calculateHeadLossDarcyWeisbach(pipe, fluid);
        }
        // Use NeqSim's PipeBeggsAndBrills for true multiphase pressure drop
        // Cache the Stream + BB model on the NetworkPipe to avoid re-creating each iteration
        try {
            NetworkNode fromNode = nodes.get(pipe.getFromNode());
            // bara
            double inletP = fromNode.getPressure() / 1e5;
            // K
            double inletT = fromNode.getTemperature();
            PipeBeggsAndBrills bbPipe = pipe.getBBModel();
            Stream inletStream;
            if (bbPipe == null) {
                // First call: create and cache the model
                SystemInterface pipeFluid = fluid.clone();
                pipeFluid.setPressure(inletP, "bara");
                pipeFluid.setTemperature(inletT, "K");
                inletStream = new Stream(pipe.getName() + "_bbInlet", pipeFluid);
                inletStream.setFlowRate(flowKgs * 3600.0, "kg/hr");
                inletStream.run();
                bbPipe = new PipeBeggsAndBrills(pipe.getName() + "_bb", inletStream);
                // m -> mm
                bbPipe.setPipeWallRoughness(pipe.getRoughness() * 1000.0);
                bbPipe.setLength(pipe.getLength());
                bbPipe.setDiameter(pipe.getDiameter());
                bbPipe.setNumberOfIncrements(pipe.getMultiphaseSegments());
                pipe.setBBModel(bbPipe);
            } else {
                // Subsequent calls: reuse model, update inlet conditions
                inletStream = (Stream) bbPipe.getInletStream();
                SystemInterface pipeFluid = inletStream.getFluid();
                pipeFluid.setPressure(inletP, "bara");
                pipeFluid.setTemperature(inletT, "K");
                inletStream.setFlowRate(flowKgs * 3600.0, "kg/hr");
                inletStream.run();
            }
            // Set elevation angle from node elevations
            NetworkNode toNode = nodes.get(pipe.getToNode());
            double dz = toNode.getElevation() - fromNode.getElevation();
            if (pipe.getLength() > 0 && Math.abs(dz) > 0.01) {
                double angle = Math.toDegrees(Math.asin(dz / pipe.getLength()));
                bbPipe.setAngle(angle);
            }
            bbPipe.run();
            double inletPPa = inletStream.getPressure("Pa");
            double outletP = bbPipe.getOutletStream().getPressure("Pa");
            double dP = inletPPa - outletP;
            // Store hydraulic properties from BB model
            pipe.setFlowRegime("BB-Multiphase");
            pipe.setOutletTemperature(bbPipe.getOutletStream().getTemperature("K"));
            // Apply pipe efficiency factor
            double effFactor = pipe.getPipeEfficiency();
            if (effFactor > 0.01 && effFactor < 1.0) {
                dP = dP / effFactor;
            }
            return Math.signum(pipe.getFlowRate()) * dP;
        } catch (Exception ex) {
            logger.warn("Beggs-Brill calculation failed for " + pipe.getName() + ", falling back to Darcy-Weisbach: " + ex.getMessage());
            return calculateHeadLossDarcyWeisbach(pipe, fluid);
        }
    }

    /**
     * Calculate head loss for a compressor element.
     *
     * <p>
     * Compressors add energy to the flow, so they produce a <b>negative</b> head loss (pressure rise). The pressure rise
     * is computed from the polytropic efficiency and compression ratio, or from a performance chart if available.
     * </p>
     *
     * @param pipe the compressor element
     * @param fluid fluid properties
     * @return head loss in Pa (negative = pressure rise)
     */
    private double calculateHeadLossCompressor(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            return 0.0;
        }
        // Use NeqSim Compressor model if available (has chart)
        if (pipe.getCompressorModel() != null) {
            try {
                Compressor comp = pipe.getCompressorModel();
                SystemInterface compFluid = fluid.clone();
                NetworkNode fromNode = nodes.get(pipe.getFromNode());
                NetworkNode toNode = nodes.get(pipe.getToNode());
                compFluid.setPressure(fromNode.getPressure() / 1e5, "bara");
                compFluid.setTemperature(fromNode.getTemperature(), "K");
                Stream compInlet = new Stream(pipe.getName() + "_compIn", compFluid);
                compInlet.setFlowRate(flowKgs * 3600.0, "kg/hr");
                compInlet.run();
                comp.setInletStream(compInlet);
                comp.setOutletPressure(toNode.getPressure() / 1e5, "bara");
                comp.run();
                double power = comp.getPower("kW");
                pipe.setCompressorPower(power);
                pipe.setCompressorEfficiency(comp.getPolytropicEfficiency());
                // Pressure rise from suction to discharge
                double pRise = comp.getOutletStream().getPressure("Pa") - fromNode.getPressure();
                pipe.setFlowRegime("Compressor-Chart");
                return -Math.signum(pipe.getFlowRate()) * Math.abs(pRise);
            } catch (Exception ex) {
                logger.warn("Compressor chart calculation failed for " + pipe.getName() + ": " + ex.getMessage());
            }
        }
        // Simplified polytropic compression calculation
        NetworkNode fromNode = nodes.get(pipe.getFromNode());
        NetworkNode toNode = nodes.get(pipe.getToNode());
        double pSuction = fromNode.getPressure();
        double pDischarge = toNode.getPressure();
        if (pDischarge <= pSuction) {
            // No compression needed (downstream pressure <= upstream)
            pipe.setFlowRegime("Compressor-Bypass");
            pipe.setCompressorPower(0.0);
            return 0.0;
        }
        // Polytropic head calculation: W_poly = (Z*R*T / (MW*(n/(n-1)))) * ((P2/P1)^((n-1)/n) - 1)
        double density = fluid.getDensity("kg/m3");
        double molarMass = fluid.getMolarMass("kg/mol");
        double temperature = fromNode.getTemperature();
        // Approx Z
        double zFactor = pSuction / (density * 8314.0 / molarMass * temperature);
        // Typical Cp/Cv for natural gas
        double kappa = 1.3;
        double nPoly = kappa / (1.0 - (kappa - 1.0) / (kappa * pipe.getCompressorEfficiency()));
        double compressionRatio = pDischarge / pSuction;
        double polytropicHead = zFactor * 8314.0 * temperature / (molarMass * (nPoly / (nPoly - 1.0))) * (Math.pow(compressionRatio, (nPoly - 1.0) / nPoly) - 1.0);
        // kW
        double power = flowKgs * polytropicHead / (pipe.getCompressorEfficiency() * 1000.0);
        pipe.setCompressorPower(power);
        pipe.setFlowRegime("Compressor-Polytropic");
        // Return negative head loss (pressure rise)
        double pRise = pDischarge - pSuction;
        return -Math.signum(pipe.getFlowRate()) * pRise;
    }

    /**
     * Calculate head loss for a pressure regulator element.
     *
     * <p>
     * The regulator maintains a fixed downstream pressure set-point. When upstream pressure exceeds the set-point, the
     * regulator throttles: &Delta;P = P_upstream - P_setpoint. When upstream is below the set-point, the regulator is
     * fully open (minimal resistance).
     * </p>
     *
     * @param pipe the regulator element
     * @param fluid fluid properties (used for velocity calculation only)
     * @return head loss in Pa
     */
    private double calculateHeadLossRegulator(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        NetworkNode fromNode = nodes.get(pipe.getFromNode());
        double upstreamP = fromNode.getPressure();
        double setPoint = pipe.getRegulatorSetPoint();
        if (upstreamP <= setPoint || flowKgs < 1e-10) {
            // Regulator fully open — minimal resistance
            pipe.setFlowRegime("Regulator-Open");
            return 0.0;
        }
        // Regulator is active — throttling to set-point
        double dP = upstreamP - setPoint;
        pipe.setFlowRegime("Regulator-Active");
        // Velocity for reporting
        double density = fluid.getDensity("kg/m3");
        double area = Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0;
        if (density > 0 && area > 0) {
            pipe.setVelocity(flowKgs / (density * area));
        }
        return Math.signum(pipe.getFlowRate()) * dP;
    }

    /**
     * Calculate derivative of head loss with respect to flow rate for any element type.
     *
     * @param pipe the network element
     * @param fluid fluid properties
     * @return dh/dQ in Pa/(kg/s)
     */
    private double calculateHeadLossDerivative(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            flowKgs = 1e-10;
        }
        switch(pipe.getElementType()) {
            case WELL_IPR:
                return calculateHeadLossDerivativeIPR(pipe);
            case CHOKE:
                return calculateHeadLossDerivativeChoke(pipe, fluid);
            case COMPRESSOR:
                return calculateHeadLossDerivativeCompressor(pipe, fluid);
            case REGULATOR:
                return calculateHeadLossDerivativeRegulator(pipe, fluid);
            default:
                // For pipes, tubing, and multiphase: h ~ Q^2, so dh/dQ = 2h/Q
                double headLoss = Math.abs(calculateHeadLoss(pipe, fluid));
                return 2.0 * headLoss / flowKgs;
        }
    }

    /**
     * Calculate dh/dQ for IPR element.
     *
     * @param pipe the IPR element
     * @return dh/dQ in Pa/(kg/s)
     */
    private double calculateHeadLossDerivativeIPR(NetworkPipe pipe) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            flowKgs = 1e-10;
        }
        double pRes = pipe.getReservoirPressure();
        switch(pipe.getIprType()) {
            case VOGEL:
                // d(dP)/dQ from Vogel: numerical differentiation
                double qmax = pipe.getVogelQmax();
                double qRatio = Math.min(flowKgs / qmax, 0.999);
                // Pwf/Pr = (-0.2 + sqrt(0.04 + 3.2*(1-q/qmax))) / 1.6
                double disc = 0.04 + 3.2 * (1.0 - qRatio);
                // d(Pwf/Pr)/d(q/qmax) = -3.2 / (2*1.6*sqrt(disc)) = -1.0/sqrt(disc)
                return pRes / (qmax * Math.sqrt(disc));
            case FETKOVICH:
                double cCoeff = pipe.getFetkovichC();
                double nExp = pipe.getFetkovichN();
                if (cCoeff < 1e-20) {
                    return 1e10;
                }
                // Pwf^2 = Pr^2 - (q/C)^(1/n)
                // dPwf/dq = -(1/(2*n*C)) * (q/C)^(1/n - 1) / sqrt(Pr^2 - (q/C)^(1/n))
                double p2diff = Math.pow(flowKgs / cCoeff, 1.0 / nExp);
                double pwf2 = pRes * pRes - p2diff;
                if (pwf2 < pRes * pRes * 0.01) {
                    // Near or beyond AOF: Pwf ~ 0, derivative singular
                    // Use secant approximation: d(dP)/dQ ≈ 2*dP/Q
                    // dP is approximately pRes when near AOF
                    double dPApprox = pRes - Math.sqrt(Math.max(pwf2, 0.0));
                    return 2.0 * dPApprox / flowKgs;
                }
                double pwf = Math.sqrt(pwf2);
                double dPwf_dq = (1.0 / (2.0 * nExp * cCoeff)) * Math.pow(flowKgs / cCoeff, 1.0 / nExp - 1.0) / pwf;
                return dPwf_dq;
            case PRODUCTIVITY_INDEX:
            default:
                if (pipe.isGasIPR()) {
                    // dP = Pr - sqrt(Pr^2 - q/PI)
                    double pi = Math.max(pipe.getProductivityIndex(), 1e-20);
                    double pwf2Gas = pRes * pRes - flowKgs / pi;
                    if (pwf2Gas < pRes * pRes * 0.01) {
                        // Near AOF: use secant approximation
                        double dPApproxGas = pRes - Math.sqrt(Math.max(pwf2Gas, 0.0));
                        return 2.0 * dPApproxGas / flowKgs;
                    }
                    return 1.0 / (2.0 * pi * Math.sqrt(pwf2Gas));
                } else {
                    return 1.0 / Math.max(pipe.getProductivityIndex(), 1e-20);
                }
        }
    }

    /**
     * Calculate dh/dQ for choke element.
     *
     * @param pipe the choke element
     * @param fluid fluid properties
     * @return dh/dQ in Pa/(kg/s)
     */
    private double calculateHeadLossDerivativeChoke(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            flowKgs = 1e-10;
        }
        double density = fluid.getDensity("kg/m3");
        double kvEff = pipe.getChokeKv() * pipe.getChokeOpening() / 100.0;
        if (kvEff < 1e-10) {
            // Closed valve
            return 1e10;
        }
        // Subcritical derivative: dP = 1e5 * (Q*3600/(rho*Kv))^2
        // d(dP)/dQ = 2 * 1e5 * Q * 3600^2 / (rho^2 * Kv^2)
        double subcriticalDeriv = 2.0 * 1e5 * flowKgs * 3600.0 * 3600.0 / (density * density * kvEff * kvEff);
        // Check if flow is in critical (choked) regime
        // In critical flow, dP is capped at upstream_P * xt, independent of Q
        // The derivative w.r.t. Q is effectively zero (dP depends on P_upstream, not Q)
        // Use a small regularized value to avoid singularity
        NetworkNode fromNode = nodes.get(pipe.getFromNode());
        double upstreamP = fromNode.getPressure();
        double xt = pipe.getChokeCriticalPressureRatio();
        double maxDp = upstreamP * xt;
        double qVolM3hr = (flowKgs / density) * 3600.0;
        double subcriticalDp = 1e5 * Math.pow(qVolM3hr / kvEff, 2);
        if (subcriticalDp > maxDp) {
            // Choked flow: return small regularized derivative
            // Use maxDp / Q as a softer estimate (pressure drop ~ constant)
            return maxDp / flowKgs;
        }
        return subcriticalDeriv;
    }

    /**
     * Calculate dh/dQ for compressor element.
     *
     * <p>
     * For a compressor (which produces a pressure rise), the head loss is negative. The derivative reflects how the
     * pressure rise changes with flow. At high flow, head decreases per the compressor curve. A first-order approximation
     * uses 2|h|/Q.
     * </p>
     *
     * @param pipe the compressor element
     * @param fluid fluid properties
     * @return dh/dQ in Pa/(kg/s) — typically negative (head rise decreases with more flow)
     */
    private double calculateHeadLossDerivativeCompressor(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            flowKgs = 1e-10;
        }
        double headLoss = calculateHeadLoss(pipe, fluid);
        // Compressor head is negative (pressure rise); derivative ~ 2|h|/Q
        return 2.0 * Math.abs(headLoss) / flowKgs;
    }

    /**
     * Calculate dh/dQ for regulator (pressure reducing valve) element.
     *
     * <p>
     * A regulator maintains a set-point downstream pressure. When it is active (upstream pressure above set-point), the
     * pressure drop is nearly independent of flow, so the derivative is small.
     * </p>
     *
     * @param pipe the regulator element
     * @param fluid fluid properties
     * @return dh/dQ in Pa/(kg/s)
     */
    private double calculateHeadLossDerivativeRegulator(NetworkPipe pipe, SystemInterface fluid) {
        double flowKgs = Math.abs(pipe.getFlowRate());
        if (flowKgs < 1e-10) {
            flowKgs = 1e-10;
        }
        NetworkNode fromNode = nodes.get(pipe.getFromNode());
        double upstreamP = fromNode.getPressure();
        double setPoint = pipe.getRegulatorSetPoint();
        if (upstreamP > setPoint) {
            // Active regulator: dP ≈ constant (upstream P - setPoint), so dh/dQ ~ dP/Q
            double dP = upstreamP - setPoint;
            return dP / flowKgs;
        }
        // Fully open: behaves like a short pipe, use quadratic approximation
        double headLoss = Math.abs(calculateHeadLoss(pipe, fluid));
        return 2.0 * headLoss / flowKgs;
    }

    /**
     * Detect loops in the network using DFS spanning tree algorithm.
     */
    private void detectLoops() {
        LoopDetector detector = new LoopDetector();
        // Add edges to detector
        for (NetworkPipe pipe : pipes.values()) {
            detector.addEdge(pipe.getFromNode(), pipe.getToNode(), pipe.getName());
        }
        // Find loops
        loops = detector.findLoops();
        if (!loops.isEmpty()) {
            logger.info("Detected " + loops.size() + " independent loop(s) in network");
        }
    }

    /**
     * Run Hardy Cross iterative solver.
     *
     * @param id calculation identifier
     */
    private void runHardyCross(UUID id) {
        if (loops == null || loops.isEmpty()) {
            logger.info("No loops detected - using sequential solver");
            runSequential(id);
            return;
        }
        // Initialize fluid for calculations (must have density and viscosity)
        SystemInterface fluid = fluidTemplate.clone();
        try {
            neqsim.thermodynamicoperations.ThermodynamicOperations ops = new neqsim.thermodynamicoperations.ThermodynamicOperations(fluid);
            ops.TPflash();
        } catch (Exception ex) {
            logger.warn("TP flash failed for fluid template: " + ex.getMessage());
        }
        fluid.initProperties();
        iterationCount = 0;
        converged = false;
        while (iterationCount < maxIterations && !converged) {
            iterationCount++;
            maxResidual = 0.0;
            // Update head losses for all pipes
            for (NetworkPipe pipe : pipes.values()) {
                double headLoss = calculateHeadLoss(pipe, fluid);
                pipe.setHeadLoss(headLoss);
            }
            // Calculate corrections for each loop
            for (NetworkLoop loop : loops) {
                // Calculate head loss imbalance around the loop
                double imbalance = 0.0;
                double derivativeSum = 0.0;
                for (NetworkLoop.LoopMember member : loop.getMembers()) {
                    NetworkPipe pipe = pipes.get(member.getPipeName());
                    if (pipe != null) {
                        // Head loss with sign based on loop direction
                        imbalance += member.getDirection() * pipe.getHeadLoss();
                        // Derivative magnitude
                        derivativeSum += calculateHeadLossDerivative(pipe, fluid);
                    }
                }
                // Update max residual
                maxResidual = Math.max(maxResidual, Math.abs(imbalance));
                // Calculate flow correction
                double correction = 0.0;
                if (derivativeSum > 1e-10) {
                    correction = -imbalance / derivativeSum;
                    correction *= relaxationFactor;
                }
                // Apply correction to all pipes in loop
                for (NetworkLoop.LoopMember member : loop.getMembers()) {
                    NetworkPipe pipe = pipes.get(member.getPipeName());
                    if (pipe != null) {
                        double newFlow = pipe.getFlowRate() + member.getDirection() * correction;
                        pipe.setFlowRate(newFlow);
                    }
                }
            }
            // Check convergence
            if (maxResidual < tolerance) {
                converged = true;
            }
            if (iterationCount % 10 == 0) {
                logger.debug("Hardy Cross iteration " + iterationCount + ", max residual: " + maxResidual + " Pa");
            }
        }
        if (converged) {
            logger.info("Hardy Cross converged in " + iterationCount + " iterations, residual: " + maxResidual + " Pa");
        } else {
            logger.warn("Hardy Cross did not converge after " + iterationCount + " iterations, residual: " + maxResidual + " Pa");
        }
        // Update node pressures based on final flow distribution
        updateNodePressures(fluid);
    }

    /**
     * Run sequential solver for tree networks.
     *
     * @param id calculation identifier
     */
    private void runSequential(UUID id) {
        // For tree networks, solve from sources to sinks
        // This is the default behavior for non-looped networks
        if (fluidTemplate == null) {
            throw new IllegalStateException("Fluid template not set");
        }
        // Initialize pipe models if needed
        initializePipeModels();
        // Run each pipe model
        for (String pipeName : pipeNames) {
            NetworkPipe pipe = pipes.get(pipeName);
            if (pipe.getPipeModel() != null) {
                pipe.getPipeModel().run(id);
                // Extract head loss from model
                double inletP = pipe.getPipeModel().getInletStream().getPressure("Pa");
                double outletP = pipe.getPipeModel().getOutletStream().getPressure("Pa");
                pipe.setHeadLoss(inletP - outletP);
            }
        }
        converged = true;
        iterationCount = 1;
    }

    /**
     * Initialize AdiabaticPipe models for each pipe.
     */
    private void initializePipeModels() {
        for (NetworkPipe pipe : pipes.values()) {
            if (pipe.getPipeModel() == null) {
                NetworkNode fromNode = nodes.get(pipe.getFromNode());
                // Create inlet stream
                SystemInterface inletFluid = fluidTemplate.clone();
                inletFluid.setTemperature(fromNode.getTemperature());
                // bara
                inletFluid.setPressure(fromNode.getPressure() / 1e5);
                Stream inlet = new Stream(pipe.getName() + "_inlet", inletFluid);
                inlet.setFlowRate(Math.abs(pipe.getFlowRate()), "kg/sec");
                inlet.run();
                // Create pipe model
                AdiabaticPipe model = new AdiabaticPipe(pipe.getName(), inlet);
                model.setLength(pipe.getLength());
                model.setDiameter(pipe.getDiameter());
                pipe.setPipeModel(model);
            }
        }
    }

    /**
     * Update node pressures based on calculated head losses.
     *
     * @param fluid fluid for calculations
     */
    private void updateNodePressures(SystemInterface fluid) {
        // Start from source nodes (fixed pressure) and propagate
        for (NetworkNode node : nodes.values()) {
            if (node.isPressureFixed()) {
                propagatePressure(node.getName(), fluid);
            }
        }
    }

    /**
     * Propagate pressure from a node to connected nodes.
     *
     * @param nodeName starting node name
     * @param fluid fluid for calculations
     */
    private void propagatePressure(String nodeName, SystemInterface fluid) {
        java.util.Set<String> visited = new java.util.HashSet<>();
        java.util.Queue<String> queue = new java.util.LinkedList<>();
        queue.add(nodeName);
        visited.add(nodeName);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            NetworkNode currentNode = nodes.get(current);
            // Find all connected pipes
            for (NetworkPipe pipe : pipes.values()) {
                String neighbor = null;
                double pressureDrop = 0.0;
                if (pipe.getFromNode().equals(current)) {
                    neighbor = pipe.getToNode();
                    // Positive = pressure drops from->to
                    pressureDrop = pipe.getHeadLoss();
                } else if (pipe.getToNode().equals(current)) {
                    neighbor = pipe.getFromNode();
                    // Negative = pressure drops to->from
                    pressureDrop = -pipe.getHeadLoss();
                }
                if (neighbor != null && !visited.contains(neighbor)) {
                    NetworkNode neighborNode = nodes.get(neighbor);
                    if (!neighborNode.isPressureFixed()) {
                        neighborNode.setPressure(currentNode.getPressure() - pressureDrop);
                    }
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Update hydraulic properties (velocity, Reynolds, friction factor) for all pipes.
     */
    private void updatePipeHydraulicProperties() {
        if (fluidTemplate == null) {
            return;
        }
        SystemInterface fluid = fluidTemplate.clone();
        try {
            neqsim.thermodynamicoperations.ThermodynamicOperations ops = new neqsim.thermodynamicoperations.ThermodynamicOperations(fluid);
            ops.TPflash();
            fluid.initProperties();
        } catch (Exception ex) {
            logger.warn("TP flash failed in property update: " + ex.getMessage());
            return;
        }
        for (NetworkPipe pipe : pipes.values()) {
            double headLoss = calculateHeadLoss(pipe, fluid);
            pipe.setHeadLoss(headLoss);
        }
    }

    public void updateCompositionalMixing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> checkErosionalVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Gas Quality Tracking (ISO 6976)
    // =====================================================================
    public Map<String, double[]> calculateGasQuality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getNodeGasQuality(String nodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> checkGasQualityLimits(double wobbeMin, double wobbeMax) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Oil Quality Tracing (TVP / RVP per ASTM D6377)
    // =====================================================================
    public Map<String, double[]> calculateOilQuality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimate the node temperature in Kelvin.
     *
     * <p>
     * For source nodes, uses the inlet fluid temperature. For other nodes, uses 15 deg C as a default. This can be
     * overridden with per-node temperature data if available.
     * </p>
     *
     * @param nodeName the node name
     * @return temperature in Kelvin
     */
    private double estimateNodeTemperature(String nodeName) {
        SystemInterface fluid = nodeFluidMap.get(nodeName);
        if (fluid != null && fluid.getTemperature() > 0) {
            // already in K
            return fluid.getTemperature();
        }
        // default 15C
        return 273.15 + 15.0;
    }

    public double[] getNodeOilQuality(String nodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> checkOilQualityLimits(double tvpMaxBara, double rvpMaxBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Nodal Analysis (IPR-VLP Crossplot)
    // =====================================================================
    public Map<String, double[]> nodalAnalysis(String iprElementName, String outflowElementName, int numPoints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute IPR flow rate at a given bottom-hole pressure.
     *
     * @param iprPipe the IPR element
     * @param pResPa reservoir pressure in Pa
     * @param bhpPa bottom-hole pressure in Pa
     * @return flow rate in kg/s (positive)
     */
    private double computeIPRFlowRate(NetworkPipe iprPipe, double pResPa, double bhpPa) {
        if (bhpPa >= pResPa) {
            return 0.0;
        }
        double pi = iprPipe.getProductivityIndex();
        if (iprPipe.isGasIPR()) {
            return pi * (pResPa * pResPa - bhpPa * bhpPa);
        } else {
            if (iprPipe.getIprType() == IPRType.VOGEL) {
                double ratio = bhpPa / pResPa;
                double qRatio = 1.0 - 0.2 * ratio - 0.8 * ratio * ratio;
                return iprPipe.getVogelQmax() * Math.max(0.0, qRatio);
            }
            return pi * (pResPa - bhpPa);
        }
    }

    /**
     * Estimate VLP (outflow) rate at a given bottom-hole pressure.
     *
     * <p>
     * For a pipe/choke downstream of the well, this estimates the flow rate that the outflow system can deliver given the
     * available driving pressure (BHP minus downstream network pressure).
     * </p>
     *
     * @param outPipe the outflow element
     * @param bhpPa available bottom-hole pressure in Pa
     * @return flow rate in kg/s (positive)
     */
    private double estimateVLPRate(NetworkPipe outPipe, double bhpPa) {
        // Get downstream node pressure as back-pressure
        NetworkNode downNode = nodes.get(outPipe.getToNode());
        double pDownPa = (downNode != null) ? downNode.getPressure() : 1e5;
        double dpAvailable = bhpPa - pDownPa;
        if (dpAvailable <= 0) {
            return 0.0;
        }
        // Estimate flow from element type
        if (outPipe.getElementType() == NetworkElementType.CHOKE) {
            double kv = outPipe.getChokeKv();
            double opening = outPipe.getChokeOpening() / 100.0;
            if (kv < 1e-10 || opening < 0.01) {
                return 0.0;
            }
            double density = (fluidTemplate != null) ? fluidTemplate.getDensity("kg/m3") : 50.0;
            if (density < 1.0) {
                density = 50.0;
            }
            double sg = density / 1000.0;
            double dpBar = dpAvailable / 1e5;
            double qm3hr = kv * opening * Math.sqrt(dpBar / Math.max(sg, 0.001));
            // kg/s
            return qm3hr * density / 3600.0;
        }
        // For pipes: Q ~ sqrt(dP) relationship using Darcy-Weisbach
        double diameter = outPipe.getDiameter();
        double length = outPipe.getLength();
        if (diameter < 0.001 || length < 0.1) {
            return 0.0;
        }
        double density = (fluidTemplate != null) ? fluidTemplate.getDensity("kg/m3") : 50.0;
        if (density < 1.0) {
            density = 50.0;
        }
        double area = Math.PI * diameter * diameter / 4.0;
        // Simplified: dP = f * L/D * rho * v^2 / 2, so v ~ sqrt(2 * dP * D / (f * L * rho))
        double fGuess = 0.015;
        double vGuess = Math.sqrt(2.0 * dpAvailable * diameter / (fGuess * length * density));
        return density * area * vGuess;
    }

    // =====================================================================
    // Constraint Envelope Checking
    // =====================================================================
    public void setNodePressureLimits(String nodeName, double minPressureBar, double maxPressureBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setElementFlowLimits(String elementName, double minFlowKgHr, double maxFlowKgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> checkConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getConstraintViolations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Compressor Fuel Gas Consumption
    // =====================================================================
    public void setFuelGasHeatRate(double heatRateKJPerKWh) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelGasHeatRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> calculateFuelGasConsumption() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimate compressor shaft power from polytropic head calculation.
     *
     * @param compPipe the compressor element
     * @return estimated power in kW
     */
    private double estimateCompressorPower(NetworkPipe compPipe) {
        String fromNodeName = compPipe.getFromNode();
        String toNodeName = compPipe.getToNode();
        NetworkNode fromNode = nodes.get(fromNodeName);
        NetworkNode toNode = nodes.get(toNodeName);
        if (fromNode == null || toNode == null) {
            return 0.0;
        }
        double pSuction = fromNode.getPressure();
        double pDischarge = toNode.getPressure();
        if (pSuction < 1e3 || pDischarge <= pSuction) {
            return 0.0;
        }
        // kg/s
        double massFlow = Math.abs(compPipe.getFlowRate());
        // typical k for natural gas
        double gamma = 1.3;
        double efficiency = compPipe.getCompressorEfficiency();
        if (efficiency < 0.1) {
            efficiency = 0.75;
        }
        // Polytropic head: Wp = (gamma/(gamma-1)) * R*T/M * [(Pd/Ps)^((gamma-1)/gamma) - 1] / eff
        // K
        double temp = fromNode.getTemperature();
        // kg/mol
        double molarMass = (fluidTemplate != null) ? fluidTemplate.getMolarMass() : 0.018;
        if (molarMass < 0.001) {
            molarMass = 0.018;
        }
        // J/(mol·K)
        double R = 8.314;
        double pratio = pDischarge / pSuction;
        double exponent = (gamma - 1.0) / gamma;
        double polyHead = (gamma / (gamma - 1.0)) * (R * temp / molarMass) * (Math.pow(pratio, exponent) - 1.0) / efficiency;
        double powerW = massFlow * polyHead;
        // kW
        return powerW / 1000.0;
    }

    public double getTotalFuelGasRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelGasPercentage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double optimizeChokeOpenings(int maxIterations, double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalSinkFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void exportVFPTables(String filePath, double[] flowRates, double[] thps, double[] waterCuts, double[] gors) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Generate BHP table for a well element across parameter ranges.
     *
     * @param pipe the well element (IPR or tubing)
     * @param flowRates flow rates to evaluate (Sm3/d)
     * @param thps tubing head pressures (bara)
     * @param waterCuts water cut values (fraction)
     * @param gors GOR values (Sm3/Sm3)
     * @return 5D BHP table: [flow][thp][wc][gor][alq]
     */
    private double[][][][][] generateBHPTable(NetworkPipe pipe, double[] flowRates, double[] thps, double[] waterCuts, double[] gors) {
        int nFlow = flowRates.length;
        int nThp = thps.length;
        int nWc = waterCuts != null ? waterCuts.length : 1;
        int nGor = gors != null ? gors.length : 1;
        // No artificial lift for now
        int nAlq = 1;
        double[][][][][] bhpTable = new double[nFlow][nThp][nWc][nGor][nAlq];
        double pRes = pipe.getReservoirPressure();
        if (pRes < 1.0) {
            // Use source node pressure as reservoir pressure
            NetworkNode srcNode = nodes.get(pipe.getFromNode());
            if (srcNode != null) {
                pRes = srcNode.getPressure();
            }
        }
        for (int f = 0; f < nFlow; f++) {
            for (int t = 0; t < nThp; t++) {
                for (int w = 0; w < nWc; w++) {
                    for (int g = 0; g < nGor; g++) {
                        // Calculate BHP from IPR at this flow rate
                        double qSm3d = flowRates[f];
                        // Convert to kg/s using approximate density (gas ~0.8 kg/m3 at std
                        // conditions)
                        double qKgs = qSm3d * 0.8 / 86400.0;
                        double bhp;
                        switch(pipe.getIprType()) {
                            case VOGEL:
                                double qmax = pipe.getVogelQmax();
                                double qRatio = Math.min(Math.abs(qKgs) / qmax, 0.999);
                                double pwfRatio = (-0.2 + Math.sqrt(0.04 + 3.2 * (1.0 - qRatio))) / 1.6;
                                bhp = pRes * pwfRatio;
                                break;
                            case FETKOVICH:
                                double cCoeff = pipe.getFetkovichC();
                                double nExp = pipe.getFetkovichN();
                                double p2d = Math.pow(Math.abs(qKgs) / cCoeff, 1.0 / nExp);
                                bhp = Math.sqrt(Math.max(pRes * pRes - p2d, 0.0));
                                break;
                            default:
                                double pi = pipe.getProductivityIndex();
                                if (pipe.isGasIPR()) {
                                    bhp = Math.sqrt(Math.max(pRes * pRes - Math.abs(qKgs) / pi, 0.0));
                                } else {
                                    bhp = pRes - Math.abs(qKgs) / Math.max(pi, 1e-20);
                                }
                                break;
                        }
                        // Convert to bara
                        bhpTable[f][t][w][g][0] = Math.max(bhp / 1e5, 0.0);
                    }
                }
            }
        }
        return bhpTable;
    }

    // =====================================================================
    // Advanced Production Optimization
    // =====================================================================
    /**
     * Per-well oil price for revenue-based optimization (USD/kg).
     */
    private final transient Map<String, Double> wellOilPrices = new LinkedHashMap<>();

    /**
     * Per-well gas price for revenue-based optimization (USD/kg).
     */
    private final transient Map<String, Double> wellGasPrices = new LinkedHashMap<>();

    /**
     * Last optimization results per well.
     */
    private final transient Map<String, double[]> wellAllocationResults = new LinkedHashMap<>();

    public void setOilPrice(double pricePerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasPrice(double pricePerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellPrice(String wellOrChokeName, double pricePerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double optimizeProduction(int maxIterations, double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute the optimization objective (revenue or total flow).
     *
     * @return objective value
     */
    private double computeObjective() {
        if (wellOilPrices.isEmpty()) {
            // kg/hr
            return getTotalSinkFlow() * 3600.0;
        }
        double revenue = 0.0;
        for (NetworkPipe pipe : pipes.values()) {
            if (pipe.getElementType() == NetworkElementType.CHOKE || pipe.getElementType() == NetworkElementType.WELL_IPR) {
                // kg/hr
                double rate = Math.abs(pipe.getFlowRate()) * 3600.0;
                Double price = wellOilPrices.get(pipe.getName());
                if (price != null) {
                    revenue += rate * price;
                } else {
                    revenue += rate;
                }
            }
        }
        return revenue;
    }

    /**
     * Compute objective with penalty for constraint violations.
     *
     * @return penalized objective
     */
    private double computeConstrainedObjective() {
        double obj = computeObjective();
        List<String> violations = checkConstraints();
        if (!violations.isEmpty()) {
            obj -= violations.size() * Math.abs(obj) * 0.1;
        }
        // Also check erosional velocity
        List<String> erosions = checkErosionalVelocity();
        if (!erosions.isEmpty()) {
            obj -= erosions.size() * Math.abs(obj) * 0.05;
        }
        return obj;
    }

    /**
     * Build per-well allocation report after optimization.
     */
    private void buildWellAllocationReport() {
        wellAllocationResults.clear();
        for (NetworkPipe pipe : pipes.values()) {
            if (pipe.getElementType() == NetworkElementType.WELL_IPR || pipe.getElementType() == NetworkElementType.CHOKE) {
                // kg/hr
                double rate = Math.abs(pipe.getFlowRate()) * 3600.0;
                Double price = wellOilPrices.get(pipe.getName());
                double rev = (price != null) ? rate * price : rate;
                double opening = pipe.getChokeOpening();
                // [0]=rate_kg_hr, [1]=revenue_usd_hr, [2]=choke_opening_pct
                wellAllocationResults.put(pipe.getName(), new double[] { rate, rev, opening });
            }
        }
    }

    public Map<String, double[]> getWellAllocationResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Sensitivity Analysis (Parametric Sweep)
    // =====================================================================
    public Map<String, double[]> sensitivityAnalysis(String elementName, String parameterType, double[] values) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Apply a parameter value to a network element.
     *
     * @param elementName element name
     * @param parameterType parameter type
     * @param value value to set
     */
    private void applyParameterValue(String elementName, String parameterType, double value) {
        NetworkPipe pipe = getPipe(elementName);
        NetworkNode node = nodes.get(elementName);
        if (pipe != null) {
            switch(parameterType) {
                case "choke_opening":
                    pipe.setChokeOpening(Math.max(1.0, Math.min(100.0, value)));
                    break;
                case "reservoir_pressure":
                    // bara -> Pa
                    pipe.setReservoirPressure(value * 1e5);
                    break;
                case "well_pi":
                    pipe.setProductivityIndex(value);
                    break;
                case "pipe_diameter":
                    pipe.setDiameter(value);
                    break;
                default:
                    break;
            }
        } else if (node != null && "sink_pressure".equals(parameterType)) {
            node.setPressure(value * 1e5);
        }
    }

    // =====================================================================
    // Production Forecast (Time-Stepping)
    // =====================================================================
    public Map<String, double[]> productionForecast(double[] reservoirPressures, double[] timestepYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Enhanced VFP Table Generation
    // =====================================================================
    public Map<String, double[][]> generateCoupledVFPTables(double[] flowRates_kghr, double[] thps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compute BHP from IPR model given a flow rate.
     *
     * @param iprPipe the IPR element
     * @param pResPa reservoir pressure in Pa
     * @param qKgs flow rate in kg/s
     * @return bottom-hole pressure in Pa
     */
    private double computeBHPFromIPR(NetworkPipe iprPipe, double pResPa, double qKgs) {
        double pi = iprPipe.getProductivityIndex();
        if (qKgs <= 0) {
            return pResPa;
        }
        switch(iprPipe.getIprType()) {
            case VOGEL:
                double qmax = iprPipe.getVogelQmax();
                double qRatio = Math.min(Math.abs(qKgs) / qmax, 0.999);
                double pwfRatio = (-0.2 + Math.sqrt(0.04 + 3.2 * (1.0 - qRatio))) / 1.6;
                return pResPa * Math.max(pwfRatio, 0.0);
            case FETKOVICH:
                double cCoeff = iprPipe.getFetkovichC();
                double nExp = iprPipe.getFetkovichN();
                double p2diff = Math.pow(Math.abs(qKgs) / cCoeff, 1.0 / nExp);
                return Math.sqrt(Math.max(pResPa * pResPa - p2diff, 0.0));
            default:
                if (iprPipe.isGasIPR()) {
                    return Math.sqrt(Math.max(pResPa * pResPa - Math.abs(qKgs) / pi, 0.0));
                }
                return Math.max(pResPa - Math.abs(qKgs) / Math.max(pi, 1e-20), 0.0);
        }
    }

    /**
     * Estimate pressure drop through a network element at a given flow rate.
     *
     * @param pipe the network element
     * @param qKgs flow rate in kg/s
     * @return pressure drop in Pa (positive)
     */
    private double estimatePressureDropAtRate(NetworkPipe pipe, double qKgs) {
        if (qKgs <= 0) {
            return 0.0;
        }
        double density = (fluidTemplate != null) ? fluidTemplate.getDensity("kg/m3") : 50.0;
        if (density < 1.0) {
            density = 50.0;
        }
        if (pipe.getElementType() == NetworkElementType.CHOKE) {
            double kv = pipe.getChokeKv();
            double opening = pipe.getChokeOpening() / 100.0;
            if (kv < 1e-10 || opening < 0.01) {
                return 1e7;
            }
            double sg = density / 1000.0;
            double qm3hr = qKgs * 3600.0 / density;
            double dpBar = (qm3hr / (kv * opening)) * (qm3hr / (kv * opening)) * sg;
            return dpBar * 1e5;
        }
        double dia = pipe.getDiameter();
        double len = pipe.getLength();
        if (dia < 0.001 || len < 0.1) {
            return 0.0;
        }
        double area = Math.PI * dia * dia / 4.0;
        double velocity = qKgs / (density * area);
        double fFriction = 0.015;
        return fFriction * (len / dia) * 0.5 * density * velocity * velocity;
    }

    public void exportCoupledVFPTables(String filePath, double[] flowRates_kghr, double[] thps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> generateNetworkBackpressureCurve(String exportNodeName, double[] flowRates_kghr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> validateVFPPoint(double[][] vfpTable, double[] flowRates_kghr, double[] thps, double actualRate, double actualTHP, double actualBHP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Bilinear interpolation in a 2D VFP table.
     *
     * @param table BHP table [flowRate][THP]
     * @param xAxis flow rate axis
     * @param yAxis THP axis
     * @param x query flow rate
     * @param y query THP
     * @return interpolated BHP
     */
    private double interpolateVFP(double[][] table, double[] xAxis, double[] yAxis, double x, double y) {
        // Find bounding indices for x
        int ix = 0;
        for (int i = 0; i < xAxis.length - 1; i++) {
            if (x >= xAxis[i] && x <= xAxis[i + 1]) {
                ix = i;
                break;
            }
            if (x > xAxis[i]) {
                ix = i;
            }
        }
        int ix2 = Math.min(ix + 1, xAxis.length - 1);
        // Find bounding indices for y
        int iy = 0;
        for (int i = 0; i < yAxis.length - 1; i++) {
            if (y >= yAxis[i] && y <= yAxis[i + 1]) {
                iy = i;
                break;
            }
            if (y > yAxis[i]) {
                iy = i;
            }
        }
        int iy2 = Math.min(iy + 1, yAxis.length - 1);
        // Bilinear interpolation factors
        double fx = (ix == ix2) ? 0.0 : (x - xAxis[ix]) / (xAxis[ix2] - xAxis[ix]);
        double fy = (iy == iy2) ? 0.0 : (y - yAxis[iy]) / (yAxis[iy2] - yAxis[iy]);
        double v00 = table[ix][iy];
        double v10 = table[ix2][iy];
        double v01 = table[ix][iy2];
        double v11 = table[ix2][iy2];
        return v00 * (1 - fx) * (1 - fy) + v10 * fx * (1 - fy) + v01 * (1 - fx) * fy + v11 * fx * fy;
    }

    public String getNetworkReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initialize pressures for free (non-fixed) nodes using BFS propagation from fixed-pressure nodes. This produces a
     * reasonable pressure gradient across the network, especially important for production networks where junctions sit
     * between high-pressure sources and low-pressure sinks.
     *
     * @param freeNodeList names of free nodes needing pressure initialization
     */
    private void initializeFreeNodePressures(List<String> freeNodeList) {
        // Find pressure range from fixed nodes
        double maxP = Double.MIN_VALUE;
        double minP = Double.MAX_VALUE;
        for (NetworkNode node : nodes.values()) {
            if (node.isPressureFixed()) {
                maxP = Math.max(maxP, node.getPressure());
                minP = Math.min(minP, node.getPressure());
            }
        }
        if (maxP <= minP) {
            // Fallback: all fixed pressures are the same
            for (String name : freeNodeList) {
                NetworkNode node = nodes.get(name);
                if (node.getPressure() < 1.0) {
                    node.setPressure(maxP * 0.9);
                }
            }
            return;
        }
        // BFS from fixed-pressure nodes: assign intermediate pressures based on
        // graph distance (hop count) from sources and sinks.
        Map<String, Integer> distFromSource = new HashMap<>();
        Map<String, Integer> distFromSink = new HashMap<>();
        // BFS from sources (high pressure)
        java.util.Queue<String> queue = new java.util.LinkedList<>();
        for (NetworkNode node : nodes.values()) {
            if (node.getType() == NodeType.SOURCE) {
                queue.add(node.getName());
                distFromSource.put(node.getName(), 0);
            }
        }
        bfsDistances(queue, distFromSource);
        // BFS from sinks (low pressure)
        queue.clear();
        for (NetworkNode node : nodes.values()) {
            if (node.getType() == NodeType.SINK) {
                queue.add(node.getName());
                distFromSink.put(node.getName(), 0);
            }
        }
        bfsDistances(queue, distFromSink);
        // Interpolate pressure for free nodes based on relative distance
        for (String name : freeNodeList) {
            NetworkNode node = nodes.get(name);
            if (node.getPressure() >= 1.0) {
                // Already initialized
                continue;
            }
            int dSrc = distFromSource.getOrDefault(name, 1);
            int dSnk = distFromSink.getOrDefault(name, 1);
            int total = dSrc + dSnk;
            if (total == 0) {
                total = 1;
            }
            // Linear interpolation: closer to source -> higher pressure
            // 0 = at source, 1 = at sink
            double fraction = (double) dSrc / total;
            double interpP = maxP - fraction * (maxP - minP);
            // Add small perturbation to avoid identical pressures at same depth
            interpP *= (0.98 + 0.02 * dSrc);
            node.setPressure(interpP);
        }
    }

    /**
     * BFS distance computation from seed nodes through pipe connections.
     *
     * @param queue initial queue of seed nodes
     * @param dist map to populate with distances
     */
    private void bfsDistances(java.util.Queue<String> queue, Map<String, Integer> dist) {
        while (!queue.isEmpty()) {
            String current = queue.poll();
            int d = dist.get(current);
            for (NetworkPipe pipe : pipes.values()) {
                String neighbor = null;
                if (pipe.getFromNode().equals(current)) {
                    neighbor = pipe.getToNode();
                } else if (pipe.getToNode().equals(current)) {
                    neighbor = pipe.getFromNode();
                }
                if (neighbor != null && !dist.containsKey(neighbor)) {
                    dist.put(neighbor, d + 1);
                    queue.add(neighbor);
                }
            }
        }
    }

    /**
     * Run Newton-Raphson Global Gradient Algorithm (Todini-Pilati, 1988).
     *
     * <p>
     * Solves the system of nodal mass balance equations + pipe head loss equations simultaneously using a Newton-Raphson
     * scheme. This is the algorithm used by EPANET and PIPESIM Network.
     * </p>
     *
     * <p>
     * The method solves: [A11 A12] [dQ] = [f1] where A11 = diag(dh/dQ), A12 = incidence matrix, [A21 0 ] [dH] = [f2] A21
     * = A12^T, f1 = head residuals, f2 = flow residuals
     * </p>
     *
     * @param id calculation identifier
     */
    private void runNewtonRaphson(UUID id) {
        // Initialize fluid for property calculation
        SystemInterface fluid = fluidTemplate.clone();
        try {
            neqsim.thermodynamicoperations.ThermodynamicOperations ops = new neqsim.thermodynamicoperations.ThermodynamicOperations(fluid);
            ops.TPflash();
        } catch (Exception ex) {
            logger.warn("TP flash failed for fluid template: " + ex.getMessage());
        }
        fluid.initProperties();
        // Build ordered lists for matrix indexing
        List<String> pipeList = new ArrayList<>(pipeNames);
        List<String> freeNodeList = new ArrayList<>();
        for (NetworkNode node : nodes.values()) {
            if (!node.isPressureFixed()) {
                freeNodeList.add(node.getName());
            }
        }
        // number of pipes/elements
        int np = pipeList.size();
        // number of free nodes (unknown pressures)
        int nn = freeNodeList.size();
        // When nn == 0 (all pressures fixed), the Schur complement is empty and
        // the back-substitution dQ = D^{-1}*(-f1) determines flows directly from
        // pressure differences. This is the "pressure-pressure" deliverability mode.
        // Initialize pressures for free nodes using propagation from fixed-pressure nodes.
        // For production networks, this creates a reasonable pressure gradient from
        // sources (high P) through junctions to sinks (low P).
        initializeFreeNodePressures(freeNodeList);
        iterationCount = 0;
        converged = false;
        double density = fluid.getDensity("kg/m3");
        while (iterationCount < maxIterations && !converged) {
            iterationCount++;
            // --- Step 1: Calculate h(Q) and dh/dQ for each element ---
            // For standard pipes: h = r*Q*|Q| and dh/dQ = 2*r*|Q|
            // For IPR/choke/tubing: use element-specific models via calculateHeadLoss
            // kg/s
            double[] pipeFlowsSI = new double[np];
            // Pa (signed)
            double[] elementHeadLoss = new double[np];
            // dh/d|Q| in Pa/(kg/s)
            double[] elementDerivative = new double[np];
            for (int i = 0; i < np; i++) {
                NetworkPipe pipe = pipes.get(pipeList.get(i));
                // Already in kg/s
                pipeFlowsSI[i] = pipe.getFlowRate();
                // Calculate head loss using the element-specific model
                elementHeadLoss[i] = calculateHeadLoss(pipe, fluid);
                elementDerivative[i] = calculateHeadLossDerivative(pipe, fluid);
            }
            // --- Step 2: Build and solve the linearized system ---
            // Using Schur complement with generalized A11 = diag(dh/dQ):
            // A11*dQ + A12*dH = -f1 and A21*dQ = -f2
            // Schur: (A21 * A11^{-1} * A12) * dH = -f2 + A21 * A11^{-1} * f1
            // Build A11 diagonal (inverse): 1/derivative for each element
            double[] a11inv = new double[np];
            for (int i = 0; i < np; i++) {
                double deriv = elementDerivative[i];
                if (deriv < 1e-10) {
                    // Avoid singularity
                    deriv = 1e-10;
                }
                a11inv[i] = 1.0 / deriv;
            }
            // Build head residuals: f1_i = h_i(Q_i) - (P_from - P_to) + rho*g*(z_to - z_from)
            // Note: calculateHeadLoss already includes elevation for pipes/tubing.
            // For the NR system we need: h_element(Q) = P_from - P_to (at solution)
            // Residual: f1_i = h_element(Q) - (P_from - P_to)
            double[] f1 = new double[np];
            for (int i = 0; i < np; i++) {
                NetworkPipe pipe = pipes.get(pipeList.get(i));
                double pFromPa = nodes.get(pipe.getFromNode()).getPressure();
                double pToPa = nodes.get(pipe.getToNode()).getPressure();
                // For standard pipes: headLoss already includes sign and elevation
                // Residual = headLoss - (P_from - P_to). When converged, headLoss = P_from - P_to
                if (pipe.getElementType() == NetworkElementType.PIPE || pipe.getElementType() == NetworkElementType.MULTIPHASE_PIPE) {
                    // calculateHeadLoss returns signed value with elevation included
                    double elevDiff = nodes.get(pipe.getToNode()).getElevation() - nodes.get(pipe.getFromNode()).getElevation();
                    double absFlow = Math.abs(pipeFlowsSI[i]);
                    if (absFlow < 1e-10) {
                        absFlow = 1e-10;
                    }
                    // Resistance formulation: r*Q*|Q| + rho*g*dz = P_from - P_to
                    double area = Math.PI * pipe.getDiameter() * pipe.getDiameter() / 4.0;
                    double vel = absFlow / (density * area);
                    double viscosity = fluid.getViscosity("kg/msec");
                    double reynolds = density * vel * pipe.getDiameter() / viscosity;
                    double ff;
                    if (reynolds < 2300) {
                        ff = 64.0 / Math.max(reynolds, 1.0);
                    } else {
                        double e = pipe.getRoughness() / pipe.getDiameter();
                        ff = 0.25 / Math.pow(Math.log10(e / 3.7 + 5.74 / Math.pow(reynolds, 0.9)), 2);
                    }
                    double resistance = ff * pipe.getLength() / (pipe.getDiameter() * 2.0 * density * area * area);
                    // Apply pipe efficiency factor (aging/fouling): increase effective resistance
                    double effFactor = pipe.getPipeEfficiency();
                    if (effFactor > 0.01 && effFactor < 1.0) {
                        resistance = resistance / effFactor;
                    }
                    f1[i] = resistance * pipeFlowsSI[i] * Math.abs(pipeFlowsSI[i]) - (pFromPa - pToPa) + density * 9.81 * elevDiff;
                } else {
                    // For IPR, choke, tubing: elementHeadLoss is the signed ΔP(Q)
                    // Residual = |elementHeadLoss| - (P_from - P_to) for positive flow dir
                    f1[i] = elementHeadLoss[i] - (pFromPa - pToPa);
                }
            }
            // Build node flow residuals: f2_j = demand_j - sum(Q_i * sign_ij)
            double[] f2 = new double[nn];
            for (int j = 0; j < nn; j++) {
                String nodeName = freeNodeList.get(j);
                NetworkNode node = nodes.get(nodeName);
                double netFlow = node.getDemand();
                for (int i = 0; i < np; i++) {
                    NetworkPipe pipe = pipes.get(pipeList.get(i));
                    if (pipe.getToNode().equals(nodeName)) {
                        // inflow
                        netFlow -= pipeFlowsSI[i];
                    }
                    if (pipe.getFromNode().equals(nodeName)) {
                        // outflow
                        netFlow += pipeFlowsSI[i];
                    }
                }
                f2[j] = netFlow;
            }
            // Build Schur complement matrix S = A21 * A11^{-1} * A12 (nn x nn)
            double[][] schur = new double[nn][nn];
            double[] rhs = new double[nn];
            for (int i = 0; i < np; i++) {
                NetworkPipe pipe = pipes.get(pipeList.get(i));
                int jFrom = freeNodeList.indexOf(pipe.getFromNode());
                int jTo = freeNodeList.indexOf(pipe.getToNode());
                double val = a11inv[i];
                if (jFrom >= 0) {
                    schur[jFrom][jFrom] += val;
                    rhs[jFrom] += val * f1[i];
                }
                if (jTo >= 0) {
                    schur[jTo][jTo] += val;
                    rhs[jTo] -= val * f1[i];
                }
                if (jFrom >= 0 && jTo >= 0) {
                    schur[jFrom][jTo] -= val;
                    schur[jTo][jFrom] -= val;
                }
            }
            for (int j = 0; j < nn; j++) {
                rhs[j] = -f2[j] + rhs[j];
            }
            double[] dH = solveLinearSystem(schur, rhs, nn);
            // --- Step 3: Adaptive relaxation ---
            // Use under-relaxation when residuals are large (early iterations) to prevent
            // overshooting, especially for mixed element networks (IPR + choke + pipe).
            double stepRelax = relaxationFactor;
            if (iterationCount <= 5 && maxResidual > 1e6) {
                stepRelax = Math.min(relaxationFactor, 0.3);
            } else if (iterationCount <= 15 && maxResidual > 1e4) {
                stepRelax = Math.min(relaxationFactor, 0.6);
            }
            // --- Step 4: Update pressures ---
            for (int j = 0; j < nn; j++) {
                NetworkNode node = nodes.get(freeNodeList.get(j));
                double newP = node.getPressure() + stepRelax * dH[j];
                // Prevent negative pressures
                if (newP < 1e3) {
                    // Minimum 0.01 bar
                    newP = 1e3;
                }
                node.setPressure(newP);
            }
            // --- Step 5: Back-substitute for new flows ---
            for (int i = 0; i < np; i++) {
                NetworkPipe pipe = pipes.get(pipeList.get(i));
                int jFrom = freeNodeList.indexOf(pipe.getFromNode());
                int jTo = freeNodeList.indexOf(pipe.getToNode());
                double atDh = 0.0;
                if (jFrom >= 0) {
                    atDh += dH[jFrom];
                }
                if (jTo >= 0) {
                    atDh -= dH[jTo];
                }
                double dQ = a11inv[i] * (-f1[i] + atDh);
                double newFlowKgs = pipeFlowsSI[i] + stepRelax * dQ;
                pipe.setFlowRate(newFlowKgs);
            }
            // --- Step 5: Check convergence ---
            maxResidual = 0.0;
            for (int i = 0; i < np; i++) {
                maxResidual = Math.max(maxResidual, Math.abs(f1[i]));
            }
            for (int j = 0; j < nn; j++) {
                maxResidual = Math.max(maxResidual, Math.abs(f2[j]) * 1e5);
            }
            if (maxResidual < tolerance) {
                converged = true;
            }
            if (iterationCount % 10 == 0) {
                logger.debug("NR-GGA iteration " + iterationCount + ", max residual: " + maxResidual);
            }
        }
        // Update head losses and hydraulic parameters for reporting
        for (NetworkPipe pipe : pipes.values()) {
            double headLoss = calculateHeadLoss(pipe, fluid);
            pipe.setHeadLoss(headLoss);
        }
        if (converged) {
            logger.info("Newton-Raphson GGA converged in " + iterationCount + " iterations");
        } else {
            logger.warn("Newton-Raphson GGA did not converge after " + iterationCount + " iterations");
        }
    }

    /**
     * Solve a linear system Ax = b using the best available solver.
     *
     * <p>
     * Delegates to {@link NetworkLinearSolver#solve(double[][], double[], int)} which automatically selects sparse CSC LU
     * (for n &gt; 30), dense EJML LU, or Gaussian elimination with partial pivoting as a fallback.
     * </p>
     *
     * @param matA coefficient matrix (n x n)
     * @param vecB right-hand side vector (n)
     * @param n system size
     * @return solution vector x
     */
    private double[] solveLinearSystem(double[][] matA, double[] vecB, int n) {
        return NetworkLinearSolver.solve(matA, vecB, n);
    }

    /**
     * Calculate overall mass balance error for the network.
     */
    private void calculateMassBalanceError() {
        massBalanceError = 0.0;
        for (NetworkNode node : nodes.values()) {
            if (node.isPressureFixed()) {
                // Source nodes balance is implicit
                continue;
            }
            // positive = outflow
            double netFlow = node.getDemand();
            for (NetworkPipe pipe : pipes.values()) {
                if (pipe.getToNode().equals(node.getName())) {
                    // inflow
                    netFlow -= pipe.getFlowRate();
                }
                if (pipe.getFromNode().equals(node.getName())) {
                    // outflow
                    netFlow += pipe.getFlowRate();
                }
            }
            massBalanceError = Math.max(massBalanceError, Math.abs(netFlow));
        }
    }

    /**
     * Apply conditions from connected feed streams to their corresponding source nodes.
     *
     * <p>
     * For each registered feed stream, updates the source node's pressure and supply flow rate from the stream's current
     * state. Also updates the fluid template from the first feed stream if not already set.
     * </p>
     */
    private void applyFeedStreams() {
        for (Map.Entry<String, StreamInterface> entry : feedStreams.entrySet()) {
            String nodeName = entry.getKey();
            StreamInterface stream = entry.getValue();
            if (stream == null) {
                continue;
            }
            // Handle the default single-feed case: bind to first source node
            if ("__default__".equals(nodeName)) {
                for (NetworkNode node : nodes.values()) {
                    if (node.getType() == NodeType.SOURCE) {
                        nodeName = node.getName();
                        break;
                    }
                }
                if ("__default__".equals(nodeName)) {
                    // No source nodes defined yet
                    continue;
                }
            }
            NetworkNode node = nodes.get(nodeName);
            if (node == null || node.getType() != NodeType.SOURCE) {
                continue;
            }
            // Update source node from stream state
            double streamPressurePa = stream.getPressure("Pa");
            if (streamPressurePa > 0) {
                node.setPressure(streamPressurePa);
            }
            double streamFlowKgs = stream.getFlowRate("kg/sec");
            if (streamFlowKgs > 0) {
                // Negative = supply
                node.setDemand(-streamFlowKgs);
            }
            node.setTemperature(stream.getTemperature("K"));
            // Update fluid template from first feed stream
            if (fluidTemplate == null && stream.getFluid() != null) {
                fluidTemplate = stream.getFluid().clone();
            }
        }
    }

    /**
     * Create or update outlet streams at sink nodes with the solved network state.
     *
     * <p>
     * For each sink node, creates a {@link Stream} containing the fluid at the solved pressure, temperature, and flow
     * rate. These streams can be connected to downstream process equipment in a
     * {@link neqsim.process.processmodel.ProcessSystem}.
     * </p>
     */
    private void updateOutletStreams() {
        if (fluidTemplate == null) {
            return;
        }
        for (NetworkNode node : nodes.values()) {
            if (node.getType() != NodeType.SINK) {
                continue;
            }
            // Calculate total flow into this sink node from all connected pipes
            double totalFlowKgs = 0.0;
            for (NetworkPipe pipe : pipes.values()) {
                if (pipe.getToNode().equals(node.getName())) {
                    totalFlowKgs += Math.abs(pipe.getFlowRate());
                }
                if (pipe.getFromNode().equals(node.getName())) {
                    totalFlowKgs -= Math.abs(pipe.getFlowRate());
                }
            }
            if (totalFlowKgs < 0) {
                totalFlowKgs = 0.0;
            }
            try {
                // Create or update outlet stream
                StreamInterface outStream = outletStreams.get(node.getName());
                if (outStream == null) {
                    SystemInterface outFluid = fluidTemplate.clone();
                    outFluid.setPressure(node.getPressure() / 1e5, "bara");
                    outFluid.setTemperature(node.getTemperature(), "K");
                    outStream = new Stream(node.getName() + "_outlet", outFluid);
                    outStream.setFlowRate(totalFlowKgs * 3600.0, "kg/hr");
                    outStream.run();
                    outletStreams.put(node.getName(), outStream);
                } else {
                    outStream.getFluid().setPressure(node.getPressure() / 1e5, "bara");
                    outStream.getFluid().setTemperature(node.getTemperature(), "K");
                    outStream.setFlowRate(totalFlowKgs * 3600.0, "kg/hr");
                    outStream.run();
                }
                // Also store on the node for direct access
                node.setStream(outStream);
            } catch (Exception ex) {
                logger.warn("Failed to create outlet stream for node " + node.getName() + ": " + ex.getMessage());
            }
        }
        // Also update streams on source nodes (useful for IPR wells)
        for (NetworkNode node : nodes.values()) {
            if (node.getType() != NodeType.SOURCE) {
                continue;
            }
            double totalFlowKgs = 0.0;
            for (NetworkPipe pipe : pipes.values()) {
                if (pipe.getFromNode().equals(node.getName())) {
                    totalFlowKgs += Math.abs(pipe.getFlowRate());
                }
            }
            if (totalFlowKgs > 0) {
                try {
                    StreamInterface srcStream = node.getStream();
                    if (srcStream == null) {
                        SystemInterface srcFluid = fluidTemplate.clone();
                        srcFluid.setPressure(node.getPressure() / 1e5, "bara");
                        srcFluid.setTemperature(node.getTemperature(), "K");
                        srcStream = new Stream(node.getName() + "_stream", srcFluid);
                        srcStream.setFlowRate(totalFlowKgs * 3600.0, "kg/hr");
                        srcStream.run();
                        node.setStream(srcStream);
                    } else {
                        srcStream.getFluid().setPressure(node.getPressure() / 1e5, "bara");
                        srcStream.getFluid().setTemperature(node.getTemperature(), "K");
                        srcStream.setFlowRate(totalFlowKgs * 3600.0, "kg/hr");
                        srcStream.run();
                    }
                } catch (Exception ex) {
                    logger.warn("Failed to create source stream for node " + node.getName() + ": " + ex.getMessage());
                }
            }
        }
    }

    public List<String> validate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPipeVelocity(String pipeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPipeHeadLoss(String pipeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPipeReynoldsNumber(String pipeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPipeFrictionFactor(String pipeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPipeFlowRegime(String pipeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> getSolutionSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // P3: Direct Node Pressure Update API
    // =====================================================================
    public void setNodePressure(String nodeName, double pressureBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirPressure(String sourceNodeName, double pressureBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // P1: Built-in Network–Topside Coupling Loop
    // =====================================================================
    /**
     * The topside {@link ProcessSystem} coupled to the network outlet.
     */
    private transient ProcessSystem topsideModel;

    /**
     * Name of the sink node used as the topside coupling point.
     */
    private String topsideSinkNodeName;

    /**
     * Maximum separator capacity utilization (0.0 to 1.0). Default 0.90.
     */
    private double maxSeparatorUtilization = 0.90;

    /**
     * Maximum compressor power in MW. Default 999 (unlimited).
     */
    private double maxCompressorPowerMW = 999.0;

    /**
     * Pressure tolerance for topside coupling convergence (bar). Default 0.5.
     */
    private double couplingToleranceBar = 0.5;

    /**
     * Maximum coupling iterations. Default 20.
     */
    private int maxCouplingIterations = 20;

    public void setTopsideModel(ProcessSystem topside, String sinkNodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem getTopsideModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxSeparatorUtilization(double maxUtil) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxSeparatorUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxCompressorPowerMW(double maxPowerMW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxCompressorPowerMW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCouplingToleranceBar(double toleranceBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxCouplingIterations(int maxIter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> runCoupled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTopsideFeasible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // P5: Production Forecast with Re-Optimization at Each Timestep
    // =====================================================================
    public Map<String, double[]> productionForecastWithOptimization(Map<String, double[]> reservoirPressureProfiles, double[] timestepYears, int optimMaxIter, double optimTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> productionForecastWithOptimization(String sourceNodeName, double[] reservoirPressures, double[] timestepYears, int optimMaxIter, double optimTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // E300 Fluid Integration
    // =====================================================================
    public SystemInterface loadFluidFromE300(String e300FilePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirCompositionFromE300(String sourceNodeName, String e300FilePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirComposition(String sourceNodeName, double[] molarComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Full Field Optimisation: Reservoir to Export
    // =====================================================================
    public Map<String, Object> optimizeFullField(int optimMaxIter, double optimTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> fullFieldForecast(Map<String, double[]> reservoirPressureProfiles, double[] timestepYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Reservoir Coupling: SimpleReservoir material-balance integration
    // =====================================================================
    /**
     * Attached reservoir info: maps a network source node to a SimpleReservoir and well within it.
     */
    static class ReservoirAttachment implements java.io.Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * The SimpleReservoir instance.
         */
        transient SimpleReservoir reservoir;

        /**
         * Well type: "gas", "oil", "water".
         */
        String wellType;

        /**
         * Index of this well within the reservoir's well list.
         */
        int wellIndex;

        /**
         * Source node name in the network.
         */
        String sourceNodeName;

        ReservoirAttachment(SimpleReservoir reservoir, String wellType, int wellIndex, String sourceNodeName) {
            this.reservoir = reservoir;
            this.wellType = wellType;
            this.wellIndex = wellIndex;
            this.sourceNodeName = sourceNodeName;
        }
    }

    /**
     * Map from source node name to reservoir attachment.
     */
    private Map<String, ReservoirAttachment> attachedReservoirs = new LinkedHashMap<>();

    public void attachReservoir(String sourceNodeName, SimpleReservoir reservoir, String wellType, int wellIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void attachReservoir(String sourceNodeName, SimpleReservoir reservoir, String wellType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimpleReservoir getAttachedReservoir(String sourceNodeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAttachedReservoirs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> runTransientCoupled(double dtSeconds, int optimMaxIter, double optimTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> productionForecastCoupled(double[] timestepYears, int optimMaxIter, double optimTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, double[]> productionForecastCoupled(double[] timestepYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Formal NLP Optimizer Integration
    // =====================================================================
    public NetworkOptimizer createOptimizer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NetworkOptimizer.OptimizationResult optimizeProductionNLP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<NetworkOptimizer.OptimizationResult> optimizeMultiObjective(int numPoints) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================================
    // Validation Benchmarks Integration
    // =====================================================================
    public static List<NetworkValidationBenchmarks.BenchmarkResult> runValidationBenchmarks() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
