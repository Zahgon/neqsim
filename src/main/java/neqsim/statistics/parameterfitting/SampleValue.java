/*
 * SampleValue.java
 *
 * Created on 22. januar 2001, 23:01
 */
package neqsim.statistics.parameterfitting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * SampleValue class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SampleValue implements Cloneable {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SampleValue.class);

    protected FunctionInterface testFunction;

    double sampleValue = 0;

    double[] dependentValues;

    String reference = "unknown";

    String description = "unknown";

    /**
     * Standard deviation of function value.
     */
    double standardDeviation = 0.0001;

    public SystemInterface system;

    public ThermodynamicOperations thermoOps;

    /**
     * Standard deviation of dependent variables.
     */
    double[] standardDeviations;

    /**
     * Constructor for SampleValue.
     */
    public SampleValue() {
    }

    /**
     * Constructor for SampleValue.
     *
     * @param sampleValue a double
     * @param standardDeviation a double
     * @param dependentValues an array of type double
     */
    public SampleValue(double sampleValue, double standardDeviation, double[] dependentValues) {
        this.dependentValues = new double[dependentValues.length];
        this.sampleValue = sampleValue;
        this.standardDeviation = standardDeviation;
        System.arraycopy(dependentValues, 0, this.dependentValues, 0, dependentValues.length);
    }

    /**
     * Constructor for SampleValue.
     *
     * @param sampleValue a double
     * @param standardDeviation a double
     * @param dependentValues an array of type double
     * @param standardDeviations an array of type double
     */
    public SampleValue(double sampleValue, double standardDeviation, double[] dependentValues, double[] standardDeviations) {
        this(sampleValue, standardDeviation, dependentValues);
        this.standardDeviations = standardDeviations;
    }

    @Override
    public SampleValue clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermodynamicSystem(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFunction(BaseFunction function) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FunctionInterface getFunction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStandardDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStandardDeviation(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSampleValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDependentValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDependentValue(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDependentValues(double[] vals) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDependentValue(int i, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.lang.String getReference() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReference(java.lang.String reference) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.lang.String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDescription(java.lang.String description) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
