package neqsim.process.mechanicaldesign.subsea;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;
import neqsim.process.costestimation.CostEstimateBasis;
import neqsim.process.costestimation.CostEstimateResult;
import neqsim.process.costestimation.EstimateClass;
import neqsim.process.costestimation.MaterialTakeOffItem;

/**
 * SURF (Subsea, Umbilicals, Risers, Flowlines) CAPEX estimator for field development.
 *
 * <p>
 * Aggregates cost estimates for all major SURF equipment categories:
 * </p>
 * <ul>
 * <li><b>S</b> — Subsea infrastructure: Christmas trees, manifolds, PLETs, PLEMs, jumpers</li>
 * <li><b>U</b> — Umbilicals: control umbilicals from host platform to subsea field</li>
 * <li><b>R</b> — Risers: dynamic or rigid risers from seabed to host platform</li>
 * <li><b>F</b> — Flowlines: infield flowlines and export pipelines</li>
 * </ul>
 *
 * <p>
 * Cost estimates are based on industry benchmarks for the Norwegian Continental Shelf (NCS) and can be adjusted for
 * other regions using the {@link SubseaCostEstimator.Region} parameter. All costs are in USD unless converted.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 * @see SubseaCostEstimator
 */
public class SURFCostEstimator {

    // ============ Field Configuration ============
    /**
     * Number of production wells.
     */
    private int numberOfWells = 4;

    /**
     * Water depth in meters.
     */
    private double waterDepthM = 300.0;

    /**
     * Region for cost adjustment.
     */
    private SubseaCostEstimator.Region region = SubseaCostEstimator.Region.NORWAY;

    // ============ Subsea Infrastructure ============
    /**
     * Tree pressure rating in psi.
     */
    private double treePressureRatingPsi = 10000.0;

    /**
     * Tree bore size in inches.
     */
    private double treeBoreSizeInches = 5.0;

    /**
     * Whether trees are horizontal.
     */
    private boolean horizontalTrees = true;

    /**
     * Whether trees are dual bore.
     */
    private boolean dualBoreTrees = false;

    /**
     * Number of manifold slots.
     */
    private int manifoldSlots = 4;

    /**
     * Manifold dry weight in tonnes.
     */
    private double manifoldWeightTonnes = 120.0;

    /**
     * Whether manifold has test header.
     */
    private boolean manifoldHasTestHeader = true;

    /**
     * Number of PLETs.
     */
    private int numberOfPLETs = 2;

    /**
     * PLET dry weight in tonnes.
     */
    private double pletWeightTonnes = 25.0;

    /**
     * PLET hub size in inches.
     */
    private double pletHubSizeInches = 16.0;

    /**
     * Number of PLEMs.
     */
    private int numberOfPLEMs = 0;

    /**
     * PLEM dry weight in tonnes.
     */
    private double plemWeightTonnes = 45.0;

    /**
     * PLEM header size in inches.
     */
    private double plemHeaderSizeInches = 16.0;

    /**
     * Number of jumpers (well to manifold).
     */
    private int numberOfJumpers = 0;

    /**
     * Jumper length in meters.
     */
    private double jumperLengthM = 30.0;

    /**
     * Jumper diameter in inches.
     */
    private double jumperDiameterInches = 6.0;

    /**
     * Whether jumpers are rigid.
     */
    private boolean rigidJumpers = true;

    // ============ Umbilical Configuration ============
    /**
     * Umbilical length in km.
     */
    private double umbilicalLengthKm = 10.0;

    /**
     * Number of hydraulic lines.
     */
    private int umbilicalHydraulicLines = 4;

    /**
     * Number of chemical injection lines.
     */
    private int umbilicalChemicalLines = 2;

    /**
     * Number of electrical cables.
     */
    private int umbilicalElectricalCables = 2;

    /**
     * Whether umbilical has dynamic section.
     */
    private boolean umbilicalDynamic = true;

    // ============ Riser Configuration ============
    /**
     * Whether risers are included.
     */
    private boolean includeRisers = true;

    /**
     * Riser inner diameter in inches.
     */
    private double riserDiameterInches = 8.0;

    /**
     * Number of production risers.
     */
    private int numberOfProductionRisers = 1;

    /**
     * Riser length in meters.
     */
    private double riserLengthM = 0.0;

    /**
     * Whether riser is flexible.
     */
    private boolean flexibleRiser = true;

    /**
     * Whether dynamic riser has buoyancy modules.
     */
    private boolean riserHasBuoyancy = true;

    // ============ Flowline Configuration ============
    /**
     * Infield flowline length in km.
     */
    private double infieldFlowlineLengthKm = 10.0;

    /**
     * Infield flowline diameter in inches.
     */
    private double infieldFlowlineDiameterInches = 14.0;

    /**
     * Whether infield flowline is flexible.
     */
    private boolean infieldFlowlineFlexible = false;

    /**
     * Export pipeline length in km.
     */
    private double exportPipelineLengthKm = 80.0;

    /**
     * Export pipeline diameter in inches.
     */
    private double exportPipelineDiameterInches = 24.0;

    /**
     * Pipeline installation method.
     */
    private String pipelineInstallMethod = "S-lay";

    /**
     * Pipeline steel grade.
     */
    private String pipelineMaterialGrade = "X65";

    /**
     * Pipeline design pressure in bar.
     */
    private double pipelineDesignPressureBar = 165.0;

    /**
     * Pipeline wall thickness in mm (0 = auto-calculate).
     */
    private double pipelineWallThicknessMm = 0.0;

    // ============ Cost Overrides ============
    /**
     * Pipeline steel price per kg USD.
     */
    private double steelPricePerKg = 1.50;

    /**
     * Pipeline coating price per m2 USD.
     */
    private double coatingPricePerM2 = 80.0;

    /**
     * Contingency percentage (0-1).
     */
    private double contingencyPct = 0.15;

    // ============ Calculated Results ============
    /**
     * Total subsea infrastructure cost (trees + manifold + PLETs + PLEMs + jumpers) in USD.
     */
    private double subseaCostUSD = 0.0;

    /**
     * Total umbilical cost in USD.
     */
    private double umbilicalCostUSD = 0.0;

    /**
     * Total riser cost in USD.
     */
    private double riserCostUSD = 0.0;

    /**
     * Total flowline cost in USD.
     */
    private double flowlineCostUSD = 0.0;

    /**
     * Grand total SURF CAPEX in USD.
     */
    private double totalSURFCostUSD = 0.0;

    /**
     * Line-item cost breakdown.
     */
    private List<Map<String, Object>> lineItems = new ArrayList<Map<String, Object>>();

    /**
     * Estimate basis for detailed SURF cost reporting.
     */
    private CostEstimateBasis estimateBasis;

    /**
     * Default constructor.
     */
    public SURFCostEstimator() {
    }

    /**
     * Constructor with basic field parameters.
     *
     * @param numberOfWells number of production wells
     * @param waterDepthM water depth in meters
     * @param region cost estimation region
     */
    public SURFCostEstimator(int numberOfWells, double waterDepthM, SubseaCostEstimator.Region region) {
        this.numberOfWells = numberOfWells;
        this.waterDepthM = waterDepthM;
        this.region = region;
        this.numberOfJumpers = numberOfWells;
        this.manifoldSlots = numberOfWells;
    }

    public CostEstimateBasis getEstimateBasis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEstimateBasis(CostEstimateBasis estimateBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EstimateClass getEstimateClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEstimateClass(EstimateClass estimateClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates the default SURF estimate basis for the current region.
     *
     * @return default SURF estimate basis
     */
    private CostEstimateBasis createDefaultEstimateBasis() {
        return new CostEstimateBasis().setEstimateClass(EstimateClass.CLASS_4).setEstimatingMethod("SURF benchmark line-item estimate").setDataSource("subsea benchmark correlations").setLocationFactor(getRegionFactor()).setLocationBasis(region.name()).setNotes("SURF estimate with line-item MTO for subsea infrastructure, umbilicals, risers and flowlines.");
    }

    public double calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate Subsea infrastructure costs (trees, manifold, PLETs, PLEMs, jumpers).
     */
    private void calculateSubseaInfrastructure() {
        SubseaCostEstimator est = new SubseaCostEstimator(region);
        // Christmas trees
        est.calculateTreeCost(treePressureRatingPsi, treeBoreSizeInches, waterDepthM, horizontalTrees, dualBoreTrees);
        double treeCost = est.getTotalCost();
        double totalTreeCost = treeCost * numberOfWells;
        subseaCostUSD += totalTreeCost;
        addLineItem("S", "Christmas Trees", numberOfWells, "ea", treeCost, totalTreeCost, est.getVesselDays() * numberOfWells);
        // Manifold
        est = new SubseaCostEstimator(region);
        est.calculateManifoldCost(manifoldSlots, manifoldWeightTonnes, waterDepthM, manifoldHasTestHeader);
        double manifoldCost = est.getTotalCost();
        subseaCostUSD += manifoldCost;
        addLineItem("S", "Subsea Manifold (" + manifoldSlots + "-slot)", 1, "ea", manifoldCost, manifoldCost, est.getVesselDays());
        // PLETs
        if (numberOfPLETs > 0) {
            est = new SubseaCostEstimator(region);
            est.calculatePLETCost(pletWeightTonnes, pletHubSizeInches, waterDepthM, true, false);
            double pletCost = est.getTotalCost();
            double totalPletCost = pletCost * numberOfPLETs;
            subseaCostUSD += totalPletCost;
            addLineItem("S", "PLETs", numberOfPLETs, "ea", pletCost, totalPletCost, est.getVesselDays() * numberOfPLETs);
        }
        // PLEMs
        if (numberOfPLEMs > 0) {
            est = new SubseaCostEstimator(region);
            est.calculatePLETCost(plemWeightTonnes, plemHeaderSizeInches, waterDepthM, true, true);
            double plemCost = est.getTotalCost();
            double totalPlemCost = plemCost * numberOfPLEMs;
            subseaCostUSD += totalPlemCost;
            addLineItem("S", "PLEMs", numberOfPLEMs, "ea", plemCost, totalPlemCost, est.getVesselDays() * numberOfPLEMs);
        }
        // Jumpers (well to manifold)
        if (numberOfJumpers > 0) {
            est = new SubseaCostEstimator(region);
            est.calculateJumperCost(jumperLengthM, jumperDiameterInches, rigidJumpers, waterDepthM);
            double jumperCost = est.getTotalCost();
            double totalJumperCost = jumperCost * numberOfJumpers;
            subseaCostUSD += totalJumperCost;
            addLineItem("S", "Jumpers (well-manifold)", numberOfJumpers, "ea", jumperCost, totalJumperCost, est.getVesselDays() * numberOfJumpers);
        }
    }

    /**
     * Calculate umbilical costs.
     */
    private void calculateUmbilicals() {
        SubseaCostEstimator est = new SubseaCostEstimator(region);
        est.calculateUmbilicalCost(umbilicalLengthKm, umbilicalHydraulicLines, umbilicalChemicalLines, umbilicalElectricalCables, waterDepthM, umbilicalDynamic);
        umbilicalCostUSD = est.getTotalCost();
        addLineItem("U", "Control Umbilical (" + String.format("%.0f", umbilicalLengthKm) + " km)", 1, "ea", umbilicalCostUSD, umbilicalCostUSD, est.getVesselDays());
    }

    /**
     * Calculate riser costs.
     */
    private void calculateRisers() {
        if (!includeRisers) {
            return;
        }
        double effectiveRiserLength = riserLengthM > 0 ? riserLengthM : waterDepthM * 1.5;
        for (int i = 0; i < numberOfProductionRisers; i++) {
            SubseaCostEstimator est = new SubseaCostEstimator(region);
            if (flexibleRiser) {
                est.calculateFlexiblePipeCost(effectiveRiserLength, riserDiameterInches, waterDepthM, true, riserHasBuoyancy);
            } else {
                // Rigid riser treated as rigid jumper with vertical orientation
                est.calculateJumperCost(effectiveRiserLength, riserDiameterInches, true, waterDepthM);
            }
            double riserCost = est.getTotalCost();
            riserCostUSD += riserCost;
            addLineItem("R", (flexibleRiser ? "Flexible" : "Rigid") + " Production Riser " + String.format("%.0f", riserDiameterInches) + "\"", 1, "ea", riserCost, riserCost, est.getVesselDays());
        }
    }

    /**
     * Calculate flowline and pipeline costs.
     */
    private void calculateFlowlines() {
        // Infield flowline
        if (infieldFlowlineLengthKm > 0) {
            double infieldCost;
            if (infieldFlowlineFlexible) {
                SubseaCostEstimator est = new SubseaCostEstimator(region);
                est.calculateFlexiblePipeCost(infieldFlowlineLengthKm * 1000, infieldFlowlineDiameterInches, waterDepthM, false, false);
                infieldCost = est.getTotalCost();
                flowlineCostUSD += infieldCost;
                addLineItem("F", "Infield Flowline " + String.format("%.0f", infieldFlowlineDiameterInches) + "\" (" + String.format("%.0f", infieldFlowlineLengthKm) + " km, flexible)", 1, "ea", infieldCost, infieldCost, est.getVesselDays());
            } else {
                infieldCost = calculateRigidPipelineCost(infieldFlowlineLengthKm, infieldFlowlineDiameterInches, "Infield Flowline");
            }
        }
        // Export pipeline
        if (exportPipelineLengthKm > 0) {
            double exportCost = calculateRigidPipelineCost(exportPipelineLengthKm, exportPipelineDiameterInches, "Export Pipeline");
        }
    }

    /**
     * Calculate cost for a rigid steel pipeline.
     *
     * @param lengthKm pipeline length in km
     * @param diameterInches outer diameter in inches
     * @param label description label
     * @return total cost in USD
     */
    private double calculateRigidPipelineCost(double lengthKm, double diameterInches, String label) {
        double lengthM = lengthKm * 1000.0;
        double outerDiameterM = diameterInches * 0.0254;
        // Wall thickness calculation (simplified Barlow formula with design factor)
        double wallThicknessM;
        if (pipelineWallThicknessMm > 0) {
            wallThicknessM = pipelineWallThicknessMm / 1000.0;
        } else {
            // Simplified: t = P * D / (2 * SMYS * F * E)
            double smys = getSMYSForGrade(pipelineMaterialGrade);
            // ASME B31.8 Location Class 1
            double designFactor = 0.72;
            double jointFactor = 1.0;
            double designPressureMPa = pipelineDesignPressureBar / 10.0;
            wallThicknessM = designPressureMPa * outerDiameterM / (2.0 * smys * designFactor * jointFactor);
            // Add corrosion allowance (3mm) and fabrication tolerance (12.5%)
            wallThicknessM = (wallThicknessM + 0.003) / (1.0 - 0.125);
            // Round up to nearest 0.5mm
            wallThicknessM = Math.ceil(wallThicknessM * 2000.0) / 2000.0;
        }
        // Steel weight per meter
        double innerDiameterM = outerDiameterM - 2.0 * wallThicknessM;
        double steelAreaM2 = Math.PI * (outerDiameterM * outerDiameterM - innerDiameterM * innerDiameterM) / 4.0;
        // kg/m
        double steelWeightPerM = steelAreaM2 * 7850.0;
        double totalSteelWeight = steelWeightPerM * lengthM;
        // Material cost
        double steelCostUSD = totalSteelWeight * steelPricePerKg;
        // Coating cost (external surface)
        double externalSurfaceM2 = Math.PI * outerDiameterM * lengthM;
        double coatingCostUSD = externalSurfaceM2 * coatingPricePerM2;
        // Installation cost per meter (varies by method and diameter)
        double installCostPerM = getInstallationCostPerMeter(pipelineInstallMethod, outerDiameterM, waterDepthM);
        double installCostUSD = installCostPerM * lengthM;
        // Welding cost
        // standard pipe joint length in meters
        double jointLength = 12.2;
        int numberOfJoints = (int) Math.ceil(lengthM / jointLength);
        // USD per field weld
        double weldCostPerJoint = 3000.0;
        double weldingCostUSD = numberOfJoints * weldCostPerJoint;
        // Direct cost subtotal
        double directCost = steelCostUSD + coatingCostUSD + installCostUSD + weldingCostUSD;
        // Indirect costs
        double engineeringUSD = directCost * 0.08;
        double testingUSD = directCost * 0.03;
        double contingencyUSD = directCost * contingencyPct;
        double totalCost = directCost + engineeringUSD + testingUSD + contingencyUSD;
        flowlineCostUSD += totalCost;
        // Estimate vessel days
        double layRateKmPerDay;
        if ("S-lay".equals(pipelineInstallMethod)) {
            layRateKmPerDay = 2.0;
        } else if ("J-lay".equals(pipelineInstallMethod)) {
            layRateKmPerDay = 1.5;
        } else if ("Reel-lay".equals(pipelineInstallMethod)) {
            layRateKmPerDay = 3.0;
        } else {
            layRateKmPerDay = 2.0;
        }
        // Plus mob/demob
        double vesselDays = lengthKm / layRateKmPerDay + 5;
        Map<String, Object> lineItem = addLineItem("F", label + " " + String.format("%.0f", diameterInches) + "\" x " + String.format("%.1f", wallThicknessM * 1000) + "mm WT (" + String.format("%.0f", lengthKm) + " km, " + pipelineMaterialGrade + ")", 1, "ea", totalCost, totalCost, vesselDays);
        lineItem.put("length_km", lengthKm);
        lineItem.put("diameter_inches", diameterInches);
        lineItem.put("wallThickness_mm", wallThicknessM * 1000.0);
        lineItem.put("materialGrade", pipelineMaterialGrade);
        lineItem.put("steelWeight_kg", totalSteelWeight);
        lineItem.put("steelCostUSD", steelCostUSD);
        lineItem.put("coatingArea_m2", externalSurfaceM2);
        lineItem.put("coatingCostUSD", coatingCostUSD);
        lineItem.put("installationCostUSD", installCostUSD);
        lineItem.put("fieldWelds", numberOfJoints);
        lineItem.put("weldingCostUSD", weldingCostUSD);
        lineItem.put("engineeringCostUSD", engineeringUSD);
        lineItem.put("testingCostUSD", testingUSD);
        lineItem.put("contingencyCostUSD", contingencyUSD);
        return totalCost;
    }

    /**
     * Get SMYS for common pipe steel grades.
     *
     * @param grade material grade (e.g. "X52", "X65", "X70")
     * @return SMYS in MPa
     */
    private double getSMYSForGrade(String grade) {
        if ("X42".equals(grade)) {
            return 290.0;
        } else if ("X52".equals(grade)) {
            return 359.0;
        } else if ("X60".equals(grade)) {
            return 414.0;
        } else if ("X65".equals(grade)) {
            return 448.0;
        } else if ("X70".equals(grade)) {
            return 483.0;
        } else if ("X80".equals(grade)) {
            return 551.0;
        }
        // Default to X65
        return 448.0;
    }

    /**
     * Get installation cost per meter for pipeline.
     *
     * @param method installation method (S-lay, J-lay, Reel-lay)
     * @param outerDiameterM outer diameter in meters
     * @param waterDepth water depth in meters
     * @return cost per meter in USD
     */
    private double getInstallationCostPerMeter(String method, double outerDiameterM, double waterDepth) {
        double baseCost;
        double depthFactor;
        if ("S-lay".equals(method)) {
            baseCost = 800.0;
            depthFactor = 2.0;
        } else if ("J-lay".equals(method)) {
            baseCost = 1200.0;
            depthFactor = 3.0;
        } else if ("Reel-lay".equals(method)) {
            baseCost = 600.0;
            depthFactor = 1.5;
        } else {
            baseCost = 300.0;
            depthFactor = 0.0;
        }
        // Scale by diameter (normalized to 20" = 0.508m)
        double diameterFactor = outerDiameterM / 0.508;
        // Region factor
        double regionFactor = getRegionFactor();
        return (baseCost + waterDepth * depthFactor) * diameterFactor * regionFactor;
    }

    /**
     * Get cost adjustment factor for region.
     *
     * @return region factor
     */
    private double getRegionFactor() {
        switch(region) {
            case NORWAY:
                return 1.35;
            case UK:
                return 1.25;
            case GOM:
                return 1.0;
            case BRAZIL:
                return 0.85;
            case WEST_AFRICA:
                return 1.1;
            default:
                return 1.0;
        }
    }

    /**
     * Add a line item to the cost breakdown.
     *
     * @param category SURF category (S, U, R, F)
     * @param description item description
     * @param quantity quantity
     * @param unit unit of measure
     * @param unitCostUSD unit cost in USD
     * @param totalCostUSD total cost in USD
     * @param vesselDays vessel days required
     * @return created mutable line-item map
     */
    private Map<String, Object> addLineItem(String category, String description, int quantity, String unit, double unitCostUSD, double totalCostUSD, double vesselDays) {
        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("category", category);
        item.put("description", description);
        item.put("quantity", quantity);
        item.put("unit", unit);
        item.put("unitCostUSD", unitCostUSD);
        item.put("totalCostUSD", totalCostUSD);
        item.put("vesselDays", vesselDays);
        lineItems.add(item);
        return item;
    }

    public Map<String, Object> getCostBreakdown() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CostEstimateResult getDetailedEstimateResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Adds one SURF line item to a detailed estimate result.
     *
     * @param result target detailed estimate result
     * @param item source SURF line-item map
     */
    private void addLineItemToDetailedResult(CostEstimateResult result, Map<String, Object> item) {
        String description = getText(item.get("description"));
        String category = getText(item.get("category"));
        double totalCost = getNumber(item.get("totalCostUSD"));
        double steelWeight = getNumber(item.get("steelWeight_kg"));
        if (steelWeight > 0.0) {
            String materialGrade = getText(item.get("materialGrade"));
            result.addMaterialTakeOff(new MaterialTakeOffItem(description + " steel pipe", category, materialGrade, steelWeight, "kg", steelWeight, getNumber(item.get("steelCostUSD")), "surf-pipeline-sizing"));
            result.addMaterialTakeOff(new MaterialTakeOffItem(description + " external coating", category, "pipeline coating", getNumber(item.get("coatingArea_m2")), "m2", Double.NaN, getNumber(item.get("coatingCostUSD")), "surf-pipeline-sizing"));
            result.addMaterialTakeOff(new MaterialTakeOffItem(description + " field welds", category, "welding", getNumber(item.get("fieldWelds")), "ea", Double.NaN, getNumber(item.get("weldingCostUSD")), "surf-pipeline-sizing"));
            result.addMaterialTakeOff(new MaterialTakeOffItem(description + " installation", category, "lay vessel", getNumber(item.get("length_km")), "km", Double.NaN, getNumber(item.get("installationCostUSD")), "surf-pipeline-sizing"));
            result.addProjectCost(description + " engineering", getNumber(item.get("engineeringCostUSD")));
            result.addProjectCost(description + " testing", getNumber(item.get("testingCostUSD")));
            result.addProjectCost(description + " contingency", getNumber(item.get("contingencyCostUSD")));
        } else {
            result.addMaterialTakeOff(new MaterialTakeOffItem(description, category, getCategoryMaterial(category), getNumber(item.get("quantity")), getText(item.get("unit")), Double.NaN, totalCost, "surf-benchmark"));
        }
    }

    /**
     * Gets the total installation vessel days in the current SURF line items.
     *
     * @return total vessel days
     */
    private double getTotalVesselDays() {
        double totalVesselDays = 0.0;
        for (Map<String, Object> item : lineItems) {
            totalVesselDays += getNumber(item.get("vesselDays"));
        }
        return totalVesselDays;
    }

    /**
     * Converts a value to text for report fields.
     *
     * @param value source value
     * @return value text, or an empty string for {@code null}
     */
    private String getText(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    /**
     * Converts a value to a double when it is numeric.
     *
     * @param value source value
     * @return numeric value, or zero when unavailable
     */
    private double getNumber(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return 0.0;
    }

    /**
     * Maps a SURF category code to a material or package basis label.
     *
     * @param category SURF category code
     * @return material or package basis label
     */
    private String getCategoryMaterial(String category) {
        if ("S".equals(category)) {
            return "subsea package";
        } else if ("U".equals(category)) {
            return "umbilical package";
        } else if ("R".equals(category)) {
            return "riser package";
        } else if ("F".equals(category)) {
            return "flowline package";
        }
        return "package";
    }

    public List<Map<String, Object>> getCategoryLineItems(String category) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCostInCurrency(double exchangeRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ Getters for cost results ============
    public double getTotalSURFCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSubseaCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUmbilicalCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRiserCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlowlineCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Map<String, Object>> getLineItems() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ Setters for configuration ============
    public void setNumberOfWells(int numberOfWells) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterDepthM(double waterDepthM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRegion(SubseaCostEstimator.Region region) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTreePressureRatingPsi(double treePressureRatingPsi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTreeBoreSizeInches(double treeBoreSizeInches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHorizontalTrees(boolean horizontalTrees) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDualBoreTrees(boolean dualBoreTrees) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setManifoldSlots(int manifoldSlots) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setManifoldWeightTonnes(double manifoldWeightTonnes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setManifoldHasTestHeader(boolean manifoldHasTestHeader) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfPLETs(int numberOfPLETs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPletWeightTonnes(double pletWeightTonnes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPletHubSizeInches(double pletHubSizeInches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfPLEMs(int numberOfPLEMs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPlemWeightTonnes(double plemWeightTonnes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPlemHeaderSizeInches(double plemHeaderSizeInches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfJumpers(int numberOfJumpers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJumperLengthM(double jumperLengthM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJumperDiameterInches(double jumperDiameterInches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRigidJumpers(boolean rigidJumpers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUmbilicalLengthKm(double umbilicalLengthKm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUmbilicalHydraulicLines(int umbilicalHydraulicLines) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUmbilicalChemicalLines(int umbilicalChemicalLines) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUmbilicalElectricalCables(int umbilicalElectricalCables) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUmbilicalDynamic(boolean umbilicalDynamic) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeRisers(boolean includeRisers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRiserDiameterInches(double riserDiameterInches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfProductionRisers(int numberOfProductionRisers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRiserLengthM(double riserLengthM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlexibleRiser(boolean flexibleRiser) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRiserHasBuoyancy(boolean riserHasBuoyancy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInfieldFlowlineLengthKm(double infieldFlowlineLengthKm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInfieldFlowlineDiameterInches(double infieldFlowlineDiameterInches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInfieldFlowlineFlexible(boolean infieldFlowlineFlexible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExportPipelineLengthKm(double exportPipelineLengthKm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExportPipelineDiameterInches(double exportPipelineDiameterInches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPipelineInstallMethod(String pipelineInstallMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPipelineMaterialGrade(String pipelineMaterialGrade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPipelineDesignPressureBar(double pipelineDesignPressureBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPipelineWallThicknessMm(double pipelineWallThicknessMm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSteelPricePerKg(double steelPricePerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoatingPricePerM2(double coatingPricePerM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setContingencyPct(double contingencyPct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void excludeExportPipeline(double lengthKm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
