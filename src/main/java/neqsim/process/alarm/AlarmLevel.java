package neqsim.process.alarm;

/**
 * Enumerates the discrete alarm levels used when evaluating measurement values.
 */
public enum AlarmLevel {

    /**
     * Low-low alarm limit exceeded.
     */
    LOLO(-2, Direction.LOW),
    /**
     * Low alarm limit exceeded.
     */
    LO(-1, Direction.LOW),
    /**
     * High alarm limit exceeded.
     */
    HI(1, Direction.HIGH),
    /**
     * High-high alarm limit exceeded.
     */
    HIHI(2, Direction.HIGH);

    /**
     * Direction of the alarm (high or low).
     */
    public enum Direction {

        /**
         * Alarm is triggered when the value becomes too low.
         */
        LOW,
        /**
         * Alarm is triggered when the value becomes too high.
         */
        HIGH
    }

    private final int priority;

    private final Direction direction;

    AlarmLevel(int priority, Direction direction) {
        this.priority = priority;
        this.direction = direction;
    }

    public int getPriority() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Direction getDirection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
