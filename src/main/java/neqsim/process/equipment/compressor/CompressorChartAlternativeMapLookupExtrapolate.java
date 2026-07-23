package neqsim.process.equipment.compressor;

import java.util.ArrayList;
import org.apache.commons.math3.analysis.interpolation.SplineInterpolator;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * CompressorChartAlternativeMapLookupExtrapolate class.
 *
 * @author ESOL
 */
public class CompressorChartAlternativeMapLookupExtrapolate extends CompressorChartAlternativeMapLookup {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CompressorChartAlternativeMapLookupExtrapolate.class);

    @Override
    public ArrayList<Double> getClosestRefSpeeds(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPolytropicHead(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPolytropicEfficiency(double flow, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Extrapolates or interpolates a value based on the given flow using the provided flow data, value data, and
     * polynomial spline function.
     *
     * @param flow the flow value for which the corresponding value needs to be determined
     * @param flowData an array of flow data points
     * @param valueData an array of value data points corresponding to the flow data points
     * @param spline a polynomial spline function created from the flow and value data points
     * @return the extrapolated or interpolated value corresponding to the given flow
     */
    private double extrapolateOrInterpolate(double flow, double[] flowData, double[] valueData, PolynomialSplineFunction spline) {
        double[] knots = spline.getKnots();
        if (flow < knots[0]) {
            logger.debug("Extrapolating below range: flow={}, knots[0]={}", flow, knots[0]);
            double slope = (valueData[1] - valueData[0]) / (flowData[1] - flowData[0]);
            return valueData[0] + slope * (flow - flowData[0]);
        } else if (flow > knots[knots.length - 1]) {
            logger.debug("Extrapolating above range: flow={}, knots[last]={}", flow, knots[knots.length - 1]);
            int last = flowData.length - 1;
            double slope = (valueData[last] - valueData[last - 1]) / (flowData[last] - flowData[last - 1]);
            return valueData[last] + slope * (flow - flowData[last]);
        }
        logger.debug("Interpolating within range: flow={}", flow);
        return spline.value(flow);
    }

    /**
     * Extrapolates or interpolates a value based on the given speed and two reference speeds with their corresponding
     * values.
     *
     * @param speed the speed at which to extrapolate or interpolate the value
     * @param speed1 the first reference speed
     * @param speed2 the second reference speed
     * @param value1 the value corresponding to the first reference speed
     * @param value2 the value corresponding to the second reference speed
     * @return the extrapolated or interpolated value at the given speed
     */
    private double extrapolateOrInterpolateSpeed(double speed, double speed1, double speed2, double value1, double value2) {
        if (speed < speed1) {
            // Extrapolate below the range
            double slope = (value2 - value1) / (speed2 - speed1);
            return value1 + slope * (speed - speed1);
        } else if (speed > speed2) {
            // Extrapolate above the range
            double slope = (value2 - value1) / (speed2 - speed1);
            return value2 + slope * (speed - speed2);
        }
        // Interpolate within the range
        return linearInterpolate(speed, speed1, speed2, value1, value2);
    }

    /**
     * Performs linear interpolation to estimate the value of y at a given x, based on two known points (x1, y1) and (x2,
     * y2).
     *
     * @param x the x-value at which to interpolate
     * @param x1 the x-value of the first known point
     * @param x2 the x-value of the second known point
     * @param y1 the y-value of the first known point
     * @param y2 the y-value of the second known point
     * @return the interpolated y-value at the given x
     */
    private double linearInterpolate(double x, double x1, double x2, double y1, double y2) {
        return y1 + (y2 - y1) * (x - x1) / (x2 - x1);
    }
}
