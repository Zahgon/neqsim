package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermTwuCoon class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AttractiveTermTwuCoon extends AttractiveTermBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double a = -0.201158;

    private double b = 0.141599;

    private double c = 2.29528;

    private double d = -0.660145;

    private double e = 0.500315;

    private double f = 2.63165;

    /**
     * Constructor for AttractiveTermTwuCoon.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermTwuCoon(ComponentEosInterface component) {
        super(component);
        m = component.getAcentricFactor();
    }

    // public AttractiveTermTwuCoon(ComponentEosInterface component, double[] params) {
    // this(component);
    // System.arraycopy(params,0,this.parameters,0,params.length);
    // // c = 1+m/2.0-parameters[0]*(1.0+parameters[1]+parameters[2]);
    // // d = 1-1.0/d;
    // }
    @Override
    public AttractiveTermTwuCoon clone() {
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
     * alphaCrit.
     *
     * @param temperature temperature in unit Kelvin
     * @return double
     */
    private double alphaCrit(double temperature) {
        // c = 1+m/2.0-parameters[0]*(1.0+parameters[1]+parameters[2]);
        // d = 1.0-1.0/d;
        return Math.pow(Math.exp(c * (1.0 - Math.pow(temperature / getComponent().getTC(), 1.0 * d))), 2.0);
    }

    /**
     * diffalphaCritT.
     *
     * @param temperature temperature in unit Kelvin
     * @return double
     */
    private double diffalphaCritT(double temperature) {
        c = 1 + m / 2.0 - parameters[0] * (1.0 + parameters[1] + parameters[2]);
        d = 1.0 - 1.0 / d;
        return -2.0 * Math.pow(Math.exp(c * (1.0 - Math.pow(temperature / getComponent().getTC(), 1.0 * d))), 2.0) * c * Math.pow(temperature / getComponent().getTC(), 1.0 * d) * d / temperature;
    }

    /**
     * diffdiffalphaCritT.
     *
     * @param temperature temperature in unit Kelvin
     * @return double
     */
    private double diffdiffalphaCritT(double temperature) {
        double TC = getComponent().getTC();
        // double Tr = (temperature / TC);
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
