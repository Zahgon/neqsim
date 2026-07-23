package neqsim.process.mechanicaldesign.valve;

/**
 * Represents a valve with a quick opening flow characteristic.
 *
 * <p>
 * Quick opening valves provide a large change in flow for a small initial valve opening, with the flow rate approaching
 * maximum at relatively low travel. This provides a high gain at low openings and low gain at high openings.
 * </p>
 *
 * <p>
 * The characteristic follows the equation:
 * </p>
 *
 * <pre>
 * Cv = Cv_max * sqrt(x)
 * </pre>
 *
 * <p>
 * where x is the fractional valve opening (0 to 1).
 * </p>
 *
 * <p>
 * Quick opening valves are typically used for:
 * </p>
 * <ul>
 * <li>On/off control applications</li>
 * <li>Safety and relief systems</li>
 * <li>Applications requiring maximum flow quickly</li>
 * <li>Surge control systems</li>
 * </ul>
 *
 * @author esol
 * @version 1.0
 * @see ValveCharacteristic
 * @see LinearCharacteristic
 */
public class QuickOpeningCharacteristic implements ValveCharacteristic {

    private static final long serialVersionUID = 1000L;

    /**
     * Default constructor.
     */
    public QuickOpeningCharacteristic() {
    }

    @Override
    public double getActualKv(double Kv, double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOpeningFactor(double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
