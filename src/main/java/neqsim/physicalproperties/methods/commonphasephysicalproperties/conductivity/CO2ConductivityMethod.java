package neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity;

import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.util.spanwagner.NeqSimSpanWagner;

/**
 * Reference thermal conductivity correlation for pure carbon dioxide. Based on correlations by Huber (JPCRD 2016) and
 * Scalabrin (JPCRD 2006).
 *
 * @author esol
 */
public class CO2ConductivityMethod extends Conductivity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for CO2ConductivityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public CO2ConductivityMethod(PhysicalProperties phase) {
        super(phase);
    }

    @Override
    public double calcConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
