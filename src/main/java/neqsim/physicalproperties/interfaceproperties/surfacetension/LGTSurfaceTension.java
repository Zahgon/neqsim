package neqsim.physicalproperties.interfaceproperties.surfacetension;

import neqsim.thermo.system.SystemInterface;

/**
 * LGTSurfaceTension class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class LGTSurfaceTension extends SurfaceTension {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int ite_step = 200;

    SystemInterface localSystem = null;

    double[][] den_interface = null;

    double[] z_step = null;

    double[] pressure_interface = null;

    /**
     * Constructor for LGTSurfaceTension.
     */
    public LGTSurfaceTension() {
    }

    /**
     * Constructor for LGTSurfaceTension.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public LGTSurfaceTension(SystemInterface system) {
        super(system);
    }

    @Override
    public double calcSurfaceTension(int interface1, int interface2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getMolarDensity(int compnum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getMolarDensityTotal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getz() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
