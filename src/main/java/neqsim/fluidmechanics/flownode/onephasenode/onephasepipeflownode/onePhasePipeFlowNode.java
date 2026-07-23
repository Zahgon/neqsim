package neqsim.fluidmechanics.flownode.onephasenode.onephasepipeflownode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphaseonephase.interphasepipeflow.InterphasePipeFlow;
import neqsim.fluidmechanics.flownode.onephasenode.onePhaseFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * onePhasePipeFlowNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class onePhasePipeFlowNode extends onePhaseFlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(onePhasePipeFlowNode.class);

    /**
     * Constructor for onePhasePipeFlowNode.
     */
    public onePhasePipeFlowNode() {
    }

    /**
     * Constructor for onePhasePipeFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public onePhasePipeFlowNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        this.interphaseTransportCoefficient = new InterphasePipeFlow(this);
        phaseOps = new ThermodynamicOperations(this.getBulkSystem());
        phaseOps.TPflash();
        initBulkSystem();
    }

    @Override
    public onePhasePipeFlowNode clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcReynoldsNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
