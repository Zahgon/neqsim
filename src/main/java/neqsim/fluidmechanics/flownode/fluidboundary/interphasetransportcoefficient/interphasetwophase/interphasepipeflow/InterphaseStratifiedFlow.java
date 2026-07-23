package neqsim.fluidmechanics.flownode.fluidboundary.interphasetransportcoefficient.interphasetwophase.interphasepipeflow;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;

/**
 * InterphaseStratifiedFlow class for stratified two-phase pipe flow.
 *
 * <p>
 * Implements transport coefficient correlations specific to stratified flow regime, where gas flows above a liquid
 * layer with a relatively flat interface. The correlations are based on Solbraa (2002) and Yih &amp; Chen (1982) for
 * liquid-side mass transfer.
 * </p>
 *
 * @author esol
 * @version $Id: $Id
 */
public class InterphaseStratifiedFlow extends InterphaseTwoPhasePipeFlow implements neqsim.thermo.ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for InterphaseStratifiedFlow.
     */
    public InterphaseStratifiedFlow() {
    }

    /**
     * Constructor for InterphaseStratifiedFlow.
     *
     * @param node a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public InterphaseStratifiedFlow(FlowNodeInterface node) {
        // flowNode = node;
    }

    @Override
    public double calcSherwoodNumber(int phaseNum, double reynoldsNumber, double schmidtNumber, FlowNodeInterface node) {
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
    public double calcWallHeatTransferCoefficient(int phaseNum, double prandtlNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcInterphaseHeatTransferCoefficient(int phaseNum, double prandtlNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcWallMassTransferCoefficient(int phaseNum, double schmidtNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcInterphaseMassTransferCoefficient(int phaseNum, double schmidtNumber, FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
    // public double calcInterphaseMassTransferCoefficient(int phaseNum, double schmidtNumber,
    // FlowNodeInterface node){
    // double redMassTrans=0.0, massTrans=0.0;
    // double c2=0.181, c3=0.72, c4=0.33;
    // if(phaseNum==1){
    // redMassTrans = c2 * Math.pow(node.getReynoldsNumber(phaseNum),c3) * Math.pow(schmidtNumber,
    // c4);
    // //System.out.println("red " + redMassTrans/Math.pow(node.getReynoldsNumber(phaseNum),c3));
    // //System.out.println("sc " + schmidtNumber);
    // massTrans =
    // redMassTrans*node.getBulkSystem().getPhase(phaseNum).getPhysicalProperties().getKinematicViscosity()
    // / schmidtNumber / node.getGeometry().getDiameter();
    // }
    // if(phaseNum==0){
    // //System.out.println("diff " +
    // node.getBulkSystem().getPhase(phaseNum).getPhysicalProperties().getKinematicViscosity() /
    // schmidtNumber);
    // //massTrans = 3.66 / node.getHydraulicDiameter(phaseNum) / schmidtNumber *
    // node.getBulkSystem().getPhase(phaseNum).getPhysicalProperties().getKinematicViscosity();
    // massTrans=0.010;
    // }
    // //System.out.println("mass trans " +massTrans + " phaseNum " + phaseNum);
    // return massTrans;
    // }
}
