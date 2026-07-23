package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * MuznyModViscosityMethod class.
 *
 * @author esol
 */
public class MuznyModViscosityMethod extends Viscosity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for MuznyModViscosityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public MuznyModViscosityMethod(PhysicalProperties phase) {
        super(phase);
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
