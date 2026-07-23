package neqsim.process.util.fielddevelopment;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.util.optimizer.ProductionOptimizer;
import neqsim.process.util.optimizer.ProductionOptimizer.OptimizationConfig;
import neqsim.process.util.optimizer.ProductionOptimizer.OptimizationResult;
import neqsim.process.util.optimizer.ProductionOptimizer.ScenarioComparisonResult;
import neqsim.process.util.optimizer.ProductionOptimizer.ScenarioKpi;
import neqsim.process.util.optimizer.ProductionOptimizer.ScenarioRequest;
import neqsim.process.util.optimizer.ProductionOptimizer.UtilizationRecord;

/**
 * Extended facility capacity analysis for field development planning.
 *
 * <p>
 * This class builds on {@link ProductionOptimizer} to provide comprehensive facility capacity assessment capabilities
 * including:
 * <ul>
 * <li>Current bottleneck identification and utilization analysis</li>
 * <li>Near-bottleneck equipment detection (approaching capacity)</li>
 * <li>Debottleneck option generation and evaluation</li>
 * <li>Multi-scenario comparison for capital planning</li>
 * <li>Capacity evolution over field life as production declines</li>
 * <li>NPV calculation for debottleneck investments</li>
 * </ul>
 *
 * <h2>Bottleneck Analysis Concepts</h2>
 * <p>
 * The facility capacity is limited by the equipment with the highest utilization ratio:
 *
 * <pre>
 * Utilization = Current Duty / Maximum Capacity
 * </pre>
 *
 * The equipment with the highest utilization is the "bottleneck". Equipment with utilization above a threshold
 * (typically 80%) are "near-bottlenecks" that may become constraints if the current bottleneck is relieved.
 *
 * <h2>Debottleneck Option Generation</h2>
 * <p>
 * For each near-bottleneck, the system generates a {@link DebottleneckOption} containing:
 * <ul>
 * <li>Current and proposed capacity</li>
 * <li>Incremental production enabled by the upgrade</li>
 * <li>Estimated CAPEX (if cost factors are configured)</li>
 * <li>Simple payback period</li>
 * </ul>
 *
 * <h2>Integration with ProductionOptimizer</h2>
 * <p>
 * This class uses {@link ProductionOptimizer} for:
 * <ul>
 * <li>Finding maximum sustainable production rate</li>
 * <li>Evaluating utilization across all equipment</li>
 * <li>Running scenario comparisons for debottleneck cases</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * FacilityCapacity capacity = new FacilityCapacity(facilityProcess);
 *
 * // Perform comprehensive capacity assessment
 * CapacityAssessment assessment = capacity.assess(feedStream, 1000.0, // lower bound
 *     100000.0, // upper bound
 *     "kg/hr");
 *
 * System.out.println("Current max rate: " + assessment.getCurrentMaxRate());
 * System.out.println("Bottleneck: " + assessment.getCurrentBottleneck());
 *
 * // Review debottleneck options
 * for (DebottleneckOption option : assessment.getDebottleneckOptions()) {
 *   System.out.printf("%s: +%.0f kg/hr for $%.0f M (payback: %.1f years)%n", option.getEquipmentName(),
 *       option.getIncrementalProduction(), option.getCapex() / 1e6, option.getPaybackYears());
 * }
 *
 * // Compare debottleneck scenarios
 * ScenarioComparisonResult comparison = capacity.compareDebottleneckScenarios(feedStream,
 *     assessment.getDebottleneckOptions().subList(0, 3), 1000.0, 100000.0, "kg/hr");
 * System.out.println(comparison.toMarkdownTable());
 * }</pre>
 *
 * @author ESOL
 * @version 1.0
 * @see ProductionOptimizer
 * @see ProductionProfile
 */
public class FacilityCapacity implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Default threshold for near-bottleneck detection (80% utilization).
     */
    public static final double DEFAULT_NEAR_BOTTLENECK_THRESHOLD = 0.80;

    /**
     * Default capacity increase factor for debottleneck options.
     */
    public static final double DEFAULT_CAPACITY_INCREASE_FACTOR = 1.5;

    /**
     * Process system representing the surface facility.
     */
    private final ProcessSystem facility;

    /**
     * Production optimizer for bottleneck analysis.
     */
    private transient ProductionOptimizer optimizer;

    /**
     * Threshold for near-bottleneck detection.
     */
    private double nearBottleneckThreshold = DEFAULT_NEAR_BOTTLENECK_THRESHOLD;

    /**
     * Default capacity increase factor for debottleneck options.
     */
    private double capacityIncreaseFactor = DEFAULT_CAPACITY_INCREASE_FACTOR;

    /**
     * Cost factors by equipment type for CAPEX estimation.
     */
    private final Map<Class<?>, Double> costFactorsByType = new HashMap<>();

    /**
     * Cost factors by equipment name for CAPEX estimation.
     */
    private final Map<String, Double> costFactorsByName = new HashMap<>();

    /**
     * Capacity assessment period for time-varying analysis.
     *
     * <p>
     * Represents the facility capacity status at a specific point in field life, capturing the current bottleneck,
     * equipment utilizations, and headroom.
     */
    public static final class CapacityPeriod implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String periodName;

        private final double time;

        private final String timeUnit;

        private final double maxFacilityRate;

        private final String rateUnit;

        private final String bottleneckEquipment;

        private final double bottleneckUtilization;

        private final Map<String, Double> equipmentUtilizations;

        private final List<String> nearBottlenecks;

        private final boolean isFacilityConstrained;

        /**
         * Creates a capacity period.
         *
         * @param periodName descriptive name for the period
         * @param time time from start
         * @param timeUnit time unit
         * @param maxFacilityRate maximum sustainable rate
         * @param rateUnit rate unit
         * @param bottleneckEquipment name of bottleneck equipment
         * @param bottleneckUtilization utilization of bottleneck
         * @param equipmentUtilizations map of equipment name to utilization
         * @param nearBottlenecks list of near-bottleneck equipment names
         * @param isFacilityConstrained true if facility limits production
         */
        public CapacityPeriod(String periodName, double time, String timeUnit, double maxFacilityRate, String rateUnit, String bottleneckEquipment, double bottleneckUtilization, Map<String, Double> equipmentUtilizations, List<String> nearBottlenecks, boolean isFacilityConstrained) {
            this.periodName = periodName;
            this.time = time;
            this.timeUnit = timeUnit;
            this.maxFacilityRate = maxFacilityRate;
            this.rateUnit = rateUnit;
            this.bottleneckEquipment = bottleneckEquipment;
            this.bottleneckUtilization = bottleneckUtilization;
            this.equipmentUtilizations = new LinkedHashMap<>(equipmentUtilizations);
            this.nearBottlenecks = new ArrayList<>(nearBottlenecks);
            this.isFacilityConstrained = isFacilityConstrained;
        }

        public String getPeriodName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTime() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getTimeUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxFacilityRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getBottleneckEquipment() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBottleneckUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getEquipmentUtilizations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getNearBottlenecks() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFacilityConstrained() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Debottleneck option with cost-benefit analysis.
     *
     * <p>
     * Represents a potential capacity upgrade for a piece of equipment, including the expected production benefit and
     * associated costs.
     */
    public static final class DebottleneckOption implements Serializable, Comparable<DebottleneckOption> {

        private static final long serialVersionUID = 1000L;

        private final String equipmentName;

        private final Class<?> equipmentType;

        private final String description;

        private final double currentCapacity;

        private final double upgradedCapacity;

        private final double currentUtilization;

        private final double incrementalProduction;

        private final String rateUnit;

        private final double capex;

        private final String currency;

        private final double paybackYears;

        private final double npv;

        /**
         * Creates a debottleneck option.
         *
         * @param equipmentName equipment name
         * @param equipmentType equipment class type
         * @param description upgrade description
         * @param currentCapacity current capacity
         * @param upgradedCapacity proposed capacity after upgrade
         * @param currentUtilization current utilization
         * @param incrementalProduction additional production enabled
         * @param rateUnit rate unit
         * @param capex capital expenditure
         * @param currency currency code
         * @param paybackYears simple payback period
         * @param npv net present value of upgrade
         */
        public DebottleneckOption(String equipmentName, Class<?> equipmentType, String description, double currentCapacity, double upgradedCapacity, double currentUtilization, double incrementalProduction, String rateUnit, double capex, String currency, double paybackYears, double npv) {
            this.equipmentName = equipmentName;
            this.equipmentType = equipmentType;
            this.description = description;
            this.currentCapacity = currentCapacity;
            this.upgradedCapacity = upgradedCapacity;
            this.currentUtilization = currentUtilization;
            this.incrementalProduction = incrementalProduction;
            this.rateUnit = rateUnit;
            this.capex = capex;
            this.currency = currency;
            this.paybackYears = paybackYears;
            this.npv = npv;
        }

        public String getEquipmentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Class<?> getEquipmentType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCurrentCapacity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUpgradedCapacity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCurrentUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getIncrementalProduction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapex() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getCurrency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPaybackYears() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNpv() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapacityIncreasePercent() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int compareTo(DebottleneckOption other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Complete facility capacity assessment result.
     *
     * <p>
     * Contains the full capacity analysis including current bottleneck, near-bottlenecks, debottleneck options, and
     * equipment headroom.
     */
    public static final class CapacityAssessment implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final double currentMaxRate;

        private final String rateUnit;

        private final String currentBottleneck;

        private final double bottleneckUtilization;

        private final transient List<UtilizationRecord> utilizationRecords;

        private final List<String> nearBottlenecks;

        private final List<DebottleneckOption> debottleneckOptions;

        private final Map<String, Double> equipmentHeadroom;

        private final boolean feasible;

        /**
         * Creates a capacity assessment.
         *
         * @param currentMaxRate maximum sustainable rate
         * @param rateUnit rate unit
         * @param currentBottleneck bottleneck equipment name
         * @param bottleneckUtilization bottleneck utilization
         * @param utilizationRecords all utilization records
         * @param nearBottlenecks near-bottleneck equipment names
         * @param debottleneckOptions generated debottleneck options
         * @param equipmentHeadroom map of equipment to remaining capacity
         * @param feasible true if a feasible operating point was found
         */
        public CapacityAssessment(double currentMaxRate, String rateUnit, String currentBottleneck, double bottleneckUtilization, List<UtilizationRecord> utilizationRecords, List<String> nearBottlenecks, List<DebottleneckOption> debottleneckOptions, Map<String, Double> equipmentHeadroom, boolean feasible) {
            this.currentMaxRate = currentMaxRate;
            this.rateUnit = rateUnit;
            this.currentBottleneck = currentBottleneck;
            this.bottleneckUtilization = bottleneckUtilization;
            this.utilizationRecords = new ArrayList<>(utilizationRecords);
            this.nearBottlenecks = new ArrayList<>(nearBottlenecks);
            this.debottleneckOptions = new ArrayList<>(debottleneckOptions);
            this.equipmentHeadroom = new LinkedHashMap<>(equipmentHeadroom);
            this.feasible = feasible;
        }

        public double getCurrentMaxRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getCurrentBottleneck() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBottleneckUtilization() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<UtilizationRecord> getUtilizationRecords() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<String> getNearBottlenecks() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<DebottleneckOption> getDebottleneckOptions() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getEquipmentHeadroom() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalPotentialGain() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<DebottleneckOption> getTopOptions(int n) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toMarkdown() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Creates a facility capacity analyzer.
     *
     * @param facility process system representing the surface facility
     */
    public FacilityCapacity(ProcessSystem facility) {
        this.facility = Objects.requireNonNull(facility, "Facility is required");
        this.optimizer = new ProductionOptimizer();
    }

    public CapacityAssessment assess(StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Generates debottleneck options for near-bottleneck equipment.
     *
     * @param baseResult the optimization result containing bottleneck and utilization data
     * @param feedStream the feed stream used for capacity calculations
     * @param lowerBound the lower bound of the rate range
     * @param upperBound the upper bound of the rate range
     * @param rateUnit the unit of measurement for the rate
     * @return list of debottleneck options sorted by NPV (best first)
     */
    private List<DebottleneckOption> generateDebottleneckOptions(OptimizationResult baseResult, StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit) {
        List<DebottleneckOption> options = new ArrayList<>();
        // Start with bottleneck
        if (baseResult.getBottleneck() != null) {
            DebottleneckOption bottleneckOption = createDebottleneckOption(baseResult.getBottleneck(), baseResult, feedStream, lowerBound, upperBound, rateUnit);
            if (bottleneckOption != null) {
                options.add(bottleneckOption);
            }
        }
        // Add near-bottlenecks
        for (UtilizationRecord record : baseResult.getUtilizationRecords()) {
            if (record.getUtilization() >= nearBottleneckThreshold) {
                ProcessEquipmentInterface equipment = findEquipment(record.getEquipmentName());
                if (equipment != null && !equipment.getName().equals(baseResult.getBottleneck() != null ? baseResult.getBottleneck().getName() : "")) {
                    DebottleneckOption option = createDebottleneckOption(equipment, baseResult, feedStream, lowerBound, upperBound, rateUnit);
                    if (option != null) {
                        options.add(option);
                    }
                }
            }
        }
        // Sort by NPV (best first)
        Collections.sort(options);
        return options;
    }

    /**
     * Creates a debottleneck option for a piece of equipment.
     *
     * @param equipment the equipment to evaluate for debottlenecking
     * @param baseResult the baseline optimization result
     * @param feedStream the feed stream to the facility
     * @param lowerBound the lower bound of the rate range
     * @param upperBound the upper bound of the rate range
     * @param rateUnit the unit for production rates
     * @return the debottleneck option, or null if not applicable
     */
    private DebottleneckOption createDebottleneckOption(ProcessEquipmentInterface equipment, OptimizationResult baseResult, StreamInterface feedStream, double lowerBound, double upperBound, String rateUnit) {
        double currentCapacity = equipment.getCapacityMax();
        double currentDuty = equipment.getCapacityDuty();
        double currentUtilization = currentCapacity > 0 ? currentDuty / currentCapacity : 0;
        if (currentCapacity <= 0) {
            // Can't create option without capacity info
            return null;
        }
        // Calculate upgraded capacity
        double upgradedCapacity = currentCapacity * capacityIncreaseFactor;
        // Estimate incremental production
        // Simple estimate: proportional to capacity increase if this is the bottleneck
        double incrementalProduction = 0;
        if (baseResult.getBottleneck() != null && baseResult.getBottleneck().getName().equals(equipment.getName())) {
            // This is the bottleneck - increasing its capacity directly increases throughput
            double capacityRatio = upgradedCapacity / currentCapacity;
            incrementalProduction = baseResult.getOptimalRate() * (capacityRatio - 1);
            // Cap at the potential of the next bottleneck
            incrementalProduction = Math.min(incrementalProduction, upperBound - baseResult.getOptimalRate());
        } else {
            // Not the bottleneck - may enable future debottlenecking
            incrementalProduction = 0;
        }
        // Estimate CAPEX
        double capex = estimateCapex(equipment, currentCapacity, upgradedCapacity);
        String currency = "USD";
        // Calculate simple payback
        // Assuming daily rate
        double annualProductionGain = incrementalProduction * 365.25;
        // Default revenue assumption (e.g., $/bbl or $/Sm3)
        double revenuePerUnit = 50.0;
        double annualRevenue = annualProductionGain * revenuePerUnit;
        double paybackYears = annualRevenue > 0 ? capex / annualRevenue : Double.POSITIVE_INFINITY;
        // Calculate NPV (simplified)
        double discountRate = 0.10;
        int years = 10;
        double npv = calculateSimpleNPV(incrementalProduction, revenuePerUnit, capex, discountRate, years);
        String description = String.format("Increase %s capacity from %.0f to %.0f", equipment.getName(), currentCapacity, upgradedCapacity);
        return new DebottleneckOption(equipment.getName(), equipment.getClass(), description, currentCapacity, upgradedCapacity, currentUtilization, incrementalProduction, rateUnit, capex, currency, paybackYears, npv);
    }

    /**
     * Estimates CAPEX for a capacity upgrade.
     *
     * @param equipment the equipment being upgraded
     * @param currentCapacity the current capacity
     * @param upgradedCapacity the target upgraded capacity
     * @return the estimated capital expenditure in currency units
     */
    private double estimateCapex(ProcessEquipmentInterface equipment, double currentCapacity, double upgradedCapacity) {
        // Check for configured cost factors
        Double costFactor = costFactorsByName.get(equipment.getName());
        if (costFactor == null) {
            costFactor = costFactorsByType.get(equipment.getClass());
        }
        if (costFactor == null) {
            // Default cost factor based on capacity increase
            // Base cost per unit capacity
            costFactor = 100000.0;
        }
        double capacityIncrease = upgradedCapacity - currentCapacity;
        return capacityIncrease * costFactor;
    }

    /**
     * Calculates simplified NPV for a debottleneck investment.
     *
     * @param dailyIncrementalProduction daily incremental production from the upgrade
     * @param revenuePerUnit revenue per unit of production
     * @param capex capital expenditure for the upgrade
     * @param discountRate annual discount rate for NPV calculation
     * @param years number of years for NPV calculation
     * @return the net present value of the investment
     */
    private double calculateSimpleNPV(double dailyIncrementalProduction, double revenuePerUnit, double capex, double discountRate, int years) {
        double annualRevenue = dailyIncrementalProduction * 365.25 * revenuePerUnit;
        double npv = -capex;
        for (int year = 1; year <= years; year++) {
            npv += annualRevenue / Math.pow(1 + discountRate, year);
        }
        return npv;
    }

    /**
     * Finds equipment by name in the facility.
     *
     * @param name the equipment name to search for
     * @return the matching equipment, or null if not found
     */
    private ProcessEquipmentInterface findEquipment(String name) {
        for (ProcessEquipmentInterface equipment : facility.getUnitOperations()) {
            if (equipment.getName().equals(name)) {
                return equipment;
            }
        }
        return null;
    }

    public ScenarioComparisonResult compareDebottleneckScenarios(StreamInterface feedStream, List<DebottleneckOption> options, double lowerBound, double upperBound, String rateUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<CapacityPeriod> analyzeOverFieldLife(ProductionProfile.ProductionForecast forecast, StreamInterface feedStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateDebottleneckNPV(DebottleneckOption option, double productPrice, double opexPerUnit, double discountRate, int yearsOfBenefit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the production optimizer instance.
     *
     * @return optimizer (creates if needed)
     */
    private ProductionOptimizer getOptimizer() {
        if (optimizer == null) {
            optimizer = new ProductionOptimizer();
        }
        return optimizer;
    }

    public ProcessSystem getFacility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNearBottleneckThreshold(double threshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNearBottleneckThreshold() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCapacityIncreaseFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCostFactorForType(Class<?> equipmentType, double costPerUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCostFactorForName(String equipmentName, double costPerUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
