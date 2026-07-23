package neqsim.process.alarm;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mutable alarm state tracking activation, acknowledgement and pending transitions.
 */
public class AlarmState implements Serializable {

    private static final long serialVersionUID = 1000L;

    private AlarmLevel activeLevel;

    private boolean acknowledged;

    private AlarmLevel pendingLevel;

    private double pendingTimer;

    private double lastValue = Double.NaN;

    private double lastUpdateTime = Double.NaN;

    /**
     * Whether this alarm point is shelved (suppressed).
     */
    private boolean shelved;

    /**
     * Simulation time when shelving expires (Double.NaN if indefinite).
     */
    private double shelveExpiry = Double.NaN;

    /**
     * Reason recorded when alarm was shelved.
     */
    private String shelveReason = "";

    public List<AlarmEvent> evaluate(AlarmConfig config, double value, double dt, double currentTime, String source) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void handlePending(AlarmConfig config, AlarmLevel candidate, double dt, double currentTime, String source, List<AlarmEvent> events) {
        if (pendingLevel != candidate) {
            pendingLevel = candidate;
            pendingTimer = 0.0;
        }
        pendingTimer += Math.max(0.0, dt);
        if (pendingTimer >= config.getDelay()) {
            if (activeLevel != null) {
                events.add(AlarmEvent.cleared(source, activeLevel, currentTime, lastValue));
            }
            activeLevel = candidate;
            acknowledged = false;
            events.add(AlarmEvent.activated(source, candidate, currentTime, lastValue));
            pendingLevel = null;
            pendingTimer = 0.0;
        }
    }

    private AlarmLevel determineCandidate(AlarmConfig config, double value) {
        if (config.getHighHighLimit() != null && value >= config.getHighHighLimit()) {
            return AlarmLevel.HIHI;
        }
        if (config.getHighLimit() != null && value >= config.getHighLimit()) {
            return AlarmLevel.HI;
        }
        if (config.getLowLowLimit() != null && value <= config.getLowLowLimit()) {
            return AlarmLevel.LOLO;
        }
        if (config.getLowLimit() != null && value <= config.getLowLimit()) {
            return AlarmLevel.LO;
        }
        return null;
    }

    private boolean isClearedByValue(AlarmConfig config, double value, AlarmLevel level) {
        double deadband = config.getDeadband();
        switch(level) {
            case HIHI:
                return config.getHighHighLimit() == null || value <= config.getHighHighLimit() - deadband;
            case HI:
                return config.getHighLimit() == null || value <= config.getHighLimit() - deadband;
            case LOLO:
                return config.getLowLowLimit() == null || value >= config.getLowLowLimit() + deadband;
            case LO:
                return config.getLowLimit() == null || value >= config.getLowLimit() + deadband;
            default:
                return true;
        }
    }

    private void clearActiveInternal() {
        activeLevel = null;
        acknowledged = false;
        pendingLevel = null;
        pendingTimer = 0.0;
    }

    private void updateLast(double value, double time) {
        lastValue = value;
        lastUpdateTime = time;
    }

    public void reset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AlarmLevel getActiveLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAcknowledged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastUpdateTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AlarmEvent acknowledge(String source, double currentTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AlarmStatusSnapshot snapshot(String source) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void shelve(String reason) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void shelve(String reason, double expiryTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void unshelve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShelved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getShelveReason() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShelveExpiry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
