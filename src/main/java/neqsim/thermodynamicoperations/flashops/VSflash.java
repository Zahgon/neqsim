package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * VSflash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class VSflash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Sspec = 0;

    double Vspec = 0;

    Flash tpFlash;

    /**
     * Constructor for VSflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Vspec a double
     * @param Sspec a double
     */
    public VSflash(SystemInterface system, double Vspec, double Sspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Sspec = Sspec;
        this.Vspec = Vspec;
        // System.out.println("enthalpy " + Hspec);
        // System.out.println("volume " + Vspec);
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
