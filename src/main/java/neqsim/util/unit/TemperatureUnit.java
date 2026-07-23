package neqsim.util.unit;

/**
 * TemperatureUnit class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class TemperatureUnit extends neqsim.util.unit.BaseUnit {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for TemperatureUnit.
     *
     * @param value a double
     * @param name a {@link java.lang.String} object
     */
    public TemperatureUnit(double value, String name) {
        super(value, name);
        // store the temperature in Kelvin for reuse
        this.SIvalue = getValue(value, name, "K");
    }

    public double getConversionFactor(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(double value, String fromUnit, String toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String toUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
