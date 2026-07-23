package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * PHflashSingleComp class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class PHflashSingleComp extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Hspec = 0;

    /**
     * Constructor for PHflashSingleComp.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Hspec a double
     * @param type a int
     */
    public PHflashSingleComp(SystemInterface system, double Hspec, int type) {
        this.system = system;
        this.Hspec = Hspec;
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
