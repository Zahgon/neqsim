/*
 * TUflash.java
 *
 * Temperature-Internal Energy flash calculation using Q-function methodology. Given temperature T
 * and internal energy U, solves for pressure P.
 */
package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * Temperature-Internal Energy (TU) flash calculation.
 *
 * <p>
 * Solves for pressure P given specified temperature T and internal energy U. Uses Newton iteration with the
 * thermodynamic derivative (∂U/∂P)_T.
 * </p>
 *
 * <p>
 * Using the relation U = H - PV: (∂U/∂P)_T = (∂H/∂P)_T - V - P(∂V/∂P)_T = V - T(∂V/∂T)_P - V - P(∂V/∂P)_T = -T(∂V/∂T)_P
 * - P(∂V/∂P)_T
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class TUflash extends QfuncFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Specified internal energy in J.
     */
    private double Uspec = 0;

    /**
     * TP flash calculator.
     */
    private Flash tpFlash;

    /**
     * Constructor for TUflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Uspec specified internal energy in J
     */
    public TUflash(SystemInterface system, double Uspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Uspec = Uspec;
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

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
