package neqsim.thermo.component;

import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseAmmoniaEos;
import neqsim.thermo.phase.PhaseInterface;

/**
 * Component implementation for the ammonia reference equation of state. The formulation mirrors the style of the
 * Leachman hydrogen model where chemical potential derivatives are expressed through reduced Helmholtz-energy
 * derivatives returned from {@link neqsim.thermo.phase.PhaseAmmoniaEos}.
 *
 * @author esol
 */
public class ComponentAmmoniaEos extends ComponentEos {

    private static final long serialVersionUID = 1000L;

    /**
     * Constructor for ComponentAmmoniaEos.
     *
     * @param name a {@link java.lang.String} object
     * @param moles a double
     * @param molesInPhase a double
     * @param compIndex a int
     */
    public ComponentAmmoniaEos(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    /**
     * Constructor for ComponentAmmoniaEos.
     *
     * @param number a int
     * @param TC a double
     * @param PC a double
     * @param M a double
     * @param a a double
     * @param moles a double
     */
    public ComponentAmmoniaEos(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentAmmoniaEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void Finit(PhaseInterface phase, double T, double p, double totalNumberOfMoles, double beta, int numberOfComponents, int initType) {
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
    public double alpha(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffdiffaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int i, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdP(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double logfugcoefdT(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] logfugcoefdN(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
