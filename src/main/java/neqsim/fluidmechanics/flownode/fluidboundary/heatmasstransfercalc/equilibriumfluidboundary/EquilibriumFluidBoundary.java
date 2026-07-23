package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.equilibriumfluidboundary;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;
import neqsim.fluidmechanics.flownode.twophasenode.twophasepipeflownode.AnnularFlow;
import neqsim.fluidmechanics.geometrydefinitions.pipe.PipeData;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * EquilibriumFluidBoundary class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class EquilibriumFluidBoundary extends neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundary {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for EquilibriumFluidBoundary.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public EquilibriumFluidBoundary(SystemInterface system) {
        super(system);
        interphaseOps = new ThermodynamicOperations(interphaseSystem);
        // interphaseOps.TPflash();
    }

    /**
     * Constructor for EquilibriumFluidBoundary.
     *
     * @param flowNode a {@link neqsim.fluidmechanics.flownode.FlowNodeInterface} object
     */
    public EquilibriumFluidBoundary(FlowNodeInterface flowNode) {
        super(flowNode);
        interphaseOps = new ThermodynamicOperations(interphaseSystem);
        // interphaseOps.TPflash();
    }

    @Override
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] calcFluxes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
