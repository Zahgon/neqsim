package neqsim.process.alarm;

import java.util.ArrayList;
import java.util.List;
import neqsim.process.measurementdevice.MeasurementDeviceInterface;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Utility class for evaluating alarms across multiple measurement devices.
 *
 * <p>
 * Simplifies the alarm evaluation loop by automatically running the process system and evaluating all registered
 * measurement devices.
 *
 * @author ESOL
 * @version 1.0
 */
public final class AlarmEvaluator {

    private AlarmEvaluator() {
        // Utility class
    }

    public static List<AlarmEvent> evaluateAll(ProcessAlarmManager alarmManager, ProcessSystem system, double dt, double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<AlarmEvent> evaluateDevices(ProcessAlarmManager alarmManager, List<MeasurementDeviceInterface> devices, double dt, double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<AlarmEvent> evaluateAndDisplay(ProcessAlarmManager alarmManager, List<MeasurementDeviceInterface> devices, double dt, double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
