package neqsim.fluidmechanics.geometrydefinitions.surrounding;

/**
 * SurroundingEnvironmentBaseClass class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class SurroundingEnvironmentBaseClass implements SurroundingEnvironment {

    private double heatTransferCoefficient = 20.0;

    private double temperature = 298.15;

    /**
     * Constructor for SurroundingEnvironmentBaseClass.
     */
    public SurroundingEnvironmentBaseClass() {
    }

    @Override
    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeatTransferCoefficient(double heatTransferCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
