package neqsim.process.equipment.battery;

import java.util.UUID;
import neqsim.process.equipment.ProcessEquipmentBaseClass;

/**
 * Simple battery storage unit maintaining a state of charge.
 *
 * <p>
 * The unit can be charged or discharged by supplying a power level and a duration. The state of charge is updated
 * accordingly and the energy stream of the unit reflects the power usage (positive duty while charging and negative
 * when discharging).
 * </p>
 *
 * @author esol
 */
public class BatteryStorage extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    // [J]
    private double capacity;

    // [J]
    private double stateOfCharge;

    private double chargeEfficiency = 0.95;

    private double dischargeEfficiency = 0.95;

    // [W]
    private double currentPower = 0.0;

    /**
     * Construct a battery with the given name and capacity.
     *
     * @param name name of the unit
     * @param capacity maximum energy capacity [J]
     */
    public BatteryStorage(String name, double capacity) {
        super(name);
        this.capacity = capacity;
        this.stateOfCharge = 0.0;
    }

    /**
     * Default constructor with zero capacity.
     */
    public BatteryStorage() {
        this("BatteryStorage", 0.0);
    }

    /**
     * Construct a battery with a given name and zero capacity.
     *
     * @param name name of the unit
     */
    public BatteryStorage(String name) {
        this(name, 0.0);
    }

    public void charge(double power, double hours) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double discharge(double power, double hours) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStateOfCharge() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStateOfCharge(double soc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCapacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCapacity(double capacity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStateOfChargeFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
