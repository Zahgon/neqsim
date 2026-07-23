package neqsim.process.util.fielddevelopment;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.util.optimizer.ProductionOptimizer;
import neqsim.process.util.optimizer.ProductionOptimizer.OptimizationConfig;
import neqsim.process.util.optimizer.ProductionOptimizer.OptimizationResult;

/**
 * Models production decline curves and plateau rates for field development planning.
 *
 * <p>
 * This class provides comprehensive production forecasting capabilities including:
 * <ul>
 * <li>Standard decline curve models (exponential, hyperbolic, harmonic)</li>
 * <li>Plateau rate handling with automatic transition to decline</li>
 * <li>Integration with facility bottleneck analysis</li>
 * <li>Cumulative production tracking</li>
 * <li>Economic limit enforcement</li>
 * </ul>
 *
 * <h2>Decline Curve Theory</h2>
 * <p>
 * The class implements Arps decline curve equations:
 * <ul>
 * <li><b>Exponential (b=0)</b>: {@code q(t) = q_i * exp(-D*t)}</li>
 * <li><b>Hyperbolic (0&lt;b&lt;1)</b>: {@code q(t) = q_i / (1 + b*D*t)^(1/b)}</li>
 * <li><b>Harmonic (b=1)</b>: {@code q(t) = q_i / (1 + D*t)}</li>
 * </ul>
 * where:
 * <ul>
 * <li>{@code q_i} = initial production rate</li>
 * <li>{@code D} = nominal decline rate (typically per year)</li>
 * <li>{@code b} = hyperbolic exponent</li>
 * <li>{@code t} = time</li>
 * </ul>
 *
 * <h2>Facility Constraint Integration</h2>
 * <p>
 * When a {@link ProcessSystem} is provided, the production forecast respects facility constraints by using
 * {@link ProductionOptimizer} to determine the maximum sustainable rate at each time step. This enables realistic
 * forecasts where:
 * <ul>
 * <li>Plateau rate is limited by the tightest facility bottleneck</li>
 * <li>Bottleneck equipment shifts as production declines</li>
 * <li>Facility utilization is tracked throughout field life</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * // Basic decline curve calculation
 * DeclineParameters params = new DeclineParameters(10000.0, // initial rate: 10,000 Sm3/day
 *     0.15, // decline rate: 15% per year
 *     DeclineType.EXPONENTIAL, "Sm3/day");
 *
 * double rateAfter2Years = ProductionProfile.calculateRate(params, 2.0);
 *
 * // Full forecast with facility constraints
 * ProductionProfile profile = new ProductionProfile(facilityProcess);
 * ProductionForecast forecast = profile.forecast(feedStream, params, 8000.0, // plateau rate
 *     3.0, // plateau duration (years)
 *     500.0, // economic limit
 *     20.0, // forecast horizon (years)
 *     30.0); // time step (days)
 *
 * System.out.println("Total recovery: " + forecast.getTotalRecovery());
 * System.out.println(forecast.toMarkdownTable());
 * }</pre>
 *
 * @author ESOL
 * @version 1.0
 * @see ProductionOptimizer
 * @see neqsim.process.equipment.reservoir.SimpleReservoir
 */
public class ProductionProfile implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Days per year for time conversion.
     */
    private static final double DAYS_PER_YEAR = 365.25;

    /**
     * Process system representing the surface facility.
     */
    private final ProcessSystem facility;

    /**
     * Production optimizer for bottleneck analysis.
     */
    private transient ProductionOptimizer optimizer;

    /**
     * Decline curve model types based on Arps equations.
     *
     * <p>
     * The decline type determines how production rate decreases over time:
     * <ul>
     * <li>{@link #EXPONENTIAL} - Constant percentage decline, most conservative</li>
     * <li>{@link #HYPERBOLIC} - Declining percentage decline, most common in practice</li>
     * <li>{@link #HARMONIC} - Special case of hyperbolic with b=1</li>
     * </ul>
     */
    public enum DeclineType {

        /**
         * Exponential decline: q(t) = q_i * exp(-D*t).
         * <p>
         * Characterized by constant percentage decline rate. Often used for:
         * <ul>
         * <li>Gas wells under depletion drive</li>
         * <li>Conservative decline estimates</li>
         * <li>Late-life production</li>
         * </ul>
         */
        EXPONENTIAL,
        /**
         * Hyperbolic decline: q(t) = q_i / (1 + b*D*t)^(1/b).
         * <p>
         * Most commonly observed in oil and gas wells. The exponent b typically ranges from 0.3 to 0.7 for oil wells and
         * 0.4 to 0.8 for gas wells.
         */
        HYPERBOLIC,
        /**
         * Harmonic decline: q(t) = q_i / (1 + D*t).
         * <p>
         * Special case of hyperbolic decline with b=1. Represents the slowest possible decline rate and is rarely observed
         * in practice without enhanced recovery.
         */
        HARMONIC
    }

    /**
     * Container for decline curve parameters.
     *
     * <p>
     * Immutable class that holds all parameters needed to calculate production rate at any point in time using Arps
     * decline curve equations.
     * </p>
     *
     * <p>
     * <b>Parameter Guidelines:</b>
     * </p>
     * <table border="1">
     * <caption>Typical decline parameters by reservoir type</caption>
     * <tr>
     * <th>Reservoir Type</th>
     * <th>Decline Type</th>
     * <th>D (1/year)</th>
     * <th>b</th>
     * </tr>
     * <tr>
     * <td>Solution gas drive</td>
     * <td>Hyperbolic</td>
     * <td>0.10-0.30</td>
     * <td>0.3-0.5</td>
     * </tr>
     * <tr>
     * <td>Water drive</td>
     * <td>Exponential</td>
     * <td>0.05-0.15</td>
     * <td>0</td>
     * </tr>
     * <tr>
     * <td>Gas cap drive</td>
     * <td>Hyperbolic</td>
     * <td>0.15-0.25</td>
     * <td>0.4-0.6</td>
     * </tr>
     * <tr>
     * <td>Tight gas</td>
     * <td>Hyperbolic</td>
     * <td>0.30-0.60</td>
     * <td>0.5-0.8</td>
     * </tr>
     * </table>
     */
    public static final class DeclineParameters implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double initialRate;

        private final double declineRate;

        private final double hyperbolicExponent;

        private final DeclineType type;

        private final String rateUnit;

        private final String timeUnit;

        /**
         * Creates decline parameters with default hyperbolic exponent of 0.5.
         *
         * @param initialRate initial production rate (q_i)
         * @param declineRate nominal decline rate (D), typically per year
         * @param type decline curve type
         * @param rateUnit engineering unit for rate (e.g., "Sm3/day", "kg/hr")
         */
        public DeclineParameters(double initialRate, double declineRate, DeclineType type, String rateUnit) {
            this(initialRate, declineRate, 0.5, type, rateUnit, "year");
        }

        /**
         * Creates decline parameters with specified hyperbolic exponent.
         *
         * @param initialRate initial production rate (q_i)
         * @param declineRate nominal decline rate (D)
         * @param hyperbolicExponent Arps b-factor (0 &lt; b &lt; 1 for hyperbolic, ignored for exponential)
         * @param type decline curve type
         * @param rateUnit engineering unit for rate (e.g., "Sm3/day", "kg/hr")
         */
        public DeclineParameters(double initialRate, double declineRate, double hyperbolicExponent, DeclineType type, String rateUnit) {
            this(initialRate, declineRate, hyperbolicExponent, type, rateUnit, "year");
        }

        /**
         * Creates decline parameters with full specification.
         *
         * @param initialRate initial production rate (q_i)
         * @param declineRate nominal decline rate (D)
         * @param hyperbolicExponent Arps b-factor (0 &lt; b &lt;= 1 for hyperbolic)
         * @param type decline curve type
         * @param rateUnit engineering unit for rate
         * @param timeUnit time unit for decline rate (e.g., "year", "day")
         * @throws IllegalArgumentException if parameters are invalid
         */
        public DeclineParameters(double initialRate, double declineRate, double hyperbolicExponent, DeclineType type, String rateUnit, String timeUnit) {
            if (initialRate <= 0) {
                throw new IllegalArgumentException("Initial rate must be positive: " + initialRate);
            }
            if (declineRate < 0) {
                throw new IllegalArgumentException("Decline rate cannot be negative: " + declineRate);
            }
            if (type == DeclineType.HYPERBOLIC && (hyperbolicExponent <= 0 || hyperbolicExponent > 1)) {
                throw new IllegalArgumentException("Hyperbolic exponent must be in (0, 1]: " + hyperbolicExponent);
            }
            this.initialRate = initialRate;
            this.declineRate = declineRate;
            this.hyperbolicExponent = hyperbolicExponent;
            this.type = Objects.requireNonNull(type, "Decline type is required");
            this.rateUnit = Objects.requireNonNull(rateUnit, "Rate unit is required");
            this.timeUnit = Objects.requireNonNull(timeUnit, "Time unit is required");
        }

        public double getInitialRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDeclineRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHyperbolicExponent() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DeclineType getType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getTimeUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DeclineParameters withInitialRate(double newInitialRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Production forecast result at a single time point.
     *
     * <p>
     * Contains the production rate, cumulative production, and facility status at a specific point in time during the
     * forecast.
     */
    public static final class ProductionPoint implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double time;

        private final String timeUnit;

        private final double rate;

        private final double cumulativeProduction;

        private final String rateUnit;

        private final String bottleneckEquipment;

        private final double facilityUtilization;

        private final boolean isOnPlateau;

        private final boolean isAboveEconomicLimit;

        /**
         * Creates a production point.
         *
         * @param time time from start
         * @param timeUnit time unit
         * @param rate production rate at this time
         * @param cumulativeProduction total production up to this time
         * @param rateUnit rate unit
         * @param bottleneckEquipment name of limiting equipment (null if unconstrained)
         * @param facilityUtilization facility utilization fraction (0-1)
         * @param isOnPlateau true if still in plateau phase
         * @param isAboveEconomicLimit true if rate exceeds economic limit
         */
        public ProductionPoint(double time, String timeUnit, double rate, double cumulativeProduction, String rateUnit, String bottleneckEquipment, double facilityUtilization, boolean isOnPlateau, boolean isAboveEconomicLimit) {
            this.time = time;
            this.timeUnit = timeUnit;
            this.rate = rate;
            this.cumulativeProduction = cumulativeProduction;
            this.rateUnit = rateUnit;
            this.bottleneckEquipment = bottleneckEquipment;
            this.facilityUtilization = facilityUtilization;
            this.isOnPlateau = isOnPlateau;
            this.isAboveEconomicLimit = isAboveEconomicLimit;
        }

        public double getTime() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getTimeUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCumulativeProduction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getBottleneckEquipment() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFacilityUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isOnPlateau() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isAboveEconomicLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Complete production forecast with plateau and decline phases.
     *
     * <p>
     * Contains the full time series of production points along with summary statistics and the parameters used to
     * generate the forecast.
     */
    public static final class ProductionForecast implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final List<ProductionPoint> profile;

        private final double plateauRate;

        private final double actualPlateauRate;

        private final double plateauDuration;

        private final double actualPlateauDuration;

        private final double economicLimit;

        private final double totalRecovery;

        private final double economicLifeYears;

        private final DeclineParameters declineParams;

        /**
         * Creates a production forecast.
         *
         * @param profile list of production points
         * @param plateauRate requested plateau rate
         * @param actualPlateauRate achieved plateau rate (may be lower due to constraints)
         * @param plateauDuration requested plateau duration in years
         * @param actualPlateauDuration achieved plateau duration
         * @param economicLimit minimum economic rate
         * @param totalRecovery total cumulative production
         * @param economicLifeYears years until economic limit reached
         * @param declineParams decline parameters used
         */
        public ProductionForecast(List<ProductionPoint> profile, double plateauRate, double actualPlateauRate, double plateauDuration, double actualPlateauDuration, double economicLimit, double totalRecovery, double economicLifeYears, DeclineParameters declineParams) {
            this.profile = new ArrayList<>(profile);
            this.plateauRate = plateauRate;
            this.actualPlateauRate = actualPlateauRate;
            this.plateauDuration = plateauDuration;
            this.actualPlateauDuration = actualPlateauDuration;
            this.economicLimit = economicLimit;
            this.totalRecovery = totalRecovery;
            this.economicLifeYears = economicLifeYears;
            this.declineParams = declineParams;
        }

        public List<ProductionPoint> getProfile() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPlateauRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getActualPlateauRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPlateauDuration() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getActualPlateauDuration() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEconomicLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalRecovery() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEconomicLifeYears() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public DeclineParameters getDeclineParams() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toMarkdownTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toCSV() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Creates a ProductionProfile without facility constraints.
     *
     * <p>
     * Use this constructor for simple decline curve calculations that don't need to consider facility bottlenecks.
     */
    public ProductionProfile() {
        this.facility = null;
        this.optimizer = null;
    }

    /**
     * Creates a ProductionProfile with facility constraint analysis.
     *
     * <p>
     * When a ProcessSystem is provided, the forecast will use {@link ProductionOptimizer} to determine the maximum
     * sustainable rate considering all equipment capacities.
     *
     * @param facility process system representing the surface facility
     */
    public ProductionProfile(ProcessSystem facility) {
        this.facility = facility;
        this.optimizer = new ProductionOptimizer();
    }

    public ProductionForecast forecast(StreamInterface feedStream, DeclineParameters decline, double plateauRate, double plateauDurationYears, double economicLimit, double forecastYears, double timeStepDays) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateRate(DeclineParameters params, double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calculateCumulativeProduction(DeclineParameters params, double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DeclineParameters fitDecline(List<Double> times, List<Double> rates, DeclineType type, String rateUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Fits exponential decline using linear regression on ln(q) vs t.
     *
     * @param times the time values for the production data
     * @param rates the production rate values
     * @return array of [qi, d] where qi is initial rate and d is decline rate
     */
    private double[] fitExponentialDecline(List<Double> times, List<Double> rates) {
        int n = times.size();
        double sumT = 0, sumLnQ = 0, sumT2 = 0, sumTLnQ = 0;
        for (int i = 0; i < n; i++) {
            double t = times.get(i);
            double lnQ = Math.log(rates.get(i));
            sumT += t;
            sumLnQ += lnQ;
            sumT2 += t * t;
            sumTLnQ += t * lnQ;
        }
        // Linear regression: ln(q) = a - D*t
        double slope = (n * sumTLnQ - sumT * sumLnQ) / (n * sumT2 - sumT * sumT);
        double intercept = (sumLnQ - slope * sumT) / n;
        double qi = Math.exp(intercept);
        double d = -slope;
        return new double[] { qi, Math.max(0, d) };
    }

    /**
     * Fits hyperbolic decline using grid search over b values.
     *
     * @param times the time values for the production data
     * @param rates the production rate values
     * @return array of [qi, d, b] where qi is initial rate, d is decline rate, and b is exponent
     */
    private double[] fitHyperbolicDecline(List<Double> times, List<Double> rates) {
        double bestError = Double.MAX_VALUE;
        double bestQi = rates.get(0);
        double bestD = 0.1;
        double bestB = 0.5;
        // Grid search over b values
        for (double b = 0.1; b <= 0.9; b += 0.1) {
            // For each b, fit qi and D using linearized form
            double[] fit = fitHyperbolicForB(times, rates, b);
            double qi = fit[0];
            double d = fit[1];
            // Calculate sum of squared errors
            double error = 0;
            for (int i = 0; i < times.size(); i++) {
                double predicted = qi / Math.pow(1.0 + b * d * times.get(i), 1.0 / b);
                double diff = predicted - rates.get(i);
                error += diff * diff;
            }
            if (error < bestError) {
                bestError = error;
                bestQi = qi;
                bestD = d;
                bestB = b;
            }
        }
        return new double[] { bestQi, bestD, bestB };
    }

    /**
     * Fits hyperbolic decline for a fixed b value.
     *
     * @param times the time values for the production data
     * @param rates the production rate values
     * @param b the fixed hyperbolic exponent
     * @return array of [qi, d] where qi is initial rate and d is decline rate
     */
    private double[] fitHyperbolicForB(List<Double> times, List<Double> rates, double b) {
        // Linearize: q^(-b) = qi^(-b) + (b*D/qi^b) * t
        int n = times.size();
        double sumT = 0, sumQnb = 0, sumT2 = 0, sumTQnb = 0;
        for (int i = 0; i < n; i++) {
            double t = times.get(i);
            double qnb = Math.pow(rates.get(i), -b);
            sumT += t;
            sumQnb += qnb;
            sumT2 += t * t;
            sumTQnb += t * qnb;
        }
        double slope = (n * sumTQnb - sumT * sumQnb) / (n * sumT2 - sumT * sumT);
        double intercept = (sumQnb - slope * sumT) / n;
        double qi = Math.pow(intercept, -1.0 / b);
        double d = slope * qi / (b * Math.pow(qi, -b));
        return new double[] { Math.max(qi, 1), Math.max(0, d) };
    }

    /**
     * Fits harmonic decline using linear regression on 1/q vs t.
     *
     * @param times the time values for the decline data points
     * @param rates the production rate values corresponding to each time point
     * @return a two-element array containing the initial rate and decline rate
     */
    private double[] fitHarmonicDecline(List<Double> times, List<Double> rates) {
        int n = times.size();
        double sumT = 0, sumInvQ = 0, sumT2 = 0, sumTInvQ = 0;
        for (int i = 0; i < n; i++) {
            double t = times.get(i);
            double invQ = 1.0 / rates.get(i);
            sumT += t;
            sumInvQ += invQ;
            sumT2 += t * t;
            sumTInvQ += t * invQ;
        }
        // Linear regression: 1/q = 1/qi + (D/qi)*t
        double slope = (n * sumTInvQ - sumT * sumInvQ) / (n * sumT2 - sumT * sumT);
        double intercept = (sumInvQ - slope * sumT) / n;
        double qi = 1.0 / intercept;
        double d = slope * qi;
        return new double[] { Math.max(qi, 1), Math.max(0, d) };
    }

    /**
     * Gets the name of the current facility bottleneck.
     *
     * @return the bottleneck equipment name, or null if no facility or bottleneck
     */
    private String getFacilityBottleneckName() {
        if (facility == null) {
            return null;
        }
        ProcessEquipmentInterface bottleneck = facility.getBottleneck();
        return bottleneck != null ? bottleneck.getName() : null;
    }

    public ProcessSystem getFacility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
