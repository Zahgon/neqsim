package neqsim.process.safety.overpressure;

import java.io.Serializable;

/**
 * Evaluates whether a peak (relieving) pressure is acceptable against the ASME VIII Div 1 / TR3001 section 2 maximum
 * allowable accumulated-pressure limits.
 *
 * <p>
 * The maximum allowable accumulated pressure is the protected item MAWP multiplied by an accumulation factor that
 * depends on the relief contingency:
 * </p>
 *
 * <table>
 * <caption>Accumulation factors for pressure relief device sizing</caption>
 * <tr>
 * <th>Contingency</th>
 * <th>Accumulation factor</th>
 * </tr>
 * <tr>
 * <td>Single relief device, non-fire</td>
 * <td>1.10 (110% MAWP)</td>
 * </tr>
 * <tr>
 * <td>Multiple relief devices, non-fire</td>
 * <td>1.16 (116% MAWP)</td>
 * </tr>
 * <tr>
 * <td>Fire case (any number of devices)</td>
 * <td>1.21 (121% MAWP)</td>
 * </tr>
 * </table>
 *
 * @author ESOL
 * @version 1.0
 */
public final class OverpressureAcceptanceChecker implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Accumulation factor for a single non-fire relief device.
     */
    public static final double SINGLE_NON_FIRE_FACTOR = 1.10;

    /**
     * Accumulation factor for multiple non-fire relief devices.
     */
    public static final double MULTIPLE_NON_FIRE_FACTOR = 1.16;

    /**
     * Accumulation factor for the fire contingency.
     */
    public static final double FIRE_FACTOR = 1.21;

    public double accumulationFactor(ReliefCause cause, boolean multipleDevices) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AcceptanceResult check(double peakPressureBara, ProtectedItem item, ReliefCause cause, boolean multipleDevices) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
