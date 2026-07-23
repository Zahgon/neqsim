package neqsim.physicalproperties.interfaceproperties.surfacetension;

import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * GTSurfaceTensionUtils class.
 *
 * <p>
 * Collection of general utility functions used by the gradient theory classes.
 *
 * @author Olaf Trygve Berglihn olaf.trygve.berglihn@sintef.no
 * @version $Id: $Id
 */
public class GTSurfaceTensionUtils {

    private static final double Pa = 1e-5;

    private static final double m3 = 1e-5;

    public static void mufun(SystemInterface sys, int ncomp, double t, double[] rho, double[] mu, double[][] dmu_drho, double[] p) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private GTSurfaceTensionUtils() {
    }
}
