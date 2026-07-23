package neqsim.physicalproperties.methods.gasphysicalproperties.viscosity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.gasphysicalproperties.GasPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.ViscosityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Abstract class for Viscosity property.
 *
 * @author Even Solbraa
 */
public abstract class Viscosity extends GasPhysicalPropertyMethod implements ViscosityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Viscosity.class);

    /**
     * Constructor for Viscosity.
     *
     * @param gasPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Viscosity(PhysicalProperties gasPhase) {
        super(gasPhase);
    }

    @Override
    public Viscosity clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
