/*
 * SurfaceTension.java
 *
 * Created on 13. august 2001, 13:14
 */
package neqsim.physicalproperties.interfaceproperties.surfacetension;

import neqsim.physicalproperties.interfaceproperties.InterfaceProperties;
import neqsim.thermo.system.SystemInterface;

/**
 * SurfaceTension class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SurfaceTension extends InterfaceProperties implements SurfaceTensionInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected SystemInterface system;

    /**
     * Constructor for SurfaceTension.
     */
    public SurfaceTension() {
    }

    /**
     * Constructor for SurfaceTension.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SurfaceTension(SystemInterface system) {
        this.system = system;
    }

    public double calcPureComponentSurfaceTension(int componentNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcSurfaceTension(int interface1, int interface2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getComponentWithHighestBoilingpoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
