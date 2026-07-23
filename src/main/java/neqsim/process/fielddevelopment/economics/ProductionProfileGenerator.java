package neqsim.process.fielddevelopment.economics;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import neqsim.process.equipment.reservoir.SimpleReservoir;
import neqsim.process.fielddevelopment.concept.ReservoirInput;

/**
 * Generates production decline profiles using Arps decline curve analysis.
 *
 * <p>
 * This class implements the classic Arps decline curve equations (exponential, hyperbolic, and harmonic) for
 * forecasting oil and gas production over the field life. These empirical models are widely used in reservoir
 * engineering for production forecasting and reserves estimation.
 * </p>
 *
 * <h2>Decline Curve Types</h2>
 * <ul>
 * <li><b>Exponential (b=0)</b>: Constant percentage decline per period. Common for solution-gas drive reservoirs and
 * boundary-dominated flow.</li>
 * <li><b>Hyperbolic (0&lt;b&lt;1)</b>: Declining percentage decline over time. Most common for multiphase flow and
 * heterogeneous reservoirs.</li>
 * <li><b>Harmonic (b=1)</b>: Linear decline rate. Represents gravity drainage or some water drive reservoirs.</li>
 * </ul>
 *
 * <h2>Arps Equations</h2>
 * <p>
 * The general Arps hyperbolic equation:
 * </p>
 *
 * <pre>
 * q(t) = qi / (1 + b * Di * t) ^ (1 / b)
 * </pre>
 *
 * <p>
 * Where:
 * </p>
 * <ul>
 * <li><b>q(t)</b> = production rate at time t</li>
 * <li><b>qi</b> = initial production rate</li>
 * <li><b>Di</b> = initial decline rate (fraction per time period)</li>
 * <li><b>b</b> = decline exponent (0 = exponential, 0&lt;b&lt;1 = hyperbolic, 1 = harmonic)</li>
 * <li><b>t</b> = time</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * // Create generator
 * ProductionProfileGenerator generator = new ProductionProfileGenerator();
 *
 * // Generate exponential decline (typical for gas wells)
 * Map<Integer, Double> gasProfile = generator.generateExponentialDecline(10.0e6, // Initial rate:
 *     // 10 MSm3/d
 *     0.15, // 15% annual decline
 *     2026, // Start year
 *     20, // 20 years
 *     0.5e6 // Economic limit: 0.5 MSm3/d
 * );
 *
 * // Generate hyperbolic decline (typical for oil wells)
 * Map<Integer, Double> oilProfile = generator.generateHyperbolicDecline(15000, // Initial rate:
 *     // 15,000 bbl/d
 *     0.20, // 20% initial decline
 *     0.5, // b-factor = 0.5
 *     2026, // Start year
 *     25, // 25 years
 *     100 // Economic limit: 100 bbl/d
 * );
 *
 * // Use with CashFlowEngine
 * CashFlowEngine engine = new CashFlowEngine("NO");
 * engine.setProductionProfile(oilProfile, gasProfile, null);
 * }</pre>
 *
 * <h2>Plateau Period</h2>
 * <p>
 * Many fields have a plateau period before decline begins. Use the methods with plateau parameters to model this
 * behavior:
 * </p>
 *
 * <pre>{@code
 * // 3 years plateau, then exponential decline
 * Map<Integer, Double> profile = generator.generateWithPlateau(10.0e6, // Plateau rate
 *     3, // Plateau years
 *     0.12, // 12% decline after plateau
 *     DeclineType.EXPONENTIAL, 2026, // Start year
 *     20 // Total years
 * );
 * }</pre>
 *
 * @author ESOL
 * @version 1.0
 * @see CashFlowEngine
 */
public class ProductionProfileGenerator implements Serializable {

    private static final long serialVersionUID = 1000L;

    // ============================================================================
    // ENUMS
    // ============================================================================
    /**
     * Decline curve type enumeration.
     */
    public enum DeclineType {

        /**
         * Exponential decline (b=0): q(t) = qi * e^(-Di*t).
         */
        EXPONENTIAL,
        /**
         * Hyperbolic decline (0&lt;b&lt;1): q(t) = qi / (1 + b*Di*t)^(1/b).
         */
        HYPERBOLIC,
        /**
         * Harmonic decline (b=1): q(t) = qi / (1 + Di*t).
         */
        HARMONIC
    }

    // ============================================================================
    // CONSTANTS
    // ============================================================================
    /**
     * Days per year for rate conversions.
     */
    private static final double DAYS_PER_YEAR = 365.25;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    /**
     * Creates a new production profile generator.
     */
    public ProductionProfileGenerator() {
        // Default constructor
    }

    // ============================================================================
    // EXPONENTIAL DECLINE
    // ============================================================================
    public Map<Integer, Double> generateExponentialDecline(double initialRatePerDay, double annualDeclineRate, int startYear, int maxYears, double economicLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> generateExponentialDecline(double initialRatePerDay, double annualDeclineRate, int startYear, int years) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // HYPERBOLIC DECLINE
    // ============================================================================
    public Map<Integer, Double> generateHyperbolicDecline(double initialRatePerDay, double initialDeclineRate, double bFactor, int startYear, int maxYears, double economicLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> generateHyperbolicDecline(double initialRatePerDay, double initialDeclineRate, double bFactor, int startYear, int years) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // HARMONIC DECLINE
    // ============================================================================
    public Map<Integer, Double> generateHarmonicDecline(double initialRatePerDay, double initialDeclineRate, int startYear, int maxYears, double economicLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> generateHarmonicDecline(double initialRatePerDay, double initialDeclineRate, int startYear, int years) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // PLATEAU + DECLINE
    // ============================================================================
    public Map<Integer, Double> generateWithPlateau(double plateauRatePerDay, int plateauYears, double declineRate, DeclineType declineType, int startYear, int totalYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> generateWithPlateau(double plateauRatePerDay, int plateauYears, double declineRate, double bFactor, DeclineType declineType, int startYear, int totalYears, double economicLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // RAMP-UP + PLATEAU + DECLINE
    // ============================================================================
    public Map<Integer, Double> generateFullProfile(double peakRatePerDay, int rampUpYears, int plateauYears, double declineRate, DeclineType declineType, int startYear, int totalYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> generateFullProfile(double peakRatePerDay, int rampUpYears, int plateauYears, double declineRate, double bFactor, DeclineType declineType, int startYear, int totalYears, double economicLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // RESERVOIR-COUPLED HELPERS
    // ============================================================================
    public Map<Integer, Double> generateFromReservoirInput(ReservoirInput reservoir, double peakRatePerDay, boolean gasProfile, int startYear, int totalYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> generateFromSimpleReservoir(SimpleReservoir reservoir, boolean gasProfile, double recoveryFactor, double peakRatePerDay, int startYear, int totalYears) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Map<Integer, Double> capProfileToCumulativeLimit(Map<Integer, Double> profile, double cumulativeLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HistoryMatchedDeclineCase fitHistoryMatchedDecline(Map<Integer, Double> history) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<Integer, Double> generateHistoryMatchedProfile(HistoryMatchedDeclineCase declineCase, int forecastStartYear, int forecastYears, double economicLimit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toVfpRateTableCsv(Map<Integer, Double> profile, String rateUnit, double exportPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets recoverable resource in the profile unit.
     *
     * @param reservoir reservoir input
     * @param gasProfile true for gas profile unit Sm3, false for oil profile unit bbl
     * @return recoverable resource in Sm3 for gas or bbl for oil
     */
    private double getRecoverableVolumeInProfileUnit(ReservoirInput reservoir, boolean gasProfile) {
        if (reservoir == null) {
            return Double.POSITIVE_INFINITY;
        }
        double recoverable = reservoir.getRecoverableResourceEstimate();
        String unit = reservoir.getResourceUnit() == null ? "" : reservoir.getResourceUnit();
        if (gasProfile) {
            if (unit.equalsIgnoreCase("GSm3")) {
                return recoverable * 1.0e9;
            }
            if (unit.equalsIgnoreCase("MSm3")) {
                return recoverable * 1.0e6;
            }
            if (unit.equalsIgnoreCase("MMboe")) {
                return recoverable * 1.0e6 * 6000.0;
            }
            return recoverable;
        }
        if (unit.equalsIgnoreCase("MMbbl")) {
            return recoverable * 1.0e6;
        }
        if (unit.equalsIgnoreCase("MSm3")) {
            return recoverable * 1.0e6 * 6.28981;
        }
        if (unit.equalsIgnoreCase("MMboe")) {
            return recoverable * 1.0e6;
        }
        return recoverable;
    }

    /**
     * Calculates linear-regression fit quality for a log-production history.
     *
     * @param history sorted production history
     * @param firstYear first history year
     * @param intercept fitted intercept
     * @param slope fitted slope
     * @return coefficient of determination
     */
    private double calculateFitQuality(TreeMap<Integer, Double> history, int firstYear, double intercept, double slope) {
        double mean = 0.0;
        int count = 0;
        for (Double value : history.values()) {
            if (value != null && value > 0.0) {
                mean += Math.log(value / DAYS_PER_YEAR);
                count++;
            }
        }
        if (count == 0) {
            return 0.0;
        }
        mean /= count;
        double ssTot = 0.0;
        double ssErr = 0.0;
        for (Map.Entry<Integer, Double> entry : history.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0.0) {
                double x = entry.getKey() - firstYear;
                double y = Math.log(entry.getValue() / DAYS_PER_YEAR);
                double predicted = intercept + slope * x;
                ssTot += (y - mean) * (y - mean);
                ssErr += (y - predicted) * (y - predicted);
            }
        }
        return ssTot > 0.0 ? 1.0 - ssErr / ssTot : 1.0;
    }

    /**
     * Fitted decline case from production history.
     */
    public static final class HistoryMatchedDeclineCase implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final int firstHistoryYear;

        private final int lastHistoryYear;

        private final double initialRatePerDay;

        private final double annualDeclineRate;

        private final double fitQuality;

        /**
         * Creates a fitted decline case.
         *
         * @param firstHistoryYear first history year
         * @param lastHistoryYear last history year
         * @param initialRatePerDay initial fitted rate per day
         * @param annualDeclineRate annual exponential decline rate
         * @param fitQuality coefficient of determination from zero to one
         */
        public HistoryMatchedDeclineCase(int firstHistoryYear, int lastHistoryYear, double initialRatePerDay, double annualDeclineRate, double fitQuality) {
            this.firstHistoryYear = firstHistoryYear;
            this.lastHistoryYear = lastHistoryYear;
            this.initialRatePerDay = initialRatePerDay;
            this.annualDeclineRate = annualDeclineRate;
            this.fitQuality = fitQuality;
        }

        public int getFirstHistoryYear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getLastHistoryYear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInitialRatePerDay() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getAnnualDeclineRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFitQuality() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    public static double calculateCumulativeProduction(Map<Integer, Double> profile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateEUR(double initialRatePerDay, double declineRate, DeclineType declineType, double bFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Map<Integer, Double> scaleProfile(Map<Integer, Double> profile, double scaleFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Map<Integer, Double> shiftProfile(Map<Integer, Double> profile, int yearShift) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Map<Integer, Double> combineProfiles(Map<Integer, Double>... profiles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String getProfileSummary(Map<Integer, Double> profile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
