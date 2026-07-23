package neqsim.fluidmechanics.flowsystem;

import java.util.UUID;
import neqsim.fluidmechanics.flowleg.FlowLegInterface;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flowsolver.AdvectionScheme;
import neqsim.fluidmechanics.flowsolver.FlowSolverInterface;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.fluidmechanics.util.fluidmechanicsvisualization.flowsystemvisualization.FlowSystemVisualizationInterface;
import neqsim.fluidmechanics.util.timeseries.TimeSeries;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Abstract FlowSystem class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public abstract class FlowSystem implements FlowSystemInterface, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Unique identifier of which solve/run call was last called successfully.
     */
    protected UUID calcIdentifier;

    protected FlowNodeInterface[] flowNode;

    protected FlowLegInterface[] flowLeg;

    protected String initFlowPattern = "annular";

    /**
     * Display interface for visualization. Marked transient for serialization.
     */
    protected transient FlowSystemVisualizationInterface display;

    protected TimeSeries timeSeries = new TimeSeries();

    protected GeometryDefinitionInterface[] equipmentGeometry;

    protected SystemInterface thermoSystem;

    protected ThermodynamicOperations thermoOperations;

    protected double inletTemperature = 0;

    protected double inletPressure = 0;

    protected double endPressure = 0;

    protected double systemLength = 0;

    protected int numberOfFlowLegs = 0;

    protected int totalNumberOfNodes = 25;

    int[] numberOfNodesInLeg;

    double[] legHeights;

    double[] legPositions;

    double[] legOuterTemperatures;

    double[] legOuterHeatTransferCoefficients;

    double[] legWallHeatTransferCoefficients;

    protected FlowSolverInterface flowSolver;

    double inletMolarLiquidFlowRate = 0;

    double inletMolarGasFlowRate = 0;

    boolean equilibriumHeatTransfer = true;

    boolean equilibriumMassTransfer = false;

    /**
     * Advection scheme for compositional tracking.
     */
    protected AdvectionScheme advectionScheme = AdvectionScheme.FIRST_ORDER_UPWIND;

    /**
     * Constructor for FlowSystem.
     */
    public FlowSystem() {
    }

    /**
     * Constructor for FlowSystem.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public FlowSystem(SystemInterface system) {
        this.setInletThermoSystem(system);
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void createSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowSolverInterface getSolver() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public TimeSeries getTimeSeries() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void flowLegInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletThermoSystem(SystemInterface thermoSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSystemLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int calcTotalNumberOfNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getTotalNumberOfNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEquipmentGeometry(GeometryDefinitionInterface[] equipmentGeometry) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEndPressure(double endPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfLegs(int numberOfFlowLegs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface getNode(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface[] getFlowNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfLegs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowSystemVisualizationInterface getDisplay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfNodesInLeg(int numberOfNodesInLeg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfNodesInLeg(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLegHeights(double[] legHeights) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLegPositions(double[] legPositions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLegOuterTemperatures(double[] temps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLegOuterHeatTransferCoefficients(double[] coefs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLegWallHeatTransferCoefficients(double[] coefs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getLegHeights() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void print() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcFluxes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalMolarMassTransferRate(int component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalMolarMassTransferRate(int component, int lastNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalPressureDrop(int lastNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInitialFlowPattern(String flowPattern) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFlowPattern(String flowPattern) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEquilibriumMassTransferModel(int startNode, int endNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNonEquilibriumMassTransferModel(int startNode, int endNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNonEquilibriumHeatTransferModel(int startNode, int endNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEquilibriumHeatTransferModel(int startNode, int endNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEquilibriumMassTransfer(boolean test) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEquilibriumHeatTransfer(boolean test) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAdvectionScheme(AdvectionScheme scheme) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AdvectionScheme getAdvectionScheme() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
