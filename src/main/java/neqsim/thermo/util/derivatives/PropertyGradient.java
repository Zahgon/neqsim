package neqsim.thermo.util.derivatives;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Container for gradients of a scalar thermodynamic property with respect to state variables.
 *
 * <p>
 * Stores derivatives of a property (e.g., density, enthalpy, entropy) with respect to:
 * </p>
 * <ul>
 * <li>Temperature (T)</li>
 * <li>Pressure (P)</li>
 * <li>Composition (mole fractions or moles)</li>
 * </ul>
 *
 * <p>
 * Example usage:
 * </p>
 *
 * <pre>
 * {@code
 * PropertyGradient densityGrad = flash.computePropertyGradient("density");
 * double dRho_dT = densityGrad.getDerivativeWrtTemperature();
 * double dRho_dP = densityGrad.getDerivativeWrtPressure();
 * double[] dRho_dz = densityGrad.getDerivativeWrtComposition();
 * }
 * </pre>
 *
 * @author ESOL
 * @since 3.0
 */
public class PropertyGradient implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Name of the property.
     */
    private final String propertyName;

    /**
     * Unit of the property.
     */
    private final String unit;

    /**
     * Current value of the property.
     */
    private final double value;

    /**
     * Derivative with respect to temperature [property_unit/K].
     */
    private final double dT;

    /**
     * Derivative with respect to pressure [property_unit/bar].
     */
    private final double dP;

    /**
     * Derivatives with respect to composition (mole fractions) [property_unit/mol_frac].
     */
    private final double[] dz;

    /**
     * Component names corresponding to composition derivatives.
     */
    private final String[] componentNames;

    /**
     * Constructor for PropertyGradient.
     *
     * @param propertyName name of the property
     * @param unit unit of the property
     * @param value current value of the property
     * @param dT derivative with respect to temperature
     * @param dP derivative with respect to pressure
     * @param dz derivatives with respect to composition
     * @param componentNames names of components
     */
    public PropertyGradient(String propertyName, String unit, double value, double dT, double dP, double[] dz, String[] componentNames) {
        this.propertyName = propertyName;
        this.unit = unit;
        this.value = value;
        this.dT = dT;
        this.dP = dP;
        this.dz = dz != null ? Arrays.copyOf(dz, dz.length) : new double[0];
        this.componentNames = componentNames != null ? Arrays.copyOf(componentNames, componentNames.length) : new String[0];
    }

    /**
     * Simplified constructor without component names.
     *
     * @param propertyName name of the property
     * @param unit unit of the property
     * @param value current value of the property
     * @param dT derivative with respect to temperature
     * @param dP derivative with respect to pressure
     * @param dz derivatives with respect to composition
     */
    public PropertyGradient(String propertyName, String unit, double value, double dT, double dP, double[] dz) {
        this(propertyName, unit, value, dT, dP, dz, null);
    }

    public String getPropertyName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDerivativeWrtTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDerivativeWrtPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDerivativeWrtComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDerivativeWrtComponent(int componentIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getComponentNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double directionalDerivative(double deltaT, double deltaP, double[] deltaZ) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] toArray() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static PropertyGradient zero(String propertyName, String unit, double value, int numberOfComponents) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
