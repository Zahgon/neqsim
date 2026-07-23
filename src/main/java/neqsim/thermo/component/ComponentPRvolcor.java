/*
 * System_SRK_EOS.java
 *
 * Created on 8. april 2000, 23:14
 */
package neqsim.thermo.component;

import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhasePrEosvolcor;

/**
 * ComponentPRvolcor class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentPRvolcor extends ComponentPR {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double c;

    private double cT;

    // private double calcc;
    public double[] Cij = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    public double Ci = 0;

    private double CiT = 0;

    /**
     * Constructor for ComponentPRvolcor.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentPRvolcor(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    public double calcc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // derivative of translation with regards to temperature
    public double calccT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // second derivative of translation with regards to temperature*temperature
    public double calccTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for ComponentPRvolcor.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentPRvolcor(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        c = calcc();
        cT = calccT();
    }

    @Override
    public void init(double temp, double pres, double totMoles, double beta, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    public double getc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getcT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // derivative of C with regards to mole fraction
    @Override
    public void Finit(PhaseInterface phase, double temp, double pres, double totMoles, double beta, int numberOfComponents, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCiT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double calculatePenelouxShift() {
        return (0.1154 - 0.4406 * (0.29056 - 0.08775 * getAcentricFactor())) * R * criticalTemperature / criticalPressure;
    }

    public double getCij(int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // depending on the type of the volume translation (T-dependent or not) these sould be properly
    // modified
    // second derivative of C with regards to mole fraction and temperature
    public double getcTT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFC(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
    // Remember this trick above that professor showed to you...you can call whichever new F
    // expression
    // you need by first specifying the type "PhasePrEosvolcor"
}
