/*
 * TSFlash.java
 *
 * Created on 8. mars 2001, 10:56
 */
package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * TSFlash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class TSFlash extends QfuncFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double Sspec = 0;

    Flash tpFlash;

    /**
     * Constructor for TSFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Sspec a double
     */
    public TSFlash(SystemInterface system, double Sspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Sspec = Sspec;
    }

    @Override
    public double calcdQdTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcdQdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdPP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double solveQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void onPhaseSolve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
