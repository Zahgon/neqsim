package neqsim.pvtsimulation.reservoirproperties;

/**
 * CompositionEstimation class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class CompositionEstimation {

    double reservoirTemperature;

    double reservoirPressure;

    /**
     * Constructor for CompositionEstimation.
     *
     * @param reservoirTemperature a double
     * @param reservoirPressure a double
     */
    public CompositionEstimation(double reservoirTemperature, double reservoirPressure) {
        this.reservoirTemperature = reservoirTemperature;
        this.reservoirPressure = reservoirPressure;
    }

    public double estimateH2Sconcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double estimateH2Sconcentration(double CO2concentration) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
