package neqsim.thermo.component;

import neqsim.thermo.component.attractiveeosterm.AttractiveTermTwu;

/**
 * ComponentTST class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentTST extends ComponentEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ComponentTST.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentTST(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        a = 0.427481 * R * R * criticalTemperature * criticalTemperature / criticalPressure;
        b = .086641 * R * criticalTemperature / criticalPressure;
        // m = 0.37464 + 1.54226 * acentricFactor - 0.26992* acentricFactor *
        // acentricFactor;
        delta1 = 1.0 + Math.sqrt(2.0);
        delta2 = 1.0 - Math.sqrt(2.0);
        setAttractiveParameter(new AttractiveTermTwu(this));
    }

    /**
     * Constructor for ComponentTST.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentTST(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentTST clone() {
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
