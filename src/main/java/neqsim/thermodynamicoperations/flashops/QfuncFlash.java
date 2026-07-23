package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * QfuncFlash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class QfuncFlash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(QfuncFlash.class);

    double Hspec = 0;

    Flash tpFlash;

    int type = 0;

    /**
     * Constructor for QfuncFlash.
     */
    public QfuncFlash() {
    }

    /**
     * Constructor for QfuncFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Hspec a double
     * @param type a int
     */
    public QfuncFlash(SystemInterface system, double Hspec, int type) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Hspec = Hspec;
        this.type = type;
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
