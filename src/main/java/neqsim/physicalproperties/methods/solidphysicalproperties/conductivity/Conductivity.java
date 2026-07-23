/*
 * Conductivity.java
 *
 * Created on 1. november 2000, 19:00
 */
package neqsim.physicalproperties.methods.solidphysicalproperties.conductivity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.methodinterface.ConductivityInterface;
import neqsim.physicalproperties.methods.solidphysicalproperties.SolidPhysicalPropertyMethod;
import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.phase.PhaseType;

/**
 * Conductivity class for solids.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Conductivity extends SolidPhysicalPropertyMethod implements ConductivityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Conductivity.class);

    double conductivity = 0;

    /**
     * Constructor for Conductivity.
     *
     * @param solidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Conductivity(PhysicalProperties solidPhase) {
        super(solidPhase);
    }

    @Override
    public Conductivity clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
