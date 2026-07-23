package neqsim.process.safety.dispersion;

import java.io.Serializable;
import java.util.Locale;

/**
 * Result from a gas dispersion screening calculation.
 *
 * <p>
 * The result is deliberately compact so it can be used from process simulations, dynamic release studies, notebooks,
 * MCP tools and QRA workflows without depending on a CFD model. Distances are centerline screening distances from the
 * release point and should be validated with detailed dispersion software for layout or regulatory decisions.
 *
 * @author ESOL
 * @version 1.0
 */
public class GasDispersionResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String scenarioName;

    private final String selectedModel;

    private final double massReleaseRateKgPerS;

    private final double flammableMassReleaseRateKgPerS;

    private final double sourceDensityKgPerM3;

    private final double airDensityKgPerM3;

    private final double fuelMoleFraction;

    private final double fuelMassFraction;

    private final double lowerFlammableLimitVolumeFraction;

    private final double flammableEndpointFractionOfLfl;

    private final double distanceToFlammableEndpointM;

    private final double distanceToHalfLflM;

    private final double distanceToLflM;

    private final double flammableCloudVolumeM3;

    private final String toxicComponentName;

    private final double toxicThresholdPpm;

    private final double toxicDistanceM;

    private final double windSpeedMPerS;

    private final char stabilityClass;

    private final String screeningBasis;

    /**
     * Creates a gas dispersion result.
     *
     * @param scenarioName scenario identifier
     * @param selectedModel selected dispersion model name
     * @param massReleaseRateKgPerS total released gas mass rate in kg/s
     * @param flammableMassReleaseRateKgPerS released flammable mass rate in kg/s
     * @param sourceDensityKgPerM3 expanded source gas density in kg/m3
     * @param airDensityKgPerM3 ambient air density in kg/m3
     * @param fuelMoleFraction fuel mole fraction in the released gas
     * @param fuelMassFraction fuel mass fraction in the released gas
     * @param lowerFlammableLimitVolumeFraction lower flammable limit as volume fraction in air
     * @param flammableEndpointFractionOfLfl endpoint concentration fraction of LFL
     * @param distanceToFlammableEndpointM distance to configured endpoint in m
     * @param distanceToHalfLflM distance to 50 percent LFL in m
     * @param distanceToLflM distance to 100 percent LFL in m
     * @param flammableCloudVolumeM3 estimated flammable cloud volume in m3
     * @param toxicComponentName toxic component name, or empty string when not evaluated
     * @param toxicThresholdPpm toxic endpoint threshold in ppm
     * @param toxicDistanceM distance to the toxic endpoint in m
     * @param windSpeedMPerS wind speed used in m/s
     * @param stabilityClass Pasquill stability class A to F
     * @param screeningBasis text describing the screening method basis
     */
    public GasDispersionResult(String scenarioName, String selectedModel, double massReleaseRateKgPerS, double flammableMassReleaseRateKgPerS, double sourceDensityKgPerM3, double airDensityKgPerM3, double fuelMoleFraction, double fuelMassFraction, double lowerFlammableLimitVolumeFraction, double flammableEndpointFractionOfLfl, double distanceToFlammableEndpointM, double distanceToHalfLflM, double distanceToLflM, double flammableCloudVolumeM3, String toxicComponentName, double toxicThresholdPpm, double toxicDistanceM, double windSpeedMPerS, char stabilityClass, String screeningBasis) {
        this.scenarioName = scenarioName;
        this.selectedModel = selectedModel;
        this.massReleaseRateKgPerS = massReleaseRateKgPerS;
        this.flammableMassReleaseRateKgPerS = flammableMassReleaseRateKgPerS;
        this.sourceDensityKgPerM3 = sourceDensityKgPerM3;
        this.airDensityKgPerM3 = airDensityKgPerM3;
        this.fuelMoleFraction = fuelMoleFraction;
        this.fuelMassFraction = fuelMassFraction;
        this.lowerFlammableLimitVolumeFraction = lowerFlammableLimitVolumeFraction;
        this.flammableEndpointFractionOfLfl = flammableEndpointFractionOfLfl;
        this.distanceToFlammableEndpointM = distanceToFlammableEndpointM;
        this.distanceToHalfLflM = distanceToHalfLflM;
        this.distanceToLflM = distanceToLflM;
        this.flammableCloudVolumeM3 = flammableCloudVolumeM3;
        this.toxicComponentName = toxicComponentName == null ? "" : toxicComponentName;
        this.toxicThresholdPpm = toxicThresholdPpm;
        this.toxicDistanceM = toxicDistanceM;
        this.windSpeedMPerS = windSpeedMPerS;
        this.stabilityClass = stabilityClass;
        this.screeningBasis = screeningBasis == null ? "" : screeningBasis;
    }

    /**
     * Creates a gas dispersion result using 50 percent LFL as the configured endpoint.
     *
     * @param scenarioName scenario identifier
     * @param selectedModel selected dispersion model name
     * @param massReleaseRateKgPerS total released gas mass rate in kg/s
     * @param flammableMassReleaseRateKgPerS released flammable mass rate in kg/s
     * @param sourceDensityKgPerM3 expanded source gas density in kg/m3
     * @param airDensityKgPerM3 ambient air density in kg/m3
     * @param fuelMoleFraction fuel mole fraction in the released gas
     * @param fuelMassFraction fuel mass fraction in the released gas
     * @param lowerFlammableLimitVolumeFraction lower flammable limit as volume fraction in air
     * @param distanceToHalfLflM distance to 50 percent LFL in m
     * @param distanceToLflM distance to 100 percent LFL in m
     * @param flammableCloudVolumeM3 estimated flammable cloud volume in m3
     * @param toxicComponentName toxic component name, or empty string when not evaluated
     * @param toxicThresholdPpm toxic endpoint threshold in ppm
     * @param toxicDistanceM distance to the toxic endpoint in m
     * @param windSpeedMPerS wind speed used in m/s
     * @param stabilityClass Pasquill stability class A to F
     * @param screeningBasis text describing the screening method basis
     */
    public GasDispersionResult(String scenarioName, String selectedModel, double massReleaseRateKgPerS, double flammableMassReleaseRateKgPerS, double sourceDensityKgPerM3, double airDensityKgPerM3, double fuelMoleFraction, double fuelMassFraction, double lowerFlammableLimitVolumeFraction, double distanceToHalfLflM, double distanceToLflM, double flammableCloudVolumeM3, String toxicComponentName, double toxicThresholdPpm, double toxicDistanceM, double windSpeedMPerS, char stabilityClass, String screeningBasis) {
        this(scenarioName, selectedModel, massReleaseRateKgPerS, flammableMassReleaseRateKgPerS, sourceDensityKgPerM3, airDensityKgPerM3, fuelMoleFraction, fuelMassFraction, lowerFlammableLimitVolumeFraction, 0.5, distanceToHalfLflM, distanceToHalfLflM, distanceToLflM, flammableCloudVolumeM3, toxicComponentName, toxicThresholdPpm, toxicDistanceM, windSpeedMPerS, stabilityClass, screeningBasis);
    }

    public String getScenarioName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSelectedModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassReleaseRateKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlammableMassReleaseRateKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSourceDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAirDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelMoleFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelMassFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLowerFlammableLimitVolumeFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlammableEndpointFractionOfLfl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDistanceToFlammableEndpointM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDistanceToHalfLflM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDistanceToLflM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlammableCloudVolumeM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getToxicComponentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getToxicThresholdPpm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getToxicDistanceM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWindSpeedMPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public char getStabilityClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getScreeningBasis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasFlammableCloud() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasToxicEndpoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Append a JSON string field.
     *
     * @param json builder to append to
     * @param name field name
     * @param value field value
     * @param comma true to append a trailing comma
     */
    private static void appendString(StringBuilder json, String name, String value, boolean comma) {
        json.append("  \"").append(escapeJson(name)).append("\": \"").append(escapeJson(value)).append("\"");
        if (comma) {
            json.append(',');
        }
        json.append('\n');
    }

    /**
     * Append a JSON numeric field.
     *
     * @param json builder to append to
     * @param name field name
     * @param value numeric value
     * @param comma true to append a trailing comma
     */
    private static void appendNumber(StringBuilder json, String name, double value, boolean comma) {
        json.append("  \"").append(escapeJson(name)).append("\": ").append(jsonNumber(value));
        if (comma) {
            json.append(',');
        }
        json.append('\n');
    }

    /**
     * Format a JSON number while preserving JSON validity for NaN and infinity.
     *
     * @param value numeric value
     * @return formatted JSON number or null literal
     */
    private static String jsonNumber(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "null";
        }
        return String.format(Locale.ROOT, "%.10g", value);
    }

    /**
     * Escape a string for JSON output.
     *
     * @param value raw string value
     * @return escaped string value
     */
    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
