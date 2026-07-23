package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * VUflashSingleComp class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class VUflashSingleComp extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Uspec = 0;

    double Vspec = 0;

    /**
     * Constructor for VUflashSingleComp.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Vspec a double
     * @param Uspec a double
     */
    public VUflashSingleComp(SystemInterface system, double Vspec, double Uspec) {
        this.system = system;
        this.Vspec = Vspec;
        this.Uspec = Uspec;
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
