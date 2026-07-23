package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * MuznyViscosityMethod implements the viscosity calculation for pure hydrogen using the model proposed by Muzny et al.
 * This method is only valid for pure hydrogen and will throw an error if used with mixtures or other components.
 * <p>
 * The calculation uses empirical correlations and parameters specific to hydrogen, including reduced temperature and
 * density, as well as scaling parameters for the Lennard-Jones potential. The method returns the viscosity in units of
 * Pa·s.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class MuznyViscosityMethod extends Viscosity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for MuznyViscosityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public MuznyViscosityMethod(PhysicalProperties phase) {
        super(phase);
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
