/*
 * ReactiveKrishnaStandartFilmModel.java
 *
 * Created on 3. august 2001, 12:15
 */
package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.reactivefilmmodel;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.KrishnaStandartFilmModel;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.reactivefilmmodel.enhancementfactor.EnhancementFactorAlg;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.reactivefilmmodel.enhancementfactor.EnhancementFactorNumeric;
import neqsim.thermo.system.SystemInterface;

/**
 * ReactiveKrishnaStandartFilmModel class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ReactiveKrishnaStandartFilmModel extends KrishnaStandartFilmModel {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int enhancementType = 1;

    /**
     * Constructor for ReactiveKrishnaStandartFilmModel.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ReactiveKrishnaStandartFilmModel(SystemInterface system) {
        super(system);
        enhancementFactor = new EnhancementFactorAlg(this);
    }

    /**
     * Constructor for ReactiveKrishnaStandartFilmModel.
     *
     * @param flowNode a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public ReactiveKrishnaStandartFilmModel(FlowNodeInterface flowNode) {
        super(flowNode);
        enhancementFactor = new EnhancementFactorAlg(this);
    }

    // public double calcBinaryMassTransferCoefficients(int phase){
    // super.calcBinaryMassTransferCoefficients(phase);
    // enhancementFactor.calcEnhancementVec(phase);
    // Matrix enhancementvec = new Matrix(enhancementFactor.getEnhancementVec(),1);
    // //System.out.println("phase " + phase);
    // //enhancementvec.print(10,10);
    // for(int i=0;i<bulkSystem.getPhase(phase).getNumberOfComponents();i++){
    // for(int j=0;j<bulkSystem.getPhase(phase).getNumberOfComponents();j++){
    // binaryMassTransferCoefficient[phase][i][j] =
    // enhancementvec.get(0,i)*binaryMassTransferCoefficient[phase][i][j];
    // }
    // }
    // return 1;
    // }
    @Override
    public void calcTotalMassTransferCoefficientMatrix(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEnhancementType(int type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
