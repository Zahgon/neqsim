/*
 * PipeLeg.java
 *
 * Created on 8. desember 2000, 19:32
 */
package neqsim.fluidmechanics.flowleg.pipeleg;

import neqsim.fluidmechanics.flowleg.FlowLeg;
import neqsim.fluidmechanics.flownode.FlowNodeInterface;

/**
 * PipeLeg class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PipeLeg extends FlowLeg {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    // FlowNodeInterface[] node;
    /**
     * Constructor for PipeLeg.
     */
    public PipeLeg() {
    }

    @Override
    public void createFlowNodes(FlowNodeInterface initNode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
