package neqsim.process.safety;

/**
 * Enumeration of initiating events for safety scenarios.
 *
 * <p>
 * Initiating events are the root causes that trigger a safety scenario. They can be categorized as:
 * <ul>
 * <li>Process upsets (blocked outlets, utility loss)</li>
 * <li>Equipment failures (PSV lift, rupture)</li>
 * <li>External events (fire exposure)</li>
 * <li>Human errors (incorrect operation)</li>
 * </ul>
 *
 * <p>
 * This enum is used with {@link ProcessSafetyScenario} to define the type of initiating event and enable automatic
 * configuration of appropriate boundary conditions and response logic.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 * @see ProcessSafetyScenario
 */
public enum InitiatingEvent {

    /**
     * Emergency Shutdown activation - controlled depressurization via blowdown.
     */
    ESD("Emergency Shutdown", "Controlled depressurization via ESD valve"),
    /**
     * Pressure Safety Valve lift - uncontrolled relief through PSV.
     */
    PSV_LIFT("PSV Lift", "Pressure safety valve has opened"),
    /**
     * Vessel or pipe rupture - catastrophic failure.
     */
    RUPTURE("Rupture", "Catastrophic vessel or pipe rupture"),
    /**
     * Small leak - hole diameter less than 10mm.
     */
    LEAK_SMALL("Small Leak", "Leak with hole diameter < 10mm"),
    /**
     * Medium leak - hole diameter between 10-50mm.
     */
    LEAK_MEDIUM("Medium Leak", "Leak with hole diameter 10-50mm"),
    /**
     * Large leak - hole diameter greater than 50mm.
     */
    LEAK_LARGE("Large Leak", "Leak with hole diameter > 50mm"),
    /**
     * Full bore rupture - complete pipe or nozzle failure.
     */
    FULL_BORE_RUPTURE("Full Bore Rupture", "Complete failure of pipe or nozzle"),
    /**
     * Blocked outlet - loss of discharge path.
     */
    BLOCKED_OUTLET("Blocked Outlet", "Discharge path blocked causing pressure buildup"),
    /**
     * Loss of utility - cooling water, instrument air, power, etc.
     */
    UTILITY_LOSS("Utility Loss", "Loss of cooling water, instrument air, or power"),
    /**
     * Fire exposure - external fire impingement.
     */
    FIRE_EXPOSURE("Fire Exposure", "External fire impingement on equipment"),
    /**
     * Runaway reaction - exothermic reaction out of control.
     */
    RUNAWAY_REACTION("Runaway Reaction", "Exothermic reaction exceeding heat removal capacity"),
    /**
     * Thermal expansion - blocked-in liquid heating.
     */
    THERMAL_EXPANSION("Thermal Expansion", "Liquid trapped and heated causing overpressure"),
    /**
     * Tube rupture - heat exchanger tube failure.
     */
    TUBE_RUPTURE("Tube Rupture", "Heat exchanger tube failure"),
    /**
     * Control valve failure - stuck open or closed.
     */
    CONTROL_VALVE_FAILURE("Control Valve Failure", "Control valve fails in wrong position"),
    /**
     * Compressor surge - compressor operating in surge region.
     */
    COMPRESSOR_SURGE("Compressor Surge", "Compressor operating in unstable surge region"),
    /**
     * Loss of containment - generic leak or spill.
     */
    LOSS_OF_CONTAINMENT("Loss of Containment", "Generic release of hazardous material"),
    /**
     * Manual intervention - operator-initiated action.
     */
    MANUAL_INTERVENTION("Manual Intervention", "Operator-initiated emergency action");

    private final String displayName;

    private final String description;

    /**
     * Creates an initiating event with name and description.
     *
     * @param displayName human-readable name
     * @param description detailed description of the event
     */
    InitiatingEvent(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isReleaseEvent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean requiresFireAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean triggersDepressurization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getTypicalHoleDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
