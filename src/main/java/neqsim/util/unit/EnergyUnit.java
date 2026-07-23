package neqsim.util.unit;

import neqsim.util.exception.InvalidInputException;

/**
 * EnergyUnit class for converting between different energy units.
 *
 * @author esol
 * @version $Id: $Id
 */
public class EnergyUnit extends neqsim.util.unit.BaseUnit {

    private static final long serialVersionUID = 1000L;

    /**
     * Constructor for EnergyUnit.
     *
     * @param value energy value
     * @param unit engineering unit of value
     */
    public EnergyUnit(double value, String unit) {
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
