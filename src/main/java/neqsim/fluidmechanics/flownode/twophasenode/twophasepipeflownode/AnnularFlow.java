package neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.interphasepipeflow.InterphaseAnnularFlow;
import neqsim.fluidmechanics.flownode.twophasenode.TwoPhaseFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.fluidmechanics.geometrydefinitions.internalgeometry.wall.MaterialLayer;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.fluidmechanics.geometrydefinitions.surrounding.PipeSurroundingEnvironment;
import neqsim.fluidmechanics.geometrydefinitions.surrounding.SurroundingEnvironment;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkCPAstatoil;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * AnnularFlow class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class AnnularFlow extends TwoPhaseFlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AnnularFlow.class);

    // ThermodynamicOperations interphaseOps = new ThermodynamicOperations();
    // double liquidFilmThickness=0;
    /**
     * Constructor for AnnularFlow.
     */
    public AnnularFlow() {
        this.flowNodeType = "annular";
    }

    /**
     * Constructor for AnnularFlow.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public AnnularFlow(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "annular";
        this.interphaseTransportCoefficient = new InterphaseAnnularFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    /**
     * Constructor for AnnularFlow.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param interphaseSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public AnnularFlow(SystemInterface system, SystemInterface interphaseSystem, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.flowNodeType = "annular";
        this.interphaseTransportCoefficient = new InterphaseAnnularFlow(this);
        this.fluidBoundary = new neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel(this);
    }

    @Override
    public AnnularFlow clone() {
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
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
