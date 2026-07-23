package neqsim.process.costestimation.topsides;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import neqsim.process.costestimation.CostEstimateBasis;
import neqsim.process.costestimation.CostEstimateResult;
import neqsim.process.costestimation.EstimateClass;
import neqsim.process.costestimation.MaterialTakeOffItem;
import neqsim.process.costestimation.ProcessCostEstimate;
import neqsim.process.costestimation.ProcessCostEstimate.EquipmentCostSummary;
import neqsim.process.processmodel.ProcessSystem;

/**
 * Offshore topsides facility cost estimator built on the standard NeqSim process cost rollup.
 *
 * <p>
 * The estimator keeps the existing equipment-specific correlations unchanged and adds a facility layer for topsides
 * modules, bulk materials, module integration, offshore installation, hook-up, commissioning, project costs, and scope
 * quality flags. The result is intended for Class 5 to Class 3 study and pre-FEED work unless replaced by vendor quotes
 * and detailed material take-off.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class TopsidesFacilityCostEstimator implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Facility configuration used for topsides factors.
     */
    public enum FacilityType {

        /**
         * Fixed offshore platform topsides.
         */
        FIXED_PLATFORM("Fixed platform", 0.18, 0.20, 0.12, 0.90, 0.18),
        /**
         * Floating production storage and offloading topsides.
         */
        FPSO("FPSO", 0.22, 0.14, 0.10, 0.70, 0.22),
        /**
         * Semi-submersible or tension-leg-platform topsides.
         */
        SEMI_SUBMERSIBLE("Semi-submersible", 0.24, 0.18, 0.12, 0.80, 0.22),
        /**
         * Onshore processing facility.
         */
        ONSHORE("Onshore", 0.08, 0.02, 0.04, 0.35, 0.25),
        /**
         * Brownfield host tie-in or modification scope.
         */
        BROWNFIELD_TIE_IN("Brownfield tie-in", 0.26, 0.12, 0.20, 0.45, 0.12);

        private final String displayName;

        private final double moduleIntegrationFactor;

        private final double installationFactor;

        private final double hookUpFactor;

        private final double structuralWeightFactor;

        private final double utilityOffsiteFactor;

        /**
         * Creates a facility-type factor set.
         *
         * @param displayName display name
         * @param moduleIntegrationFactor module integration fraction of process module cost
         * @param installationFactor offshore installation fraction of direct field cost
         * @param hookUpFactor hook-up and commissioning fraction of direct field cost
         * @param structuralWeightFactor structural steel weight fraction of equipment dry weight
         * @param utilityOffsiteFactor utility and offsite allowance fraction of process module cost
         */
        FacilityType(String displayName, double moduleIntegrationFactor, double installationFactor, double hookUpFactor, double structuralWeightFactor, double utilityOffsiteFactor) {
            this.displayName = displayName;
            this.moduleIntegrationFactor = moduleIntegrationFactor;
            this.installationFactor = installationFactor;
            this.hookUpFactor = hookUpFactor;
            this.structuralWeightFactor = structuralWeightFactor;
            this.utilityOffsiteFactor = utilityOffsiteFactor;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getModuleIntegrationFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInstallationFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHookUpFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getStructuralWeightFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUtilityOffsiteFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Project execution context used for brownfield and congestion factors.
     */
    public enum ProjectContext {

        /**
         * New topsides facility with normal integration scope.
         */
        GREENFIELD("Greenfield", 1.00),
        /**
         * Brownfield modification on an existing facility.
         */
        BROWNFIELD_MODIFICATION("Brownfield modification", 1.35),
        /**
         * Tie-in to an existing host facility.
         */
        HOST_TIE_IN("Host tie-in", 1.50);

        private final String displayName;

        private final double congestionFactor;

        /**
         * Creates a project-context descriptor.
         *
         * @param displayName display name
         * @param congestionFactor brownfield or congestion multiplier
         */
        ProjectContext(String displayName, double congestionFactor) {
            this.displayName = displayName;
            this.congestionFactor = congestionFactor;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCongestionFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private ProcessSystem processSystem;

    private ProcessCostEstimate processCostEstimate;

    private FacilityType facilityType = FacilityType.FIXED_PLATFORM;

    private ProjectContext projectContext = ProjectContext.GREENFIELD;

    private CostEstimateBasis estimateBasis = new CostEstimateBasis().setDataSource("topsides-factored-mto").setNotes("Topsides facility estimate derived from NeqSim equipment costs plus module and bulk allowances.");

    private double pipingBulkFactor = 0.25;

    private double electricalInstrumentationFactor = 0.16;

    private double insulationPaintFireproofingFactor = 0.06;

    private double hvacTelecomSafetyFactor = 0.08;

    private double engineeringProcurementFactor = 0.14;

    private double constructionManagementFactor = 0.06;

    private double projectContingencyFactor = 0.15;

    private double ownerCostFactor = 0.10;

    private boolean includeUtilitiesAndOffsites = true;

    /**
     * Creates an empty topsides estimator.
     */
    public TopsidesFacilityCostEstimator() {
    }

    /**
     * Creates a topsides estimator for a process system.
     *
     * @param processSystem process system representing the topsides scope
     */
    public TopsidesFacilityCostEstimator(ProcessSystem processSystem) {
        this.processSystem = processSystem;
    }

    /**
     * Creates a topsides estimator for an already calculated process cost estimate.
     *
     * @param processCostEstimate process cost estimate to reuse
     */
    public TopsidesFacilityCostEstimator(ProcessCostEstimate processCostEstimate) {
        this.processCostEstimate = processCostEstimate;
    }

    public TopsidesFacilityCostEstimator setProcessSystem(ProcessSystem processSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setProcessCostEstimate(ProcessCostEstimate processCostEstimate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setFacilityType(FacilityType facilityType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FacilityType getFacilityType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setProjectContext(ProjectContext projectContext) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProjectContext getProjectContext() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setEstimateBasis(CostEstimateBasis estimateBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateBasis getEstimateBasis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setEstimateClass(EstimateClass estimateClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setLocationFactor(double locationFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setPipingBulkFactor(double pipingBulkFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setElectricalInstrumentationFactor(double electricalInstrumentationFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TopsidesFacilityCostEstimator setIncludeUtilitiesAndOffsites(boolean includeUtilitiesAndOffsites) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateResult estimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Resolves or calculates the process cost estimate.
     *
     * @return process cost estimate, or {@code null} when no process is available
     */
    private ProcessCostEstimate resolveProcessCostEstimate() {
        ProcessCostEstimate resolved = processCostEstimate;
        if (resolved == null && processSystem != null) {
            resolved = new ProcessCostEstimate(processSystem);
            processCostEstimate = resolved;
        }
        if (resolved != null) {
            resolved.setLocationFactor(estimateBasis.getLocationFactor());
            resolved.calculateAllCosts();
        }
        return resolved;
    }

    /**
     * Resolves a display name for the estimate.
     *
     * @param processCost process cost estimate
     * @return estimate name
     */
    private String resolveEstimateName(ProcessCostEstimate processCost) {
        if (processSystem != null && processSystem.getName() != null && !processSystem.getName().trim().isEmpty()) {
            return processSystem.getName() + " Topsides";
        }
        if (processCost != null) {
            return "Topsides Facility";
        }
        return "Unspecified Topsides Facility";
    }

    /**
     * Adds module costs to the result capital stack.
     *
     * @param result estimate result
     * @param moduleCosts module-cost map
     */
    private void addModuleCapitalCosts(CostEstimateResult result, Map<String, Double> moduleCosts) {
        for (Map.Entry<String, Double> entry : moduleCosts.entrySet()) {
            result.addCapitalCostBreakdown("module." + normalizeKey(entry.getKey()), entry.getValue());
        }
    }

    /**
     * Adds scope and quality flags based on the estimate basis.
     *
     * @param result estimate result
     * @param processModuleCost process module cost in USD
     * @param equipmentWeight equipment dry weight in kg
     */
    private void addScopeQualityFlags(CostEstimateResult result, double processModuleCost, double equipmentWeight) {
        result.addQualityFlag("Facility type factor set: " + facilityType.getDisplayName());
        result.addQualityFlag("Project context factor set: " + projectContext.getDisplayName());
        if (processModuleCost <= 0.0) {
            result.addQualityFlag("No positive topsides process module cost was calculated.");
        }
        if (equipmentWeight <= 0.0) {
            result.addQualityFlag("No positive equipment dry weight was available; bulk MTO weights are allowance based.");
        }
        if (includeUtilitiesAndOffsites) {
            result.addQualityFlag("Utilities and offsites are factor allowances unless explicit utility modules are included.");
        }
        if (!ProjectContext.GREENFIELD.equals(projectContext)) {
            result.addQualityFlag("Brownfield or host tie-in congestion factor applied; verify with site-specific survey data.");
        }
        if (estimateBasis.getEstimateClass().getClassNumber() > EstimateClass.CLASS_3.getClassNumber()) {
            result.addQualityFlag("Estimate is not a detailed Class 1-3 vendor or firm-quantity estimate.");
        }
    }

    /**
     * Classifies an equipment summary into a topsides module.
     *
     * @param summary equipment cost summary
     * @return module name
     */
    private String classifyModule(EquipmentCostSummary summary) {
        String type = summary.getType();
        if (type == null) {
            return "Miscellaneous Process Packages";
        }
        if (type.contains("Compressor") || type.contains("Expander")) {
            return "Compression and Rotating Equipment";
        }
        if (type.contains("Pump")) {
            return "Pumping and Utility Packages";
        }
        if (type.contains("Heat Exchanger")) {
            return "Heat Transfer and Cooling";
        }
        if (type.contains("Valve") || type.contains("Piping") || type.contains("Pipeline")) {
            return "Piping and Flow Control";
        }
        if (type.contains("Column") || type.contains("Vessel") || type.contains("Tank")) {
            return "Separation and Treatment Modules";
        }
        return "Miscellaneous Process Packages";
    }

    /**
     * Checks whether an equipment summary is outside the topsides scope.
     *
     * @param summary equipment cost summary
     * @return true if the item should be excluded from topsides module costs
     */
    private boolean isExcludedFromTopsides(EquipmentCostSummary summary) {
        String type = summary.getType();
        return type != null && (type.contains("Well") || type.contains("Reservoir"));
    }

    /**
     * Adds a value to a double map.
     *
     * @param map target map
     * @param key map key
     * @param value value to add
     */
    private void addToMap(Map<String, Double> map, String key, double value) {
        Double current = map.get(key);
        if (current == null) {
            current = 0.0;
        }
        map.put(key, current + value);
    }

    /**
     * Normalizes a label to a simple camel-style map key.
     *
     * @param label input label
     * @return normalized key
     */
    private String normalizeKey(String label) {
        if (label == null || label.trim().isEmpty()) {
            return "unknown";
        }
        String[] parts = label.split("[^A-Za-z0-9]+");
        List<String> cleaned = new ArrayList<String>();
        for (String part : parts) {
            if (part != null && !part.isEmpty()) {
                cleaned.add(part);
            }
        }
        if (cleaned.isEmpty()) {
            return "unknown";
        }
        StringBuilder builder = new StringBuilder(cleaned.get(0).substring(0, 1).toLowerCase() + cleaned.get(0).substring(1));
        for (int partIndex = 1; partIndex < cleaned.size(); partIndex++) {
            String part = cleaned.get(partIndex);
            builder.append(part.substring(0, 1).toUpperCase()).append(part.substring(1));
        }
        return builder.toString();
    }

    /**
     * Clamps a factor to non-negative values.
     *
     * @param value input value
     * @return non-negative value
     */
    private double clampNonNegative(double value) {
        return Math.max(0.0, value);
    }
}
