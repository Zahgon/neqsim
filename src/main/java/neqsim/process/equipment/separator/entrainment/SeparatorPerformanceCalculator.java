package neqsim.process.equipment.separator.entrainment;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;

/**
 * Calculates detailed separation performance for a separator or scrubber using droplet size distributions and grade
 * efficiency curves.
 *
 * <p>
 * This calculator provides an optional, physics-based alternative to the simple entrainment fractions in the base
 * {@code Separator} class. When enabled, it computes entrainment from first-principles using:
 * </p>
 *
 * <ol>
 * <li><b>Inlet droplet size distribution</b> (Rosin-Rammler, log-normal, or from Hinze correlation)</li>
 * <li><b>Gravity separation section</b> — cut diameter from vessel geometry and gas/liquid residence time</li>
 * <li><b>Mist eliminator grade efficiency</b> — wire mesh, vane pack, cyclone, or custom</li>
 * <li><b>Liquid-liquid separation</b> (three-phase) — oil/water droplet settling with plate pack option</li>
 * </ol>
 *
 * <p>
 * The overall entrainment is the fraction of the inlet DSD that passes through all separation stages without being
 * captured. For three-phase separators, separate calculations are performed for gas-oil, gas-water, oil-in-water, and
 * water-in-oil entrainment.
 * </p>
 *
 * <p>
 * <b>Usage pattern:</b>
 * </p>
 *
 * <pre>
 * SeparatorPerformanceCalculator calc = new SeparatorPerformanceCalculator();
 *
 * // Configure inlet DSD (e.g., from pipe flow)
 * calc.setGasLiquidDSD(DropletSizeDistribution.rosinRammler(100e-6, 2.6));
 *
 * // Configure mist eliminator
 * calc.setMistEliminatorCurve(GradeEfficiencyCurve.wireMeshDefault());
 *
 * // Run calculation
 * calc.calculate(gasDensity, oilDensity, waterDensity, gasViscosity, oilViscosity, waterViscosity, gasVelocity,
 *     separatorDiameter, separatorLength, orientation, liquidLevelFraction);
 *
 * // Get results
 * double oilInGas = calc.getOilInGasFraction();
 * double waterInGas = calc.getWaterInGasFraction();
 * </pre>
 *
 * @author NeqSim team
 * @version 1.0
 */
public class SeparatorPerformanceCalculator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Gravitational acceleration [m/s2].
     */
    private static final double G = 9.81;

    // -- Configuration --
    /**
     * Inlet droplet size distribution for liquid-in-gas.
     */
    private DropletSizeDistribution gasLiquidDSD;

    /**
     * Inlet droplet size distribution for oil-in-water (three-phase).
     */
    private DropletSizeDistribution oilInWaterDSD;

    /**
     * Inlet droplet size distribution for water-in-oil (three-phase).
     */
    private DropletSizeDistribution waterInOilDSD;

    /**
     * Inlet droplet size distribution for gas bubbles in liquid.
     */
    private DropletSizeDistribution gasBubbleDSD;

    /**
     * Grade efficiency curve for the mist eliminator (gas section).
     */
    private GradeEfficiencyCurve mistEliminatorCurve;

    /**
     * Grade efficiency curve for oil-water coalescer (if present).
     */
    private GradeEfficiencyCurve oilWaterCoalescerCurve;

    /**
     * Whether to include gravity pre-separation before mist eliminator.
     */
    private boolean includeGravitySection = true;

    // -- Enhanced framework (flow regime, inlet device, geometry, database) --
    /**
     * Flow regime calculator for the inlet pipe.
     */
    private MultiphaseFlowRegime flowRegimeCalc;

    /**
     * Inlet device model.
     */
    private InletDeviceModel inletDeviceModel;

    /**
     * Separator geometry calculator.
     */
    private SeparatorGeometryCalculator geometryCalc;

    /**
     * Whether to use the enhanced calculation chain (flow regime + inlet device + geometry).
     */
    private boolean useEnhancedCalculation = false;

    /**
     * Inlet pipe diameter [m] for flow regime prediction.
     */
    private double inletPipeDiameter = 0.2;

    /**
     * Gas-liquid interfacial tension [N/m] for DSD generation.
     */
    private double surfaceTension = 0.025;

    /**
     * Oil-water interfacial tension [N/m] for liquid-liquid DSD estimation.
     */
    private double oilWaterInterfacialTension = 0.030;

    /**
     * Liquid-liquid residence time override [s]. Zero means use geometry-calculated value.
     */
    private double liquidLiquidResidenceTimeOverride = 0.0;

    /**
     * Oil volume fraction in the liquid phase [0-1] for three-phase calculations. Defaults to 0.5 (equal oil/water
     * split). Set via {@link #setOilVolumeFraction(double)} when the actual oil/water split is known from the
     * thermodynamic system.
     */
    private double oilVolumeFraction = 0.5;

    /**
     * Whether to apply turbulent diffusion correction to the gravity cut diameter.
     */
    private boolean applyTurbulenceCorrection = true;

    /**
     * Whether flooding was detected in the mist eliminator.
     */
    private boolean mistEliminatorFlooded = false;

    /**
     * DSD after inlet device transformation (intermediate result).
     */
    private DropletSizeDistribution postInletDeviceDSD;

    /**
     * API 12J compliance result (populated after calculate() if geometry is known).
     */
    private transient DropletSettlingCalculator.ApiComplianceResult apiComplianceResult;

    // -- Results --
    /**
     * Calculated oil-in-gas entrainment fraction (volume basis).
     */
    private double oilInGasFraction = 0.0;

    /**
     * Calculated water-in-gas entrainment fraction (volume basis).
     */
    private double waterInGasFraction = 0.0;

    /**
     * Calculated gas-in-oil carry-under fraction (volume basis).
     */
    private double gasInOilFraction = 0.0;

    /**
     * Calculated gas-in-water carry-under fraction (volume basis).
     */
    private double gasInWaterFraction = 0.0;

    /**
     * Calculated oil-in-water fraction (volume basis).
     */
    private double oilInWaterFraction = 0.0;

    /**
     * Calculated water-in-oil fraction (volume basis).
     */
    private double waterInOilFraction = 0.0;

    /**
     * Gravity section efficiency for gas-liquid separation.
     */
    private double gravitySectionEfficiency = 0.0;

    /**
     * Mist eliminator efficiency.
     */
    private double mistEliminatorEfficiency = 0.0;

    /**
     * Overall gas-liquid separation efficiency.
     */
    private double overallGasLiquidEfficiency = 0.0;

    /**
     * Gravity section cut diameter [m].
     */
    private double gravityCutDiameter = 0.0;

    /**
     * Liquid-liquid gravity section efficiency.
     */
    private double liquidLiquidGravityEfficiency = 0.0;

    /**
     * K-factor (Souders-Brown) at operating conditions.
     */
    private double kFactor = 0.0;

    /**
     * K-factor utilization (operating K / design K).
     */
    private double kFactorUtilization = 0.0;

    /**
     * Calibration multiplier for liquid-in-gas carryover fractions.
     */
    private double liquidInGasCalibrationFactor = 1.0;

    /**
     * Calibration multiplier for gas carry-under fractions (gas in liquid).
     */
    private double gasCarryUnderCalibrationFactor = 1.0;

    /**
     * Calibration multiplier for liquid-liquid cross-contamination fractions.
     */
    private double liquidLiquidCalibrationFactor = 1.0;

    /**
     * Inlet device bulk separation efficiency.
     */
    private double inletDeviceBulkEfficiency = 0.0;

    /**
     * Flow regime at separator inlet.
     */
    private MultiphaseFlowRegime.FlowRegime inletFlowRegime;

    /**
     * Creates a new SeparatorPerformanceCalculator with default settings.
     */
    public SeparatorPerformanceCalculator() {
        // Defaults: no DSD set, user must configure before calculating
    }

    public void calculate(double gasDensity, double oilDensity, double waterDensity, double gasViscosity, double oilViscosity, double waterViscosity, double gasVelocity, double vesselDiameter, double vesselLength, String orientation, double liquidLevelFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Applies user-defined calibration multipliers to calculated entrainment fractions.
     *
     * <p>
     * This preserves the mechanistic model structure while allowing reconciliation to plant/vendor test data. All
     * calibrated values are clamped to [0, 1].
     * </p>
     */
    private void applyCalibrationFactors() {
        oilInGasFraction = clamp01(oilInGasFraction * liquidInGasCalibrationFactor);
        waterInGasFraction = clamp01(waterInGasFraction * liquidInGasCalibrationFactor);
        gasInOilFraction = clamp01(gasInOilFraction * gasCarryUnderCalibrationFactor);
        gasInWaterFraction = clamp01(gasInWaterFraction * gasCarryUnderCalibrationFactor);
        oilInWaterFraction = clamp01(oilInWaterFraction * liquidLiquidCalibrationFactor);
        waterInOilFraction = clamp01(waterInOilFraction * liquidLiquidCalibrationFactor);
    }

    /**
     * Clamps a value to the physical [0, 1] range.
     *
     * @param value raw value
     * @return clamped value in [0, 1]
     */
    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    /**
     * Standard calculation path (original implementation).
     *
     * @param gasDensity gas density [kg/m3]
     * @param oilDensity oil density [kg/m3]
     * @param waterDensity water density [kg/m3]
     * @param gasViscosity gas viscosity [Pa.s]
     * @param oilViscosity oil viscosity [Pa.s]
     * @param waterViscosity water viscosity [Pa.s]
     * @param gasVelocity gas velocity [m/s]
     * @param vesselDiameter vessel diameter [m]
     * @param vesselLength vessel length [m]
     * @param orientation vessel orientation
     * @param liquidLevelFraction liquid level fraction
     */
    private void calculateStandard(double gasDensity, double oilDensity, double waterDensity, double gasViscosity, double oilViscosity, double waterViscosity, double gasVelocity, double vesselDiameter, double vesselLength, String orientation, double liquidLevelFraction) {
        // --- Gas-liquid separation ---
        if (gasLiquidDSD != null && (oilDensity > 0 || waterDensity > 0)) {
            double liquidDensity = (oilDensity > 0) ? oilDensity : waterDensity;
            double liquidViscosity = (oilDensity > 0) ? oilViscosity : waterViscosity;
            calcGasLiquidSeparation(gasDensity, liquidDensity, gasViscosity, gasVelocity, vesselDiameter, vesselLength, orientation, liquidLevelFraction);
            double totalEntrainmentFraction = 1.0 - overallGasLiquidEfficiency;
            // Split entrainment between oil and water based on relative liquid volumes
            if (oilDensity > 0 && waterDensity > 0) {
                // Three-phase: split proportionally (simplified — in reality, feed composition matters)
                oilInGasFraction = totalEntrainmentFraction;
                waterInGasFraction = totalEntrainmentFraction;
            } else if (oilDensity > 0) {
                oilInGasFraction = totalEntrainmentFraction;
            } else {
                waterInGasFraction = totalEntrainmentFraction;
            }
        }
        // --- Gas bubble carry-under in liquid ---
        if (gasBubbleDSD != null && (oilDensity > 0 || waterDensity > 0)) {
            double liquidDensity = (oilDensity > 0) ? oilDensity : waterDensity;
            double liquidViscosity = (oilDensity > 0) ? oilViscosity : waterViscosity;
            calcGasBubbleCarryUnder(gasDensity, liquidDensity, liquidViscosity, gasVelocity, vesselDiameter, vesselLength, orientation, liquidLevelFraction);
        }
        // --- Liquid-liquid separation (three-phase) ---
        if (oilDensity > 0 && waterDensity > 0) {
            calcLiquidLiquidSeparation(oilDensity, waterDensity, oilViscosity, waterViscosity, vesselDiameter, vesselLength, orientation, liquidLevelFraction);
        }
        // --- Build API 12J compliance if enough info is available ---
        if (gravityCutDiameter > 0) {
            double liqResTime = estimateLiquidResidenceTime(vesselDiameter, vesselLength, orientation, liquidLevelFraction, gasVelocity);
            boolean hasMe = (mistEliminatorCurve != null);
            boolean isThreePhase = (oilDensity > 0 && waterDensity > 0);
            apiComplianceResult = DropletSettlingCalculator.checkApi12JCompliance(gravityCutDiameter, kFactor, hasMe, liqResTime, orientation, isThreePhase);
        }
    }

    /**
     * Enhanced calculation chain integrating flow regime prediction, inlet device modeling, detailed vessel geometry, and
     * database-driven internals performance.
     *
     * <p>
     * Calculation sequence:
     * </p>
     * <ol>
     * <li>Predict inlet pipe flow regime and generate regime-specific DSD</li>
     * <li>Model inlet device: bulk separation, DSD transformation, pressure drop</li>
     * <li>Calculate vessel geometry: gas/liquid areas, settling heights, K-factor</li>
     * <li>Gravity section: droplet settling with proper residence time from geometry</li>
     * <li>Mist eliminator: grade efficiency with K-factor flooding check</li>
     * <li>Liquid-liquid separation with geometry-based residence time (three-phase)</li>
     * </ol>
     *
     * @param gasDensity gas phase density [kg/m3]
     * @param oilDensity oil phase density [kg/m3], 0 if no oil
     * @param waterDensity water phase density [kg/m3], 0 if no water
     * @param gasViscosity gas phase dynamic viscosity [Pa.s]
     * @param oilViscosity oil phase dynamic viscosity [Pa.s]
     * @param waterViscosity water phase dynamic viscosity [Pa.s]
     * @param gasVelocity superficial gas velocity in gas section [m/s]
     * @param vesselDiameter internal diameter of separator [m]
     * @param vesselLength length of separator [m]
     * @param orientation "horizontal" or "vertical"
     * @param liquidLevelFraction fraction of vessel cross-section occupied by liquid [0-1]
     */
    private void calculateEnhanced(double gasDensity, double oilDensity, double waterDensity, double gasViscosity, double oilViscosity, double waterViscosity, double gasVelocity, double vesselDiameter, double vesselLength, String orientation, double liquidLevelFraction) {
        double liquidDensity = (oilDensity > 0) ? oilDensity : waterDensity;
        double liquidViscosity = (oilDensity > 0) ? oilViscosity : waterViscosity;
        boolean isVertical = "vertical".equalsIgnoreCase(orientation);
        // ============================================================
        // STAGE 1: Flow regime prediction and inlet DSD generation
        // ============================================================
        if (flowRegimeCalc == null) {
            flowRegimeCalc = new MultiphaseFlowRegime();
        }
        // Estimate superficial liquid velocity from gas velocity and liquid fraction
        double superficialLiquidVelocity = gasVelocity * liquidLevelFraction / (1.0 - liquidLevelFraction + 1e-10);
        if (superficialLiquidVelocity < 0.001) {
            // minimum to avoid degenerate regime
            superficialLiquidVelocity = 0.01;
        }
        // Configure and run flow regime prediction
        flowRegimeCalc.setGasDensity(gasDensity);
        flowRegimeCalc.setLiquidDensity(liquidDensity);
        flowRegimeCalc.setGasViscosity(gasViscosity);
        flowRegimeCalc.setLiquidViscosity(liquidViscosity);
        flowRegimeCalc.setSurfaceTension(surfaceTension);
        flowRegimeCalc.setPipeDiameter(inletPipeDiameter);
        flowRegimeCalc.setGasSuperficialVelocity(gasVelocity);
        flowRegimeCalc.setLiquidSuperficialVelocity(superficialLiquidVelocity);
        flowRegimeCalc.setPipeOrientation(isVertical ? "vertical" : "horizontal");
        flowRegimeCalc.predict();
        inletFlowRegime = flowRegimeCalc.getPredictedRegime();
        // Generate regime-specific DSD if none explicitly set
        DropletSizeDistribution workingDSD = gasLiquidDSD;
        if (workingDSD == null) {
            workingDSD = flowRegimeCalc.getGeneratedDSD();
        }
        // ============================================================
        // STAGE 2: Inlet device modeling
        // ============================================================
        if (inletDeviceModel == null) {
            inletDeviceModel = new InletDeviceModel(InletDeviceModel.InletDeviceType.HALF_PIPE);
        }
        // Estimate actual volume flows from superficial velocities and pipe area
        double pipeArea = Math.PI * inletPipeDiameter * inletPipeDiameter / 4.0;
        double gasVolumeFlow = gasVelocity * pipeArea;
        double liquidVolumeFlow = superficialLiquidVelocity * pipeArea;
        inletDeviceModel.setInletNozzleDiameter(inletPipeDiameter);
        if (workingDSD != null) {
            inletDeviceModel.calculate(workingDSD, gasDensity, liquidDensity, gasVolumeFlow, liquidVolumeFlow, surfaceTension);
        }
        inletDeviceBulkEfficiency = inletDeviceModel.getBulkSeparationEfficiency();
        postInletDeviceDSD = inletDeviceModel.getDownstreamDSD();
        // Use post-inlet-device DSD for downstream stages
        DropletSizeDistribution gravityInletDSD = (postInletDeviceDSD != null) ? postInletDeviceDSD : workingDSD;
        // ============================================================
        // STAGE 3: Vessel geometry calculation
        // ============================================================
        if (geometryCalc == null) {
            geometryCalc = new SeparatorGeometryCalculator();
        }
        geometryCalc.setOrientation(isVertical ? "vertical" : "horizontal");
        geometryCalc.setInternalDiameter(vesselDiameter);
        geometryCalc.setTangentToTangentLength(vesselLength);
        geometryCalc.setNormalLiquidLevel(liquidLevelFraction);
        // Estimate actual vessel flows from vessel geometry
        double vesselArea = Math.PI * vesselDiameter * vesselDiameter / 4.0;
        double vesselGasFlow = gasVelocity * vesselArea * (1.0 - liquidLevelFraction);
        double vesselLiquidFlow = superficialLiquidVelocity * vesselArea * liquidLevelFraction;
        if (oilDensity > 0 && waterDensity > 0) {
            // Three-phase: use configured oil volume fraction (default 0.5; set via setOilVolumeFraction)
            double oilFrac = Math.max(0.01, Math.min(0.99, oilVolumeFraction));
            geometryCalc.calculateThreePhase(vesselGasFlow, vesselLiquidFlow * oilFrac, vesselLiquidFlow * (1.0 - oilFrac), oilFrac);
        } else {
            geometryCalc.calculate(vesselGasFlow, vesselLiquidFlow);
        }
        // K-factor from Souders-Brown
        kFactor = SeparatorGeometryCalculator.calcKFactor(gasVelocity, gasDensity, liquidDensity);
        double designKFactor = 0.0;
        if (mistEliminatorCurve != null) {
            // Use database design K-factor for the mist eliminator type
            SeparatorInternalsDatabase db = SeparatorInternalsDatabase.getInstance();
            String meType = mistEliminatorCurve.getType().name();
            List<SeparatorInternalsDatabase.InternalsRecord> records = db.findByType(meType);
            if (!records.isEmpty()) {
                designKFactor = records.get(0).maxKFactor;
            } else {
                // GPSA default for wire mesh
                designKFactor = 0.107;
            }
        }
        kFactorUtilization = (designKFactor > 0) ? kFactor / designKFactor : 0.0;
        mistEliminatorFlooded = kFactorUtilization > 1.0;
        // ============================================================
        // STAGE 4: Gravity section separation
        // ============================================================
        double effectiveSettlingHeight = geometryCalc.getEffectiveGasSettlingHeight();
        double gasResidenceTime = geometryCalc.getGasResidenceTime();
        if (includeGravitySection && gravityInletDSD != null) {
            gravityCutDiameter = DropletSettlingCalculator.calcCriticalDiameter(effectiveSettlingHeight, gasResidenceTime, gasDensity, liquidDensity, gasViscosity);
            // Apply turbulence correction to cut diameter (Csanady 1963 / Koenders 2015)
            double effectiveCutDiam = gravityCutDiameter;
            if (applyTurbulenceCorrection) {
                effectiveCutDiam = DropletSettlingCalculator.calcTurbulenceCorrectedCutDiameter(gravityCutDiameter, gasVelocity, effectiveSettlingHeight, kFactor, designKFactor, gasDensity, liquidDensity, gasViscosity);
            }
            GradeEfficiencyCurve gravityCurve = GradeEfficiencyCurve.gravity(effectiveCutDiam);
            gravitySectionEfficiency = gravityCurve.calcOverallEfficiency(gravityInletDSD);
            // ============================================================
            // STAGE 5: Mist eliminator (with flooding check)
            // ============================================================
            if (mistEliminatorCurve != null && !mistEliminatorFlooded) {
                mistEliminatorEfficiency = mistEliminatorCurve.calcOverallEfficiency(gravityInletDSD);
                overallGasLiquidEfficiency = calcCombinedEfficiency(gravityInletDSD, gravityCurve, mistEliminatorCurve);
            } else if (mistEliminatorCurve != null && mistEliminatorFlooded) {
                // Partially flooded: efficiency degrades linearly with excess K-factor.
                // At K_util = 1.0 (onset of flooding): efficiency = 50% of normal.
                // At K_util >= 2.0: efficiency = 0 (complete flooding / re-entrainment).
                // Based on: Fabian, P., et al. (1993). GPSA Engineering Data Book, Sec 7.
                double floodPenalty = Math.max(0.0, 1.0 - (kFactorUtilization - 1.0));
                double normalMeEff = mistEliminatorCurve.calcOverallEfficiency(gravityInletDSD);
                mistEliminatorEfficiency = normalMeEff * floodPenalty * 0.5;
                overallGasLiquidEfficiency = gravitySectionEfficiency + (1.0 - gravitySectionEfficiency) * mistEliminatorEfficiency;
            } else {
                overallGasLiquidEfficiency = gravitySectionEfficiency;
            }
        } else if (mistEliminatorCurve != null && gravityInletDSD != null && !mistEliminatorFlooded) {
            mistEliminatorEfficiency = mistEliminatorCurve.calcOverallEfficiency(gravityInletDSD);
            overallGasLiquidEfficiency = mistEliminatorEfficiency;
        }
        // --- API 12J compliance check ---
        if (gravityCutDiameter > 0) {
            double liqResTime = geometryCalc.getLiquidResidenceTime();
            if (liqResTime <= 0) {
                liqResTime = estimateLiquidResidenceTime(vesselDiameter, vesselLength, orientation, liquidLevelFraction, gasVelocity);
            }
            boolean hasMe = (mistEliminatorCurve != null);
            boolean isThreePhase = (oilDensity > 0 && waterDensity > 0);
            apiComplianceResult = DropletSettlingCalculator.checkApi12JCompliance(gravityCutDiameter, kFactor, hasMe, liqResTime, orientation, isThreePhase);
        }
        // Apply inlet device bulk efficiency (pre-gravity removal)
        // Total liquid removed = bulk + (1-bulk) * downstream_efficiency
        double combinedEfficiency = inletDeviceBulkEfficiency + (1.0 - inletDeviceBulkEfficiency) * overallGasLiquidEfficiency;
        overallGasLiquidEfficiency = Math.min(1.0, combinedEfficiency);
        // Set entrainment fractions
        double totalEntrainmentFraction = 1.0 - overallGasLiquidEfficiency;
        if (oilDensity > 0 && waterDensity > 0) {
            oilInGasFraction = totalEntrainmentFraction;
            waterInGasFraction = totalEntrainmentFraction;
        } else if (oilDensity > 0) {
            oilInGasFraction = totalEntrainmentFraction;
        } else {
            waterInGasFraction = totalEntrainmentFraction;
        }
        // ============================================================
        // STAGE 6: Gas bubble carry-under
        // ============================================================
        if (gasBubbleDSD != null && liquidDensity > 0) {
            double liquidHeight = geometryCalc.getEffectiveLiquidSettlingHeight();
            double liquidResidenceTime = geometryCalc.getLiquidResidenceTime();
            if (liquidResidenceTime <= 0) {
                liquidResidenceTime = 120.0;
            }
            double bubbleCutDiameter = DropletSettlingCalculator.calcCriticalDiameter(liquidHeight, liquidResidenceTime, liquidDensity, gasDensity, liquidViscosity);
            GradeEfficiencyCurve bubbleGravity = GradeEfficiencyCurve.gravity(bubbleCutDiameter);
            double bubbleEff = bubbleGravity.calcOverallEfficiency(gasBubbleDSD);
            gasInOilFraction = 1.0 - bubbleEff;
            gasInWaterFraction = gasInOilFraction;
        }
        // ============================================================
        // STAGE 7: Liquid-liquid separation (three-phase)
        // ============================================================
        if (oilDensity > 0 && waterDensity > 0) {
            double llResidenceTime = (liquidLiquidResidenceTimeOverride > 0) ? liquidLiquidResidenceTimeOverride : geometryCalc.getLiquidResidenceTime();
            if (llResidenceTime <= 0) {
                llResidenceTime = 300.0;
            }
            double oilPadHeight = geometryCalc.getOilPadThickness();
            if (oilPadHeight <= 0) {
                oilPadHeight = vesselDiameter * liquidLevelFraction / 2.0;
            }
            // Water droplets settling in oil
            if (waterInOilDSD != null) {
                double dCut = DropletSettlingCalculator.calcCriticalDiameter(oilPadHeight, llResidenceTime, oilDensity, waterDensity, oilViscosity);
                GradeEfficiencyCurve waterInOilGravity = GradeEfficiencyCurve.gravity(dCut);
                double gravEff = waterInOilGravity.calcOverallEfficiency(waterInOilDSD);
                if (oilWaterCoalescerCurve != null) {
                    double coalEff = oilWaterCoalescerCurve.calcOverallEfficiency(waterInOilDSD);
                    waterInOilFraction = (1.0 - gravEff) * (1.0 - coalEff);
                } else {
                    waterInOilFraction = 1.0 - gravEff;
                }
            }
            // Oil droplets rising in water
            if (oilInWaterDSD != null) {
                double waterLayerHeight = geometryCalc.getWaterLayerHeight();
                if (waterLayerHeight <= 0) {
                    waterLayerHeight = oilPadHeight;
                }
                double dCut = DropletSettlingCalculator.calcCriticalDiameter(waterLayerHeight, llResidenceTime, waterDensity, oilDensity, waterViscosity);
                GradeEfficiencyCurve oilInWaterGravity = GradeEfficiencyCurve.gravity(dCut);
                double gravEff = oilInWaterGravity.calcOverallEfficiency(oilInWaterDSD);
                if (oilWaterCoalescerCurve != null) {
                    double coalEff = oilWaterCoalescerCurve.calcOverallEfficiency(oilInWaterDSD);
                    oilInWaterFraction = (1.0 - gravEff) * (1.0 - coalEff);
                } else {
                    oilInWaterFraction = 1.0 - gravEff;
                }
                liquidLiquidGravityEfficiency = gravEff;
            }
        }
    }

    /**
     * Calculates gas-liquid separation efficiency combining gravity section and mist eliminator.
     *
     * @param gasDensity gas density [kg/m3]
     * @param liquidDensity liquid density [kg/m3]
     * @param gasViscosity gas viscosity [Pa.s]
     * @param gasVelocity superficial gas velocity [m/s]
     * @param diameter vessel diameter [m]
     * @param length vessel length [m]
     * @param orientation vessel orientation
     * @param liquidLevelFrac liquid level fraction
     */
    private void calcGasLiquidSeparation(double gasDensity, double liquidDensity, double gasViscosity, double gasVelocity, double diameter, double length, String orientation, double liquidLevelFrac) {
        // Calculate gravity section
        double gasAreaFraction = 1.0 - liquidLevelFrac;
        double availableHeight;
        double gasResidenceTime;
        if ("vertical".equalsIgnoreCase(orientation)) {
            availableHeight = length * gasAreaFraction;
            double gasArea = Math.PI * diameter * diameter / 4.0 * gasAreaFraction;
            gasResidenceTime = (gasArea > 0 && gasVelocity > 0) ? length / gasVelocity : 0.0;
        } else {
            // Horizontal: droplets must settle across the gas cap height
            availableHeight = diameter * (1.0 - liquidLevelFrac);
            double gasArea = Math.PI * diameter * diameter / 4.0 * gasAreaFraction;
            gasResidenceTime = (gasVelocity > 0) ? length / gasVelocity : 0.0;
        }
        // Calculate gravity cut diameter
        gravityCutDiameter = DropletSettlingCalculator.calcCriticalDiameter(availableHeight, gasResidenceTime, gasDensity, liquidDensity, gasViscosity);
        // Create gravity grade efficiency
        GradeEfficiencyCurve gravityCurve = GradeEfficiencyCurve.gravity(gravityCutDiameter);
        if (includeGravitySection) {
            gravitySectionEfficiency = gravityCurve.calcOverallEfficiency(gasLiquidDSD);
        }
        // Mist eliminator efficiency
        if (mistEliminatorCurve != null) {
            mistEliminatorEfficiency = mistEliminatorCurve.calcOverallEfficiency(gasLiquidDSD);
        }
        // Combined efficiency: gravity removes some droplets, mist eliminator catches the rest
        // The DSD reaching the mist eliminator is the "penetration" through gravity
        if (includeGravitySection && mistEliminatorCurve != null) {
            overallGasLiquidEfficiency = calcCombinedEfficiency(gasLiquidDSD, gravityCurve, mistEliminatorCurve);
        } else if (includeGravitySection) {
            overallGasLiquidEfficiency = gravitySectionEfficiency;
        } else if (mistEliminatorCurve != null) {
            overallGasLiquidEfficiency = mistEliminatorEfficiency;
        }
    }

    /**
     * Calculates combined efficiency of two stages in series (gravity + mist eliminator).
     *
     * <p>
     * For each size class, the combined efficiency is:
     * </p>
     *
     * <p>
     * $$ \eta_{combined}(d) = 1 - (1 - \eta_1(d)) \cdot (1 - \eta_2(d)) $$
     *
     * @param dsd droplet size distribution
     * @param stage1 first stage (gravity)
     * @param stage2 second stage (mist eliminator)
     * @return combined overall efficiency
     */
    private double calcCombinedEfficiency(DropletSizeDistribution dsd, GradeEfficiencyCurve stage1, GradeEfficiencyCurve stage2) {
        double[][] classes = dsd.getDiscreteClasses();
        double totalEfficiency = 0.0;
        for (double[] cls : classes) {
            double midDiameter = cls[1];
            double volumeFraction = cls[2];
            double eta1 = stage1.getEfficiency(midDiameter);
            double eta2 = stage2.getEfficiency(midDiameter);
            double combinedEta = 1.0 - (1.0 - eta1) * (1.0 - eta2);
            totalEfficiency += combinedEta * volumeFraction;
        }
        return Math.max(0.0, Math.min(1.0, totalEfficiency));
    }

    /**
     * Calculates gas bubble carry-under in the liquid phase.
     *
     * @param gasDensity gas density [kg/m3]
     * @param liquidDensity liquid density [kg/m3]
     * @param liquidViscosity liquid viscosity [Pa.s]
     * @param diameter vessel diameter [m]
     * @param length vessel length [m]
     * @param orientation vessel orientation
     * @param liquidLevelFrac liquid level fraction
     */
    /**
     * Estimates the liquid residence time from vessel geometry and gas velocity.
     *
     * <p>
     * Uses mass continuity to derive the superficial liquid velocity from the superficial gas velocity and the phase
     * fraction, then divides vessel length by that velocity.
     * </p>
     *
     * @param diameter vessel internal diameter [m]
     * @param length vessel tangent-to-tangent length [m]
     * @param orientation "horizontal" or "vertical"
     * @param liquidLevelFrac fraction of cross-section occupied by liquid [0-1]
     * @param gasVelocity superficial gas velocity [m/s]
     * @return estimated liquid residence time [s]
     */
    private static double estimateLiquidResidenceTime(double diameter, double length, String orientation, double liquidLevelFrac, double gasVelocity) {
        // Superficial liquid velocity via continuity (same volumetric flow density approach)
        double gasFrac = Math.max(0.01, 1.0 - liquidLevelFrac);
        double liqFrac = Math.max(0.01, liquidLevelFrac);
        double superficialLiquidVelocity = gasVelocity * gasFrac / liqFrac;
        // Liquid residence time = vessel length / liquid velocity
        return length / Math.max(superficialLiquidVelocity, 0.0001);
    }

    private void calcGasBubbleCarryUnder(double gasDensity, double liquidDensity, double liquidViscosity, double gasVelocity, double diameter, double length, String orientation, double liquidLevelFrac) {
        double liquidHeight;
        if ("vertical".equalsIgnoreCase(orientation)) {
            liquidHeight = length * liquidLevelFrac;
        } else {
            liquidHeight = diameter * liquidLevelFrac;
        }
        // Compute liquid residence time from vessel geometry and continuity (not hardcoded)
        double liquidResidenceTime = estimateLiquidResidenceTime(diameter, length, orientation, liquidLevelFrac, gasVelocity);
        if (liquidHeight <= 0) {
            liquidResidenceTime = 0.0;
        }
        double bubbleCutDiameter = DropletSettlingCalculator.calcCriticalDiameter(liquidHeight, liquidResidenceTime, liquidDensity, gasDensity, liquidViscosity);
        GradeEfficiencyCurve bubbleGravity = GradeEfficiencyCurve.gravity(bubbleCutDiameter);
        double bubbleEfficiency = bubbleGravity.calcOverallEfficiency(gasBubbleDSD);
        gasInOilFraction = 1.0 - bubbleEfficiency;
        // Simplified: same for both liquid phases
        gasInWaterFraction = gasInOilFraction;
    }

    /**
     * Calculates liquid-liquid separation (oil-water and water-oil).
     *
     * @param oilDensity oil density [kg/m3]
     * @param waterDensity water density [kg/m3]
     * @param oilViscosity oil viscosity [Pa.s]
     * @param waterViscosity water viscosity [Pa.s]
     * @param diameter vessel diameter [m]
     * @param length vessel length [m]
     * @param orientation vessel orientation
     * @param liquidLevelFrac total liquid level fraction
     */
    private void calcLiquidLiquidSeparation(double oilDensity, double waterDensity, double oilViscosity, double waterViscosity, double diameter, double length, String orientation, double liquidLevelFrac) {
        double liquidHeight;
        if ("vertical".equalsIgnoreCase(orientation)) {
            liquidHeight = length * liquidLevelFrac;
        } else {
            liquidHeight = diameter * liquidLevelFrac;
        }
        // Assume oil-water interface is at mid-liquid level
        double settlingHeight = liquidHeight / 2.0;
        // Default residence time for liquid-liquid separation
        // 5 minutes default
        double liquidResidenceTime = 300.0;
        // Water droplets settling in oil (water-in-oil)
        if (waterInOilDSD != null) {
            double dCut = DropletSettlingCalculator.calcCriticalDiameter(settlingHeight, liquidResidenceTime, oilDensity, waterDensity, oilViscosity);
            GradeEfficiencyCurve gravityCurve = GradeEfficiencyCurve.gravity(dCut);
            double gravityEff = gravityCurve.calcOverallEfficiency(waterInOilDSD);
            if (oilWaterCoalescerCurve != null) {
                double coalescerEff = oilWaterCoalescerCurve.calcOverallEfficiency(waterInOilDSD);
                waterInOilFraction = (1.0 - gravityEff) * (1.0 - coalescerEff);
            } else {
                waterInOilFraction = 1.0 - gravityEff;
            }
        }
        // Oil droplets rising in water (oil-in-water)
        if (oilInWaterDSD != null) {
            double dCut = DropletSettlingCalculator.calcCriticalDiameter(settlingHeight, liquidResidenceTime, waterDensity, oilDensity, waterViscosity);
            GradeEfficiencyCurve gravityCurve = GradeEfficiencyCurve.gravity(dCut);
            double gravityEff = gravityCurve.calcOverallEfficiency(oilInWaterDSD);
            if (oilWaterCoalescerCurve != null) {
                double coalescerEff = oilWaterCoalescerCurve.calcOverallEfficiency(oilInWaterDSD);
                oilInWaterFraction = (1.0 - gravityEff) * (1.0 - coalescerEff);
            } else {
                oilInWaterFraction = 1.0 - gravityEff;
            }
            liquidLiquidGravityEfficiency = gravityEff;
        }
    }

    /**
     * Resets all calculated results to zero.
     */
    private void resetResults() {
        oilInGasFraction = 0.0;
        waterInGasFraction = 0.0;
        gasInOilFraction = 0.0;
        gasInWaterFraction = 0.0;
        oilInWaterFraction = 0.0;
        waterInOilFraction = 0.0;
        gravitySectionEfficiency = 0.0;
        mistEliminatorEfficiency = 0.0;
        overallGasLiquidEfficiency = 0.0;
        gravityCutDiameter = 0.0;
        liquidLiquidGravityEfficiency = 0.0;
        kFactor = 0.0;
        kFactorUtilization = 0.0;
        inletDeviceBulkEfficiency = 0.0;
        inletFlowRegime = null;
        mistEliminatorFlooded = false;
        postInletDeviceDSD = null;
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ----- Getters for results -----
    public double getOilInGasFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterInGasFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasInOilFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasInWaterFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilInWaterFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterInOilFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGravitySectionEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMistEliminatorEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallGasLiquidEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGravityCutDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidLiquidGravityEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ----- Setters for configuration -----
    public void setGasLiquidDSD(DropletSizeDistribution dsd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DropletSizeDistribution getGasLiquidDSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilInWaterDSD(DropletSizeDistribution dsd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterInOilDSD(DropletSizeDistribution dsd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasBubbleDSD(DropletSizeDistribution dsd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMistEliminatorCurve(GradeEfficiencyCurve curve) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public GradeEfficiencyCurve getMistEliminatorCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilWaterCoalescerCurve(GradeEfficiencyCurve curve) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeGravitySection(boolean include) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeGravitySection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidLiquidResidenceTime(double seconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidInGasCalibrationFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidInGasCalibrationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasCarryUnderCalibrationFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasCarryUnderCalibrationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidLiquidCalibrationFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidLiquidCalibrationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Result object for one-point calibration of entrainment factors.
     */
    public static class CalibrationSummary implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1002L;

        /**
         * Previous liquid-in-gas factor.
         */
        public final double previousLiquidInGasFactor;

        /**
         * Previous gas carry-under factor.
         */
        public final double previousGasCarryUnderFactor;

        /**
         * Previous liquid-liquid factor.
         */
        public final double previousLiquidLiquidFactor;

        /**
         * New liquid-in-gas factor.
         */
        public final double newLiquidInGasFactor;

        /**
         * New gas carry-under factor.
         */
        public final double newGasCarryUnderFactor;

        /**
         * New liquid-liquid factor.
         */
        public final double newLiquidLiquidFactor;

        /**
         * Number of usable points in liquid-in-gas group.
         */
        public final int liquidInGasPointsUsed;

        /**
         * Number of usable points in gas carry-under group.
         */
        public final int gasCarryUnderPointsUsed;

        /**
         * Number of usable points in liquid-liquid group.
         */
        public final int liquidLiquidPointsUsed;

        /**
         * Constructs a calibration summary.
         *
         * @param prevLig previous liquid-in-gas factor
         * @param prevGcu previous gas carry-under factor
         * @param prevLiqLiq previous liquid-liquid factor
         * @param newLig new liquid-in-gas factor
         * @param newGcu new gas carry-under factor
         * @param newLiqLiq new liquid-liquid factor
         * @param ligPoints number of liquid-in-gas points used
         * @param gcuPoints number of gas carry-under points used
         * @param liqLiqPoints number of liquid-liquid points used
         */
        public CalibrationSummary(double prevLig, double prevGcu, double prevLiqLiq, double newLig, double newGcu, double newLiqLiq, int ligPoints, int gcuPoints, int liqLiqPoints) {
            this.previousLiquidInGasFactor = prevLig;
            this.previousGasCarryUnderFactor = prevGcu;
            this.previousLiquidLiquidFactor = prevLiqLiq;
            this.newLiquidInGasFactor = newLig;
            this.newGasCarryUnderFactor = newGcu;
            this.newLiquidLiquidFactor = newLiqLiq;
            this.liquidInGasPointsUsed = ligPoints;
            this.gasCarryUnderPointsUsed = gcuPoints;
            this.liquidLiquidPointsUsed = liqLiqPoints;
        }
    }

    /**
     * One field/vendor calibration case with modeled and measured entrainment fractions.
     */
    public static class CalibrationCase implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1003L;

        /**
         * Optional case identifier.
         */
        public final String caseId;

        /**
         * Modeled fractions.
         */
        public final double modeledOilInGas;

        public final double modeledWaterInGas;

        public final double modeledGasInOil;

        public final double modeledGasInWater;

        public final double modeledOilInWater;

        public final double modeledWaterInOil;

        /**
         * Measured fractions.
         */
        public final double measuredOilInGas;

        public final double measuredWaterInGas;

        public final double measuredGasInOil;

        public final double measuredGasInWater;

        public final double measuredOilInWater;

        public final double measuredWaterInOil;

        /**
         * Constructs a calibration case.
         *
         * @param caseIdArg case identifier
         * @param moig modeled oil-in-gas
         * @param mwig modeled water-in-gas
         * @param mgio modeled gas-in-oil
         * @param mgiw modeled gas-in-water
         * @param moiw modeled oil-in-water
         * @param mwio modeled water-in-oil
         * @param eoig measured oil-in-gas
         * @param ewig measured water-in-gas
         * @param egio measured gas-in-oil
         * @param egiw measured gas-in-water
         * @param eoiw measured oil-in-water
         * @param ewio measured water-in-oil
         */
        public CalibrationCase(String caseIdArg, double moig, double mwig, double mgio, double mgiw, double moiw, double mwio, double eoig, double ewig, double egio, double egiw, double eoiw, double ewio) {
            this.caseId = caseIdArg;
            this.modeledOilInGas = moig;
            this.modeledWaterInGas = mwig;
            this.modeledGasInOil = mgio;
            this.modeledGasInWater = mgiw;
            this.modeledOilInWater = moiw;
            this.modeledWaterInOil = mwio;
            this.measuredOilInGas = eoig;
            this.measuredWaterInGas = ewig;
            this.measuredGasInOil = egio;
            this.measuredGasInWater = egiw;
            this.measuredOilInWater = eoiw;
            this.measuredWaterInOil = ewio;
        }
    }

    /**
     * Summary for batch calibration against multiple cases.
     */
    public static class BatchCalibrationSummary extends CalibrationSummary {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1004L;

        /**
         * Number of calibration cases processed.
         */
        public final int casesProcessed;

        /**
         * Mean absolute percentage error before calibration [-].
         */
        public final double mapeBefore;

        /**
         * Mean absolute percentage error after calibration [-].
         */
        public final double mapeAfter;

        /**
         * Constructs a batch calibration summary.
         *
         * @param base base summary fields
         * @param cases number of cases processed
         * @param before mean absolute percentage error before calibration
         * @param after mean absolute percentage error after calibration
         */
        public BatchCalibrationSummary(CalibrationSummary base, int cases, double before, double after) {
            super(base.previousLiquidInGasFactor, base.previousGasCarryUnderFactor, base.previousLiquidLiquidFactor, base.newLiquidInGasFactor, base.newGasCarryUnderFactor, base.newLiquidLiquidFactor, base.liquidInGasPointsUsed, base.gasCarryUnderPointsUsed, base.liquidLiquidPointsUsed);
            this.casesProcessed = cases;
            this.mapeBefore = before;
            this.mapeAfter = after;
        }
    }

    public static List<CalibrationCase> loadCalibrationCasesFromCsv(String filePath) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CalibrationSummary calibrateFromGroupedMeasurements(double measuredLiquidInGas, double measuredGasCarryUnder, double measuredLiquidLiquid, double modelFloor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BatchCalibrationSummary calibrateFromCaseLibrary(List<CalibrationCase> cases, double modelFloor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String buildBatchCalibrationReportJson(List<CalibrationCase> cases, BatchCalibrationSummary summary, double modelFloor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void saveBatchCalibrationReportJson(String filePath, List<CalibrationCase> cases, BatchCalibrationSummary summary, double modelFloor) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Parses a numeric CSV column value.
     *
     * @param cols CSV columns
     * @param idx header index map
     * @param key column key
     * @param row row number (for diagnostics)
     * @return parsed double value
     * @throws IOException if parsing fails
     */
    private static double getDouble(String[] cols, Map<String, Integer> idx, String key, int row) throws IOException {
        Integer iObj = idx.get(key);
        if (iObj == null) {
            throw new IOException("Missing column " + key + " at row " + row);
        }
        int i = iObj.intValue();
        if (i >= cols.length) {
            throw new IOException("Missing value for column " + key + " at row " + row);
        }
        try {
            return Double.parseDouble(cols[i].trim());
        } catch (NumberFormatException e) {
            throw new IOException("Invalid number in column " + key + " at row " + row + ": " + cols[i], e);
        }
    }

    /**
     * Parses an optional string CSV column value.
     *
     * @param cols CSV columns
     * @param idx header index map
     * @param key column key
     * @param defaultValue default value if column missing/blank
     * @return parsed string
     */
    private static String getString(String[] cols, Map<String, Integer> idx, String key, String defaultValue) {
        Integer iObj = idx.get(key);
        if (iObj == null) {
            return defaultValue;
        }
        int i = iObj.intValue();
        if (i >= cols.length) {
            return defaultValue;
        }
        String val = cols[i].trim();
        return val.isEmpty() ? defaultValue : val;
    }

    /**
     * Adds finite ratio values to a list.
     *
     * @param list target list
     * @param ratio ratio value
     */
    private static void addRatio(List<Double> list, double ratio) {
        if (!Double.isNaN(ratio) && !Double.isInfinite(ratio)) {
            list.add(Double.valueOf(ratio));
        }
    }

    /**
     * Returns arithmetic mean of a list of doubles.
     *
     * @param values values list
     * @return mean value
     */
    private static double meanList(List<Double> values) {
        if (values == null || values.isEmpty()) {
            return 1.0;
        }
        double sum = 0.0;
        for (int i = 0; i < values.size(); i++) {
            sum += values.get(i).doubleValue();
        }
        return sum / values.size();
    }

    /**
     * Computes absolute percentage error for one modeled/measured pair.
     *
     * @param modeled modeled value
     * @param measured measured value
     * @param floor small floor to avoid division by zero
     * @return absolute percentage error
     */
    private static double pairMape(double modeled, double measured, double floor) {
        double denom = Math.max(Math.max(0.0, measured), Math.max(1e-12, floor));
        return Math.abs(modeled - Math.max(0.0, measured)) / denom;
    }

    /**
     * Returns average of positive values above a floor, or 0 if no values qualify.
     *
     * @param a value a
     * @param b value b
     * @param floor minimum value threshold
     * @return average or 0
     */
    private static double averagePositive(double a, double b, double floor) {
        double f = Math.max(0.0, floor);
        boolean aOk = a > f;
        boolean bOk = b > f;
        if (aOk && bOk) {
            return 0.5 * (a + b);
        }
        if (aOk) {
            return a;
        }
        if (bOk) {
            return b;
        }
        return 0.0;
    }

    public CalibrationSummary calibrateFromMeasuredFractions(double measuredOilInGas, double measuredWaterInGas, double measuredGasInOil, double measuredGasInWater, double measuredOilInWater, double measuredWaterInOil, double modelFloor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Computes measured/model ratio for calibration if modeled value exceeds floor.
     *
     * @param measured measured fraction
     * @param modeled modeled fraction
     * @param floor minimum modeled value for ratio use
     * @return ratio, or NaN if modeled value is below floor
     */
    private static double safeRatio(double measured, double modeled, double floor) {
        double m = Math.max(0.0, measured);
        if (modeled <= Math.max(0.0, floor)) {
            return Double.NaN;
        }
        return m / modeled;
    }

    /**
     * Counts finite values in an array.
     *
     * @param values input values
     * @return number of finite values
     */
    private static int countFinite(double[] values) {
        int count = 0;
        for (int i = 0; i < values.length; i++) {
            if (!Double.isNaN(values[i]) && !Double.isInfinite(values[i])) {
                count++;
            }
        }
        return count;
    }

    /**
     * Calculates the arithmetic mean of finite values, or returns a default value.
     *
     * @param values input values
     * @param defaultValue fallback if no finite values are present
     * @return arithmetic mean of finite values or defaultValue
     */
    private static double averageFinite(double[] values, double defaultValue) {
        double sum = 0.0;
        int count = 0;
        for (int i = 0; i < values.length; i++) {
            if (!Double.isNaN(values[i]) && !Double.isInfinite(values[i])) {
                sum += values[i];
                count++;
            }
        }
        if (count == 0) {
            return defaultValue;
        }
        return sum / count;
    }

    // ----- Enhanced framework getters/setters -----
    public void setUseEnhancedCalculation(boolean use) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseEnhancedCalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletPipeDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletPipeDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurfaceTension(double sigma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSurfaceTension() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilWaterInterfacialTension(double sigma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilWaterInterfacialTension() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletDeviceModel(InletDeviceModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public InletDeviceModel getInletDeviceModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowRegimeCalculator(MultiphaseFlowRegime calc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MultiphaseFlowRegime getFlowRegimeCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGeometryCalculator(SeparatorGeometryCalculator calc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SeparatorGeometryCalculator getGeometryCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKFactorUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletDeviceBulkEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MultiphaseFlowRegime.FlowRegime getInletFlowRegime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMistEliminatorFlooded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DropletSizeDistribution getPostInletDeviceDSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilVolumeFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilVolumeFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setApplyTurbulenceCorrection(boolean apply) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isApplyTurbulenceCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DropletSettlingCalculator.ApiComplianceResult getApiComplianceResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static DropletSizeDistribution generateLiquidLiquidDSD(double interfacialTension, double continuousDensity, double nozzleVelocity, double nozzleDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
