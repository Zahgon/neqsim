package neqsim.process.electricaldesign.components;

import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.GsonBuilder;

/**
 * Model of switchgear / motor control center (MCC) bucket for process electrical systems.
 *
 * <p>
 * Handles rated current, short-circuit withstand, protection coordination, and starter type selection. Supports
 * direct-on-line (DOL), star-delta, soft starter, and VFD starters per IEC 61439.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class Switchgear implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Standard switchgear current ratings (A).
     */
    private static final double[] STANDARD_RATINGS_A = { 100, 160, 250, 400, 630, 800, 1000, 1250, 1600, 2000, 2500, 3150, 4000 };

    // === Configuration ===
    private double ratedCurrentA;

    private double ratedVoltageV;

    private double shortCircuitCurrentKA = 25.0;

    private String starterType = "DOL";

    private String switchgearType = "MCC";

    // === Protection ===
    private double circuitBreakerRatingA;

    private double fuseRatingA;

    private String protectionRelay = "Overcurrent + Earth Fault";

    private boolean hasMotorProtection = true;

    // === Physical ===
    private double bucketWidthMM = 600;

    private double bucketHeightMM = 200;

    private double weightKg;

    private double estimatedCostUSD;

    public void sizeSwitchgear(double motorRatedCurrentA, double motorRatedPowerKW, double voltageV, boolean useVFD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Select next standard current rating.
     *
     * @param requiredA required current in A
     * @return next standard rating
     */
    private double selectStandardRating(double requiredA) {
        for (double std : STANDARD_RATINGS_A) {
            if (std >= requiredA) {
                return std;
            }
        }
        return Math.ceil(requiredA / 100.0) * 100.0;
    }

    /**
     * Select standard fuse rating for motor protection.
     *
     * @param motorFLC motor full-load current in A
     * @return fuse current rating in A
     */
    private double selectStandardFuseRating(double motorFLC) {
        double[] fuseRatings = { 16, 20, 25, 32, 40, 50, 63, 80, 100, 125, 160, 200, 250, 315, 400, 500, 630, 800, 1000, 1250 };
        double target = motorFLC * 1.6;
        for (double fuse : fuseRatings) {
            if (fuse >= target) {
                return fuse;
            }
        }
        return fuseRatings[fuseRatings.length - 1];
    }

    /**
     * Estimate switchgear weight.
     *
     * @param voltageV system voltage in V
     * @param currentA rated current in A
     * @return weight in kg
     */
    private double estimateWeight(double voltageV, double currentA) {
        if (voltageV > 1000) {
            return currentA * 0.5 + 200;
        }
        return currentA * 0.15 + 50;
    }

    /**
     * Estimate switchgear cost.
     *
     * @param voltageV system voltage in V
     * @param currentA rated current in A
     * @param starter starter type
     * @return cost in USD
     */
    private double estimateCost(double voltageV, double currentA, String starter) {
        double baseCost;
        if (voltageV > 1000) {
            baseCost = 25000 + currentA * 20;
        } else {
            baseCost = 3000 + currentA * 5;
        }
        if ("VFD".equals(starter)) {
            // VFD cost is handled separately
            baseCost *= 1.0;
        } else if ("Soft Starter".equals(starter)) {
            baseCost *= 1.4;
        } else if ("Star-Delta".equals(starter)) {
            baseCost *= 1.2;
        }
        return baseCost;
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // === Getters and Setters ===
    public double getRatedCurrentA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedVoltageV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShortCircuitCurrentKA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShortCircuitCurrentKA(double shortCircuitCurrentKA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStarterType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStarterType(String starterType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSwitchgearType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCircuitBreakerRatingA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuseRatingA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeightKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
