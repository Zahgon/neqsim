package neqsim.util.unit;

import neqsim.util.exception.InvalidInputException;

/**
 * PowerUnit class for converting between different power units.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PowerUnit extends neqsim.util.unit.BaseUnit {

    private static final long serialVersionUID = 1000L;

    /**
     * Constructor for PowerUnit.
     *
     * @param value power value
     * @param unit engineering unit of value
     */
    public PowerUnit(double value, String unit) {
        super(value, unit);
    }

    public double getConversionFactor(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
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
