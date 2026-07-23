package neqsim.thermo.component.attractiveeosterm;

import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermTwuCoonStatoil class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class AttractiveTermTwuCoonStatoil extends AttractiveTermBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double a = 0.0;

    private double b = 0.0;

    private double c = 0.0;

    /**
     * Constructor for AttractiveTermTwuCoonStatoil.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermTwuCoonStatoil(ComponentEosInterface component) {
        super(component);
        a = this.parameters[0];
        b = this.parameters[1];
        c = this.parameters[2];
    }

    /**
     * Constructor for AttractiveTermTwuCoonStatoil.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     * @param params an array of type double
     */
    public AttractiveTermTwuCoonStatoil(ComponentEosInterface component, double[] params) {
        this(component);
        // this.parameters [0] for aa benytte gitte input parametre
        System.arraycopy(params, 0, this.parameters, 0, params.length);
    }

    @Override
    public AttractiveTermTwuCoonStatoil clone() {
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

    // private double alphaCrit(double temperature){
    // c = 1+m/2.0-parameters[0]*(1.0+parameters[1]+parameters[2]);
    // d = 1.0-1.0/d;
    // return Math.pow(Math.exp(c*(1.0-Math.pow(temperature/component.getTC(),1.0*d))),2.0);
    // }
    // private double diffalphaCritT(double temperature){
    // c = 1+m/2.0-parameters[0]*(1.0+parameters[1]+parameters[2]);
    // d = 1.0-1.0/d;
    // return
    // -2.0*Math.pow(Math.exp(c*(1.0
    // -
    // Math.pow(temperature/component.getTC(),1.0*d))),2.0)*c*Math.pow(temperature/component.getTC(),1.0*d)*d/temperature;
    // }
    // private double diffdiffalphaCritT(double temperature){
    // c = 1+m/2.0-parameters[0]*(1.0+parameters[1]+parameters[2]);
    // d = 1-1.0/d;
    // double TC = component.getTC();
    // return
    // 4.0 * Math.pow(Math.exp(c*(1.0-Math.pow(temperature/TC,1.0*d))),2.0) *
    // c*c*Math.pow(Math.pow(temperature/TC,1.0*d),2.0)*d*d/(temperature*temperature)-2.0 *
    // Math.pow(Math.exp(c*(1.0-Math.pow(temperature/TC,1.0*d))),2.0)*c*Math.pow(temperature/TC,1.0*d)*d*d/(temperature*
    // temperature)+2.0*Math.pow(Math.exp(c*(1.0-Math.pow(temperature/TC,1.0*d))),2.0)*c*Math.pow(
    // temperature/TC,1.0*d)*d/(temperature*temperature);
    // }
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
