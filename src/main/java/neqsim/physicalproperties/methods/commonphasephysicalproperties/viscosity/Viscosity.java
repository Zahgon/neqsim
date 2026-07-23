package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.CommonPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.ViscosityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Abstract class for Viscosity property.
 *
 * @author Even Solbraa
 */
public abstract class Viscosity extends CommonPhysicalPropertyMethod implements ViscosityInterface {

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
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Viscosity(PhysicalProperties phase) {
        super(phase);
        pureComponentViscosity = new double[phase.getPhase().getNumberOfComponents()];
    }

    public void calcPureComponentViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getViscosityPressureCorrection(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPureComponentViscosity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Viscosity clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
