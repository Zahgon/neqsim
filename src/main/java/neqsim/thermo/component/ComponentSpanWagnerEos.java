package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseInterface;

/**
 * Component class for the Span-Wagner reference equation for CO2. The model is limited to pure CO2 and therefore many
 * mixture related methods return simplified values.
 *
 * @author esol
 */
public class ComponentSpanWagnerEos extends ComponentEos {

    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ComponentSpanWagnerEos.
     *
     * @param name a {@link java.lang.String} object
     * @param moles a double
     * @param molesInPhase a double
     * @param compIndex a int
     */
    public ComponentSpanWagnerEos(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    /**
     * Constructor for ComponentSpanWagnerEos.
     *
     * @param number a int
     * @param TC a double
     * @param PC a double
     * @param M a double
     * @param a a double
     * @param moles a double
     */
    public ComponentSpanWagnerEos(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentSpanWagnerEos clone() {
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
}
