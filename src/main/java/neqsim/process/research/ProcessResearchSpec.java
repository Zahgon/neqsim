package neqsim.process.research;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Input specification for a process research run.
 *
 * <p>
 * The specification describes feed composition, desired products, allowed unit operations, reaction options,
 * candidate-count limits, and optimization variables. It is intentionally declarative so callers can generate the same
 * process candidates from Java, Python, notebooks, or web APIs.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ProcessResearchSpec {

    /**
     * Objective used by the default candidate ranker.
     */
    public enum Objective {

        /**
         * Maximize weighted product flow and purity.
         */
        MAXIMIZE_PRODUCT,
        /**
         * Minimize energy use; currently applied as a secondary penalty.
         */
        MINIMIZE_ENERGY,
        /**
         * Maximize the combined weighted score.
         */
        MAXIMIZE_SCORE
    }

    private String name = "process research";

    private String fluidModel = "SRK";

    private String mixingRule = "classic";

    private String feedMaterialName = "feed";

    private double feedTemperatureK = 298.15;

    private double feedPressureBara = 50.0;

    private double feedFlowRate = 10000.0;

    private String feedFlowUnit = "kg/hr";

    private int maxCandidates = 20;

    private int maxOptimizationCases = 81;

    private int maxSynthesisDepth = 4;

    private boolean evaluateCandidates = true;

    private boolean enableFeasibilityPruning = true;

    private boolean includeSynthesisLibrary = false;

    private boolean includeHeatIntegration = false;

    private boolean includeCostEstimate = false;

    private boolean includeEmissionEstimate = false;

    private double heatIntegrationDeltaTMinC = 10.0;

    private Objective objective = Objective.MAXIMIZE_PRODUCT;

    private ScoringWeights scoringWeights = new ScoringWeights();

    private SynthesisConstraints synthesisConstraints = new SynthesisConstraints();

    private EconomicAssumptions economicAssumptions = new EconomicAssumptions();

    private final Map<String, Double> feedComponents = new LinkedHashMap<>();

    private final List<MaterialNode> materialNodes = new ArrayList<>();

    private final List<ProductTarget> productTargets = new ArrayList<>();

    private final List<String> allowedUnitTypes = new ArrayList<>();

    private final List<OperationOption> operationOptions = new ArrayList<>();

    private final List<ReactionOption> reactionOptions = new ArrayList<>();

    private final List<DecisionVariable> decisionVariables = new ArrayList<>();

    private final List<RobustnessScenario> robustnessScenarios = new ArrayList<>();

    /**
     * Creates an empty process research specification.
     */
    public ProcessResearchSpec() {
    }

    public static Builder builder() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFluidModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFeedMaterialName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFeedFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFeedFlowUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxCandidates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxOptimizationCases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxSynthesisDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEvaluateCandidates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFeasibilityPruningEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeSynthesisLibrary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeHeatIntegration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeCostEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeEmissionEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatIntegrationDeltaTMinC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Objective getObjective() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ScoringWeights getScoringWeights() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SynthesisConstraints getSynthesisConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicAssumptions getEconomicAssumptions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getFeedComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<MaterialNode> getMaterialNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ProductTarget> getProductTargets() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAllowedUnitTypes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<OperationOption> getOperationOptions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ReactionOption> getReactionOptions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<DecisionVariable> getDecisionVariables() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<RobustnessScenario> getRobustnessScenarios() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean allowsUnitType(String unitType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Product target used for candidate scoring.
     */
    public static class ProductTarget {

        private final String name;

        private String componentName;

        private String materialName;

        private String streamRole = "product";

        private String streamReference;

        private double minPurity = 0.0;

        private double minFlowRate = 0.0;

        private double weight = 1.0;

        /**
         * Creates a product target.
         *
         * @param name target name; must be non-empty
         */
        public ProductTarget(String name) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Product target name cannot be empty");
            }
            this.name = name;
        }

        public ProductTarget setComponentName(String componentName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProductTarget setMaterialName(String materialName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProductTarget setStreamRole(String streamRole) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProductTarget setStreamReference(String streamReference) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProductTarget setMinPurity(double minPurity) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProductTarget setMinFlowRate(double minFlowRate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProductTarget setWeight(double weight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getComponentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getMaterialName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getStreamRole() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getStreamReference() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMinPurity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMinFlowRate() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Continuous decision variable for per-candidate optimization.
     */
    public static class DecisionVariable {

        private final String equipmentName;

        private final String propertyName;

        private final double lowerBound;

        private final double upperBound;

        private final String unit;

        private int gridLevels = 3;

        /**
         * Creates a decision variable.
         *
         * @param equipmentName equipment name in the generated candidate
         * @param propertyName property setter name without the set prefix
         * @param lowerBound lower bound
         * @param upperBound upper bound
         * @param unit unit string accepted by the equipment setter
         */
        public DecisionVariable(String equipmentName, String propertyName, double lowerBound, double upperBound, String unit) {
            this.equipmentName = equipmentName;
            this.propertyName = propertyName;
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
            this.unit = unit;
        }

        public DecisionVariable setGridLevels(int gridLevels) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getEquipmentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getPropertyName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLowerBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUpperBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getGridLevels() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Weights used to collapse process synthesis metrics into a ranking score.
     */
    public static class ScoringWeights {

        private double productFlowWeight = 1.0;

        private double purityWeight = 1000.0;

        private double electricPowerPenalty = 0.0;

        private double hotUtilityPenalty = 0.0;

        private double coldUtilityPenalty = 0.0;

        private double capitalCostPenalty = 0.0;

        private double emissionsPenalty = 0.0;

        private double complexityPenalty = 0.0;

        private double robustnessWeight = 0.0;

        /**
         * Creates scoring weights with backwards-compatible product-focused defaults.
         */
        public ScoringWeights() {
        }

        public ScoringWeights setProductFlowWeight(double productFlowWeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setPurityWeight(double purityWeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setElectricPowerPenalty(double electricPowerPenalty) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setHotUtilityPenalty(double hotUtilityPenalty) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setColdUtilityPenalty(double coldUtilityPenalty) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setCapitalCostPenalty(double capitalCostPenalty) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setEmissionsPenalty(double emissionsPenalty) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setComplexityPenalty(double complexityPenalty) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ScoringWeights setRobustnessWeight(double robustnessWeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getProductFlowWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPurityWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getElectricPowerPenalty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHotUtilityPenalty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getColdUtilityPenalty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCapitalCostPenalty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEmissionsPenalty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getComplexityPenalty() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRobustnessWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Hard acceptance constraints for generated synthesis candidates.
     */
    public static class SynthesisConstraints {

        private double maxEquipmentCount = Double.POSITIVE_INFINITY;

        private double maxTotalPowerKW = Double.POSITIVE_INFINITY;

        private double maxHotUtilityKW = Double.POSITIVE_INFINITY;

        private double maxColdUtilityKW = Double.POSITIVE_INFINITY;

        private double maxCapitalCostProxyUSD = Double.POSITIVE_INFINITY;

        private double maxEmissionsKgCO2ePerHr = Double.POSITIVE_INFINITY;

        private double maxAnnualOperatingCostProxyUSDPerYr = Double.POSITIVE_INFINITY;

        /**
         * Creates unconstrained synthesis acceptance criteria.
         */
        public SynthesisConstraints() {
        }

        public SynthesisConstraints setMaxEquipmentCount(double maxEquipmentCount) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SynthesisConstraints setMaxTotalPowerKW(double maxTotalPowerKW) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SynthesisConstraints setMaxHotUtilityKW(double maxHotUtilityKW) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SynthesisConstraints setMaxColdUtilityKW(double maxColdUtilityKW) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SynthesisConstraints setMaxCapitalCostProxyUSD(double maxCapitalCostProxyUSD) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SynthesisConstraints setMaxEmissionsKgCO2ePerHr(double maxEmissionsKgCO2ePerHr) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SynthesisConstraints setMaxAnnualOperatingCostProxyUSDPerYr(double maxAnnualOperatingCostProxyUSDPerYr) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxEquipmentCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxTotalPowerKW() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxHotUtilityKW() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxColdUtilityKW() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxCapitalCostProxyUSD() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxEmissionsKgCO2ePerHr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxAnnualOperatingCostProxyUSDPerYr() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Economic and emissions assumptions for synthesis ranking.
     */
    public static class EconomicAssumptions {

        private double operatingHoursPerYear = 8000.0;

        private double electricityCostUsdPerKWh = 0.08;

        private double hotUtilityCostUsdPerKWh = 0.03;

        private double coldUtilityCostUsdPerKWh = 0.01;

        private double electricityEmissionFactorKgCO2PerKWh = 0.35;

        private double carbonPriceUsdPerTonne = 0.0;

        private double defaultEquipmentCostUsd = 250000.0;

        private final Map<String, Double> equipmentCostProxyUsd = new LinkedHashMap<String, Double>();

        /**
         * Creates economic assumptions with generic screening values.
         */
        public EconomicAssumptions() {
            equipmentCostProxyUsd.put("Stream", 0.0);
            equipmentCostProxyUsd.put("Separator", 500000.0);
            equipmentCostProxyUsd.put("Compressor", 1500000.0);
            equipmentCostProxyUsd.put("Pump", 250000.0);
            equipmentCostProxyUsd.put("Heater", 350000.0);
            equipmentCostProxyUsd.put("Cooler", 350000.0);
            equipmentCostProxyUsd.put("HeatExchanger", 450000.0);
            equipmentCostProxyUsd.put("GibbsReactor", 1000000.0);
            equipmentCostProxyUsd.put("PlugFlowReactor", 1200000.0);
            equipmentCostProxyUsd.put("StirredTankReactor", 900000.0);
        }

        public EconomicAssumptions setOperatingHoursPerYear(double operatingHoursPerYear) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EconomicAssumptions setElectricityCostUsdPerKWh(double electricityCostUsdPerKWh) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EconomicAssumptions setHotUtilityCostUsdPerKWh(double hotUtilityCostUsdPerKWh) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EconomicAssumptions setColdUtilityCostUsdPerKWh(double coldUtilityCostUsdPerKWh) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EconomicAssumptions setElectricityEmissionFactorKgCO2PerKWh(double electricityEmissionFactorKgCO2PerKWh) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EconomicAssumptions setCarbonPriceUsdPerTonne(double carbonPriceUsdPerTonne) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EconomicAssumptions setDefaultEquipmentCostUsd(double defaultEquipmentCostUsd) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EconomicAssumptions setEquipmentCostProxyUsd(String equipmentType, double costUsd) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getOperatingHoursPerYear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getElectricityCostUsdPerKWh() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHotUtilityCostUsdPerKWh() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getColdUtilityCostUsdPerKWh() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getElectricityEmissionFactorKgCO2PerKWh() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCarbonPriceUsdPerTonne() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEquipmentCostProxyUsd(String equipmentType) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Robustness scenario for feed-condition sensitivity checks.
     */
    public static class RobustnessScenario {

        private final String name;

        private double feedFlowMultiplier = 1.0;

        private double feedTemperatureOffsetK = 0.0;

        private double feedPressureMultiplier = 1.0;

        /**
         * Creates a robustness scenario.
         *
         * @param name scenario name
         */
        public RobustnessScenario(String name) {
            this.name = name;
        }

        public RobustnessScenario setFeedFlowMultiplier(double feedFlowMultiplier) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public RobustnessScenario setFeedTemperatureOffsetK(double feedTemperatureOffsetK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public RobustnessScenario setFeedPressureMultiplier(double feedPressureMultiplier) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFeedFlowMultiplier() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFeedTemperatureOffsetK() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFeedPressureMultiplier() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Builder for {@link ProcessResearchSpec}.
     */
    public static class Builder {

        private final ProcessResearchSpec spec = new ProcessResearchSpec();

        public Builder setName(String name) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFluidModel(String fluidModel) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setMixingRule(String mixingRule) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedMaterialName(String feedMaterialName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedTemperature(double temperatureK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedPressure(double pressureBara) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setFeedFlowRate(double flowRate, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addFeedComponent(String componentName, double moleFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addMaterialNode(MaterialNode node) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addProductTarget(ProductTarget target) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addAllowedUnitType(String unitType) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addOperationOption(OperationOption option) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addReactionOption(ReactionOption option) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addDecisionVariable(DecisionVariable variable) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addRobustnessScenario(RobustnessScenario scenario) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setMaxCandidates(int maxCandidates) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setMaxOptimizationCases(int maxOptimizationCases) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setMaxSynthesisDepth(int maxSynthesisDepth) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setEvaluateCandidates(boolean evaluateCandidates) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setEnableFeasibilityPruning(boolean enableFeasibilityPruning) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setIncludeSynthesisLibrary(boolean includeSynthesisLibrary) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setIncludeHeatIntegration(boolean includeHeatIntegration) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setIncludeCostEstimate(boolean includeCostEstimate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setIncludeEmissionEstimate(boolean includeEmissionEstimate) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setHeatIntegrationDeltaTMinC(double heatIntegrationDeltaTMinC) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setObjective(Objective objective) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setScoringWeights(ScoringWeights scoringWeights) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setSynthesisConstraints(SynthesisConstraints synthesisConstraints) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder setEconomicAssumptions(EconomicAssumptions economicAssumptions) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ProcessResearchSpec build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
