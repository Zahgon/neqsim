package neqsim.process.controllerdevice;

import java.util.List;
import java.util.UUID;
import neqsim.process.ProcessElementInterface;
import neqsim.process.measurementdevice.MeasurementDeviceInterface;

/**
 * General contract for feedback controllers operating on measurement devices in NeqSim. Implementations typically
 * provide proportional-integral-derivative (PID) control but the API is prepared for other regulators. The interface
 * exposes unit-aware set points and measurements, tuning parameters, auto tuning hooks, gain scheduling and performance
 * logging features.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public interface ControllerDeviceInterface extends ProcessElementInterface {

    /**
     * getMeasuredValue.
     *
     * @return a double
     */
    public double getMeasuredValue();

    public default double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * setControllerSetPoint.
     *
     * @param signal a double
     */
    public void setControllerSetPoint(double signal);

    public default void setControllerSetPoint(double signal, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * getControllerSetPoint.
     *
     * @return current controller set point
     */
    public double getControllerSetPoint();

    /**
     * getUnit.
     *
     * @return a {@link java.lang.String} object
     */
    public String getUnit();

    /**
     * setUnit.
     *
     * @param unit a {@link java.lang.String} object
     */
    public void setUnit(String unit);

    /**
     * setTransmitter.
     *
     * @param device a {@link neqsim.process.measurementdevice.MeasurementDeviceInterface} object
     */
    public void setTransmitter(MeasurementDeviceInterface device);

    public default void runTransient(double initResponse, double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * runTransient. Calculates controller output. Sets calc identifier UUID.
     *
     * @param initResponse Init value for response calculation
     * @param dt Delta time [s]
     * @param id Calculation identifier
     */
    public void runTransient(double initResponse, double dt, UUID id);

    /**
     * getResponse.
     *
     * @return a double
     */
    public double getResponse();

    /**
     * isReverseActing.
     *
     * @return a boolean
     */
    public boolean isReverseActing();

    /**
     * setReverseActing.
     *
     * @param reverseActing a boolean
     */
    public void setReverseActing(boolean reverseActing);

    /**
     * Set PID tuning parameters.
     *
     * @param Kp Proportional gain
     * @param Ti Integral time in seconds
     * @param Td Derivative time in seconds
     */
    public void setControllerParameters(double Kp, double Ti, double Td);

    public default void setOutputLimits(double min, double max) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setDerivativeFilterTime(double timeConstant) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void autoTune(double ultimateGain, double ultimatePeriod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void autoTune(double ultimateGain, double ultimatePeriod, boolean tuneDerivative) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Operating modes for a feedback controller. These mirror the standard modes found in commercial DCS and simulator
     * products (AUTO, MANUAL, CASCADE).
     */
    public static enum ControllerMode {

        /**
         * Controller output is computed by the PID algorithm.
         */
        AUTO,
        /**
         * Controller output is set manually by the operator; PID computation is bypassed.
         */
        MANUAL,
        /**
         * Controller receives its set-point from an upstream (primary) controller rather than from a fixed value.
         */
        CASCADE
    }

    public default ControllerMode getMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setMode(ControllerMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setSetpointWeight(double b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getSetpointWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setDeadBand(double deadBand) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getDeadBand() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getManualOutput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setManualOutput(double output) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Available tuning rules for step-response based auto-tuning.
     */
    public static enum StepResponseTuningMethod {

        /**
         * Original Ziegler-Nichols-inspired correlations used historically in NeqSim.
         */
        CLASSIC,
        /**
         * Skogestad Internal Model Control (SIMC) correlations.
         */
        SIMC
    }

    public default void setStepResponseTuningMethod(StepResponseTuningMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default StepResponseTuningMethod getStepResponseTuningMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void autoTuneStepResponse(double processGain, double timeConstant, double deadTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void autoTuneStepResponse(double processGain, double timeConstant, double deadTime, boolean tuneDerivative) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean autoTuneFromEventLog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean autoTuneFromEventLog(boolean tuneDerivative) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void addGainSchedulePoint(double processValue, double Kp, double Ti, double Td) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default List<ControllerEvent> getEventLog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void resetEventLog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default ControllerPerformanceMetrics getPerformanceMetrics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getIntegralAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getSettlingTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void resetPerformanceMetrics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o);

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode();

    /**
     * setActive. Set if controller is active
     *
     * @param isActive Set true to make controller active.
     */
    public void setActive(boolean isActive);

    /**
     * isActive. Specifies if controller is active
     *
     * @return a boolean
     */
    public boolean isActive();
}
