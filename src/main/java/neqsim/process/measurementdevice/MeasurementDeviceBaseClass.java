package neqsim.process.measurementdevice;

import java.util.Collections;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import neqsim.process.alarm.AlarmConfig;
import neqsim.process.alarm.AlarmEvent;
import neqsim.process.alarm.AlarmState;
import neqsim.process.measurementdevice.online.OnlineSignal;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.NamedBaseClass;

/**
 * Base implementation for measurement devices supplying values to controllers and process equipment. The class offers
 * unit handling as well as configurable Gaussian noise and discrete sample delay to mimic realistic transmitter
 * behaviour.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public abstract class MeasurementDeviceBaseClass extends NamedBaseClass implements MeasurementDeviceInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected String unit;

    private double maximumValue = 1.0;

    private double minimumValue = 0.0;

    private boolean logging = false;

    private OnlineSignal onlineSignal = null;

    private boolean isOnlineSignal = false;

    private double onlineMeasurementValue = 0.0;

    private String onlineMeasurementValueUnit = "";

    private final Deque<Double> delayBuffer = new LinkedList<>();

    private int delaySteps = 0;

    private double noiseStdDev = 0.0;

    private transient volatile Random random = new Random();

    /**
     * First-order filter time constant in seconds (0 = disabled).
     */
    private double firstOrderTimeConstant = 0.0;

    /**
     * Previous filtered value used by the first-order filter.
     */
    private double filteredPreviousValue = Double.NaN;

    private boolean conditionAnalysis = true;

    private String conditionAnalysisMessage = "";

    private double conditionAnalysisMaxDeviation = 0.0;

    private SensorFaultType faultType = SensorFaultType.NONE;

    private double faultParameter = 0.0;

    private double faultAccumulator = 0.0;

    private AlarmConfig alarmConfig;

    private final AlarmState alarmState = new AlarmState();

    private String tag = "";

    private InstrumentTagRole tagRole = InstrumentTagRole.VIRTUAL;

    private double fieldValue = Double.NaN;

    private boolean fieldValueSet = false;

    /**
     * Constructor for MeasurementDeviceBaseClass.
     *
     * @param name Name of the object
     * @param unit Engineering unit of the measurement
     */
    public MeasurementDeviceBaseClass(String name, String unit) {
        super(name);
        setUnit(unit);
    }

    @Override
    public OnlineSignal getOnlineSignal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOnlineSignal(OnlineSignal onlineSignal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnlineSignal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIsOnlineSignal(boolean isOnlineSignal, String plantName, String transmitterame) {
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

    @Override
    public double getMaximumValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMaximumValue(double maximumValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMinimumValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMinimumValue(double minimumValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredPercentValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isLogging() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLogging(boolean logging) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAlarmConfig(AlarmConfig alarmConfig) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AlarmConfig getAlarmConfig() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AlarmState getAlarmState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<AlarmEvent> evaluateAlarm(double measuredValue, double dt, double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AlarmEvent acknowledgeAlarm(double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void shelveAlarm(String reason) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void shelveAlarm(String reason, double expiryTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void unshelveAlarm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAlarmShelved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected double applySignalModifiers(double rawValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNoiseStdDev(double noiseStdDev) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNoiseStdDev() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFirstOrderTimeConstant(double timeConstant) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFirstOrderTimeConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDelaySteps(int delaySteps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getDelaySteps() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRandomSeed(long seed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getTag() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTag(String tag) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public InstrumentTagRole getTagRole() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTagRole(InstrumentTagRole role) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFieldValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFieldValue(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean hasFieldValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOnlineMeasurementValue(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOnlineMeasurementValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean doConditionAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Apply a sensor fault to the raw measurement value. The fault transformation depends on the currently configured
     * {@link SensorFaultType}.
     *
     * @param rawValue true process measurement before fault injection
     * @return measurement value after fault transformation
     */
    private double applyFault(double rawValue) {
        switch(faultType) {
            case STUCK_AT_VALUE:
                return faultParameter;
            case LINEAR_DRIFT:
                faultAccumulator += faultParameter;
                return rawValue + faultAccumulator;
            case BIAS:
                return rawValue + faultParameter;
            case NOISE_BURST:
                Random r = random;
                if (r == null) {
                    r = new Random();
                    random = r;
                }
                return rawValue + r.nextGaussian() * faultParameter;
            case SATURATION:
                if (faultParameter >= 0) {
                    return Math.min(rawValue, faultParameter);
                } else {
                    return Math.max(rawValue, faultParameter);
                }
            case NONE:
            default:
                return rawValue;
        }
    }

    public void setFault(SensorFaultType type, double parameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearFault() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SensorFaultType getFaultType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFaultParameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConditionAnalysis(boolean conditionMonitor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runConditionAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConditionAnalysisMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setQualityCheckMessage(String conditionAnalysisMessage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConditionAnalysisMaxDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConditionAnalysisMaxDeviation(double conditionAnalysisMaxDeviation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
