/*
 * VUflashQfunc.java
 *
 * Created on 8. mars 2001, 10:56
 */
package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * VUflashQfunc class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class VUflashQfunc extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(VUflashQfunc.class);

    double Vspec = 0;

    double Uspec = 0.0;

    Flash tpFlash;

    /**
     * Constructor for VUflashQfunc.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Vspec a double
     * @param Uspec a double
     */
    public VUflashQfunc(SystemInterface system, double Vspec, double Uspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Vspec = Vspec;
        this.Uspec = Uspec;
    }

    public double calcdQdPP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdTP() {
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

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
