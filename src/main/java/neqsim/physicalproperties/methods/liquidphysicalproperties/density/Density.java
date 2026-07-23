/*
 * Density.java
 *
 * Created on 24. januar 2001, 19:49
 */
package neqsim.physicalproperties.methods.liquidphysicalproperties.density;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.liquidphysicalproperties.LiquidPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.DensityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Density class foir liquids.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Density extends LiquidPhysicalPropertyMethod implements DensityInterface {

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
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Density(PhysicalProperties liquidPhase) {
        super(liquidPhase);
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
