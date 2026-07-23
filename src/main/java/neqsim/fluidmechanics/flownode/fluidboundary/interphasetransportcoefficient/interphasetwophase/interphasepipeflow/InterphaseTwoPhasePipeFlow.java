package neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.interphasepipeflow;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.InterphaseTwoPhase;

/**
 * InterphaseTwoPhasePipeFlow class.
 *
 * <p>
 * Base class for interphase transport coefficients in two-phase pipe flow. Provides methods for calculating Sherwood
 * numbers (mass transfer) and Nusselt numbers (heat transfer) based on flow pattern-specific correlations.
 * </p>
 *
 * @author esol
 * @version $Id: $Id
 */
public class InterphaseTwoPhasePipeFlow extends InterphaseTwoPhase {

    /**
     * Constructor for InterphaseTwoPhasePipeFlow.
     */
    public InterphaseTwoPhasePipeFlow() {
    }

    /**
     * Constructor for InterphaseTwoPhasePipeFlow.
     *
     * @param node a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public InterphaseTwoPhasePipeFlow(FlowNodeInterface node) {
        // flowNode = node;
    }

    public double calcSherwoodNumber(int phaseNum, double reynoldsNumber, double schmidtNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWallSherwoodNumber(int phaseNum, double reynoldsNumber, double schmidtNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcNusseltNumber(int phaseNum, double reynoldsNumber, double prandtlNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcMassTransferCoefficientFromSherwood(double sherwoodNumber, double characteristicLength, double diffusivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcHeatTransferCoefficientFromNusselt(double nusseltNumber, double characteristicLength, double thermalConductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
