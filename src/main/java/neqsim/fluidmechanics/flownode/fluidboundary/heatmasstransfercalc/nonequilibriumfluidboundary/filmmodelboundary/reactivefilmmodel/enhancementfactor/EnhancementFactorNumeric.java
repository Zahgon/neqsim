package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.reactivefilmmodel.enhancementfactor;

import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.fluidboundarynonreactive.FluidBoundarySystemNonReactive;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.fluidboundarysystemreactive.FluidBoundarySystemReactive;

/**
 * EnhancementFactorNumeric class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class EnhancementFactorNumeric extends EnhancementFactor {

    /**
     * Constructor for EnhancementFactorNumeric.
     *
     * @param fluidBoundary a
     * {@link neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface} object
     */
    public EnhancementFactorNumeric(FluidBoundaryInterface fluidBoundary) {
        super(fluidBoundary);
        // fluidBoundary.setNumericSolve(true);
        reactiveInterface = new FluidBoundarySystemReactive(fluidBoundary);
        nonReactiveInterface = new FluidBoundarySystemNonReactive(fluidBoundary);
        reactiveInterface.createSystem();
        nonReactiveInterface.createSystem();
        // numericInterface.createSystem();
    }

    public void calcEnhancementMatrix(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
