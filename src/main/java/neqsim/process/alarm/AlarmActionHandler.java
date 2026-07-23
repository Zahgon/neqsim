package neqsim.process.alarm;

import java.io.Serializable;
import java.util.List;
import neqsim.process.logic.ProcessLogic;

/**
 * Interface for handling alarm-triggered actions.
 *
 * <p>
 * This interface allows automatic responses to alarm events, such as:
 * <ul>
 * <li>Control adjustments (valve throttling, flow reduction)</li>
 * <li>Safety logic activation (ESD, HIPPS)</li>
 * <li>Operator notifications</li>
 * <li>Logging and reporting</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
@FunctionalInterface
public interface AlarmActionHandler extends Serializable {

    /**
     * Handles an alarm event and performs the configured action.
     *
     * @param event the alarm event that triggered this handler
     * @return true if action was taken, false otherwise
     */
    boolean handle(AlarmEvent event);

    default int getPriority() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default String getActionDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static AlarmActionHandler activateLogic(String sourceName, AlarmLevel level, AlarmEventType eventType, ProcessLogic logic) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static AlarmActionHandler activateLogicOnHIHI(String sourceName, ProcessLogic logic) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static AlarmActionHandler activateLogicOnLOLO(String sourceName, ProcessLogic logic) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static AlarmActionHandler composite(List<AlarmActionHandler> handlers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
