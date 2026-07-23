package neqsim.process.electricaldesign.loadanalysis;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a single electrical load item in a load list.
 *
 * <p>
 * Each load item captures the power consumption for one piece of process equipment, including rated, absorbed, and
 * design powers, plus demand and diversity factors used for plant-wide aggregation.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class LoadItem implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    private String tagNumber;

    private String description;

    private String loadCategory;

    // === Power values ===
    private double ratedPowerKW;

    private double absorbedPowerKW;

    private double apparentPowerKVA;

    private double powerFactor;

    // === Factors ===
    private double demandFactor = 1.0;

    private double diversityFactor = 1.0;

    // === Electrical ===
    private double ratedVoltageV;

    private double ratedCurrentA;

    private boolean continuousDuty = true;

    private boolean hasVFD = false;

    private boolean isSpare = false;

    /**
     * Construct a LoadItem.
     *
     * @param tagNumber equipment tag number
     * @param description load description
     * @param ratedPowerKW rated power in kW
     */
    public LoadItem(String tagNumber, String description, double ratedPowerKW) {
        this.tagNumber = tagNumber;
        this.description = description;
        this.ratedPowerKW = ratedPowerKW;
        this.absorbedPowerKW = ratedPowerKW;
    }

    public double getMaxDemandKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxDemandKVA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // === Getters and Setters ===
    public String getTagNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTagNumber(String tagNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDescription(String description) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLoadCategory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLoadCategory(String loadCategory) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedPowerKW(double ratedPowerKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAbsorbedPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAbsorbedPowerKW(double absorbedPowerKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getApparentPowerKVA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setApparentPowerKVA(double apparentPowerKVA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPowerFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPowerFactor(double powerFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDemandFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDemandFactor(double demandFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiversityFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDiversityFactor(double diversityFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedVoltageV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedVoltageV(double ratedVoltageV) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedCurrentA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedCurrentA(double ratedCurrentA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isContinuousDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setContinuousDuty(boolean continuousDuty) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isHasVFD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHasVFD(boolean hasVFD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSpare() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSpare(boolean spare) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
