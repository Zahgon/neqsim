package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * PHflashLeachman class.
 *
 * @author victorigi99
 * @version $Id: $Id
 */
public class PHflashLeachman extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Hspec = 0;

    Flash tpFlash;

    double enthalpy_Leachman = 0.0;

    double cP_Leachman = 0.0;

    /**
     * Constructor for PHflashLeachman.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Hspec a double
     */
    public PHflashLeachman(SystemInterface system, double Hspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Hspec = Hspec;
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
