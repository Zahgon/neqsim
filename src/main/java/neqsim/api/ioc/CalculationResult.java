package neqsim.api.ioc;

import java.util.Arrays;

/**
 * CalculationResult class.
 *
 * @author jo.lyshoel
 * @version $Id: $Id
 */
public class CalculationResult {

    public Double[][] fluidProperties;

    public String[] calculationError;

    /**
     * Constructor for CalculationResult.
     *
     * @param fluidProperties an array of {@link java.lang.Double} objects
     * @param calculationError an array of {@link java.lang.String} objects
     */
    public CalculationResult(Double[][] fluidProperties, String[] calculationError) {
        this.fluidProperties = fluidProperties;
        this.calculationError = calculationError;
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
