package neqsim.fluidmechanics.flownode.onephasenode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.flownode.FlowNode;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Abstract onePhaseFlowNode class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public abstract class onePhaseFlowNode extends FlowNode {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(onePhaseFlowNode.class);

    /**
     * Constructor for onePhaseFlowNode.
     */
    public onePhaseFlowNode() {
    }

    /**
     * Constructor for onePhaseFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public onePhaseFlowNode(SystemInterface system) {
    }

    /**
     * Constructor for onePhaseFlowNode.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param pipe a {@link neqsim.fluidmechanics.geometrydefinitions.GeometryDefinitionInterface} object
     */
    public onePhaseFlowNode(SystemInterface system, GeometryDefinitionInterface pipe) {
        super(system, pipe);
    }

    @Override
    public onePhaseFlowNode clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void increaseMolarRate(double moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initFlowCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void updateMolarFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public double initVelocity(){
    // initBulkSystem();
    // molarFlowRate[0] = getBulkSystem().getPhases()[0].getNumberOfMolesInPhase();
    // massFlowRate[0] =
    // molarFlowRate[0]*getBulkSystem().getPhases()[0].getMolarMass();
    // volumetricFlowRate[0] =
    // massFlowRate[0]/getBulkSystem().getPhases()[0].getPhysicalProperties().getDensity();
    // superficialVelocity[0] = volumetricFlowRate[0]/pipe.getArea();
    // velocity[0] = superficialVelocity[0];
    // return velocity[0];
    // }
    public double calcReynoldsNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
