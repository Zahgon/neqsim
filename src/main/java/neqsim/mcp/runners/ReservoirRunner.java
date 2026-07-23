package neqsim.mcp.runners;

import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import neqsim.mcp.model.ResultProvenance;
import neqsim.process.equipment.reservoir.SimpleReservoir;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemPrEos;
import neqsim.thermo.system.SystemSrkEos;

/**
 * Stateless reservoir simulation runner for MCP integration.
 *
 * <p>
 * Supports simple reservoir material balance (tank model) with producer and injector wells. Provides production
 * forecasting by running transient steps to simulate depletion over time.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ReservoirRunner {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Private constructor — all methods are static.
     */
    private ReservoirRunner() {
    }

    public static String run(String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a fluid system from the JSON input.
     *
     * @param input the JSON object
     * @return the configured fluid system
     */
    private static SystemInterface createFluidFromInput(JsonObject input) {
        String model = input.has("model") ? input.get("model").getAsString().toUpperCase() : "SRK";
        double tempK = input.has("reservoirTemperature_C") ? input.get("reservoirTemperature_C").getAsDouble() + 273.15 : 373.15;
        double pBara = input.has("reservoirPressure_bara") ? input.get("reservoirPressure_bara").getAsDouble() : 200.0;
        SystemInterface fluid;
        switch(model.toUpperCase()) {
            case "PR":
                fluid = new SystemPrEos(tempK, pBara);
                break;
            default:
                fluid = new SystemSrkEos(tempK, pBara);
                break;
        }
        JsonObject comps = input.getAsJsonObject("components");
        for (Map.Entry<String, JsonElement> entry : comps.entrySet()) {
            fluid.addComponent(entry.getKey(), entry.getValue().getAsDouble());
        }
        String mixingRule = input.has("mixingRule") ? input.get("mixingRule").getAsString() : "classic";
        fluid.setMixingRule(mixingRule);
        fluid.setMultiPhaseCheck(true);
        return fluid;
    }

    /**
     * Creates a standard error JSON string.
     *
     * @param code the error code
     * @param message the error message
     * @param remediation the fix suggestion
     * @return the error JSON string
     */
    private static String errorJson(String code, String message, String remediation) {
        JsonObject error = new JsonObject();
        error.addProperty("status", "error");
        JsonArray errors = new JsonArray();
        JsonObject err = new JsonObject();
        err.addProperty("code", code);
        err.addProperty("message", message);
        err.addProperty("remediation", remediation);
        errors.add(err);
        error.add("errors", errors);
        return GSON.toJson(error);
    }
}
