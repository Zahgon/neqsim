/*
 * FluidBoundarySystemReactive.java
 *
 * Created on 8. august 2001, 13:56
 */
package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.fluidboundarysystemreactive;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarynode.fluidboundaryreactivenode.FluidBoundaryNodeReactive;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.FluidBoundarySystem;
import neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode.StratifiedFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemFurstElectrolyteEos;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * FluidBoundarySystemReactive class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FluidBoundarySystemReactive extends FluidBoundarySystem {

    /**
     * Constructor for FluidBoundarySystemReactive.
     */
    public FluidBoundarySystemReactive() {
    }

    /**
     * Constructor for FluidBoundarySystemReactive.
     *
     * @param boundary a {@link neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface}
     * object
     */
    public FluidBoundarySystemReactive(FluidBoundaryInterface boundary) {
        super(boundary);
        reactive = true;
    }

    @Override
    public void createSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
