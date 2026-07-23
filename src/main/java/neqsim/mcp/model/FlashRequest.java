package neqsim.mcp.model;

import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Typed request model for flash calculations.
 *
 * <p>
 * Represents the input for a flash calculation with all parameters as typed fields. Supports deserialization from JSON
 * via the {@link #fromJson(JsonObject)} factory, or direct construction via the builder pattern.
 * </p>
 *
 * <h2>JSON format:</h2>
 *
 * <pre>{@code { "model": "SRK", "temperature": {"value": 25.0, "unit": "C"}, "pressure": {"value":
 * 50.0, "unit": "bara"}, "flashType": "TP", "components": {"methane": 0.85, "ethane": 0.10,
 * "propane": 0.05}, "mixingRule": "classic" } }</pre>
 *
 * @author Even Solbraa @version 1.0
 */
public class FlashRequest {

    private String model;

    private ValueWithUnit temperature;

    private ValueWithUnit pressure;

    private String flashType;

    private Map<String, Double> components;

    private String mixingRule;

    private ValueWithUnit enthalpy;

    private ValueWithUnit entropy;

    private ValueWithUnit volume;

    /**
     * Default constructor. Creates a request with default values (SRK, TP, 15C, 1 atm, classic).
     */
    public FlashRequest() {
        this.model = "SRK";
        this.flashType = "TP";
        this.temperature = new ValueWithUnit(288.15, "K");
        this.pressure = new ValueWithUnit(1.01325, "bara");
        this.mixingRule = "classic";
        this.components = new LinkedHashMap<String, Double>();
    }

    public static FlashRequest fromJson(JsonObject root) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setModel(String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValueWithUnit getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setTemperature(ValueWithUnit temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValueWithUnit getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setPressure(ValueWithUnit pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFlashType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setFlashType(String flashType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setComponents(Map<String, Double> components) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest addComponent(String name, double moleFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setMixingRule(String mixingRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValueWithUnit getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setEnthalpy(ValueWithUnit enthalpy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValueWithUnit getEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setEntropy(ValueWithUnit entropy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValueWithUnit getVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlashRequest setVolume(ValueWithUnit volume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
