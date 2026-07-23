package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * PVrefluxflash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class PVrefluxflash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    Flash tpFlash;

    int refluxPhase = 0;

    double refluxSpec = 0.5;

    /**
     * Constructor for PVrefluxflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param refluxSpec a double
     * @param refluxPhase a int
     */
    public PVrefluxflash(SystemInterface system, double refluxSpec, int refluxPhase) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.refluxSpec = refluxSpec;
        this.refluxPhase = refluxPhase;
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
