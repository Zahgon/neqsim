package neqsim.process.alarm;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents an alarm life-cycle event such as activation, acknowledgement or clearance.
 */
public final class AlarmEvent implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String source;

    private final AlarmLevel level;

    private final AlarmEventType type;

    private final double timestamp;

    private final double value;

    private AlarmEvent(String source, AlarmLevel level, AlarmEventType type, double timestamp, double value) {
        this.source = Objects.requireNonNull(source, "source");
        this.level = Objects.requireNonNull(level, "level");
        this.type = Objects.requireNonNull(type, "type");
        this.timestamp = timestamp;
        this.value = value;
    }

    public static AlarmEvent activated(String source, AlarmLevel level, double timestamp, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static AlarmEvent cleared(String source, AlarmLevel level, double timestamp, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static AlarmEvent acknowledged(String source, AlarmLevel level, double timestamp, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AlarmLevel getLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AlarmEventType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTimestamp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
