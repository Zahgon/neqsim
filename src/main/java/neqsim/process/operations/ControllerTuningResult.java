package neqsim.process.operations;

import java.io.Serializable;
import com.google.gson.GsonBuilder;

/**
 * Quantitative result from a controller tuning or performance screening study.
 *
 * <p>
 * The metrics are calculated from time, process-value, and controller-output histories and can be used with existing
 * NeqSim controllers, measurement devices, or imported tagreader data.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class ControllerTuningResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String controllerName;

    private final double setPoint;

    private final double meanAbsoluteError;

    private final double maxAbsoluteError;

    private final double integralAbsoluteError;

    private final double integralSquaredError;

    private final double overshootPercent;

    private final double settlingTimeSeconds;

    private final double outputSaturationFraction;

    private final boolean stableAtEnd;

    private final String recommendation;

    /**
     * Creates a controller tuning result.
     *
     * @param controllerName controller name
     * @param setPoint controller set point
     * @param meanAbsoluteError mean absolute control error
     * @param maxAbsoluteError maximum absolute control error
     * @param integralAbsoluteError integral absolute error
     * @param integralSquaredError integral squared error
     * @param overshootPercent overshoot as percent of step magnitude
     * @param settlingTimeSeconds settling time in seconds, or NaN if not settled
     * @param outputSaturationFraction fraction of samples at output limits
     * @param stableAtEnd true if the final response is within tolerance with low variation
     * @param recommendation short tuning recommendation
     */
    ControllerTuningResult(String controllerName, double setPoint, double meanAbsoluteError, double maxAbsoluteError, double integralAbsoluteError, double integralSquaredError, double overshootPercent, double settlingTimeSeconds, double outputSaturationFraction, boolean stableAtEnd, String recommendation) {
        this.controllerName = controllerName;
        this.setPoint = setPoint;
        this.meanAbsoluteError = meanAbsoluteError;
        this.maxAbsoluteError = maxAbsoluteError;
        this.integralAbsoluteError = integralAbsoluteError;
        this.integralSquaredError = integralSquaredError;
        this.overshootPercent = overshootPercent;
        this.settlingTimeSeconds = settlingTimeSeconds;
        this.outputSaturationFraction = outputSaturationFraction;
        this.stableAtEnd = stableAtEnd;
        this.recommendation = recommendation;
    }

    public String getControllerName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSetPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeanAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntegralAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntegralSquaredError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOvershootPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSettlingTimeSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutputSaturationFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isStableAtEnd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecommendation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
