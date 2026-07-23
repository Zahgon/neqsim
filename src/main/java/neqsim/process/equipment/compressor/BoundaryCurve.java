package neqsim.process.equipment.compressor;

import java.util.Arrays;
import java.util.Objects;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;
import org.apache.commons.math3.fitting.PolynomialCurveFitter;
import org.apache.commons.math3.fitting.WeightedObservedPoints;

/**
 * Abstract base implementation for compressor limit curves such as surge and stone wall curves.
 *
 * @author esol
 */
public abstract class BoundaryCurve implements BoundaryCurveInterface {

    private static final long serialVersionUID = 1000L;

    protected double[] flow;

    protected double[] head;

    protected double[] chartConditions;

    protected boolean isActive = false;

    protected WeightedObservedPoints flowFitter = new WeightedObservedPoints();

    protected PolynomialFunction flowFitterFunc = null;

    /**
     * Constructor for BoundaryCurve.
     */
    protected BoundaryCurve() {
    }

    /**
     * Constructor for BoundaryCurve.
     *
     * @param flow an array of double objects
     * @param head an array of double objects
     */
    protected BoundaryCurve(double[] flow, double[] head) {
        setCurve(null, flow, head);
    }

    @Override
    public void setCurve(double[] chartConditions, double[] flow, double[] head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFlow(double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setActive(boolean isActive) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getHead() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
