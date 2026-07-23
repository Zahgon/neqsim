package neqsim.fluidmechanics.flownode.twophasenode.twophasereactorflownode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.interphasereactorflow.InterphasePackedBed;
import neqsim.fluidmechanics.flownode.twophasenode.TwoPhaseFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.fluidmechanics.geometrydefinitions.reactor.ReactorData;
import neqsim.physicalproperties.system.PhysicalPropertyModel;
import neqsim.thermo.system.SystemFurstElectrolyteEos;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * TwoPhasePackedBedFlowNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class TwoPhasePackedBedFlowNode extends TwoPhaseFlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(TwoPhasePackedBedFlowNode.class);

    /**
     * Constructor for TwoPhasePackedBedFlowNode.
     */
    public TwoPhasePackedBedFlowNode() {
        this.flowNodeType = "packed bed";
    }

    /**
     * Constructor for TwoPhasePackedBedFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public TwoPhasePackedBedFlowNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "packed bed";
        this.interphaseTransportCoefficient = new InterphasePackedBed(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    /**
     * Constructor for TwoPhasePackedBedFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param interphaseSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public TwoPhasePackedBedFlowNode(SystemInterface system, SystemInterface interphaseSystem, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "packed bed";
        this.interphaseTransportCoefficient = new InterphasePackedBed(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    @Override
    public TwoPhasePackedBedFlowNode clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initFlowCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcHydraulicDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcReynoldNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcContactLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcGasLiquidContactArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowNodeInterface getNextNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void update() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
