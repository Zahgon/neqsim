package neqsim.physicalproperties.methods.liquidphysicalproperties.viscosity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.liquidphysicalproperties.LiquidPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.ViscosityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Viscosity class.
 *
 * @author Even Solbraa
 * @version Method was checked on 2.8.2001 - seems to be correct - Even Solbraa
 */
public class Viscosity extends LiquidPhysicalPropertyMethod implements ViscosityInterface {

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
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Viscosity(PhysicalProperties liquidPhase) {
        super(liquidPhase);
        pureComponentViscosity = new double[liquidPhase.getPhase().getNumberOfComponents()];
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
