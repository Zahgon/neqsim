package neqsim.process.automation;

import java.io.Serializable;
import com.google.gson.JsonObject;

/**
 * Describes a single adjustable parameter (a degree of freedom) exposed by a process simulation.
 *
 * <p>
 * An adjustable parameter is an input that an agent or optimizer may change to influence the process. It is sourced
 * either from a writable {@link SimulationVariable} of type {@link SimulationVariable.VariableType#INPUT}, or from an
 * {@link neqsim.process.equipment.util.Adjuster} unit operation. For adjuster-sourced parameters the
 * {@link #getTargetUnitName()} and {@link #getTargetProperty()} fields make explicit what the parameter actually
 * affects, eliminating the guesswork that arises when a handle name does not match the variable it drives.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class AdjustableParameter implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Identifies where an adjustable parameter originates.
     */
    public enum Source {

        /**
         * A writable INPUT variable discovered through process automation.
         */
        INPUT_VARIABLE,
        /**
         * An {@link neqsim.process.equipment.util.Adjuster} unit operation.
         */
        ADJUSTER
    }

    private final String name;

    private final String address;

    private final String unit;

    private final Double lowerBound;

    private final Double upperBound;

    private final String targetUnitName;

    private final String targetProperty;

    private final Source source;

    /**
     * Creates a new adjustable parameter descriptor.
     *
     * @param name the short, human-readable parameter name
     * @param address the stable dot-notation address used with
     * {@link ProcessAutomation#setVariableValue(String, double, String)}
     * @param unit the unit of measure for the parameter, e.g. "bara", "C", "kg/hr"
     * @param lowerBound the lower bound of the parameter, or null if unbounded
     * @param upperBound the upper bound of the parameter, or null if unbounded
     * @param targetUnitName the name of the unit operation that the parameter actually affects, or null if the parameter
     * affects its own owning unit
     * @param targetProperty the property the parameter actually drives toward, or null if not applicable
     * @param source where the parameter originates ({@link Source#INPUT_VARIABLE} or {@link Source#ADJUSTER})
     */
    public AdjustableParameter(String name, String address, String unit, Double lowerBound, Double upperBound, String targetUnitName, String targetProperty, Source source) {
        this.name = name;
        this.address = address;
        this.unit = unit;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.targetUnitName = targetUnitName;
        this.targetProperty = targetProperty;
        this.source = source;
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getAddress() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getLowerBound() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getUpperBound() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTargetUnitName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTargetProperty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Source getSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject toJsonObject() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
