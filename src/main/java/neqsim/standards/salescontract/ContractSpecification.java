/*
 * ContractSpecification.java
 *
 * Created on 15. juni 2004, 22:59
 */
package neqsim.standards.salescontract;

import neqsim.standards.StandardInterface;
import neqsim.util.NamedBaseClass;

/**
 * ContractSpecification class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class ContractSpecification extends NamedBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    StandardInterface standard = null;

    String specification = "dew point temperature specification";

    private String country = "";

    private String terminal = "";

    private double minValue = 0;

    private double maxValue = 0;

    private double referenceTemperatureMeasurement = 0;

    private double referenceTemperatureCombustion = 0;

    private double referencePressure = 0;

    private String unit = "";

    private String comments = "";

    /**
     * Constructor for ContractSpecification.
     *
     * @param name a {@link java.lang.String} object
     * @param specification a {@link java.lang.String} object
     * @param country a {@link java.lang.String} object
     * @param terminal a {@link java.lang.String} object
     * @param standard a {@link neqsim.standards.StandardInterface} object
     * @param minValue a double
     * @param maxValue a double
     * @param unit a {@link java.lang.String} object
     * @param referenceTemperature a double
     * @param referenceTemperatureComb a double
     * @param referencePressure a double
     * @param comments a {@link java.lang.String} object
     */
    public ContractSpecification(String name, String specification, String country, String terminal, StandardInterface standard, double minValue, double maxValue, String unit, double referenceTemperature, double referenceTemperatureComb, double referencePressure, String comments) {
        super(name);
        this.country = country;
        this.terminal = terminal;
        this.specification = specification;
        this.standard = standard;
        this.unit = unit;
        this.setReferenceTemperatureMeasurement(referenceTemperature);
        this.setReferenceTemperatureCombustion(referenceTemperatureComb);
        this.setReferencePressure(referencePressure);
        this.setComments(comments);
        this.setMinValue(minValue);
        this.setMaxValue(maxValue);
    }

    public neqsim.standards.StandardInterface getStandard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStandard(neqsim.standards.StandardInterface standard) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.lang.String getSpecification() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSpecification(java.lang.String specification) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinValue(double minValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxValue(double maxValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUnit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReferenceTemperatureMeasurement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceTemperatureMeasurement(double referenceTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReferencePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferencePressure(double referencePressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getComments() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComments(String comments) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReferenceTemperatureCombustion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceTemperatureCombustion(double referenceTemperatureCombustion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCountry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCountry(String country) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTerminal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTerminal(String terminal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
