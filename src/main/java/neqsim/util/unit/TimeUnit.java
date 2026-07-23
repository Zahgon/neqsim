/*
 * TimeUnit.java
 *
 * Created on 25. januar 2002, 20:23
 */
package neqsim.util.unit;

import neqsim.util.exception.InvalidInputException;

/**
 * TimeUnit class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class TimeUnit extends neqsim.util.unit.BaseUnit {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for TimeUnit.
     *
     * @param value Numeric value
     * @param name Name of unit
     */
    public TimeUnit(double value, String name) {
        super(value, name);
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
