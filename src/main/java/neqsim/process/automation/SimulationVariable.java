package neqsim.process.automation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Describes a single variable exposed by a unit operation in a process simulation. Each variable has a stable string
 * address that can be used with {@link ProcessAutomation#getVariableValue(String, String)} and
 * {@link ProcessAutomation#setVariableValue(String, double, String)}.
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class SimulationVariable implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Variable access type.
     */
    public enum VariableType {

        /**
         * A calculated output (read-only).
         */
        OUTPUT,
        /**
         * A user-settable input (read-write).
         */
        INPUT
    }

    private final String address;

    private final String name;

    private final VariableType type;

    private final String defaultUnit;

    private final String description;

    private final String category;

    private final String source;

    private final String unitFamily;

    private final Double minimumValue;

    private final Double maximumValue;

    private final List<String> allowedValues;

    private final boolean writable;

    private final boolean invalidatesProcess;

    private final String applicability;

    /**
     * Creates a new simulation variable descriptor.
     *
     * @param address the stable dot-separated address, e.g. "separator-1.gasOutStream.temperature"
     * @param name the short property name, e.g. "temperature"
     * @param type whether the variable is INPUT (read-write) or OUTPUT (read-only)
     * @param defaultUnit the default unit of measure, e.g. "K", "bara", "kg/hr"
     * @param description a human-readable description
     */
    public SimulationVariable(String address, String name, VariableType type, String defaultUnit, String description) {
        this(address, name, type, defaultUnit, description, "general", "process-automation", inferUnitFamily(defaultUnit), null, null, new ArrayList<String>(), type == VariableType.INPUT, type == VariableType.INPUT, "Available when the owning unit operation is present");
    }

    /**
     * Creates a fully specified simulation variable descriptor.
     *
     * @param address the stable dot-separated address
     * @param name the short property name
     * @param type whether the variable is INPUT or OUTPUT
     * @param defaultUnit the default unit of measure
     * @param description a human-readable description
     * @param category variable category such as stream, equipment, or tuning
     * @param source metadata source identifier
     * @param unitFamily physical unit family such as temperature or pressure
     * @param minimumValue optional minimum physically meaningful value
     * @param maximumValue optional maximum physically meaningful value
     * @param allowedValues optional allowed symbolic values
     * @param writable true if the variable can be written through automation
     * @param invalidatesProcess true if writes require the process to be rerun
     * @param applicability short note describing when the variable applies
     */
    private SimulationVariable(String address, String name, VariableType type, String defaultUnit, String description, String category, String source, String unitFamily, Double minimumValue, Double maximumValue, List<String> allowedValues, boolean writable, boolean invalidatesProcess, String applicability) {
        this.address = address;
        this.name = name;
        this.type = type;
        this.defaultUnit = defaultUnit;
        this.description = description;
        this.category = category;
        this.source = source;
        this.unitFamily = unitFamily;
        this.minimumValue = minimumValue;
        this.maximumValue = maximumValue;
        this.allowedValues = Collections.unmodifiableList(new ArrayList<String>(allowedValues));
        this.writable = writable;
        this.invalidatesProcess = invalidatesProcess;
        this.applicability = applicability;
    }

    /**
     * Infers a unit family from a default unit string.
     *
     * @param defaultUnit default unit string
     * @return unit family name
     */
    private static String inferUnitFamily(String defaultUnit) {
        if (defaultUnit == null || defaultUnit.trim().isEmpty()) {
            return "dimensionless";
        }
        if ("K".equals(defaultUnit) || "C".equals(defaultUnit)) {
            return "temperature";
        }
        if ("bara".equals(defaultUnit)) {
            return "pressure";
        }
        if ("kg/hr".equals(defaultUnit) || "mol/sec".equals(defaultUnit)) {
            return "flow";
        }
        if ("kg/m3".equals(defaultUnit)) {
            return "density";
        }
        if ("W".equals(defaultUnit) || "kW".equals(defaultUnit)) {
            return "power";
        }
        if ("m".equals(defaultUnit) || "m3".equals(defaultUnit)) {
            return "geometry";
        }
        if ("rpm".equals(defaultUnit)) {
            return "rotational_speed";
        }
        return "other";
    }

    public SimulationVariable withCategory(String category) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationVariable withBounds(Double minimumValue, Double maximumValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationVariable withAllowedValues(String... allowedValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationVariable withWritableSafety(boolean writable, boolean invalidatesProcess) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationVariable withApplicability(String applicability) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationVariable withUnitFamily(String unitFamily) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimulationVariable withSource(String source) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a copied descriptor with updated metadata.
     *
     * @param category variable category
     * @param source metadata source identifier
     * @param unitFamily physical unit family
     * @param minimumValue optional minimum value
     * @param maximumValue optional maximum value
     * @param allowedValues allowed symbolic values
     * @param writable true if writable
     * @param invalidatesProcess true if writes require process rerun
     * @param applicability applicability note
     * @return copied variable descriptor
     */
    private SimulationVariable copy(String category, String source, String unitFamily, Double minimumValue, Double maximumValue, List<String> allowedValues, boolean writable, boolean invalidatesProcess, String applicability) {
        return new SimulationVariable(address, name, type, defaultUnit, description, category, source, unitFamily, minimumValue, maximumValue, allowedValues, writable, invalidatesProcess, applicability);
    }

    public String getAddress() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VariableType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDefaultUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCategory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnitFamily() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getMinimumValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getMaximumValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAllowedValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWritable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInvalidatesProcess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getApplicability() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
