package neqsim.physicalproperties;

import neqsim.util.exception.InvalidInputException;

/**
 * Types of PhysicalProperties, e.g. mass density, dynamic viscosity, thermal conductivity.
 *
 * @author ASMF
 */
public enum PhysicalPropertyType {

    MASS_DENSITY, DYNAMIC_VISCOSITY, THERMAL_CONDUCTIVITY;

    // We know we'll never mutate this, so we can keep a local copy for fast lookup in byName
    /**
     * Constant <code>copyOfValues</code>.
     */
    private static final PhysicalPropertyType[] copyOfValues = values();

    public static PhysicalPropertyType byName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
