/*
 * VUflash.java
 *
 * Created on 8. mars 2001, 10:56
 */
package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * VUflash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class VUflash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Uspec = 0;

    double Vspec = 0;

    Flash pHFlash;

    /**
     * Constructor for VUflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Vspec a double
     * @param Uspec a double
     */
    public VUflash(SystemInterface system, double Vspec, double Uspec) {
        this.system = system;
        this.pHFlash = new PHflash(system, Uspec, 0);
        this.Uspec = Uspec;
        this.Vspec = Vspec;
        // System.out.println("enthalpy " + Hspec);
        // System.out.println("volume " + Vspec);
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
