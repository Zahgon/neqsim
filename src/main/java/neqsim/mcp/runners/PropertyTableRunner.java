package neqsim.mcp.runners;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import neqsim.mcp.model.ApiEnvelope;
import neqsim.mcp.model.ResultProvenance;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Stateless property table runner for MCP integration.
 *
 * <p>
 * Sweeps temperature or pressure over a range and returns a table of thermodynamic and transport properties at each
 * point. This is the "one-shot engineering answer" tool that external agents need most often — no process flowsheet
 * construction required.
 * </p>
 *
 * <h2>Input JSON Format:</h2>
 *
 * <pre>{@code { "model": "SRK", "components": {"methane": 0.85, "ethane": 0.10, "propane": 0.05},
 * "mixingRule": "classic", "sweep": "temperature", "sweepFrom": {"value": -40.0, "unit": "C"},
 * "sweepTo": {"value": 80.0, "unit": "C"}, "points": 25, "fixedPressure": {"value": 50.0, "unit":
 * "bara"}, "fixedTemperature": {"value": 25.0, "unit": "C"}, "properties": ["density", "viscosity",
 * "Cp", "Z", "enthalpy", "entropy", "thermalConductivity", "molarMass", "soundSpeed"] } }</pre>
 *
 * @author Even Solbraa @version 1.0
 */
public class PropertyTableRunner {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    private static final List<String> AVAILABLE_PROPERTIES = Collections.unmodifiableList(Arrays.asList("density", "viscosity", "Cp", "Cv", "Z", "enthalpy", "entropy", "thermalConductivity", "molarMass", "soundSpeed", "jouleThomsonCoefficient", "numberOfPhases"));

    /**
     * Private constructor — all methods are static.
     */
    private PropertyTableRunner() {
    }

    public static String run(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<String> getAvailableProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Adds a named property value to a JSON row object.
     *
     * @param row the JSON row to add to
     * @param fluid the fluid system to read from
     * @param property the property name
     */
    private static void addProperty(JsonObject row, SystemInterface fluid, String property) {
        try {
            switch(property) {
                case "density":
                    double density = fluid.getDensity("kg/m3");
                    row.addProperty("density", density);
                    row.addProperty("density_kg_m3", density);
                    if (fluid.hasPhaseType("gas")) {
                        row.addProperty("gasDensity_kg_m3", fluid.getPhase("gas").getDensity("kg/m3"));
                    }
                    if (fluid.hasPhaseType("oil") || fluid.hasPhaseType("liquid")) {
                        String liqPhase = fluid.hasPhaseType("oil") ? "oil" : "liquid";
                        row.addProperty("liquidDensity_kg_m3", fluid.getPhase(liqPhase).getDensity("kg/m3"));
                    }
                    break;
                case "viscosity":
                    if (fluid.hasPhaseType("gas")) {
                        row.addProperty("gasViscosity_cP", fluid.getPhase("gas").getViscosity("cP"));
                    }
                    if (fluid.hasPhaseType("oil") || fluid.hasPhaseType("liquid")) {
                        String liqPhase = fluid.hasPhaseType("oil") ? "oil" : "liquid";
                        row.addProperty("liquidViscosity_cP", fluid.getPhase(liqPhase).getViscosity("cP"));
                    }
                    break;
                case "Cp":
                    row.addProperty("Cp_J_kgK", fluid.getCp("J/kgK"));
                    break;
                case "Cv":
                    row.addProperty("Cv_J_kgK", fluid.getCv("J/kgK"));
                    break;
                case "Z":
                    row.addProperty("compressibilityFactor", fluid.getZ());
                    break;
                case "enthalpy":
                    row.addProperty("enthalpy_J_kg", fluid.getEnthalpy("J/kg"));
                    break;
                case "entropy":
                    row.addProperty("entropy_J_kgK", fluid.getEntropy("J/kgK"));
                    break;
                case "thermalConductivity":
                    if (fluid.hasPhaseType("gas")) {
                        row.addProperty("gasThermalConductivity_W_mK", fluid.getPhase("gas").getThermalConductivity("W/mK"));
                    }
                    if (fluid.hasPhaseType("oil") || fluid.hasPhaseType("liquid")) {
                        String liqPhase = fluid.hasPhaseType("oil") ? "oil" : "liquid";
                        row.addProperty("liquidThermalConductivity_W_mK", fluid.getPhase(liqPhase).getThermalConductivity("W/mK"));
                    }
                    break;
                case "molarMass":
                    row.addProperty("molarMass_kg_mol", fluid.getMolarMass("kg/mol"));
                    break;
                case "soundSpeed":
                    if (fluid.hasPhaseType("gas")) {
                        row.addProperty("soundSpeed_m_s", fluid.getPhase("gas").getSoundSpeed("m/s"));
                    }
                    break;
                case "jouleThomsonCoefficient":
                    if (fluid.hasPhaseType("gas")) {
                        row.addProperty("jouleThomsonCoefficient_K_bar", fluid.getPhase("gas").getJouleThomsonCoefficient("K/bar"));
                    }
                    break;
                case "numberOfPhases":
                    // Already added above
                    break;
                default:
                    row.addProperty(property + "_note", "unknown property: " + property);
                    break;
            }
        } catch (Exception e) {
            row.addProperty(property + "_error", e.getMessage());
        }
    }

    /**
     * Creates a standard error JSON response.
     *
     * @param code the error code
     * @param message the error message
     * @param remediation the fix suggestion
     * @return JSON error string
     */
    private static String errorJson(String code, String message, String remediation) {
        JsonObject error = new JsonObject();
        error.addProperty("status", "error");
        error.addProperty("code", code);
        error.addProperty("message", message);
        error.addProperty("remediation", remediation);
        JsonArray errors = new JsonArray();
        JsonObject issue = new JsonObject();
        issue.addProperty("code", code);
        issue.addProperty("message", message);
        issue.addProperty("remediation", remediation);
        errors.add(issue);
        error.add("errors", errors);
        ApiEnvelope.applyStandardFields(error, "getPropertyTable", null, ApiEnvelope.validationStatus(false, "input", message), ApiEnvelope.qualityGate("failed", message, true));
        return GSON.toJson(error);
    }
}
