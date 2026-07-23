package neqsim.process.safety.esd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import neqsim.process.operations.OperationalTagBinding;
import neqsim.process.operations.OperationalTagMap;
import neqsim.process.safety.ProcessSafetyScenario;

/**
 * Configuration for one emergency shutdown dynamic test.
 *
 * <p>
 * A plan combines the process disturbance, enabled and triggered logic sequences, monitored tagreader or automation
 * signals, document references, and acceptance criteria. It is intentionally plant-agnostic so public NeqSim models can
 * use logical tags while private historian tag names stay in the {@link OperationalTagMap} supplied by the caller.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public final class EmergencyShutdownTestPlan implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final ProcessSafetyScenario scenario;

    private final double durationSeconds;

    private final double timeStepSeconds;

    private final double triggerTimeSeconds;

    private final boolean initializeSteadyState;

    private final OperationalTagMap tagMap;

    private final Map<String, Double> fieldData;

    private final List<EmergencyShutdownTestCriterion> criteria;

    private final List<String> enabledLogicNames;

    private final List<String> triggerLogicNames;

    private final Set<String> monitoredLogicalTags;

    private final Map<String, String> monitoredUnits;

    private final List<String> evidenceReferences;

    private final List<String> standardReferences;

    private final double defaultFieldComparisonToleranceFraction;

    /**
     * Creates a test plan from a builder.
     *
     * @param builder populated builder
     */
    private EmergencyShutdownTestPlan(Builder builder) {
        name = requireText(builder.name, "name");
        scenario = builder.scenario;
        durationSeconds = requirePositive(builder.durationSeconds, "durationSeconds");
        timeStepSeconds = requirePositive(builder.timeStepSeconds, "timeStepSeconds");
        triggerTimeSeconds = Math.max(0.0, builder.triggerTimeSeconds);
        initializeSteadyState = builder.initializeSteadyState;
        tagMap = builder.tagMap == null ? new OperationalTagMap() : builder.tagMap;
        fieldData = Collections.unmodifiableMap(new LinkedHashMap<String, Double>(builder.fieldData));
        criteria = Collections.unmodifiableList(new ArrayList<EmergencyShutdownTestCriterion>(builder.criteria));
        enabledLogicNames = Collections.unmodifiableList(new ArrayList<String>(builder.enabledLogicNames));
        triggerLogicNames = Collections.unmodifiableList(new ArrayList<String>(builder.triggerLogicNames));
        monitoredLogicalTags = Collections.unmodifiableSet(collectMonitoredTags(builder));
        monitoredUnits = Collections.unmodifiableMap(collectMonitorUnits(builder));
        evidenceReferences = Collections.unmodifiableList(new ArrayList<String>(builder.evidenceReferences));
        standardReferences = Collections.unmodifiableList(new ArrayList<String>(builder.standardReferences));
        defaultFieldComparisonToleranceFraction = Math.max(0.0, builder.defaultFieldComparisonToleranceFraction);
    }

    public static Builder builder(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyScenario getScenario() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDurationSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTimeStepSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTriggerTimeSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInitializeSteadyState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationalTagMap getTagMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getFieldData() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<EmergencyShutdownTestCriterion> getCriteria() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getEnabledLogicNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getTriggerLogicNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Set<String> getMonitoredLogicalTags() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getMonitoredUnits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getEvidenceReferences() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getStandardReferences() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDefaultFieldComparisonToleranceFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Collects all monitored tags from explicit monitors, criteria, and tag bindings.
     *
     * @param builder source builder
     * @return monitored tag set
     */
    private static Set<String> collectMonitoredTags(Builder builder) {
        Set<String> tags = new LinkedHashSet<String>(builder.monitoredLogicalTags);
        if (builder.tagMap != null) {
            for (OperationalTagBinding binding : builder.tagMap.getBindings()) {
                tags.add(binding.getLogicalTag());
            }
        }
        for (EmergencyShutdownTestCriterion criterion : builder.criteria) {
            if (!criterion.getLogicalTag().isEmpty()) {
                tags.add(criterion.getLogicalTag());
            }
        }
        return tags;
    }

    /**
     * Collects monitor units from tag bindings and criteria.
     *
     * @param builder source builder
     * @return unit map
     */
    private static Map<String, String> collectMonitorUnits(Builder builder) {
        Map<String, String> units = new LinkedHashMap<String, String>(builder.monitoredUnits);
        if (builder.tagMap != null) {
            for (OperationalTagBinding binding : builder.tagMap.getBindings()) {
                if (!binding.getUnit().isEmpty()) {
                    units.put(binding.getLogicalTag(), binding.getUnit());
                }
            }
        }
        for (EmergencyShutdownTestCriterion criterion : builder.criteria) {
            if (!criterion.getLogicalTag().isEmpty() && !criterion.getUnit().isEmpty()) {
                units.put(criterion.getLogicalTag(), criterion.getUnit());
            }
        }
        return units;
    }

    /**
     * Requires a positive numeric value.
     *
     * @param value value to validate
     * @param fieldName field name for error messages
     * @return validated value
     */
    private static double requirePositive(double value, String fieldName) {
        if (value <= 0.0 || Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    /**
     * Requires a non-empty text value.
     *
     * @param text text value
     * @param fieldName field name for error messages
     * @return trimmed text
     */
    private static String requireText(String text, String fieldName) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        return value;
    }

    /**
     * Builder for {@link EmergencyShutdownTestPlan}.
     */
    public static final class Builder {

        private final String name;

        private ProcessSafetyScenario scenario;

        private double durationSeconds = 60.0;

        private double timeStepSeconds = 1.0;

        private double triggerTimeSeconds = 0.0;

        private boolean initializeSteadyState = true;

        private OperationalTagMap tagMap = new OperationalTagMap();

        private final Map<String, Double> fieldData = new LinkedHashMap<String, Double>();

        private final List<EmergencyShutdownTestCriterion> criteria = new ArrayList<EmergencyShutdownTestCriterion>();

        private final List<String> enabledLogicNames = new ArrayList<String>();

        private final List<String> triggerLogicNames = new ArrayList<String>();

        private final Set<String> monitoredLogicalTags = new LinkedHashSet<String>();

        private final Map<String, String> monitoredUnits = new LinkedHashMap<String, String>();

        private final List<String> evidenceReferences = new ArrayList<String>();

        private final List<String> standardReferences = new ArrayList<String>();

        private double defaultFieldComparisonToleranceFraction = 0.05;

        /**
         * Creates a builder.
         *
         * @param name plan name
         */
        private Builder(String name) {
            this.name = name;
        }

        public Builder scenario(ProcessSafetyScenario scenario) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder duration(double durationSeconds) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder timeStep(double timeStepSeconds) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder triggerTime(double triggerTimeSeconds) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder initializeSteadyState(boolean initializeSteadyState) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder tagMap(OperationalTagMap tagMap) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fieldData(String tag, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder fieldData(Map<String, Double> values) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder criterion(EmergencyShutdownTestCriterion criterion) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder enableLogic(String logicName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder triggerLogic(String logicName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder monitor(String logicalTag, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder evidenceReference(String evidenceReference) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder standardReference(String standardReference) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder defaultFieldComparisonTolerance(double toleranceFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EmergencyShutdownTestPlan build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Adds non-empty text to a list.
         *
         * @param target target list
         * @param value text value
         */
        private static void addText(List<String> target, String value) {
            if (value != null && !value.trim().isEmpty()) {
                target.add(value.trim());
            }
        }
    }
}
