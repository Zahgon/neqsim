package neqsim.process.safety.depressurization;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Result from evaluating a depressurization run against STS0131 acceptance criteria.
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class STS0131AcceptanceResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Limiting evaluation time in seconds.
     */
    private final double limitingTimeS;

    /**
     * Pressure at limiting time in bara.
     */
    private final double pressureAtLimitingTimeBara;

    /**
     * Remaining mass at limiting time in kg.
     */
    private final double remainingMassAtLimitingTimeKg;

    /**
     * Peak discharge rate up to limiting time in kg/s.
     */
    private final double peakDischargeRateKgPerS;

    /**
     * True when pressure criterion was configured.
     */
    private final boolean pressureCriterionConfigured;

    /**
     * True when pressure criterion was met.
     */
    private final boolean pressureCriterionMet;

    /**
     * True when remaining mass criterion was configured.
     */
    private final boolean massCriterionConfigured;

    /**
     * True when remaining mass criterion was met.
     */
    private final boolean massCriterionMet;

    /**
     * True when escalated fire rate criterion was configured.
     */
    private final boolean fireRateCriterionConfigured;

    /**
     * True when escalated fire rate criterion was met.
     */
    private final boolean fireRateCriterionMet;

    /**
     * True when all configured criteria were met.
     */
    private final boolean acceptable;

    /**
     * Creates an STS0131 acceptance result.
     *
     * @param limitingTimeS limiting evaluation time in s
     * @param pressureAtLimitingTimeBara pressure at limiting time in bara
     * @param remainingMassAtLimitingTimeKg remaining mass at limiting time in kg
     * @param peakDischargeRateKgPerS peak discharge rate up to limiting time in kg/s
     * @param pressureCriterionConfigured true if the pressure criterion was configured
     * @param pressureCriterionMet true if the pressure criterion was met
     * @param massCriterionConfigured true if the mass criterion was configured
     * @param massCriterionMet true if the remaining mass criterion was met
     * @param fireRateCriterionConfigured true if the fire-rate criterion was configured
     * @param fireRateCriterionMet true if the fire-rate criterion was met
     * @param acceptable true if all configured criteria were met
     */
    public STS0131AcceptanceResult(double limitingTimeS, double pressureAtLimitingTimeBara, double remainingMassAtLimitingTimeKg, double peakDischargeRateKgPerS, boolean pressureCriterionConfigured, boolean pressureCriterionMet, boolean massCriterionConfigured, boolean massCriterionMet, boolean fireRateCriterionConfigured, boolean fireRateCriterionMet, boolean acceptable) {
        this.limitingTimeS = limitingTimeS;
        this.pressureAtLimitingTimeBara = pressureAtLimitingTimeBara;
        this.remainingMassAtLimitingTimeKg = remainingMassAtLimitingTimeKg;
        this.peakDischargeRateKgPerS = peakDischargeRateKgPerS;
        this.pressureCriterionConfigured = pressureCriterionConfigured;
        this.pressureCriterionMet = pressureCriterionMet;
        this.massCriterionConfigured = massCriterionConfigured;
        this.massCriterionMet = massCriterionMet;
        this.fireRateCriterionConfigured = fireRateCriterionConfigured;
        this.fireRateCriterionMet = fireRateCriterionMet;
        this.acceptable = acceptable;
    }

    public double getLimitingTimeS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureAtLimitingTimeBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRemainingMassAtLimitingTimeKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPeakDischargeRateKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPressureCriterionConfigured() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPressureCriterionMet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMassCriterionConfigured() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMassCriterionMet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFireRateCriterionConfigured() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFireRateCriterionMet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAcceptable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
