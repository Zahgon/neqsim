package neqsim.process.mechanicaldesign.valve;

/**
 * Represents a valve with a modified parabolic (or parabolic) flow characteristic.
 *
 * <p>
 * Modified parabolic valves provide a characteristic that falls between linear and equal percentage. At low openings,
 * it behaves more like equal percentage, and at high openings, it approaches linear behavior.
 * </p>
 *
 * <p>
 * The characteristic follows the equation:
 * </p>
 *
 * <pre>
 * Cv = Cv_max * x ^ n
 * </pre>
 *
 * <p>
 * where:
 * </p>
 * <ul>
 * <li>x = fractional valve opening (0 to 1)</li>
 * <li>n = exponent (default 2.0 for parabolic, can be adjusted)</li>
 * </ul>
 *
 * <p>
 * Modified parabolic valves are used when:
 * </p>
 * <ul>
 * <li>A compromise between linear and equal percentage is needed</li>
 * <li>The process has moderate pressure drop variations</li>
 * <li>Butterfly valves (which have inherent parabolic characteristics)</li>
 * </ul>
 *
 * @author esol
 * @version 1.0
 * @see ValveCharacteristic
 * @see LinearCharacteristic
 */
public class ModifiedParabolicCharacteristic implements ValveCharacteristic {

    private static final long serialVersionUID = 1000L;

    /**
     * The exponent for the parabolic curve. Default is 2.0 for standard parabolic. Values between 1.5 and 2.5 are common
     * for modified parabolic characteristics.
     */
    private double exponent = 2.0;

    /**
     * Default constructor with standard parabolic exponent of 2.0.
     */
    public ModifiedParabolicCharacteristic() {
        this.exponent = 2.0;
    }

    /**
     * Constructor with custom exponent.
     *
     * @param exponent the exponent for the parabolic curve (typically 1.5 to 2.5)
     */
    public ModifiedParabolicCharacteristic(double exponent) {
        if (exponent <= 0.0) {
            throw new IllegalArgumentException("Exponent must be positive");
        }
        this.exponent = exponent;
    }

    @Override
    public double getActualKv(double Kv, double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOpeningFactor(double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExponent(double exponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
