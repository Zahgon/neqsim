package neqsim.process.safety.settleout;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.unit.PressureUnit;
import neqsim.util.unit.TemperatureUnit;

/**
 * Compressor settle-out (and general gas-volume equalisation) pressure screening.
 *
 * <p>
 * Implements the HAZOP "More Pressure" deviation that follows a compressor trip. When a compressor stops, the gas held
 * on the low-pressure (suction) side and the gas held on the high-pressure (discharge) side equalise through the
 * machine and across non-tight check valves to a single intermediate <b>settle-out pressure</b>. Because the discharge
 * inventory is at a much higher pressure than the suction casing and suction-side piping/coolers were designed for, the
 * settle-out pressure can exceed the suction-system design pressure and challenge its relief protection.
 * </p>
 *
 * <p>
 * The analysis treats each connected gas volume as a compartment of fixed volume at a known pressure and temperature.
 * The molar inventory of every compartment is summed (conserved), a settle-out temperature is taken (mole-weighted
 * average by default, or user supplied), and the common settle-out pressure that fills the combined volume with the
 * total inventory is computed. With an optional {@link SystemInterface} gas the compressibility factor {@code Z} is
 * evaluated at each state and iterated at the settle-out condition; without it an ideal-gas basis is used.
 * </p>
 *
 * <p>
 * This is a screening calculation. It assumes rigid, fully connected gas volumes, no liquid hold-up, and equilibrium at
 * a single settle-out temperature. It does not model the equalisation transient, heat exchange with the surroundings,
 * or check-valve leak paths.
 * </p>
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>API STD 521 — Pressure-relieving and Depressuring Systems (settle-out / blocked-in gas)</li>
 * <li>API STD 617 — Axial and Centrifugal Compressors (settle-out pressure basis)</li>
 * <li>GPSA Engineering Data Book — compressor settle-out pressure</li>
 * <li>IEC 61882 — HAZOP "More Pressure" deviation</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class SettleOutPressureAnalyzer implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger logger = LogManager.getLogger(SettleOutPressureAnalyzer.class);

    /**
     * Universal gas constant in J/(mol·K).
     */
    private static final double R_GAS = 8.314462618;

    private final List<Compartment> compartments = new ArrayList<Compartment>();

    private SystemInterface gas;

    private double settleOutTemperatureK = Double.NaN;

    private double protectedRatingBara = 0.0;

    private boolean ratingProvided = false;

    public SettleOutPressureAnalyzer addVolume(String name, double volume, String volumeUnit, double pressure, String pressureUnit, double temperature, String temperatureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SettleOutPressureAnalyzer setGas(SystemInterface gas) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SettleOutPressureAnalyzer setSettleOutTemperature(double temperature, String temperatureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SettleOutPressureAnalyzer setProtectedPressureRating(double pressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SettleOutPressureResult analyze() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Computes the ideal real-gas pressure that fills a volume with a fixed molar inventory at a temperature.
     *
     * @param moles total moles in mol
     * @param z compressibility factor (dimensionless)
     * @param temperatureK temperature in K
     * @param volumeM3 total volume in m3
     * @return pressure in bara
     */
    private double ideal(double moles, double z, double temperatureK, double volumeM3) {
        return moles * z * R_GAS * temperatureK / volumeM3 / 1.0e5;
    }

    /**
     * Returns the compressibility factor {@code Z} at a state, using the optional NeqSim gas when available and falling
     * back to ideal gas otherwise.
     *
     * @param pressureBara pressure in bara
     * @param temperatureK temperature in K
     * @param warnings warning sink for flash failures
     * @return compressibility factor; 1.0 when no gas is supplied or the flash fails
     */
    private double compressibility(double pressureBara, double temperatureK, List<String> warnings) {
        if (gas == null) {
            return 1.0;
        }
        try {
            SystemInterface state = gas.clone();
            state.setPressure(pressureBara, "bara");
            state.setTemperature(temperatureK);
            new ThermodynamicOperations(state).TPflash();
            state.initProperties();
            double z = state.getZ();
            if (z <= 0.0 || Double.isNaN(z)) {
                return 1.0;
            }
            return z;
        } catch (Exception ex) {
            warnings.add("Z evaluation failed at " + String.format("%.2f", pressureBara) + " bara; ideal gas assumed (" + ex.getMessage() + ").");
            logger.warn("Z evaluation failed during settle-out at {} bara: {}", pressureBara, ex.getMessage());
            return 1.0;
        }
    }

    /**
     * Converts a volume to cubic metres.
     *
     * @param value volume value
     * @param unit volume unit, supported values are "m3" and "litre"
     * @return volume in m3
     * @throws IllegalArgumentException if the unit is unsupported
     */
    private double toCubicMetre(double value, String unit) {
        if (unit == null) {
            throw new IllegalArgumentException("volume unit must not be null");
        }
        String u = unit.trim().toLowerCase();
        if (u.equals("m3") || u.equals("m^3") || u.equals("m3a")) {
            return value;
        }
        if (u.equals("litre") || u.equals("liter") || u.equals("l")) {
            return value / 1000.0;
        }
        throw new IllegalArgumentException("unsupported volume unit: " + unit);
    }

    /**
     * Verdict of a settle-out pressure screening.
     */
    public enum SettleOutVerdict {

        /**
         * No protected-system rating supplied; verdict not determined.
         */
        NO_RATING,
        /**
         * Settle-out pressure stays at or below the protected-system rating.
         */
        WITHIN_RATING,
        /**
         * Settle-out pressure exceeds the protected-system rating.
         */
        EXCEEDS_RATING
    }

    /**
     * Mutable working record for one connected gas volume.
     */
    private static final class Compartment implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String name;

        private final double volumeM3;

        private final double pressureBara;

        private final double temperatureK;

        private double zFactor = 1.0;

        private double moles = 0.0;

        private Compartment(String name, double volumeM3, double pressureBara, double temperatureK) {
            this.name = name;
            this.volumeM3 = volumeM3;
            this.pressureBara = pressureBara;
            this.temperatureK = temperatureK;
        }
    }
}
