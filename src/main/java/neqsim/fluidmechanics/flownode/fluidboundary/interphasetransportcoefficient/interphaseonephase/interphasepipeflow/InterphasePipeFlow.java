package neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphaseonephase.interphasepipeflow;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphaseonephase.InterphaseOnePhase;

/**
 * InterphasePipeFlow class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class InterphasePipeFlow extends InterphaseOnePhase {

    /**
     * Constructor for InterphasePipeFlow.
     */
    public InterphasePipeFlow() {
    }

    /**
     * Constructor for InterphasePipeFlow.
     *
     * @param node a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public InterphasePipeFlow(FlowNodeInterface node) {
        // flowNode = node;
    }

    @Override
    public double calcWallFrictionFactor(FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWallFrictionFactor(int phase, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWallHeatTransferCoefficient(int phaseNum, double prandtlNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWallMassTransferCoefficient(int phaseNum, double schmidtNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
