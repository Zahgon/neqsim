package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * VHflash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class VHflash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Hspec = 0;

    double Vspec = 0;

    Flash pHFlash;

    /**
     * Constructor for VHflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Hspec a double
     * @param Vspec a double
     */
    public VHflash(SystemInterface system, double Hspec, double Vspec) {
        this.system = system;
        this.pHFlash = new PHflash(system, Hspec, 0);
        this.Hspec = Hspec;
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
