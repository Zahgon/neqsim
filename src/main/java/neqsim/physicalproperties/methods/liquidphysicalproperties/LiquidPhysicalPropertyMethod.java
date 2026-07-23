package neqsim.physicalproperties.methods.liquidphysicalproperties;

import neqsim.physicalproperties.methods.PhysicalPropertyMethod;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * LiquidPhysicalPropertyMethod class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public abstract class LiquidPhysicalPropertyMethod extends PhysicalPropertyMethod {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected PhysicalProperties liquidPhase;

    /**
     * Constructor for LiquidPhysicalPropertyMethod.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public LiquidPhysicalPropertyMethod(PhysicalProperties liquidPhase) {
        super(liquidPhase);
    }

    @Override
    public void setPhase(PhysicalProperties phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
