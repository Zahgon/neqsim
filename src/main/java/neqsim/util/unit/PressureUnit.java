package neqsim.util.unit;

import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.util.exception.InvalidInputException;

/**
 * PressureUnit class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PressureUnit extends neqsim.util.unit.BaseUnit {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PressureUnit.
     *
     * @param value Pressure value
     * @param unit Engineering unit of value
     */
    public PressureUnit(double value, String unit) {
        super(value, unit);
    }

    public double getConversionFactor(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double toAbsoluteBar(double value, String unit) {
        switch(unit) {
            case "bara":
            case "bar":
                return value;
            case "barg":
                return value + ThermodynamicConstantsInterface.referencePressure;
            case "psi":
            case "psia":
                return value * getConversionFactor("psi");
            case "psig":
                return value * getConversionFactor("psi") + ThermodynamicConstantsInterface.referencePressure;
            case "atm":
                return value * ThermodynamicConstantsInterface.referencePressure;
            default:
                return value * getConversionFactor(unit);
        }
    }

    private double fromAbsoluteBar(double value, String unit) {
        switch(unit) {
            case "bara":
            case "bar":
                return value;
            case "barg":
                return value - ThermodynamicConstantsInterface.referencePressure;
            case "psi":
            case "psia":
                return value / getConversionFactor("psi");
            case "psig":
                return value / getConversionFactor("psi") - ThermodynamicConstantsInterface.referencePressure / getConversionFactor("psi");
            case "atm":
                return value / ThermodynamicConstantsInterface.referencePressure;
            default:
                return value / getConversionFactor(unit);
        }
    }

    @Override
    public double getSIvalue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(double val, String fromunit, String tounit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String tounit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
