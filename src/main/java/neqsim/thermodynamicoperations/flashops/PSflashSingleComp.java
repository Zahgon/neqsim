package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * PSflashSingleComp class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class PSflashSingleComp extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Sspec = 0;

    /**
     * Constructor for PSflashSingleComp.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Sspec a double
     * @param type a int
     */
    public PSflashSingleComp(SystemInterface system, double Sspec, int type) {
        this.system = system;
        this.Sspec = Sspec;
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
