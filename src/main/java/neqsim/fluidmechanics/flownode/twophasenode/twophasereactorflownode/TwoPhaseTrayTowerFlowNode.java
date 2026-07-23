package neqsim.fluidmechanics.flownode.twophasenode.twophasereactorflownode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.interphasepipeflow.InterphaseStratifiedFlow;
import neqsim.fluidmechanics.flownode.twophasenode.TwoPhaseFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemFurstElectrolyteEos;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * TwoPhaseTrayTowerFlowNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class TwoPhaseTrayTowerFlowNode extends TwoPhaseFlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(TwoPhaseTrayTowerFlowNode.class);

    /**
     * Constructor for TwoPhaseTrayTowerFlowNode.
     */
    public TwoPhaseTrayTowerFlowNode() {
        this.flowNodeType = "stratified";
    }

    /**
     * Constructor for TwoPhaseTrayTowerFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public TwoPhaseTrayTowerFlowNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "stratified";
        this.interphaseTransportCoefficient = new InterphaseStratifiedFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    /**
     * Constructor for TwoPhaseTrayTowerFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param interphaseSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public TwoPhaseTrayTowerFlowNode(SystemInterface system, SystemInterface interphaseSystem, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "stratified";
        this.interphaseTransportCoefficient = new InterphaseStratifiedFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    @Override
    public TwoPhaseTrayTowerFlowNode clone() {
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
    public FlowNodeInterface getNextNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
