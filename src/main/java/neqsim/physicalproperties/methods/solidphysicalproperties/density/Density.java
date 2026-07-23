/*
 * Density.java
 *
 * Created on 24. januar 2001, 19:49
 */
package neqsim.physicalproperties.methods.solidphysicalproperties.density;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.methodinterface.DensityInterface;
import neqsim.physicalproperties.methods.solidphysicalproperties.SolidPhysicalPropertyMethod;
import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.phase.PhaseType;

/**
 * Density class for solids.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Density extends SolidPhysicalPropertyMethod implements DensityInterface {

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
