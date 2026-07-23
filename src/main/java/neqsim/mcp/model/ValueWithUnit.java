package neqsim.mcp.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * A numeric value with its associated unit.
 *
 * <p>
 * Used in MCP request/response models to represent physical quantities that can be specified with different units.
 * Supports JSON deserialization from either a bare number (uses default unit) or an object with {@code value} and
 * {@code unit} fields.
 * </p>
 *
 * <pre>{@code
 * // Bare number — default unit assumed
 * 25.0
 *
 * // Object with unit
 * {"value": 25.0, "unit": "C"}
 * }</pre>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ValueWithUnit {

    private final double value;

    private final String unit;

    /**
     * Creates a value with unit.
     *
     * @param value the numeric value
     * @param unit the unit string
     */
    public ValueWithUnit(double value, String unit) {
        this.value = value;
        this.unit = unit;
    }

    public double getValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ValueWithUnit fromJson(JsonElement element, String defaultUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonElement toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
