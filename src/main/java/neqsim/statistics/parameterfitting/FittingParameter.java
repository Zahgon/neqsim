package neqsim.statistics.parameterfitting;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Definition of one fitted model parameter including bounds, transform and prior metadata.
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class FittingParameter implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private String name = "parameter";

    private double initialValue = 0.0;

    private double lowerBound = -1.0e20;

    private double upperBound = 1.0e20;

    private String unit = "";

    private ParameterTransform transform = ParameterTransform.LINEAR;

    private String category = "generic";

    private double priorValue = Double.NaN;

    private double priorStandardDeviation = Double.NaN;

    /**
     * Creates a default parameter definition for serialization frameworks.
     */
    public FittingParameter() {
    }

    /**
     * Creates a bounded linear fitting parameter.
     *
     * @param name parameter name
     * @param initialValue initial physical parameter value
     * @param lowerBound lower physical parameter bound
     * @param upperBound upper physical parameter bound
     */
    public FittingParameter(String name, double initialValue, double lowerBound, double upperBound) {
        this(name, initialValue, lowerBound, upperBound, "", ParameterTransform.LINEAR, "generic", Double.NaN, Double.NaN);
    }

    /**
     * Creates a complete fitting parameter definition.
     *
     * @param name parameter name
     * @param initialValue initial physical parameter value
     * @param lowerBound lower physical parameter bound
     * @param upperBound upper physical parameter bound
     * @param unit parameter unit label
     * @param transform parameter-space transform
     * @param category parameter category or physical meaning
     * @param priorValue optional prior value, or NaN when unused
     * @param priorStandardDeviation optional prior standard deviation, or NaN when unused
     */
    public FittingParameter(String name, double initialValue, double lowerBound, double upperBound, String unit, ParameterTransform transform, String category, double priorValue, double priorStandardDeviation) {
        this.name = defaultString(name, "parameter");
        this.initialValue = initialValue;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.unit = defaultString(unit, "");
        this.transform = transform == null ? ParameterTransform.LINEAR : transform;
        this.category = defaultString(category, "generic");
        this.priorValue = priorValue;
        this.priorStandardDeviation = priorStandardDeviation;
        validate();
    }

    public void validate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInitialValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialValue(double initialValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLowerBound() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLowerBound(double lowerBound) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUpperBound() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUpperBound(double upperBound) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUnit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ParameterTransform getTransform() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTransform(ParameterTransform transform) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCategory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCategory(String category) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPriorValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPriorValue(double priorValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPriorStandardDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPriorStandardDeviation(double priorStandardDeviation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public boolean hasPrior() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public double getInternalInitialValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public double[] getInternalBounds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double toExternalValue(double internalValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns a default string when the value is null.
     *
     * @param value user-supplied value
     * @param defaultValue fallback value
     * @return value or defaultValue
     */
    private static String defaultString(String value, String defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * Validates that a number is finite.
     *
     * @param name value name used in exception messages
     * @param value value to validate
     */
    private static void validateFinite(String name, double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be finite");
        }
    }
}
