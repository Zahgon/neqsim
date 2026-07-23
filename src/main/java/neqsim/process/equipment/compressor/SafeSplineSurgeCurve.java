package neqsim.process.equipment.compressor;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map.Entry;
import java.util.TreeMap;
import org.apache.commons.math3.analysis.UnivariateFunction;
import org.apache.commons.math3.analysis.interpolation.SplineInterpolator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Spline based implementation of the surge curve with safe extrapolation.
 *
 * @author esol
 */
public class SafeSplineSurgeCurve extends SurgeCurve {

    private static final long serialVersionUID = 1001L;

    static Logger logger = LogManager.getLogger(SafeSplineSurgeCurve.class);

    private double[] sortedHead;

    private double[] sortedFlow;

    // head = f(flow)
    private transient UnivariateFunction headFromFlow;

    // flow = f(head)
    private transient UnivariateFunction flowFromHead;

    /**
     * Flag indicating single-point surge (for single-speed compressors). When true, surge flow is constant regardless of
     * head.
     */
    private boolean isSinglePoint = false;

    /**
     * Single surge flow value used when isSinglePoint is true.
     */
    private double singleSurgeFlow = 0.0;

    /**
     * Single surge head value used when isSinglePoint is true.
     */
    private double singleSurgeHead = 0.0;

    /**
     * Default constructor.
     */
    public SafeSplineSurgeCurve() {
    }

    /**
     * Create a spline based surge curve from flow and head arrays.
     *
     * @param flow array of flow values
     * @param head array of head values
     */
    public SafeSplineSurgeCurve(double[] flow, double[] head) {
        setCurve(null, flow, head);
    }

    public double[] getSortedHead() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getSortedFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCurve(double[] chartConditions, double[] flow, double[] head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFlow(double headValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurgeFlow(double headValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSurgeHead(double flowValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isSurge(double headValue, double flowValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSinglePointSurge() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSingleSurgeFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSingleSurgeHead() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
