package neqsim.process.util.fielddevelopment;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import neqsim.process.equipment.reservoir.SimpleReservoir;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.util.optimizer.ProductionOptimizer;

/**
 * Schedules well interventions, workovers, and tracks well availability.
 *
 * <p>
 * This class provides comprehensive well scheduling capabilities including:
 * <ul>
 * <li>Well status and availability tracking</li>
 * <li>Intervention and workover scheduling</li>
 * <li>Production impact analysis</li>
 * <li>Schedule optimization to minimize deferred production</li>
 * <li>Rig/vessel constraint handling</li>
 * <li>Gantt chart generation for visualization</li>
 * </ul>
 *
 * <h2>Well Status Model</h2>
 * <p>
 * Each well can be in one of several states that affect its contribution to total production:
 * <ul>
 * <li>{@link WellStatus#PRODUCING} - Well is online and producing</li>
 * <li>{@link WellStatus#SHUT_IN} - Well is temporarily shut in</li>
 * <li>{@link WellStatus#WORKOVER} - Well is undergoing intervention</li>
 * <li>{@link WellStatus#WAITING_ON_WEATHER} - Operations delayed by weather</li>
 * <li>{@link WellStatus#DRILLING} - New well being drilled</li>
 * <li>{@link WellStatus#PLUGGED} - Well permanently abandoned</li>
 * </ul>
 *
 * <h2>Intervention Planning</h2>
 * <p>
 * Interventions are scheduled activities that temporarily take a well offline but may improve its performance
 * afterward. The scheduler calculates:
 * <ul>
 * <li>Deferred production during intervention</li>
 * <li>Expected production gain after intervention</li>
 * <li>Net present value of the intervention</li>
 * <li>Optimal timing considering rig availability</li>
 * </ul>
 *
 * <h2>Integration with Facility Model</h2>
 * <p>
 * When a {@link ProcessSystem} is provided, the scheduler accounts for facility bottlenecks. This ensures that:
 * <ul>
 * <li>Production is capped at facility capacity even when well potential exceeds it</li>
 * <li>Interventions on non-bottleneck wells may not increase total production</li>
 * <li>Optimal scheduling prioritizes interventions that relieve constraints</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 *
 * <pre>{@code
 * WellScheduler scheduler = new WellScheduler(reservoir, facility);
 *
 * // Add wells with their current potential
 * scheduler.addWell("Well-A", 5000.0, "Sm3/day");
 * scheduler.addWell("Well-B", 4000.0, "Sm3/day");
 * scheduler.addWell("Well-C", 3000.0, "Sm3/day");
 *
 * // Schedule interventions
 * scheduler.scheduleIntervention(Intervention.builder("Well-A").type(InterventionType.COILED_TUBING)
 *     .startDate(LocalDate.of(2024, 6, 15)).durationDays(5).expectedGain(0.15) // 15%
 *     // improvement
 *     .cost(500000, "USD").build());
 *
 * // Optimize the schedule
 * ScheduleResult result = scheduler.optimizeSchedule(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31), 1); // max 1
 * // concurrent
 * // intervention
 *
 * System.out.println("Total deferred: " + result.getTotalDeferredProduction());
 * System.out.println("Total gain: " + result.getTotalProductionGain());
 * System.out.println(result.toGanttMarkdown());
 * }</pre>
 *
 * @author ESOL
 * @version 1.0
 * @see ProductionOptimizer
 * @see SimpleReservoir
 */
public class WellScheduler implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Days per year for calculations.
     */
    private static final double DAYS_PER_YEAR = 365.25;

    /**
     * Reservoir model (may be null).
     */
    private final SimpleReservoir reservoir;

    /**
     * Surface facility process system (may be null).
     */
    private final ProcessSystem facility;

    /**
     * Map of well names to well records.
     */
    private final Map<String, WellRecord> wells;

    /**
     * Default rate unit for wells.
     */
    private String defaultRateUnit = "Sm3/day";

    /**
     * Well operational status.
     *
     * <p>
     * Defines the possible states a well can be in during field operations. The status affects both production
     * contribution and intervention scheduling.
     */
    public enum WellStatus {

        /**
         * Well is producing at its current potential.
         */
        PRODUCING("Producing", true),
        /**
         * Well is temporarily shut in (no production).
         */
        SHUT_IN("Shut-in", false),
        /**
         * Well is undergoing intervention/workover.
         */
        WORKOVER("Workover", false),
        /**
         * Operations delayed waiting for weather window.
         */
        WAITING_ON_WEATHER("WoW", false),
        /**
         * Well is being drilled (not yet completed).
         */
        DRILLING("Drilling", false),
        /**
         * Well is permanently plugged and abandoned.
         */
        PLUGGED("P&A", false);

        private final String displayName;

        private final boolean isProducing;

        WellStatus(String displayName, boolean isProducing) {
            this.displayName = displayName;
            this.isProducing = isProducing;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isProducing() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Types of well interventions.
     *
     * <p>
     * Each intervention type has typical duration ranges and cost factors that can be used for planning purposes.
     */
    public enum InterventionType {

        /**
         * Coiled tubing intervention for cleanout, stimulation, or logging. Typical duration: 2-7 days.
         */
        COILED_TUBING("Coiled Tubing", 2, 7),
        /**
         * Wireline operations for logging, perforation, or plug setting. Typical duration: 1-3 days.
         */
        WIRELINE("Wireline", 1, 3),
        /**
         * Hydraulic workover without rig. Typical duration: 5-15 days.
         */
        HYDRAULIC_WORKOVER("HWO", 5, 15),
        /**
         * Full rig workover for major repairs or recompletions. Typical duration: 15-45 days.
         */
        RIG_WORKOVER("Rig Workover", 15, 45),
        /**
         * Well stimulation (acidizing, fracturing). Typical duration: 3-10 days.
         */
        STIMULATION("Stimulation", 3, 10),
        /**
         * Artificial lift system installation (ESP, gas lift). Typical duration: 5-20 days.
         */
        ARTIFICIAL_LIFT_INSTALL("AL Install", 5, 20),
        /**
         * Water or gas shut-off treatment. Typical duration: 3-7 days.
         */
        WATER_SHUT_OFF("WSO", 3, 7),
        /**
         * Scale or wax treatment. Typical duration: 2-5 days.
         */
        SCALE_TREATMENT("Scale Treatment", 2, 5),
        /**
         * Plug and abandon operations. Typical duration: 10-30 days.
         */
        PLUG_AND_ABANDON("P&A", 10, 30);

        private final String displayName;

        private final int minDurationDays;

        private final int maxDurationDays;

        InterventionType(String displayName, int minDays, int maxDays) {
            this.displayName = displayName;
            this.minDurationDays = minDays;
            this.maxDurationDays = maxDays;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMinDurationDays() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getMaxDurationDays() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Scheduled intervention record.
     *
     * <p>
     * Represents a planned well intervention with timing, cost, and expected outcome information.
     */
    public static final class Intervention implements Serializable, Comparable<Intervention> {

        private static final long serialVersionUID = 1000L;

        private final String wellName;

        private final InterventionType type;

        private final LocalDate startDate;

        private final int durationDays;

        private final double expectedProductionGain;

        private final double cost;

        private final String currency;

        private final String description;

        private final int priority;

        private Intervention(Builder builder) {
            this.wellName = builder.wellName;
            this.type = builder.type;
            this.startDate = builder.startDate;
            this.durationDays = builder.durationDays;
            this.expectedProductionGain = builder.expectedProductionGain;
            this.cost = builder.cost;
            this.currency = builder.currency;
            this.description = builder.description;
            this.priority = builder.priority;
        }

        public static Builder builder(String wellName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getWellName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public InterventionType getType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LocalDate getStartDate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getDurationDays() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public LocalDate getEndDate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getExpectedProductionGain() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCost() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getCurrency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getPriority() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean overlaps(LocalDate rangeStart, LocalDate rangeEnd) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isActiveOn(LocalDate date) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int compareTo(Intervention other) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Builder for creating Intervention instances.
         */
        public static final class Builder {

            private final String wellName;

            private InterventionType type = InterventionType.COILED_TUBING;

            private LocalDate startDate = LocalDate.now();

            private int durationDays = 5;

            private double expectedProductionGain = 0.0;

            private double cost = 0.0;

            private String currency = "USD";

            private String description = null;

            private int priority = 5;

            private Builder(String wellName) {
                this.wellName = Objects.requireNonNull(wellName, "Well name is required");
            }

            public Builder type(InterventionType type) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder startDate(LocalDate startDate) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder durationDays(int durationDays) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder expectedGain(double gain) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder cost(double cost, String currency) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder description(String description) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Builder priority(int priority) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            public Intervention build() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }
    }

    /**
     * Well record for availability and production tracking.
     *
     * <p>
     * Maintains the complete history of a well's status and production, along with scheduled interventions.
     */
    public static final class WellRecord implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String wellName;

        private final Map<LocalDate, WellStatus> statusHistory;

        private final Map<LocalDate, Double> productionHistory;

        private final List<Intervention> scheduledInterventions;

        private double currentPotential;

        private double originalPotential;

        private String rateUnit;

        private WellStatus currentStatus;

        /**
         * Creates a new well record.
         *
         * @param wellName well identifier
         * @param initialPotential initial production potential
         * @param rateUnit rate unit
         */
        public WellRecord(String wellName, double initialPotential, String rateUnit) {
            this.wellName = wellName;
            this.currentPotential = initialPotential;
            this.originalPotential = initialPotential;
            this.rateUnit = rateUnit;
            this.currentStatus = WellStatus.PRODUCING;
            this.statusHistory = new LinkedHashMap<>();
            this.productionHistory = new LinkedHashMap<>();
            this.scheduledInterventions = new ArrayList<>();
        }

        public String getWellName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCurrentPotential() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setCurrentPotential(double potential) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOriginalPotential() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public WellStatus getCurrentStatus() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setStatus(WellStatus status, LocalDate date) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public WellStatus getStatusOn(LocalDate date) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Intervention> getScheduledInterventions() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void addIntervention(Intervention intervention) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void recordProduction(LocalDate date, double rate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calculateAvailability(LocalDate startDate, LocalDate endDate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Intervention> getInterventionsInRange(LocalDate startDate, LocalDate endDate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Schedule optimization result.
     *
     * <p>
     * Contains the complete optimized schedule and associated metrics including deferred production, production gains,
     * and facility utilization.
     */
    public static final class ScheduleResult implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final List<Intervention> optimizedSchedule;

        private final Map<String, Double> wellUptime;

        private final double totalDeferredProduction;

        private final double totalProductionGain;

        private final Map<LocalDate, Double> dailyFacilityRate;

        private final Map<LocalDate, String> dailyBottleneck;

        private final double overallAvailability;

        private final String rateUnit;

        /**
         * Creates a schedule result.
         *
         * @param optimizedSchedule list of scheduled interventions
         * @param wellUptime map of well name to uptime fraction
         * @param totalDeferredProduction production lost during interventions
         * @param totalProductionGain production gained from interventions
         * @param dailyFacilityRate daily total production rates
         * @param dailyBottleneck daily bottleneck equipment
         * @param overallAvailability overall system availability
         * @param rateUnit rate unit for production values
         */
        public ScheduleResult(List<Intervention> optimizedSchedule, Map<String, Double> wellUptime, double totalDeferredProduction, double totalProductionGain, Map<LocalDate, Double> dailyFacilityRate, Map<LocalDate, String> dailyBottleneck, double overallAvailability, String rateUnit) {
            this.optimizedSchedule = new ArrayList<>(optimizedSchedule);
            this.wellUptime = new HashMap<>(wellUptime);
            this.totalDeferredProduction = totalDeferredProduction;
            this.totalProductionGain = totalProductionGain;
            this.dailyFacilityRate = dailyFacilityRate != null ? new LinkedHashMap<>(dailyFacilityRate) : new LinkedHashMap<>();
            this.dailyBottleneck = dailyBottleneck != null ? new LinkedHashMap<>(dailyBottleneck) : new LinkedHashMap<>();
            this.overallAvailability = overallAvailability;
            this.rateUnit = rateUnit;
        }

        public List<Intervention> getOptimizedSchedule() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getWellUptime() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalDeferredProduction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTotalProductionGain() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<LocalDate, Double> getDailyFacilityRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<LocalDate, String> getDailyBottleneck() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOverallAvailability() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getNetProductionImpact() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toGanttMarkdown() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toMarkdownTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Creates a well scheduler without reservoir or facility models.
     */
    public WellScheduler() {
        this(null, null);
    }

    /**
     * Creates a well scheduler with reservoir and facility models.
     *
     * @param reservoir reservoir model for production tracking
     * @param facility surface facility for bottleneck analysis
     */
    public WellScheduler(SimpleReservoir reservoir, ProcessSystem facility) {
        this.reservoir = reservoir;
        this.facility = facility;
        this.wells = new LinkedHashMap<>();
    }

    public WellRecord addWell(String name, double initialPotential, String rateUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WellRecord getWell(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.Collection<WellRecord> getAllWells() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void scheduleIntervention(Intervention intervention) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Intervention> getAllInterventions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ScheduleResult optimizeSchedule(LocalDate startDate, LocalDate endDate, int maxConcurrentInterventions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Counts concurrent interventions on a specific date.
     *
     * @param interventions list of interventions to check
     * @param date the date to check for concurrency
     * @return the count of concurrent interventions on the specified date
     */
    private long countConcurrentOnDate(List<Intervention> interventions, LocalDate date) {
        return interventions.stream().filter(i -> i.isActiveOn(date)).count();
    }

    public double calculateSystemAvailability(LocalDate startDate, LocalDate endDate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalPotentialOn(LocalDate date) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SimpleReservoir getReservoir() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem getFacility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDefaultRateUnit(String rateUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
