package neqsim.process.equipment.compressor;

/**
 * Enum representing different types of compressor drivers.
 *
 * <p>
 * Each driver type has different characteristics for power delivery, efficiency, and response time.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public enum DriverType {

    /**
     * Electric motor driver. Fast response, constant torque, high efficiency at rated speed.
     */
    ELECTRIC_MOTOR("Electric Motor", 0.95, 1.0, true),
    /**
     * Variable frequency drive electric motor. Allows continuous speed variation with high efficiency.
     */
    VFD_MOTOR("VFD Electric Motor", 0.93, 5.0, true),
    /**
     * Gas turbine driver. Variable speed, power dependent on ambient conditions.
     */
    GAS_TURBINE("Gas Turbine", 0.35, 30.0, false),
    /**
     * Steam turbine driver. Variable speed, power from steam supply.
     */
    STEAM_TURBINE("Steam Turbine", 0.40, 20.0, false),
    /**
     * Reciprocating engine driver. High efficiency, limited speed range.
     */
    RECIPROCATING_ENGINE("Reciprocating Engine", 0.42, 15.0, false),
    /**
     * Direct drive from process expander. No external power required.
     */
    EXPANDER_DRIVE("Expander Drive", 0.85, 5.0, false);

    private final String displayName;

    private final double typicalEfficiency;

    private final double typicalResponseTime;

    private final boolean isElectric;

    /**
     * Constructor for DriverType.
     *
     * @param displayName human-readable name
     * @param typicalEfficiency typical driver efficiency (0-1)
     * @param typicalResponseTime typical response time in seconds
     * @param isElectric true if electrically driven
     */
    DriverType(String displayName, double typicalEfficiency, double typicalResponseTime, boolean isElectric) {
        this.displayName = displayName;
        this.typicalEfficiency = typicalEfficiency;
        this.typicalResponseTime = typicalResponseTime;
        this.isElectric = isElectric;
    }

    public String getDisplayName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTypicalEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTypicalResponseTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isElectric() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean supportsVariableSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DriverType fromName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
