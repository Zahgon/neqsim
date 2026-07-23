package neqsim.physicalproperties.methods.solidphysicalproperties.viscosity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.methodinterface.ViscosityInterface;
import neqsim.physicalproperties.methods.solidphysicalproperties.SolidPhysicalPropertyMethod;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Viscosity class.
 *
 * @author Even Solbraa
 * @version Method was checked on 2.8.2001 - seems to be correct - Even Solbraa
 */
public class Viscosity extends SolidPhysicalPropertyMethod implements ViscosityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Viscosity.class);

    public double[] pureComponentViscosity;

    /**
     * Constructor for Viscosity.
     *
     * @param solidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Viscosity(PhysicalProperties solidPhase) {
        super(solidPhase);
    }

    @Override
    public Viscosity clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcPureComponentViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentViscosity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getViscosityPressureCorrection(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
