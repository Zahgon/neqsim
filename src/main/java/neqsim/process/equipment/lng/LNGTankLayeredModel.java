package neqsim.process.equipment.lng;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.standards.gasquality.Standard_ISO6578;
import neqsim.standards.gasquality.Standard_ISO6976;
import neqsim.standards.gasquality.Standard_ISO6976_2016;
import neqsim.thermo.system.SystemGERG2008Eos;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Multi-layer LNG tank model with stratification support.
 *
 * <p>
 * This model extends the single-layer approach of {@code LNGship.solveTransient()} to support multiple horizontal
 * liquid layers. Each layer has its own composition, temperature, and density. The model tracks how preferential
 * boil-off of lighter components (N2, methane) enriches the residual liquid in heavier components over time.
 * </p>
 *
 * <p>
 * Physics modeled:
 * </p>
 * <ul>
 * <li><b>Heat ingress:</b> Q = U * A * (T_ambient - T_LNG) distributed to layers by wall contact area fraction</li>
 * <li><b>Boil-off:</b> Bubble-point flash at tank pressure determines vapor composition; moles removed proportional to
 * gas-phase mole fractions (following LNGship pattern)</li>
 * <li><b>Quality tracking:</b> ISO 6578 density, ISO 6976 WI/GCV at each time step</li>
 * <li><b>Stratification:</b> Multiple layers with independent compositions and temperatures; layers can be merged when
 * density difference drops below threshold</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class LNGTankLayeredModel implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1006L;

    /**
     * Logger object.
     */
    private static final Logger logger = LogManager.getLogger(LNGTankLayeredModel.class);

    /**
     * List of liquid layers from bottom (index 0) to top.
     */
    private List<LNGTankLayer> layers;

    /**
     * Tank total volume (m3).
     */
    private double totalTankVolume = 140000.0;

    /**
     * Tank pressure (bara).
     */
    private double tankPressure = 1.013;

    /**
     * Overall heat transfer coefficient (W/m2/K).
     */
    private double overallHeatTransferCoeff = 0.04;

    /**
     * Tank outer surface area (m2).
     */
    private double tankSurfaceArea = 12000.0;

    /**
     * Ambient temperature (K).
     */
    private double ambientTemperature = 273.15 + 25.0;

    /**
     * Minimum density difference to maintain separate layers (kg/m3).
     */
    private double layerMergeDensityThreshold = 0.5;

    /**
     * Reference thermo system (used as template for flash calculations).
     */
    private transient SystemInterface referenceSystem;

    /**
     * ISO 6976 standard for quality calculations.
     */
    private transient Standard_ISO6976 standardISO6976;

    /**
     * Current vapor composition from last flash.
     */
    private Map<String, Double> currentVaporComposition;

    /**
     * Current bulk liquid temperature (K).
     */
    private double bulkTemperature;

    /**
     * Current bulk liquid density (kg/m3).
     */
    private double bulkDensity;

    /**
     * Current total liquid moles.
     */
    private double totalLiquidMoles;

    /**
     * Sloshing mixing enhancement factor (1.0 = no sloshing, &gt;1.0 = enhanced mixing).
     */
    private double sloshingMixingFactor = 1.0;

    /**
     * Whether to use GERG-2008 EOS for density and quality calculations.
     */
    private boolean useGERG2008 = false;

    /**
     * Tank geometry model (optional, overrides surface area if set).
     */
    private TankGeometry tankGeometry;

    /**
     * Multi-zone heat transfer model (optional, overrides simple U*A if set).
     */
    private TankHeatTransferModel heatTransferModel;

    /**
     * Methane number calculator (optional, overrides simplified correlation if set).
     */
    private MethaneNumberCalculator methaneNumberCalculator;

    /**
     * Sloshing model (optional, overrides constant sloshing factor if set).
     */
    private LNGSloshingModel sloshingModel;

    /**
     * Effective diffusion coefficient for inter-layer mass transfer (m2/s).
     */
    private double effectiveDiffusionCoeff = 1.0e-9;

    /**
     * Constructor for LNGTankLayeredModel.
     *
     * @param referenceSystem template thermodynamic system (defines EOS and components)
     */
    public LNGTankLayeredModel(SystemInterface referenceSystem) {
        this.referenceSystem = referenceSystem;
        this.layers = new ArrayList<LNGTankLayer>();
        this.currentVaporComposition = new LinkedHashMap<String, Double>();
    }

    public void initialise(double totalLiquidVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addLayerOnTop(LNGTankLayer layer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LNGAgeingResult step(double timeStepHours, double currentAmbientTemp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Build a thermo system for flash calculation from a layer's composition.
     *
     * @param layer the tank layer
     * @return configured thermo system ready for flash
     */
    private SystemInterface buildFlashSystem(LNGTankLayer layer) {
        SystemInterface system = referenceSystem.clone();
        system.setPressure(tankPressure);
        system.setTemperature(layer.getTemperature());
        // Set composition from layer
        system.init(0);
        double currentMoles = system.getTotalNumberOfMoles();
        Map<String, Double> comp = layer.getComposition();
        for (int i = 0; i < system.getPhase(0).getNumberOfComponents(); i++) {
            String name = system.getPhase(0).getComponent(i).getComponentName();
            double targetFrac = comp.containsKey(name) ? comp.get(name) : 0.0;
            double currentFrac = system.getPhase(0).getComponent(i).getz();
            double molesNeeded = (targetFrac - currentFrac) * layer.getTotalMoles();
            if (Math.abs(molesNeeded) > 1e-20) {
                system.addComponent(name, molesNeeded);
            }
        }
        return system;
    }

    /**
     * Estimate latent heat of vaporisation from a flashed system (J/kg).
     *
     * @param flashSystem flashed thermo system with gas and liquid phases
     * @return latent heat (J/kg), or default 510000 if calculation fails
     */
    private double estimateLatentHeat(SystemInterface flashSystem) {
        try {
            flashSystem.initProperties();
            if (flashSystem.getNumberOfPhases() > 1 && flashSystem.hasPhaseType("gas") && flashSystem.hasPhaseType("oil")) {
                double hGas = flashSystem.getPhase("gas").getEnthalpy() / flashSystem.getPhase("gas").getNumberOfMolesInPhase() / flashSystem.getPhase("gas").getMolarMass("kg/mol");
                double hLiq = flashSystem.getPhase("oil").getEnthalpy() / flashSystem.getPhase("oil").getNumberOfMolesInPhase() / flashSystem.getPhase("oil").getMolarMass("kg/mol");
                double calc = Math.abs(hGas - hLiq);
                if (calc > 100.0) {
                    return calc;
                }
            }
        } catch (Exception ex) {
            logger.debug("Latent heat estimation failed, using default", ex);
        }
        // default LNG latent heat J/kg
        return 510000.0;
    }

    /**
     * Estimate molar heat capacity of the liquid phase (J/(mol*K)).
     *
     * @param flashSystem flashed thermo system
     * @return molar Cp (J/(mol*K)), or default 55.0 if estimation fails
     */
    private double estimateCp(SystemInterface flashSystem) {
        try {
            if (flashSystem.hasPhaseType("oil")) {
                // Cp in J/(mol*K)
                double cpMass = flashSystem.getPhase("oil").getCp("J/kgK");
                double molarMass = flashSystem.getPhase("oil").getMolarMass("kg/mol");
                return cpMass * molarMass;
            }
        } catch (Exception ex) {
            logger.debug("Cp estimation failed, using default", ex);
        }
        // approximate molar Cp for LNG in J/(mol*K)
        return 55.0;
    }

    /**
     * Distribute heat ingress across multiple layers based on wall contact fraction.
     *
     * @param totalHeatJ total heat ingress (J)
     * @param flashSystem thermo system for Cp estimation
     */
    private void distributeHeatToLayers(double totalHeatJ, SystemInterface flashSystem) {
        double totalVolume = 0;
        for (LNGTankLayer layer : layers) {
            totalVolume += layer.getVolume();
        }
        double cpEstimate = estimateCp(flashSystem);
        for (LNGTankLayer layer : layers) {
            double fraction = (totalVolume > 0) ? layer.getVolume() / totalVolume : 1.0 / layers.size();
            layer.addHeat(totalHeatJ * fraction, cpEstimate);
        }
    }

    /**
     * Update bulk properties from all layers.
     */
    private void updateBulkProperties() {
        double totalMoles = 0;
        double totalMass = 0;
        double totalVolume = 0;
        double weightedTemp = 0;
        for (LNGTankLayer layer : layers) {
            totalMoles += layer.getTotalMoles();
            double mass = layer.getMass();
            totalMass += mass;
            totalVolume += layer.getVolume();
            weightedTemp += layer.getTemperature() * mass;
        }
        this.totalLiquidMoles = totalMoles;
        if (totalMass > 0) {
            this.bulkTemperature = weightedTemp / totalMass;
        }
        if (totalVolume > 0) {
            this.bulkDensity = totalMass / totalVolume;
        }
    }

    /**
     * Merge layers whose density difference is below threshold.
     */
    private void mergeSimilarLayers() {
        if (layers.size() < 2) {
            return;
        }
        // Apply sloshing mixing: if wave height causes significant sloshing, reduce threshold
        double effectiveThreshold = layerMergeDensityThreshold / sloshingMixingFactor;
        List<LNGTankLayer> merged = new ArrayList<LNGTankLayer>();
        LNGTankLayer current = layers.get(0);
        for (int i = 1; i < layers.size(); i++) {
            LNGTankLayer next = layers.get(i);
            if (current.getDensityDifference(next) < effectiveThreshold) {
                current = mergeTwoLayers(current, next);
            } else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);
        // Re-index layers
        for (int i = 0; i < merged.size(); i++) {
            merged.get(i).setLayerIndex(i);
        }
        this.layers = merged;
    }

    /**
     * Merge two layers into one (mass-weighted mixing).
     *
     * @param lower lower layer
     * @param upper upper layer
     * @return merged layer
     */
    private LNGTankLayer mergeTwoLayers(LNGTankLayer lower, LNGTankLayer upper) {
        double totalMoles = lower.getTotalMoles() + upper.getTotalMoles();
        double massLow = lower.getMass();
        double massUp = upper.getMass();
        double totalMass = massLow + massUp;
        // Mass-weighted temperature
        double mergedTemp = (totalMass > 0) ? (lower.getTemperature() * massLow + upper.getTemperature() * massUp) / totalMass : lower.getTemperature();
        // Mole-averaged composition
        Map<String, Double> mergedComp = new LinkedHashMap<String, Double>();
        for (Map.Entry<String, Double> entry : lower.getComposition().entrySet()) {
            String comp = entry.getKey();
            double xLow = entry.getValue() * lower.getTotalMoles();
            double xUp = upper.getComposition().containsKey(comp) ? upper.getComposition().get(comp) * upper.getTotalMoles() : 0.0;
            mergedComp.put(comp, (xLow + xUp) / totalMoles);
        }
        // Add any components only in upper
        for (Map.Entry<String, Double> entry : upper.getComposition().entrySet()) {
            if (!mergedComp.containsKey(entry.getKey())) {
                mergedComp.put(entry.getKey(), entry.getValue() * upper.getTotalMoles() / totalMoles);
            }
        }
        LNGTankLayer merged = new LNGTankLayer(lower.getLayerIndex(), totalMoles, mergedTemp, lower.getPressure());
        merged.setComposition(mergedComp);
        merged.setVolume(lower.getVolume() + upper.getVolume());
        merged.setMolarMass((totalMass > 0) ? totalMass / totalMoles : lower.getMolarMass());
        merged.setDensity((merged.getVolume() > 0) ? totalMass / merged.getVolume() : lower.getDensity());
        return merged;
    }

    /**
     * Build an ageing result snapshot from current state.
     *
     * @param heatIngressW heat ingress (W)
     * @param bogMassRateKgHr BOG mass flow rate (kg/hr)
     * @param bogMolesStep BOG moles removed this step
     * @return result snapshot
     */
    private LNGAgeingResult buildResult(double heatIngressW, double bogMassRateKgHr, double bogMolesStep) {
        LNGAgeingResult result = new LNGAgeingResult();
        result.setTemperature(bulkTemperature);
        result.setPressure(tankPressure);
        result.setDensity(bulkDensity);
        result.setHeatIngressKW(heatIngressW / 1000.0);
        result.setBogMassFlowRate(bogMassRateKgHr);
        result.setAmbientTemperature(ambientTemperature);
        result.setNumberOfLayers(layers.size());
        // Calculate total liquid volume and mass
        double totalVol = 0;
        double totalMass = 0;
        for (LNGTankLayer layer : layers) {
            totalVol += layer.getVolume();
            totalMass += layer.getMass();
        }
        result.setLiquidVolume(totalVol);
        result.setLiquidMass(totalMass);
        result.setLiquidMoles(totalLiquidMoles);
        // BOR %/day
        if (totalMass > 0) {
            result.setBoilOffRatePctPerDay(bogMassRateKgHr * 24.0 / totalMass * 100.0);
        }
        // Max density difference between layers
        if (layers.size() > 1) {
            double maxDiff = 0;
            for (int i = 0; i < layers.size() - 1; i++) {
                double diff = layers.get(i).getDensityDifference(layers.get(i + 1));
                if (diff > maxDiff) {
                    maxDiff = diff;
                }
            }
            result.setMaxLayerDensityDifference(maxDiff);
        }
        // Get bulk liquid and vapor composition
        result.setLiquidComposition(getBulkLiquidComposition());
        result.setVaporComposition(new LinkedHashMap<String, Double>(currentVaporComposition));
        // Calculate quality KPIs using ISO 6976 if available
        calculateQualityKPIs(result);
        return result;
    }

    /**
     * Calculate ISO 6976 quality KPIs (WI, GCV) from current state.
     *
     * <p>
     * If GERG-2008 mode is enabled, uses GERG-2008 EOS for density calculation. Always uses ISO 6976 for calorific
     * values.
     * </p>
     *
     * @param result ageing result to populate with quality data
     */
    private void calculateQualityKPIs(LNGAgeingResult result) {
        if (standardISO6976 == null || layers.isEmpty()) {
            return;
        }
        try {
            LNGTankLayer topLayer = layers.get(layers.size() - 1);
            SystemInterface qualitySystem = buildFlashSystem(topLayer);
            qualitySystem.init(0);
            ThermodynamicOperations ops = new ThermodynamicOperations(qualitySystem);
            ops.bubblePointTemperatureFlash();
            qualitySystem.init(0);
            // Density calculation: GERG-2008 or ISO 6578
            if (useGERG2008) {
                double gergDensity = calculateGERG2008Density(topLayer);
                if (gergDensity > 0) {
                    result.setDensity(gergDensity);
                } else {
                    // Fall back to ISO 6578
                    Standard_ISO6578 densityStd = new Standard_ISO6578(qualitySystem);
                    densityStd.calculate();
                    result.setDensity(densityStd.getValue("density"));
                }
            } else {
                Standard_ISO6578 densityStd = new Standard_ISO6578(qualitySystem);
                densityStd.calculate();
                result.setDensity(densityStd.getValue("density"));
            }
            // ISO 6976 quality
            standardISO6976.setThermoSystem(qualitySystem);
            standardISO6976.calculate();
            result.setWobbeIndex(standardISO6976.getValue("SuperiorWobbeIndex") / 1000.0);
            result.setGcvVolumetric(standardISO6976.getValue("SuperiorCalorificValue") / 1000.0);
            standardISO6976.setReferenceType("mass");
            result.setGcvMass(standardISO6976.getValue("SuperiorCalorificValue") / 1000.0);
            standardISO6976.setReferenceType("volume");
            // Methane Number — use calculator if available, otherwise simplified correlation
            Map<String, Double> comp = topLayer.getComposition();
            if (methaneNumberCalculator != null) {
                result.setMethaneNumber(methaneNumberCalculator.calculate(comp));
            } else {
                double xC1 = comp.containsKey("methane") ? comp.get("methane") : 0;
                double xC2 = comp.containsKey("ethane") ? comp.get("ethane") : 0;
                double xC3 = comp.containsKey("propane") ? comp.get("propane") : 0;
                double xN2 = comp.containsKey("nitrogen") ? comp.get("nitrogen") : 0;
                double mn = 137.78 * xC1 - 29.948 * xC2 - 18.193 * xC3 - 167.06 * xN2;
                if (mn < 0) {
                    mn = 0;
                }
                result.setMethaneNumber(mn);
            }
        } catch (Exception ex) {
            logger.warn("Failed to calculate quality KPIs", ex);
        }
    }

    /**
     * Calculate LNG density using GERG-2008 EOS.
     *
     * <p>
     * Creates a GERG-2008 thermo system from the layer composition, runs a TP flash at the layer temperature and tank
     * pressure, and returns the liquid density. This provides higher accuracy density than the Klosek-McKinley (ISO 6578)
     * correlation.
     * </p>
     *
     * @param layer the tank layer
     * @return density (kg/m3) or -1 if calculation fails
     */
    private double calculateGERG2008Density(LNGTankLayer layer) {
        try {
            SystemGERG2008Eos gergSystem = new SystemGERG2008Eos(layer.getTemperature(), tankPressure);
            Map<String, Double> comp = layer.getComposition();
            for (Map.Entry<String, Double> entry : comp.entrySet()) {
                if (entry.getValue() > 1e-10) {
                    gergSystem.addComponent(entry.getKey(), entry.getValue());
                }
            }
            gergSystem.setMixingRule(2);
            gergSystem.init(0);
            ThermodynamicOperations gergOps = new ThermodynamicOperations(gergSystem);
            gergOps.TPflash();
            gergSystem.initProperties();
            if (gergSystem.hasPhaseType("oil")) {
                return gergSystem.getPhase("oil").getDensity("kg/m3");
            } else if (gergSystem.getNumberOfPhases() > 0) {
                return gergSystem.getPhase(0).getDensity("kg/m3");
            }
        } catch (Exception ex) {
            logger.debug("GERG-2008 density calculation failed, falling back to ISO 6578", ex);
        }
        return -1;
    }

    /**
     * Apply inter-layer molecular diffusion using Fick's first law.
     *
     * <p>
     * For each pair of adjacent layers, calculate mass transfer flux: J_i = D_eff * (c_upper_i - c_lower_i) / delta_h,
     * where c is concentration (mole fraction), and transfer moles to equalise compositions over time. The effective
     * diffusion coefficient includes both molecular diffusion and turbulent eddy diffusion from natural convection.
     * </p>
     *
     * @param timeStepHours time step (hours)
     */
    private void applyInterLayerDiffusion(double timeStepHours) {
        double dtSeconds = timeStepHours * 3600.0;
        for (int i = 0; i < layers.size() - 1; i++) {
            LNGTankLayer lower = layers.get(i);
            LNGTankLayer upper = layers.get(i + 1);
            // Estimate interface area and layer height
            double interfaceArea = estimateInterfaceArea();
            double deltaH = estimateLayerSpacing(lower, upper);
            if (deltaH <= 0 || interfaceArea <= 0) {
                continue;
            }
            Map<String, Double> lowerComp = lower.getComposition();
            Map<String, Double> upperComp = upper.getComposition();
            // Moles transferred per component: dn = D_eff * A * (c_upper - c_lower) / dH * dt
            // c here is mole fraction (simplified — full model would use molar concentration)
            double transferScale = effectiveDiffusionCoeff * interfaceArea * dtSeconds / deltaH;
            // Limit transfer to avoid instability (max 1% of smaller layer per step)
            double maxTransfer = Math.min(lower.getTotalMoles(), upper.getTotalMoles()) * 0.01;
            transferScale = Math.min(transferScale, maxTransfer);
            Map<String, Double> newLowerComp = new LinkedHashMap<String, Double>(lowerComp);
            Map<String, Double> newUpperComp = new LinkedHashMap<String, Double>(upperComp);
            for (String comp : lowerComp.keySet()) {
                double xLower = lowerComp.containsKey(comp) ? lowerComp.get(comp) : 0;
                double xUpper = upperComp.containsKey(comp) ? upperComp.get(comp) : 0;
                double diff = xUpper - xLower;
                if (Math.abs(diff) > 1e-12) {
                    double molesTransferred = diff * transferScale;
                    // Transfer from higher concentration to lower
                    double fracOfLower = lower.getTotalMoles() > 0 ? molesTransferred / lower.getTotalMoles() : 0;
                    double fracOfUpper = upper.getTotalMoles() > 0 ? molesTransferred / upper.getTotalMoles() : 0;
                    newLowerComp.put(comp, Math.max(0, xLower + fracOfLower));
                    newUpperComp.put(comp, Math.max(0, xUpper - fracOfUpper));
                }
            }
            lower.setComposition(newLowerComp);
            upper.setComposition(newUpperComp);
        }
    }

    /**
     * Estimate the liquid cross-sectional area for diffusion interface.
     *
     * @return interface area (m2)
     */
    private double estimateInterfaceArea() {
        if (tankGeometry != null) {
            return tankGeometry.getLiquidSurfaceArea(getCurrentFillFraction());
        }
        // Default: assume cylindrical with 40m diameter
        double diameter = 40.0;
        return Math.PI * diameter * diameter / 4.0;
    }

    /**
     * Estimate the vertical spacing between two layer centres.
     *
     * @param lower lower layer
     * @param upper upper layer
     * @return spacing (m)
     */
    private double estimateLayerSpacing(LNGTankLayer lower, LNGTankLayer upper) {
        double area = estimateInterfaceArea();
        if (area <= 0) {
            return 1.0;
        }
        double hLower = lower.getVolume() / area;
        double hUpper = upper.getVolume() / area;
        return (hLower + hUpper) / 2.0;
    }

    public double getCurrentFillFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getBulkLiquidComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<LNGTankLayer> getLayers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalTankVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTotalTankVolume(double totalTankVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTankPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTankPressure(double tankPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallHeatTransferCoeff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOverallHeatTransferCoeff(double u) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTankSurfaceArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTankSurfaceArea(double tankSurfaceArea) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBulkTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBulkDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalLiquidMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getCurrentVaporComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLayerMergeDensityThreshold() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLayerMergeDensityThreshold(double threshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSloshingMixingFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSloshingMixingFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getReferenceSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseGERG2008(boolean useGERG2008) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseGERG2008() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTankGeometry(TankGeometry geometry) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TankGeometry getTankGeometry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatTransferModel(TankHeatTransferModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TankHeatTransferModel getHeatTransferModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMethaneNumberCalculator(MethaneNumberCalculator calculator) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethaneNumberCalculator getMethaneNumberCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSloshingModel(LNGSloshingModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LNGSloshingModel getSloshingModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEffectiveDiffusionCoeff(double diffCoeff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEffectiveDiffusionCoeff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
