/*
 * RateUnit.java
 *
 * Created on 25. januar 2002, 20:22
 */
package neqsim.util.unit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.util.exception.InvalidInputException;

/**
 * RateUnit class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class RateUnit extends neqsim.util.unit.BaseUnit {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(RateUnit.class);

    double molarmass = 0.0;

    double stddens = 0.0;

    double boilp = 0.0;

    /**
     * Constructor for RateUnit.
     *
     * @param value a double
     * @param name a {@link java.lang.String} object
     * @param molarmass a double
     * @param stddens a double
     * @param boilp a double
     */
    public RateUnit(double value, String name, double molarmass, double stddens, double boilp) {
        super(value, name);
        this.molarmass = molarmass;
        this.stddens = stddens;
        this.boilp = boilp;
    }

    public double getConversionFactor(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSIvalue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String tounit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
