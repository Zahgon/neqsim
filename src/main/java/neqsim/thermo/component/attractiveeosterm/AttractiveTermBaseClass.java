/*
 * AttractiveTermBaseClass.java
 *
 * Created on 13. mai 2001, 21:58
 */
package neqsim.thermo.component.attractiveeosterm;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentEosInterface;

/**
 * AttractiveTermBaseClass class.
 *
 * @author esol
 * @version $Id: $Id
 */
public abstract class AttractiveTermBaseClass implements AttractiveTermInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AttractiveTermBaseClass.class);

    private ComponentEosInterface component = null;

    protected double m;

    protected double[] parameters = new double[3];

    protected double[] parametersSolid = new double[3];

    /**
     * Constructor for AttractiveTermBaseClass.
     *
     * @param component a {@link neqsim.thermo.component.ComponentEosInterface} object
     */
    public AttractiveTermBaseClass(ComponentEosInterface component) {
        this.setComponent(component);
    }

    @Override
    public void setm(double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AttractiveTermBaseClass clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffdiffalphaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double diffdiffaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double aT(double temperature) {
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
    public double diffalphaT(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setParameters(int i, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getParameters(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    ComponentEosInterface getComponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setComponent(ComponentEosInterface component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
