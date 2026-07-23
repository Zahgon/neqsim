package neqsim.thermo.util.readwrite;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseEosInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Read and write NeqSim fluids in a JSON format that provides full EOS-level fidelity equivalent to Eclipse E300 fluid
 * files.
 *
 * <p>
 * The JSON format supports all parameters needed to exactly reproduce a PVT-tuned fluid: component critical properties,
 * acentric factors, molecular weights, volume shifts, parachors, binary interaction coefficients, viscosity model
 * coefficients (LBC/Pedersen), and pseudo-component (TBP fraction) definitions.
 * </p>
 *
 * <p>
 * Example JSON:
 * </p>
 *
 * <pre>
 * {
 *   "format": "neqsim-fluid",
 *   "version": "1.0",
 *   "eos": "SRK",
 *   "reservoirTemperature": { "value": 90.0, "unit": "C" },
 *   "components": [
 *     {
 *       "name": "methane",
 *       "moleFraction": 0.85,
 *       "criticalTemperature": 190.6,
 *       "criticalPressure": 46.0,
 *       "acentricFactor": 0.008,
 *       "molarMass": 16.043,
 *       "normalBoilingPoint": 111.6,
 *       "criticalVolume": 0.0986,
 *       "volumeShift": -0.194,
 *       "parachor": 77.3,
 *       "isPseudo": false
 *     }
 *   ],
 *   "binaryInteractionCoefficients": [
 *     { "i": "methane", "j": "ethane", "kij": 0.0 }
 *   ]
 * }
 * </pre>
 *
 * @author copilot
 * @version 1.0
 */
public class JsonFluidReadWrite {

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(JsonFluidReadWrite.class);

    /**
     * Format identifier expected in the JSON.
     */
    private static final String FORMAT_ID = "neqsim-fluid";

    /**
     * Current format version.
     */
    private static final String FORMAT_VERSION = "1.0";

    /**
     * Private constructor to prevent instantiation — all methods are static.
     */
    private JsonFluidReadWrite() {
    }

    public static SystemInterface read(String inputFile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface read(String inputFile, boolean addWater) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface read(String inputFile, boolean addWater, double waterKij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface readString(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface readString(String json, boolean addWater) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface readString(String json, boolean addWater, double waterKij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void write(SystemInterface fluid, String outputFile) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void write(SystemInterface fluid, String outputFile, double reservoirTempC) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void write(SystemInterface fluid, Path outputPath) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void write(SystemInterface fluid, Path outputPath, double reservoirTempC) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toJsonString(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toJsonString(SystemInterface fluid, double reservoirTempC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void convertE300ToJson(String inputE300File, String outputJsonFile) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void convertE300ToJson(String inputE300File, String outputJsonFile, double reservoirTempC) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void convertJsonToE300(String inputJsonFile, String outputE300File) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void convertJsonToE300(String inputJsonFile, String outputE300File, double reservoirTempC) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Internal helper methods =====
    /**
     * Create a SystemInterface for the given EOS type.
     *
     * @param eosType the EOS type string (SRK, PR, etc.)
     * @param prcorr whether to use the 1978 PR correction
     * @return a new SystemInterface instance
     */
    private static SystemInterface createFluidByEOS(String eosType, boolean prcorr) {
        double refT = 288.15;
        double refP = ThermodynamicConstantsInterface.referencePressure;
        if ("PR".equals(eosType)) {
            if (prcorr) {
                return new neqsim.thermo.system.SystemPrEos1978(refT, refP);
            } else {
                return new neqsim.thermo.system.SystemPrEos(refT, refP);
            }
        } else {
            // Default to SRK
            return new neqsim.thermo.system.SystemSrkEos(refT, refP);
        }
    }

    /**
     * Parse a single component from its JSON object representation.
     *
     * @param comp the JSON object for the component
     * @return a ComponentData record with all parsed values
     * @throws IllegalArgumentException if required fields are missing
     */
    private static ComponentData parseComponent(JsonObject comp) {
        if (!comp.has("name")) {
            throw new IllegalArgumentException("Component is missing required field 'name'.");
        }
        if (!comp.has("moleFraction")) {
            throw new IllegalArgumentException("Component '" + comp.get("name").getAsString() + "' is missing 'moleFraction'.");
        }
        ComponentData data = new ComponentData();
        data.name = comp.get("name").getAsString();
        data.moleFraction = comp.get("moleFraction").getAsDouble();
        data.criticalTemperature = getDoubleOrDefault(comp, "criticalTemperature", 0.0);
        data.criticalPressure = getDoubleOrDefault(comp, "criticalPressure", 0.0);
        data.acentricFactor = getDoubleOrDefault(comp, "acentricFactor", 0.0);
        data.molarMass = getDoubleOrDefault(comp, "molarMass", 0.0);
        data.normalBoilingPoint = getDoubleOrDefault(comp, "normalBoilingPoint", 0.0);
        data.criticalVolume = getDoubleOrDefault(comp, "criticalVolume", 0.0);
        data.volumeShift = getDoubleOrDefault(comp, "volumeShift", 0.0);
        data.volumeShiftSurface = getDoubleOrDefault(comp, "volumeShiftSurface", 0.0);
        data.parachor = getDoubleOrDefault(comp, "parachor", 0.0);
        data.isPseudo = comp.has("isPseudo") && comp.get("isPseudo").getAsBoolean();
        data.density = getDoubleOrDefault(comp, "density", 0.0);
        return data;
    }

    /**
     * Get a double value from a JSON object, or return a default if the field is missing.
     *
     * @param obj the JSON object
     * @param field the field name
     * @param defaultValue the default value
     * @return the field value or the default
     */
    private static double getDoubleOrDefault(JsonObject obj, String field, double defaultValue) {
        if (obj.has(field) && !obj.get(field).isJsonNull()) {
            return obj.get(field).getAsDouble();
        }
        return defaultValue;
    }

    /**
     * Map E300-style short component names to NeqSim database component names.
     *
     * @param name the input name (e.g., "C1", "N2")
     * @return the NeqSim database name (e.g., "methane", "nitrogen")
     */
    private static String mapToNeqSimName(String name) {
        switch(name) {
            case "C1":
                return "methane";
            case "C2":
                return "ethane";
            case "C3":
                return "propane";
            case "iC4":
                return "i-butane";
            case "C4":
                return "n-butane";
            case "iC5":
                return "i-pentane";
            case "C5":
                return "n-pentane";
            case "C6":
                return "n-hexane";
            case "N2":
                return "nitrogen";
            case "CO2":
                return "CO2";
            case "H2O":
                return "water";
            case "H2S":
                return "H2S";
            default:
                return name;
        }
    }

    /**
     * Apply binary interaction coefficients from a JSON array to the fluid.
     *
     * <p>
     * The array contains objects with "i", "j", and "kij" fields. Components are referenced by name.
     * </p>
     *
     * @param fluid the fluid
     * @param componentNames list of component names in order
     * @param bicArray the JSON array of BIC entries
     */
    private static void applyBinaryInteractionCoefficients(SystemInterface fluid, List<String> componentNames, JsonArray bicArray) {
        for (int k = 0; k < bicArray.size(); k++) {
            JsonObject bic = bicArray.get(k).getAsJsonObject();
            String nameI = bic.get("i").getAsString();
            String nameJ = bic.get("j").getAsString();
            double kijValue = bic.get("kij").getAsDouble();
            int idxI = findComponentIndex(fluid, componentNames, nameI);
            int idxJ = findComponentIndex(fluid, componentNames, nameJ);
            if (idxI < 0 || idxJ < 0) {
                logger.warn("BIC references unknown component(s): i='{}', j='{}'", nameI, nameJ);
                continue;
            }
            for (int phase = 0; phase < fluid.getMaxNumberOfPhases(); phase++) {
                ((PhaseEosInterface) fluid.getPhase(phase)).getEosMixingRule().setBinaryInteractionParameter(idxI, idxJ, kijValue);
                ((PhaseEosInterface) fluid.getPhase(phase)).getEosMixingRule().setBinaryInteractionParameter(idxJ, idxI, kijValue);
            }
        }
    }

    /**
     * Find the index of a component in the fluid by name. Tries exact match first, then checks the mapped names in the
     * componentNames list.
     *
     * @param fluid the fluid
     * @param componentNames ordered list of component names
     * @param name the name to find
     * @return the component index, or -1 if not found
     */
    private static int findComponentIndex(SystemInterface fluid, List<String> componentNames, String name) {
        // Try exact match in componentNames list first
        for (int i = 0; i < componentNames.size(); i++) {
            if (componentNames.get(i).equals(name)) {
                return i;
            }
        }
        // Try mapped name
        String mapped = mapToNeqSimName(name);
        for (int i = 0; i < componentNames.size(); i++) {
            if (componentNames.get(i).equals(mapped)) {
                return i;
            }
        }
        // Try fluid component lookup
        try {
            return fluid.getComponent(name).getComponentNumber();
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Apply viscosity model configuration from JSON to the fluid.
     *
     * @param fluid the fluid
     * @param viscObj the viscosity model JSON object
     */
    private static void applyViscosityModel(SystemInterface fluid, JsonObject viscObj) {
        if (!viscObj.has("type")) {
            return;
        }
        String type = viscObj.get("type").getAsString().toUpperCase();
        if ("LBC".equals(type) && viscObj.has("coefficients")) {
            JsonArray coeffs = viscObj.getAsJsonArray("coefficients");
            if (coeffs.size() >= 5) {
                double[] lbcParams = new double[5];
                for (int i = 0; i < 5; i++) {
                    lbcParams[i] = coeffs.get(i).getAsDouble();
                }
                for (int phase = 0; phase < fluid.getMaxNumberOfPhases(); phase++) {
                    try {
                        fluid.getPhase(phase).getPhysicalProperties().setViscosityModel("LBC");
                        fluid.getPhase(phase).getPhysicalProperties().setLbcParameters(lbcParams);
                    } catch (Exception e) {
                        logger.debug("Could not set LBC model for phase {}: {}", phase, e.getMessage());
                    }
                }
            }
        } else if ("PEDERSEN".equals(type) || "PFCT".equals(type)) {
            for (int phase = 0; phase < fluid.getMaxNumberOfPhases(); phase++) {
                try {
                    fluid.getPhase(phase).getPhysicalProperties().setViscosityModel("PFCT");
                } catch (Exception e) {
                    logger.debug("Could not set PFCT model for phase {}: {}", phase, e.getMessage());
                }
            }
        }
    }

    /**
     * Build a JSON object representing the viscosity model configuration of a fluid.
     *
     * @param fluid the fluid
     * @return a JsonObject, or null if no special viscosity model is configured
     */
    private static JsonObject buildViscosityModelJson(SystemInterface fluid) {
        // Check for PFCT (Pedersen)
        try {
            for (int phase = 0; phase < fluid.getMaxNumberOfPhases(); phase++) {
                if (fluid.getPhase(phase).getPhysicalProperties() != null && fluid.getPhase(phase).getPhysicalProperties().isPFCTViscosityModel()) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("type", "PEDERSEN");
                    return obj;
                }
            }
        } catch (Exception e) {
            // ignore
        }
        // Check for LBC
        try {
            for (int phase = 0; phase < fluid.getMaxNumberOfPhases(); phase++) {
                if (fluid.getPhase(phase).getPhysicalProperties() != null && fluid.getPhase(phase).getPhysicalProperties().isLBCViscosityModel()) {
                    double[] params = fluid.getPhase(phase).getPhysicalProperties().getLbcParameters();
                    if (params != null && params.length >= 5) {
                        JsonObject obj = new JsonObject();
                        obj.addProperty("type", "LBC");
                        JsonArray coeffArr = new JsonArray();
                        for (int i = 0; i < 5; i++) {
                            coeffArr.add(params[i]);
                        }
                        obj.add("coefficients", coeffArr);
                        return obj;
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    /**
     * Determine the EOS type string from the fluid class.
     *
     * @param fluid the fluid
     * @return "SRK" or "PR"
     */
    private static String getEOSType(SystemInterface fluid) {
        String className = fluid.getClass().getSimpleName().toLowerCase();
        if (className.contains("pr")) {
            return "PR";
        }
        return "SRK";
    }

    /**
     * Get the binary interaction parameter matrix from the fluid.
     *
     * @param fluid the fluid
     * @return 2D array of kij values
     */
    private static double[][] getBinaryInteractionParameters(SystemInterface fluid) {
        int n = fluid.getNumberOfComponents();
        double[][] kij = new double[n][n];
        if (fluid.getPhase(0) instanceof PhaseEosInterface) {
            PhaseEosInterface phase = (PhaseEosInterface) fluid.getPhase(0);
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    kij[i][j] = phase.getEosMixingRule().getBinaryInteractionParameter(i, j);
                }
            }
        }
        return kij;
    }

    /**
     * Internal data holder for a parsed component.
     */
    private static class ComponentData {

        /**
         * Component name.
         */
        String name;

        /**
         * Mole fraction.
         */
        double moleFraction;

        /**
         * Critical temperature in K.
         */
        double criticalTemperature;

        /**
         * Critical pressure in bar.
         */
        double criticalPressure;

        /**
         * Acentric factor.
         */
        double acentricFactor;

        /**
         * Molar mass in g/mol.
         */
        double molarMass;

        /**
         * Normal boiling point in K.
         */
        double normalBoilingPoint;

        /**
         * Critical volume in m3/kmol.
         */
        double criticalVolume;

        /**
         * Volume shift parameter.
         */
        double volumeShift;

        /**
         * Volume shift at surface conditions.
         */
        double volumeShiftSurface;

        /**
         * Parachor for IFT calculation.
         */
        double parachor;

        /**
         * Whether this is a pseudo-component (TBP fraction).
         */
        boolean isPseudo;

        /**
         * Liquid density in kg/m3 (for pseudo-components).
         */
        double density;
    }
}
