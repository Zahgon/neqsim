package neqsim.process.costestimation;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A material take-off line item used in detailed NeqSim cost estimates.
 *
 * <p>
 * Each item records the quantity basis, material, weight, cost, and source used for a cost estimate. It is
 * intentionally generic so vessel shells, piping, internals, structures, wells, and package equipment can share the
 * same report contract.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class MaterialTakeOffItem implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    private final String item;

    private final String category;

    private final String material;

    private final double quantity;

    private final String unit;

    private final double weightKg;

    private final double costUSD;

    private final String source;

    /**
     * Creates a material take-off item.
     *
     * @param item item label
     * @param category category label such as vessel, piping, electrical, structural, or package
     * @param material material label
     * @param quantity quantity value
     * @param unit quantity unit
     * @param weightKg item weight in kg, or {@link Double#NaN} when not weight-based
     * @param costUSD estimated cost in USD
     * @param source source identifier for the quantity or cost
     */
    public MaterialTakeOffItem(String item, String category, String material, double quantity, String unit, double weightKg, double costUSD, String source) {
        this.item = item == null ? "" : item;
        this.category = category == null ? "" : category;
        this.material = material == null ? "" : material;
        this.quantity = quantity;
        this.unit = unit == null ? "" : unit;
        this.weightKg = weightKg;
        this.costUSD = costUSD;
        this.source = source == null ? "" : source;
    }

    public String getItem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCategory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMaterial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQuantity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeightKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
