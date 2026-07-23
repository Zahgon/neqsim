package neqsim.process.mechanicaldesign.designstandards;

import neqsim.process.mechanicaldesign.MechanicalDesign;

/**
 * JointEfficiencyPipelineStandard class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class JointEfficiencyPipelineStandard extends DesignStandard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for JointEfficiencyPipelineStandard.
     *
     * @param name a {@link java.lang.String} object
     * @param equipmentInn a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public JointEfficiencyPipelineStandard(String name, MechanicalDesign equipmentInn) {
        super(name, equipmentInn);
    }

    public double getJEFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJEFactor(double JEFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    String typeName = "Double welded Butt joints";

    String radiagraphType = "Fully rediographed";

    private double JEFactor = 1.0;

    public void readJointEfficiencyStandard(String typeName, String radiagraphType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
