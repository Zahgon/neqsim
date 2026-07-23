package neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.interphasepipeflow.InterphaseDropletFlow;
import neqsim.fluidmechanics.flownode.twophasenode.TwoPhaseFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkCPAstatoil;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * DropletFlowNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class DropletFlowNode extends TwoPhaseFlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double averageDropletDiameter = 100.0e-6;

    /**
     * Constructor for DropletFlowNode.
     */
    public DropletFlowNode() {
        this.flowNodeType = "droplet";
    }

    /**
     * Constructor for DropletFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public DropletFlowNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "droplet";
        this.interphaseTransportCoefficient = new InterphaseDropletFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    /**
     * Constructor for DropletFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param interphaseSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public DropletFlowNode(SystemInterface system, SystemInterface interphaseSystem, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "droplet";
        this.interphaseTransportCoefficient = new InterphaseDropletFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    @Override
    public double calcGasLiquidContactArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initFlowCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public DropletFlowNode clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcContactLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected double calcGeometricInterfacialAreaPerVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected double calcEmpiricalInterfacialAreaPerVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface getNextNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void mainOld(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAverageDropletDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAverageDropletDiameter(double averageDropletDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
