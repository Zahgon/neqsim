package neqsim.fluidmechanics.flownode.multiphasenode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.FlowNode;
import neqsim.fluidmechanics.flownode.twophasenode.TwoPhaseFlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Abstract MultiPhaseFlowNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public abstract class MultiPhaseFlowNode extends FlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MultiPhaseFlowNode.class);

    /**
     * Constructor for MultiPhaseFlowNode.
     */
    public MultiPhaseFlowNode() {
    }

    /**
     * Constructor for MultiPhaseFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public MultiPhaseFlowNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
        getBulkSystem().initBeta();
        getBulkSystem().init_x_y();
    }

    @Override
    public TwoPhaseFlowNode clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double initVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initFlowCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcHydraulicDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcReynoldNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWallFrictionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFluxes(double[] dn) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void updateMolarFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcContactLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcGasLiquidContactArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcFluxes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void update() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
