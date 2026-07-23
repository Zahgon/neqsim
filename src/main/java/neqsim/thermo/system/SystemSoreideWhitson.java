package neqsim.thermo.system;

import neqsim.thermo.phase.PhaseSoreideWhitson;

/**
 * This class defines a thermodynamic system using the Søreide-Whitson Peng-Robinson EoS (modified alpha and mixing
 * rule).
 *
 * @author sviat
 */
public class SystemSoreideWhitson extends SystemPrEos1978 {

    private static final long serialVersionUID = 1000L;

    // salinity in mole/sec
    private double salinity = 0.0;

    /**
     * Default constructor: 298.15 K, 1.0 bara, no solid check.
     */
    public SystemSoreideWhitson() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor with temperature and pressure.
     *
     * @param T temperature in Kelvin
     * @param P pressure in bara
     */
    public SystemSoreideWhitson(double T, double P) {
        this(T, P, false);
    }

    /**
     * Full constructor.
     *
     * @param T temperature in Kelvin
     * @param P pressure in bara
     * @param checkForSolids check for solids
     */
    public SystemSoreideWhitson(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "Soreide-Whitson-PR-EoS";
        attractiveTermNumber = 20;
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i] = new neqsim.thermo.phase.PhaseSoreideWhitson();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
        }
    }

    public void addSalinity(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSalinity(String saltType, double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSalinity(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSalinity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean calcSalinity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemSoreideWhitson clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
