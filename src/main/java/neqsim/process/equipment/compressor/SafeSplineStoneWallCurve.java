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
 * Spline based representation of the stone wall curve with safe extrapolation.
 *
 * @author esol
 */
public class SafeSplineStoneWallCurve extends StoneWallCurve {

    private static final long serialVersionUID = 1001L;

    static Logger logger = LogManager.getLogger(SafeSplineStoneWallCurve.class);

    private double[] sortedHead;

    private double[] sortedFlow;

    // head = f(flow)
    private transient UnivariateFunction headFromFlow;

    // flow = f(head)
    private transient UnivariateFunction flowFromHead;

    /**
     * Flag indicating single-point stone wall (for single-speed compressors). When true, stone wall flow is constant
     * regardless of head.
     */
    private boolean isSinglePoint = false;

    /**
     * Single stone wall flow value used when isSinglePoint is true.
     */
    private double singleStoneWallFlow = 0.0;

    /**
     * Single stone wall head value used when isSinglePoint is true.
     */
    private double singleStoneWallHead = 0.0;

    /**
     * Default constructor.
     */
    public SafeSplineStoneWallCurve() {
    }

    /**
     * Create a spline based stone wall curve from flow and head arrays.
     *
     * @param flow array of flow values
     * @param head array of head values
     */
    public SafeSplineStoneWallCurve(double[] flow, double[] head) {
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
    public double getStoneWallFlow(double headValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStoneWallHead(double flowValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isStoneWall(double headValue, double flowValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSinglePointStoneWall() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSingleStoneWallFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSingleStoneWallHead() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
