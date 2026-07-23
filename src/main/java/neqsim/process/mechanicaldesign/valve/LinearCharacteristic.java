package neqsim.process.mechanicaldesign.valve;

/**
 * Represents a valve with a linear flow characteristic. For linear characteristics, the flow is directly proportional
 * to the opening.
 *
 * @author esol
 */
public class LinearCharacteristic implements ValveCharacteristic {

    private static final long serialVersionUID = 1L;

    @Override
    public double getActualKv(double Kv, double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOpeningFactor(double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
