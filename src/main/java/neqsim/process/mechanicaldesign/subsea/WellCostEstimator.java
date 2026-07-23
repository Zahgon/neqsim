package neqsim.process.mechanicaldesign.subsea;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.subsea.SubseaWell;

/**
 * Cost estimation calculator for subsea wells.
 *
 * <p>
 * Provides cost estimation for drilling and completing subsea wells including:
 * </p>
 * <ul>
 * <li>Drilling costs (rig, casing, cement, mud, bits)</li>
 * <li>Completion costs (tubing, packers, screens, safety valves)</li>
 * <li>Wellhead and Xmas tree procurement</li>
 * <li>Logging and evaluation</li>
 * <li>Contingency and risk allowances</li>
 * </ul>
 *
 * <p>
 * Cost data is based on industry benchmarks and regional factors. Baseline costs are representative of Norwegian
 * Continental Shelf (NCS) development wells in the 2020-2024 timeframe, aligned with data from actual field development
 * plans (e.g., Ultima Thule concept study estimates).
 * </p>
 *
 * <h2>Cost Breakdown Structure</h2>
 *
 * <table>
 * <caption>Typical well cost categories as percentage of total</caption>
 * <tr>
 * <th>Category</th>
 * <th>Oil Producer</th>
 * <th>Water Injector</th>
 * </tr>
 * <tr>
 * <td>Drilling</td>
 * <td>55-60%</td>
 * <td>55-60%</td>
 * </tr>
 * <tr>
 * <td>Completion</td>
 * <td>20-25%</td>
 * <td>15-20%</td>
 * </tr>
 * <tr>
 * <td>Wellhead/Tree</td>
 * <td>10-12%</td>
 * <td>12-15%</td>
 * </tr>
 * <tr>
 * <td>Logging</td>
 * <td>5-8%</td>
 * <td>4-6%</td>
 * </tr>
 * <tr>
 * <td>Contingency</td>
 * <td>15%</td>
 * <td>15%</td>
 * </tr>
 * </table>
 *
 * @author ESOL
 * @version 1.0
 * @see WellMechanicalDesign
 * @see SubseaCostEstimator
 */
public class WellCostEstimator {

    /**
     * Well location and tree installation basis for screening cost estimates.
     */
    public enum WellLocationType {

        /**
         * Subsea well with wet tree installed at the seabed.
         */
        SUBSEA_WET_TREE,
        /**
         * Platform or dry-tree well with tree and controls on the host facility.
         */
        PLATFORM_DRY_TREE
    }

    /**
     * Region for cost adjustment — reuses SubseaCostEstimator.Region.
     */
    private SubseaCostEstimator.Region region = SubseaCostEstimator.Region.NORWAY;

    /**
     * Well location and tree installation basis.
     */
    private WellLocationType wellLocationType = WellLocationType.SUBSEA_WET_TREE;

    // ============ Cost Components (USD) ============
    /**
     * Drilling rig and services cost.
     */
    private double drillingCost = 0.0;

    /**
     * Casing material cost.
     */
    private double casingMaterialCost = 0.0;

    /**
     * Cement and cementing services cost.
     */
    private double cementCost = 0.0;

    /**
     * Drilling mud / fluids cost.
     */
    private double mudCost = 0.0;

    /**
     * Drill bits and downhole tools cost.
     */
    private double bitsCost = 0.0;

    /**
     * Completion equipment cost (tubing, packers, screens).
     */
    private double completionCost = 0.0;

    /**
     * Wellhead and Xmas tree cost.
     */
    private double wellheadCost = 0.0;

    /**
     * Safety valves (DHSV, SCSSV) cost.
     */
    private double safetyValveCost = 0.0;

    /**
     * Logging, surveys and evaluation cost.
     */
    private double loggingCost = 0.0;

    /**
     * Well testing cost.
     */
    private double wellTestCost = 0.0;

    /**
     * Contingency allowance.
     */
    private double contingencyCost = 0.0;

    /**
     * Total well cost.
     */
    private double totalCost = 0.0;

    // ============ Settings ============
    /**
     * Contingency percentage (default 15%).
     */
    private double contingencyPct = 0.15;

    /**
     * Regional cost factor.
     */
    private double regionFactor = 1.0;

    // ============ Rate Assumptions ============
    /**
     * Rig day rate in USD.
     */
    private double rigDayRate = 400000.0;

    /**
     * Casing cost per tonne USD.
     */
    private double casingCostPerTonne = 3000.0;

    /**
     * Cement cost per m3 USD.
     */
    private double cementCostPerM3 = 2000.0;

    /**
     * Mud cost per m3 USD.
     */
    private double mudCostPerM3 = 1500.0;

    /**
     * Completion equipment base cost USD (producer).
     */
    private double completionBaseCostProducer = 5500000.0;

    /**
     * Completion equipment base cost USD (injector).
     */
    private double completionBaseCostInjector = 4000000.0;

    /**
     * Wellhead and tree base cost USD.
     */
    private double wellheadBaseCost = 2500000.0;

    /**
     * Logging base cost per day USD.
     */
    private double loggingDayRate = 150000.0;

    /**
     * DHSV cost USD.
     */
    private double dhsvCost = 350000.0;

    /**
     * Well test cost per day USD.
     */
    private double wellTestDayRate = 250000.0;

    /**
     * Default constructor.
     */
    public WellCostEstimator() {
        applyRegionFactor();
    }

    /**
     * Constructor with region.
     *
     * @param region cost estimation region
     */
    public WellCostEstimator(SubseaCostEstimator.Region region) {
        this.region = region;
        applyRegionFactor();
    }

    /**
     * Apply regional cost adjustment factor.
     *
     * <p>
     * Regional factors reflect differences in rig markets, labor costs, logistics, and regulatory requirements.
     * </p>
     */
    private void applyRegionFactor() {
        switch(region) {
            case NORWAY:
                regionFactor = 1.35;
                break;
            case UK:
                regionFactor = 1.20;
                break;
            case GOM:
                regionFactor = 1.0;
                break;
            case BRAZIL:
                regionFactor = 0.90;
                break;
            case WEST_AFRICA:
                regionFactor = 1.10;
                break;
            default:
                regionFactor = 1.0;
                break;
        }
        // Adjust base rates by region
        rigDayRate *= regionFactor;
        casingCostPerTonne *= regionFactor;
        cementCostPerM3 *= regionFactor;
        mudCostPerM3 *= regionFactor;
        completionBaseCostProducer *= regionFactor;
        completionBaseCostInjector *= regionFactor;
        wellheadBaseCost *= regionFactor;
        loggingDayRate *= regionFactor;
        dhsvCost *= regionFactor;
        wellTestDayRate *= regionFactor;
    }

    public void calculateWellCost(String wellType, String rigType, String completionType, double measuredDepth, double waterDepth, double drillingDays, double completionDays, double rigDayRateOverride, boolean hasDHSV, int numberOfCasingStrings) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calculateWellCost(String wellType, String rigType, String completionType, double measuredDepth, double waterDepth, double drillingDays, double completionDays, double rigDayRateOverride, boolean hasDHSV, int numberOfCasingStrings, WellLocationType locationType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get rig type cost factor.
     *
     * @param rigType rig type string
     * @return cost factor multiplier
     */
    private double getRigTypeFactor(String rigType) {
        if ("DRILLSHIP".equals(rigType)) {
            return 1.20;
        } else if ("SEMI_SUBMERSIBLE".equals(rigType)) {
        } else if ("JACK_UP".equals(rigType)) {
            return 0.70;
        } else if ("PLATFORM_RIG".equals(rigType)) {
            return 0.60;
        }
        return 1.0;
    }

    /**
     * Get completion type cost factor.
     *
     * @param completionType completion type string
     * @return cost factor multiplier
     */
    private double getCompletionTypeFactor(String completionType) {
        if ("OPEN_HOLE".equals(completionType)) {
            return 0.70;
        } else if ("CASED_PERFORATED".equals(completionType)) {
        } else if ("GRAVEL_PACK".equals(completionType)) {
            return 1.30;
        } else if ("ICD".equals(completionType)) {
            return 1.25;
        } else if ("AICD".equals(completionType)) {
            return 1.45;
        } else if ("MULTI_ZONE".equals(completionType)) {
            return 1.80;
        }
        return 1.0;
    }

    /**
     * Get rig logistics factor for well location.
     *
     * @param locationType well location type
     * @return cost factor multiplier
     */
    private double getLocationRigFactor(WellLocationType locationType) {
        if (locationType == WellLocationType.PLATFORM_DRY_TREE) {
            return 0.85;
        }
        return 1.0;
    }

    /**
     * Get completion equipment factor for well location.
     *
     * @param locationType well location type
     * @return cost factor multiplier
     */
    private double getLocationCompletionFactor(WellLocationType locationType) {
        if (locationType == WellLocationType.PLATFORM_DRY_TREE) {
            return 0.90;
        }
        return 1.0;
    }

    /**
     * Get tree and wellhead procurement factor for dry versus wet tree basis.
     *
     * @param locationType well location type
     * @return cost factor multiplier
     */
    private double getTreeLocationFactor(WellLocationType locationType) {
        if (locationType == WellLocationType.PLATFORM_DRY_TREE) {
            return 0.55;
        }
        return 1.0;
    }

    /**
     * Get safety valve factor for dry versus wet tree basis.
     *
     * @param locationType well location type
     * @return cost factor multiplier
     */
    private double getLocationSafetyValveFactor(WellLocationType locationType) {
        if (locationType == WellLocationType.PLATFORM_DRY_TREE) {
            return 0.80;
        }
        return 1.0;
    }

    /**
     * Estimate casing weight from well depth and string count.
     *
     * @param measuredDepth measured depth in meters
     * @param numberOfStrings number of casing strings
     * @return estimated weight in tonnes
     */
    private double estimateCasingWeight(double measuredDepth, int numberOfStrings) {
        // Average 100-150 kg/m for a typical multi-string casing program
        // kg/m
        double averageLinearWeight = 80.0 + 20.0 * numberOfStrings;
        return averageLinearWeight * measuredDepth / 1000.0;
    }

    /**
     * Estimate cement volume from depth and string count.
     *
     * @param measuredDepth measured depth in meters
     * @param numberOfStrings number of casing strings
     * @return cement volume in m3
     */
    private double estimateCementVolume(double measuredDepth, int numberOfStrings) {
        // Roughly 0.05 m3 per meter per string (annular volume)
        return 0.05 * measuredDepth * numberOfStrings / 2.0;
    }

    /**
     * Estimate mud volume from depth.
     *
     * @param measuredDepth measured depth in meters
     * @return mud volume in m3
     */
    private double estimateMudVolume(double measuredDepth) {
        // Active volume + losses, typically 100-300 m3
        return 100.0 + 0.05 * measuredDepth;
    }

    public Map<String, Object> getCostBreakdown() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Map<String, Object>> generateBillOfMaterials(SubseaWell well) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Create a BOM item.
     *
     * @param name item name
     * @param description item description
     * @param category item category
     * @param quantity quantity
     * @param unit unit of measure
     * @return map representing the BOM item
     */
    private Map<String, Object> createBOMItem(String name, String description, String category, double quantity, String unit) {
        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("name", name);
        item.put("description", description);
        item.put("category", category);
        item.put("quantity", quantity);
        item.put("unit", unit);
        return item;
    }

    /**
     * Estimate total cement volume from well properties.
     *
     * @param well the subsea well
     * @return estimated cement volume in m3
     */
    private double totalCementVolumeFrom(SubseaWell well) {
        double depth = well.getProductionCasingDepth();
        if (depth <= 0) {
            depth = 3500.0;
        }
        int strings = well.getNumberOfCasingStrings();
        return estimateCementVolume(depth, strings);
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ Getters ============
    public double getTotalCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDrillingCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompletionCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellheadCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLoggingCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCasingMaterialCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getContingencyCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getContingencyPct() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SubseaCostEstimator.Region getRegion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WellLocationType getWellLocationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellLocationType(WellLocationType wellLocationType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRegion(SubseaCostEstimator.Region region) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setContingencyPct(double contingencyPct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRigDayRate(double rigDayRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCementCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMudCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBitsCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSafetyValveCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellTestCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRegionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
