/*
 * ControllerPerformanceMetrics.java
 */
package neqsim.process.controllerdevice;

import java.io.Serializable;
import java.util.List;

/**
 * Loop-tuning key performance indicators (KPIs) computed from a controller event log or from raw time / process-value /
 * set-point / controller-output arrays.
 *
 * <p>
 * The helper computes the standard metrics used when comparing PID tunings on a control loop: the integral error
 * criteria (IAE, ISE, ITAE), process-value variability, controller-output (valve) travel and reversals, and the
 * settling time. It lets tuning studies report consistent numbers without re-implementing the definitions in every
 * task.
 * </p>
 *
 * <p>
 * Instances are immutable and are created through the static factory methods {@link #fromEventLog(List)} and
 * {@link #fromArrays(double[], double[], double[], double[])}.
 * </p>
 *
 * @author esol
 * @version $Id: $Id
 */
public final class ControllerPerformanceMetrics implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Default settling band as a fraction of max(|setpoint|, 1).
     */
    public static final double DEFAULT_SETTLING_TOLERANCE = 0.02;

    private final int sampleCount;

    private final double duration;

    private final double integralAbsoluteError;

    private final double integralSquaredError;

    private final double integralTimeAbsoluteError;

    private final double meanProcessValue;

    private final double processValueStandardDeviation;

    private final double peakAbsoluteError;

    private final double controllerOutputTravel;

    private final int controllerOutputReversals;

    private final double settlingTime;

    private final double settlingTolerance;

    private ControllerPerformanceMetrics(int sampleCount, double duration, double integralAbsoluteError, double integralSquaredError, double integralTimeAbsoluteError, double meanProcessValue, double processValueStandardDeviation, double peakAbsoluteError, double controllerOutputTravel, int controllerOutputReversals, double settlingTime, double settlingTolerance) {
        this.sampleCount = sampleCount;
        this.duration = duration;
        this.integralAbsoluteError = integralAbsoluteError;
        this.integralSquaredError = integralSquaredError;
        this.integralTimeAbsoluteError = integralTimeAbsoluteError;
        this.meanProcessValue = meanProcessValue;
        this.processValueStandardDeviation = processValueStandardDeviation;
        this.peakAbsoluteError = peakAbsoluteError;
        this.controllerOutputTravel = controllerOutputTravel;
        this.controllerOutputReversals = controllerOutputReversals;
        this.settlingTime = settlingTime;
        this.settlingTolerance = settlingTolerance;
    }

    public static ControllerPerformanceMetrics fromEventLog(List<ControllerEvent> eventLog) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ControllerPerformanceMetrics fromEventLog(List<ControllerEvent> eventLog, double settlingTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ControllerPerformanceMetrics fromArrays(double[] time, double[] processValue, double[] setPoint, double[] controllerOutput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ControllerPerformanceMetrics fromArrays(double[] time, double[] processValue, double[] setPoint, double[] controllerOutput, double settlingTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSampleCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntegralAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntegralSquaredError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntegralTimeAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeanProcessValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProcessValueStandardDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getControllerOutputTravel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getControllerOutputReversals() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSettlingTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSettlingTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
