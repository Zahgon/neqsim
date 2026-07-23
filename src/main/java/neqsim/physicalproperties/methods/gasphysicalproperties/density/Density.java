/*
 * Density.java
 *
 * Created on 24. januar 2001, 19:49
 */
package neqsim.physicalproperties.methods.gasphysicalproperties.density;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.gasphysicalproperties.GasPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.DensityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Density class for gases.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Density extends GasPhysicalPropertyMethod implements DensityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Density.class);

    /**
     * Constructor for Density.
     *
     * @param gasPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Density(PhysicalProperties gasPhase) {
        super(gasPhase);
    }

    @Override
    public Density clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
