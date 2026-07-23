/*
 * PhysicalPropertyMethod.java
 *
 * Created on 3. august 2001, 22:49
 */
package neqsim.physicalproperties.methods;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Abstract PhysicalPropertyMethod class.
 *
 * @author esol
 * @version $Id: $Id
 */
public abstract class PhysicalPropertyMethod implements PhysicalPropertyMethodInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhysicalPropertyMethod.class);

    /**
     * Constructor for PhysicalPropertyMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public PhysicalPropertyMethod(PhysicalProperties phase) {
        setPhase(phase);
    }

    @Override
    public PhysicalPropertyMethod clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void tuneModel(double val, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
