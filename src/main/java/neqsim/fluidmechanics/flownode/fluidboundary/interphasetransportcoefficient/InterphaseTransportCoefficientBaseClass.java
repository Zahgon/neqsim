package neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;

/**
 * InterphaseTransportCoefficientBaseClass class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class InterphaseTransportCoefficientBaseClass implements InterphaseTransportCoefficientInterface {

    /**
     * Constructor for InterphaseTransportCoefficientBaseClass.
     */
    public InterphaseTransportCoefficientBaseClass() {
    }

    /**
     * Constructor for InterphaseTransportCoefficientBaseClass.
     *
     * @param node a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public InterphaseTransportCoefficientBaseClass(FlowNodeInterface node) {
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
    public double calcInterPhaseFrictionFactor(int phase, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWallHeatTransferCoefficient(int phase, double prandtlNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWallHeatTransferCoefficient(int phase, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWallMassTransferCoefficient(int phase, double schmidtNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcInterphaseHeatTransferCoefficient(int phase, double prandtlNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcInterphaseMassTransferCoefficient(int phase, double schmidt, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
