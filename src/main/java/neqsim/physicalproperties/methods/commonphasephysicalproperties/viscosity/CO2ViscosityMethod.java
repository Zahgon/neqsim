package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.util.spanwagner.NeqSimSpanWagner;

/**
 * Reference viscosity correlation for pure carbon dioxide. Based on correlations by Laesecke et al. (JPCRD 2017).
 *
 * @author esol
 */
public class CO2ViscosityMethod extends Viscosity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for CO2ViscosityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public CO2ViscosityMethod(PhysicalProperties phase) {
        super(phase);
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
