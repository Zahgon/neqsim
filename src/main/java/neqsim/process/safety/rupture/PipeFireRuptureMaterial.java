package neqsim.process.safety.rupture;

import com.google.gson.GsonBuilder;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Temperature-dependent material properties for blowdown pipe fire-rupture strain-rate studies.
 *
 * <p>
 * The curve stores the material properties used by the legacy strain-rate workbook: heat capacity, thermal
 * conductivity, ultimate tensile strength, strain-rate multiplier, rupture strain limit, steel density, and
 * Sellars-Tegart creep/strain constants. Temperatures are represented in degrees Celsius to align with
 * material-certificate and spreadsheet tables.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class PipeFireRuptureMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String materialName;

    private final double[] temperatureC;

    private final double[] heatCapacityJPerKgK;

    private final double[] thermalConductivityWPerMK;

    private final double[] ultimateTensileStrengthMPa;

    private final double[] strainEffectFactor;

    private final double[] ruptureStrainLimit;

    private final double densityKgPerM3;

    private final double sellarsTegartA;

    private final double sellarsTegartAlpha;

    private final double sellarsTegartN;

    private final double activationTemperatureK;

    private final double correctionStrainRatePerMinute;

    private final double correctionLimitTemperatureC;

    private final String dataSource;

    /**
     * Creates a material curve for pipe fire-rupture strain-rate calculations.
     *
     * @param materialName material name; must not be empty
     * @param temperatureC temperature grid in degrees Celsius; must be strictly increasing
     * @param heatCapacityJPerKgK heat capacity values in J/kg-K; must match the temperature grid
     * @param thermalConductivityWPerMK thermal conductivity values in W/m-K; must match the grid
     * @param ultimateTensileStrengthMPa UTS values in MPa; must match the grid
     * @param strainEffectFactor strain-rate multiplier values; must match the grid
     * @param ruptureStrainLimit limiting accumulated strain values; must match the grid
     * @param densityKgPerM3 material density in kg/m3; must be positive
     * @param sellarsTegartA Sellars-Tegart pre-exponential constant; must be positive
     * @param sellarsTegartAlpha Sellars-Tegart alpha constant in 1/MPa; must be positive
     * @param sellarsTegartN Sellars-Tegart exponent; must be positive
     * @param activationTemperatureK activation term Q/R in K; must be positive
     * @param correctionStrainRatePerMinute strain rate used to correct extrapolated temperatures; must be positive
     * @param correctionLimitTemperatureC temperature above which the correction factor is set to one
     * @param dataSource description of data source or assumption basis
     * @throws IllegalArgumentException if the material curve is invalid
     */
    public PipeFireRuptureMaterial(String materialName, double[] temperatureC, double[] heatCapacityJPerKgK, double[] thermalConductivityWPerMK, double[] ultimateTensileStrengthMPa, double[] strainEffectFactor, double[] ruptureStrainLimit, double densityKgPerM3, double sellarsTegartA, double sellarsTegartAlpha, double sellarsTegartN, double activationTemperatureK, double correctionStrainRatePerMinute, double correctionLimitTemperatureC, String dataSource) {
        validateName(materialName);
        validateCurves(temperatureC, heatCapacityJPerKgK, thermalConductivityWPerMK, ultimateTensileStrengthMPa, strainEffectFactor, ruptureStrainLimit);
        validatePositive(densityKgPerM3, "densityKgPerM3");
        validatePositive(sellarsTegartA, "sellarsTegartA");
        validatePositive(sellarsTegartAlpha, "sellarsTegartAlpha");
        validatePositive(sellarsTegartN, "sellarsTegartN");
        validatePositive(activationTemperatureK, "activationTemperatureK");
        validatePositive(correctionStrainRatePerMinute, "correctionStrainRatePerMinute");
        this.materialName = materialName.trim();
        this.temperatureC = Arrays.copyOf(temperatureC, temperatureC.length);
        this.heatCapacityJPerKgK = Arrays.copyOf(heatCapacityJPerKgK, heatCapacityJPerKgK.length);
        this.thermalConductivityWPerMK = Arrays.copyOf(thermalConductivityWPerMK, thermalConductivityWPerMK.length);
        this.ultimateTensileStrengthMPa = Arrays.copyOf(ultimateTensileStrengthMPa, ultimateTensileStrengthMPa.length);
        this.strainEffectFactor = Arrays.copyOf(strainEffectFactor, strainEffectFactor.length);
        this.ruptureStrainLimit = Arrays.copyOf(ruptureStrainLimit, ruptureStrainLimit.length);
        this.densityKgPerM3 = densityKgPerM3;
        this.sellarsTegartA = sellarsTegartA;
        this.sellarsTegartAlpha = sellarsTegartAlpha;
        this.sellarsTegartN = sellarsTegartN;
        this.activationTemperatureK = activationTemperatureK;
        this.correctionStrainRatePerMinute = correctionStrainRatePerMinute;
        this.correctionLimitTemperatureC = correctionLimitTemperatureC;
        this.dataSource = dataSource == null ? "" : dataSource.trim();
    }

    public static PipeFireRuptureMaterial spreadsheetDuplex22Cr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static PipeFireRuptureMaterial spreadsheetSs316() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static PipeFireRuptureMaterial spreadsheetCarbonSteel235() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static PipeFireRuptureMaterial spreadsheetCarbonSteel360Api5lX52() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static PipeFireRuptureMaterial spreadsheetSuperduplex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static PipeFireRuptureMaterial spreadsheet6Mo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static PipeFireRuptureMaterial fromSpreadsheetMaterialName(String materialName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMaterialName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDataSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double heatCapacityAt(double metalTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double thermalConductivityAt(double metalTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double ultimateTensileStrengthAt(double metalTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double strainEffectAt(double metalTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double ruptureStrainLimitAt(double metalTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double temperatureCorrectionFactor(double metalTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double strainRatePerMinute(double vonMisesStressMPa, double metalTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the default temperature grid used by workbook material tables.
     *
     * @return temperature grid in degrees Celsius
     */
    private static double[] defaultTemperatureGrid() {
        return new double[] { 0.0, 100.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 750.0, 800.0, 900.0, 1000.0, 1100.0, 1150.0, 1350.0 };
    }

    /**
     * Performs linear interpolation with endpoint clamping.
     *
     * @param value requested x value
     * @param xValues increasing x grid
     * @param yValues y values corresponding to the x grid
     * @return interpolated y value
     */
    private static double interpolate(double value, double[] xValues, double[] yValues) {
        if (value <= xValues[0]) {
            return yValues[0];
        }
        for (int index = 1; index < xValues.length; index++) {
            if (value <= xValues[index]) {
                double fraction = (value - xValues[index - 1]) / (xValues[index] - xValues[index - 1]);
                return yValues[index - 1] + fraction * (yValues[index] - yValues[index - 1]);
            }
        }
        return yValues[yValues.length - 1];
    }

    /**
     * Converts a primitive array to a list.
     *
     * @param values values to convert
     * @return list of boxed double values
     */
    private static List<Double> copyToList(double[] values) {
        List<Double> list = new ArrayList<Double>();
        for (double value : values) {
            list.add(Double.valueOf(value));
        }
        return list;
    }

    /**
     * Validates a material name.
     *
     * @param materialName material name
     * @throws IllegalArgumentException if the name is empty
     */
    private static void validateName(String materialName) {
        if (materialName == null || materialName.trim().isEmpty()) {
            throw new IllegalArgumentException("materialName must not be empty");
        }
    }

    /**
     * Validates that a value is positive and finite.
     *
     * @param value value to validate
     * @param name parameter name for messages
     * @throws IllegalArgumentException if the value is invalid
     */
    private static void validatePositive(double value, String name) {
        if (value <= 0.0 || Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be positive and finite");
        }
    }

    /**
     * Validates curve arrays.
     *
     * @param temperatureC temperature grid
     * @param heatCapacityJPerKgK heat capacity values
     * @param thermalConductivityWPerMK thermal conductivity values
     * @param ultimateTensileStrengthMPa ultimate tensile strength values
     * @param strainEffectFactor strain-effect values
     * @param ruptureStrainLimit rupture strain limit values
     * @throws IllegalArgumentException if any array is invalid
     */
    private static void validateCurves(double[] temperatureC, double[] heatCapacityJPerKgK, double[] thermalConductivityWPerMK, double[] ultimateTensileStrengthMPa, double[] strainEffectFactor, double[] ruptureStrainLimit) {
        int expectedLength = validateGrid(temperatureC);
        validateCurveLength(heatCapacityJPerKgK, expectedLength, "heatCapacityJPerKgK");
        validateCurveLength(thermalConductivityWPerMK, expectedLength, "thermalConductivityWPerMK");
        validateCurveLength(ultimateTensileStrengthMPa, expectedLength, "ultimateTensileStrengthMPa");
        validateCurveLength(strainEffectFactor, expectedLength, "strainEffectFactor");
        validateCurveLength(ruptureStrainLimit, expectedLength, "ruptureStrainLimit");
    }

    /**
     * Validates the temperature grid.
     *
     * @param temperatureC temperature grid
     * @return validated grid length
     * @throws IllegalArgumentException if the grid is invalid
     */
    private static int validateGrid(double[] temperatureC) {
        if (temperatureC == null || temperatureC.length < 2) {
            throw new IllegalArgumentException("temperatureC must contain at least two values");
        }
        double previous = temperatureC[0];
        if (Double.isNaN(previous) || Double.isInfinite(previous)) {
            throw new IllegalArgumentException("temperatureC values must be finite");
        }
        for (int index = 1; index < temperatureC.length; index++) {
            double current = temperatureC[index];
            if (Double.isNaN(current) || Double.isInfinite(current) || current <= previous) {
                throw new IllegalArgumentException("temperatureC must be strictly increasing and finite");
            }
            previous = current;
        }
        return temperatureC.length;
    }

    /**
     * Validates one curve array length and values.
     *
     * @param values curve values
     * @param expectedLength expected array length
     * @param name parameter name for messages
     * @throws IllegalArgumentException if the curve is invalid
     */
    private static void validateCurveLength(double[] values, int expectedLength, String name) {
        if (values == null || values.length != expectedLength) {
            throw new IllegalArgumentException(name + " must match the temperature grid length");
        }
        for (double value : values) {
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new IllegalArgumentException(name + " values must be finite");
            }
        }
    }
}
