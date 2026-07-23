package neqsim.physicalproperties.interfaceproperties.surfacetension;

import neqsim.thermo.system.SystemInterface;

/**
 * ParachorSurfaceTension class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ParachorSurfaceTension extends SurfaceTension {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ParachorSurfaceTension.
     */
    public ParachorSurfaceTension() {
    }

    /**
     * Constructor for ParachorSurfaceTension.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ParachorSurfaceTension(SystemInterface system) {
        super(system);
    }

    @Override
    public double calcPureComponentSurfaceTension(int componentNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcSurfaceTension(int interface1, int interface2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
