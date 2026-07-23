package neqsim.process.safety.hazid;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Design limits used by {@link HazopConsequenceAutoPopulator#quantify} to turn a computed consequence value into a
 * deterministic PASS / EXCEEDS verdict.
 *
 * <p>
 * Two screening limits are carried, each with a sensible default and an optional per-unit override keyed by unit name:
 * </p>
 *
 * <ul>
 * <li><b>Maximum discharge temperature</b> — the highest gas temperature a compressor or expander discharge may reach
 * before seal, lube-oil or downstream material limits are challenged. Default 150 &deg;C (a common API 617 screening
 * value).</li>
 * <li><b>Minimum design metal temperature (MDMT)</b> — the lowest metal temperature the material remains tough at,
 * below which Joule-Thomson auto-refrigeration across a valve risks brittle fracture. Default -46 &deg;C (a common
 * low-temperature carbon-steel value per ASME UCS-66).</li>
 * </ul>
 *
 * <p>
 * The defaults are conservative screening values only; a competent engineer should supply the actual equipment data
 * sheet and material MDMT before relying on a verdict.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class HazopQuantificationLimits implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Default maximum discharge temperature in degrees Celsius (API 617 screening value).
     */
    public static final double DEFAULT_MAX_DISCHARGE_TEMPERATURE_C = 150.0;

    /**
     * Default minimum design metal temperature in degrees Celsius (ASME UCS-66 low-temperature carbon steel).
     */
    public static final double DEFAULT_MIN_DESIGN_METAL_TEMPERATURE_C = -46.0;

    private double maxDischargeTemperatureC = DEFAULT_MAX_DISCHARGE_TEMPERATURE_C;

    private double minDesignMetalTemperatureC = DEFAULT_MIN_DESIGN_METAL_TEMPERATURE_C;

    private final Map<String, Double> maxDischargeTemperatureByUnit = new HashMap<String, Double>();

    private final Map<String, Double> minDesignMetalTemperatureByUnit = new HashMap<String, Double>();

    /**
     * Construct a limits holder with the conservative default screening limits.
     */
    public HazopQuantificationLimits() {
    }

    public HazopQuantificationLimits setMaxDischargeTemperatureC(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HazopQuantificationLimits setMinDesignMetalTemperatureC(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HazopQuantificationLimits setMaxDischargeTemperatureC(String unitName, double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HazopQuantificationLimits setMinDesignMetalTemperatureC(String unitName, double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double maxDischargeTemperatureC(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double minDesignMetalTemperatureC(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String basisForMaxDischargeTemperature(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String basisForMinDesignMetalTemperature(String unitName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
