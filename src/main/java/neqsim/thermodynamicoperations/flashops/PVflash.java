/*
 * PVflash.java
 *
 * Pressure-Volume flash calculation using Q-function methodology. Given pressure P and volume V,
 * solves for temperature T.
 */
package neqsim.thermodynamicoperations.flashops;

import neqsim.thermo.system.SystemInterface;

/**
 * Pressure-Volume (PV) flash calculation.
 *
 * <p>
 * Solves for temperature T given specified pressure P and volume V. Uses Newton iteration with the thermodynamic
 * derivative (∂V/∂T)_P.
 * </p>
 *
 * <p>
 * Applications include fixed volume vessels at constant pressure and process simulation where pressure and volume are
 * specified independently.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PVflash extends QfuncFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Specified volume in m³.
     */
    private double Vspec = 0;

    /**
     * TP flash calculator.
     */
    private Flash tpFlash;

    /**
     * Constructor for PVflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Vspec specified volume in m³
     */
    public PVflash(SystemInterface system, double Vspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Vspec = Vspec;
    }

    @Override
    public double calcdQdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcdQdTT() {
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
