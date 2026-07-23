package neqsim.thermo.component;

import neqsim.thermo.component.attractiveeosterm.AttractiveTermRk;

/**
 * ComponentRK class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentRK extends ComponentEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ComponentRK.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentRK(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        a = 1.0 / (9.0 * (Math.pow(2.0, 1.0 / 3.0) - 1.0)) * R * R * criticalTemperature * criticalTemperature / criticalPressure;
        b = (Math.pow(2.0, 1.0 / 3.0) - 1.0) / 3.0 * R * criticalTemperature / criticalPressure;
        delta1 = 1.0;
        delta2 = 0.0;
        setAttractiveParameter(new AttractiveTermRk(this));
    }

    /**
     * Constructor for ComponentRK.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentRK(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentRK clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calca() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQpure(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdQpuredT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdQpuredTdT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
