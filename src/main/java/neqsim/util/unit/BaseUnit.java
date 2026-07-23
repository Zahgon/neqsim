package neqsim.util.unit;

/**
 * BaseUnit class.
 *
 * @author esol
 * @version $Id: $Id
 */
public abstract class BaseUnit implements Unit, neqsim.thermo.ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Process value in SI units
     */
    protected double SIvalue = 0.0;

    /**
     * Process value in given unit
     */
    protected double invalue = 0.0;

    /**
     * Unit of process value
     */
    protected String inunit = null;

    /**
     * Conversion factor
     */
    protected double factor = 1.0;

    /**
     * Constructor for BaseUnit.
     *
     * @param value a double
     * @param name a {@link java.lang.String} object
     */
    public BaseUnit(double value, String name) {
        this.invalue = value;
        this.inunit = name;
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
    public double getValue(String fromunit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
