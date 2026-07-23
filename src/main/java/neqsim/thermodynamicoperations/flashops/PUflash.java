package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * PUflash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class PUflash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Uspec = 0;

    Flash tpFlash;

    /**
     * Constructor for PUflash.
     */
    public PUflash() {
    }

    /**
     * Constructor for PUflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Uspec a double
     */
    public PUflash(SystemInterface system, double Uspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Uspec = Uspec;
    }

    public double calcdQdTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solveQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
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
