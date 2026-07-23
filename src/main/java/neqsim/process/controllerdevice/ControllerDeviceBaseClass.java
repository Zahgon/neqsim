/*
 * ControllerDeviceBaseClass.java
 *
 * Created on 10. oktober 2006, 19:59
 */
package neqsim.process.controllerdevice;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.ToDoubleFunction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.measurementdevice.MeasurementDeviceInterface;
import neqsim.util.NamedBaseClass;

/**
 * Discrete PID controller implementation providing common features for process control in NeqSim. The class supports
 * anti-windup clamping, derivative filtering, gain scheduling, event logging and performance metrics as well as
 * auto-tuning utilities.
 *
 * <p>
 * The controller operates on a {@link neqsim.process.measurementdevice.MeasurementDeviceInterface} transmitter and
 * exposes a standard PID API through {@link neqsim.process.controllerdevice.ControllerDeviceInterface}.
 * </p>
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class ControllerDeviceBaseClass extends NamedBaseClass implements ControllerDeviceInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ControllerDeviceBaseClass.class);

    /**
     * Unique identifier of which solve/run call was last called successfully.
     */
    protected UUID calcIdentifier;

    private String unit = "[?]";

    private MeasurementDeviceInterface transmitter = null;

    private double controllerSetPoint = 0.0;

    private double oldError = 0.0;

    private double oldoldError = 0.0;

    private double error = 0.0;

    private double response = 30.0;

    int propConstant = 1;

    private boolean reverseActing = false;

    private double Kp = 1.0;

    private double Ti = 300.0;

    private double Td = 0.0;

    private StepResponseTuningMethod stepResponseTuningMethod = StepResponseTuningMethod.CLASSIC;

    // Internal state of integration contribution
    private double TintValue = 0.0;

    private double derivativeState = 0.0;

    // Previous measurement and setpoint, used by the engineering-unit 2-DOF velocity form so a
    // setpoint step produces only the weighted (b) proportional kick. NaN until the first step.
    private double oldMeasurement = Double.NaN;

    private double oldControllerSetPoint = Double.NaN;

    private double derivativeFilterTime = 0.0;

    private double minResponse = Double.NEGATIVE_INFINITY;

    private double maxResponse = Double.POSITIVE_INFINITY;

    boolean isActive = true;

    private ControllerMode mode = ControllerMode.AUTO;

    private double manualOutput = 30.0;

    private boolean bumplessTransferPending = false;

    private NavigableMap<Double, double[]> gainSchedule = new TreeMap<>();

    private java.util.List<ControllerEvent> eventLog = new java.util.ArrayList<>();

    private double totalTime = 0.0;

    private double integralAbsoluteError = 0.0;

    private double lastTimeOutsideBand = 0.0;

    private double settlingTolerance = 0.02;

    private double setpointWeight = 1.0;

    private double deadBand = 0.0;

    private neqsim.process.equipment.iec81346.ReferenceDesignation referenceDesignation = new neqsim.process.equipment.iec81346.ReferenceDesignation();

    /**
     * Constructor for ControllerDeviceBaseClass.
     */
    public ControllerDeviceBaseClass() {
        this("controller");
    }

    @Override
    public void setActive(boolean isActive) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for ControllerDeviceBaseClass.
     *
     * @param name Name of PID controller object
     */
    public ControllerDeviceBaseClass(String name) {
        super(name);
    }

    @Override
    public void setTransmitter(MeasurementDeviceInterface device) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double initResponse, double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setControllerSetPoint(double signal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setControllerSetPoint(double signal, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getControllerSetPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUnit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.equipment.iec81346.ReferenceDesignation getReferenceDesignation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceDesignation(neqsim.process.equipment.iec81346.ReferenceDesignation referenceDesignation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getReferenceDesignationString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getResponse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isReverseActing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setReverseActing(boolean reverseActing) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutputLimits(double min, double max) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDerivativeFilterTime(double timeConstant) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKp(double Kp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setControllerParameters(double Kp, double Ti, double Td) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTi(double Ti) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTd(double Td) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setStepResponseTuningMethod(StepResponseTuningMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StepResponseTuningMethod getStepResponseTuningMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoTune(double ultimateGain, double ultimatePeriod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoTune(double ultimateGain, double ultimatePeriod, boolean tuneDerivative) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoTuneStepResponse(double processGain, double timeConstant, double deadTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoTuneStepResponse(double processGain, double timeConstant, double deadTime, boolean tuneDerivative) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean autoTuneFromEventLog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean autoTuneFromEventLog(boolean tuneDerivative) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addGainSchedulePoint(double processValue, double Kp, double Ti, double Td) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.util.List<ControllerEvent> getEventLog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetEventLog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getIntegralAbsoluteError() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSettlingTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetPerformanceMetrics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ControllerMode getMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMode(ControllerMode newMode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getManualOutput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setManualOutput(double output) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSetpointWeight(double b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSetpointWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDeadBand(double deadBand) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDeadBand() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Apply gain-scheduled controller parameters based on the current measurement value. The schedule selects the
     * parameter set with the highest threshold not exceeding the measurement.
     *
     * @param measurement current process value
     */
    private void applyGainSchedule(double measurement) {
        if (gainSchedule.isEmpty()) {
            return;
        }
        Map.Entry<Double, double[]> entry = gainSchedule.floorEntry(measurement);
        if (entry != null) {
            double[] params = entry.getValue();
            this.Kp = params[0];
            this.Ti = params[1];
            this.Td = params[2];
        }
    }

    /**
     * Calculate the average value of the {@link ControllerEvent} properties for the last entries in the event log.
     *
     * @param count number of samples to include in the average
     * @param extractor function returning the value to average from the event
     * @return average of the selected event property
     */
    private double averageOfLast(int count, ToDoubleFunction<ControllerEvent> extractor) {
        if (eventLog.isEmpty()) {
            return 0.0;
        }
        int startIndex = Math.max(0, eventLog.size() - count);
        double sum = 0.0;
        int actualCount = 0;
        for (int i = startIndex; i < eventLog.size(); i++) {
            sum += extractor.applyAsDouble(eventLog.get(i));
            actualCount++;
        }
        return actualCount > 0 ? sum / actualCount : 0.0;
    }
}
