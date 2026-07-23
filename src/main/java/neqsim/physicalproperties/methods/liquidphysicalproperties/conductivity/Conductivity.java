/*
 * Conductivity.java
 *
 * Created on 1. november 2000, 19:00
 */
package neqsim.physicalproperties.methods.liquidphysicalproperties.conductivity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.liquidphysicalproperties.LiquidPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.ConductivityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Conductivity class for liquids.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Conductivity extends LiquidPhysicalPropertyMethod implements ConductivityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Conductivity.class);

    double conductivity = 0;

    public double[] pureComponentConductivity;

    /**
     * Constructor for Conductivity.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Conductivity(PhysicalProperties liquidPhase) {
        super(liquidPhase);
        pureComponentConductivity = new double[liquidPhase.getPhase().getNumberOfComponents()];
    }

    @Override
    public Conductivity clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPureComponentConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
