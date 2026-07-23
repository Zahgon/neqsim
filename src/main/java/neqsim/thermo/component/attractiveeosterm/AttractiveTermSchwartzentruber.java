package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermSchwartzentruber class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermSchwartzentruber extends AttractiveTermBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double c = 0.0;

    private double d = 0.0;

    /**
     * Constructor for AttractiveTermSchwartzentruber.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermSchwartzentruber(ComponentEosInterface component) {
        super(component);
        m = (0.48508 + 1.55191 * component.getAcentricFactor() - 0.15613 * component.getAcentricFactor() * component.getAcentricFactor());
    }

    /**
     * Constructor for AttractiveTermSchwartzentruber.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     * @param params an array of type double
     */
    public AttractiveTermSchwartzentruber(ComponentEosInterface component, double[] params) {
        this(component);
        System.arraycopy(params, 0, this.parameters, 0, params.length);
        d = 1.0 + m / 2.0 - parameters[0] * (1.0 + parameters[1] + parameters[2]);
        c = 1.0 - 1.0 / d;
    }

    @Override
    public AttractiveTermSchwartzentruber clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double alpha(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @param temperature temperature in Kelvin
     * @return double returns the alphacrit
     */
    private double alphaCrit(double temperature) {
        d = 1.0 + m / 2.0 - parameters[0] * (1.0 + parameters[1] + parameters[2]);
        c = 1.0 - 1.0 / d;
        return Math.pow(Math.exp(c * (1.0 - Math.pow(temperature / getComponent().getTC(), 1.0 * d))), 2.0);
    }

    /**
     * @param temperature temperature in Kelvin
     * @return double diff alpha crit with respecct to temperature
     */
    private double diffalphaCritT(double temperature) {
        d = 1.0 + m / 2.0 - parameters[0] * (1.0 + parameters[1] + parameters[2]);
        c = 1.0 - 1.0 / d;
        return -2.0 * Math.pow(Math.exp(c * (1.0 - Math.pow(temperature / getComponent().getTC(), 1.0 * d))), 2.0) * c * Math.pow(temperature / getComponent().getTC(), 1.0 * d) * d / temperature;
    }

    /**
     * @param temperature temperature in Kelvin
     * @return double double diff alpha crit with respecct to temperature
     */
    private double diffdiffalphaCritT(double temperature) {
        d = 1.0 + m / 2.0 - parameters[0] * (1.0 + parameters[1] + parameters[2]);
        c = 1.0 - 1.0 / d;
        double TC = getComponent().getTC();
        return 4.0 * Math.pow(Math.exp(c * (1.0 - Math.pow(temperature / TC, 1.0 * d))), 2.0) * c * c * Math.pow(Math.pow(temperature / TC, 1.0 * d), 2.0) * d * d / (temperature * temperature) - 2.0 * Math.pow(Math.exp(c * (1.0 - Math.pow(temperature / TC, 1.0 * d))), 2.0) * c * Math.pow(temperature / TC, 1.0 * d) * d * d / (temperature * temperature) + 2.0 * Math.pow(Math.exp(c * (1.0 - Math.pow(temperature / TC, 1.0 * d))), 2.0) * c * Math.pow(temperature / TC, 1.0 * d) * d / (temperature * temperature);
    }

    @Override
    public double aT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffalphaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffdiffalphaT(double temperature) {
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
}
