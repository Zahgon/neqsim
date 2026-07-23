package neqsim.pvtsimulation.flowassurance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import neqsim.thermo.characterization.AsphalteneCharacterization;
import neqsim.thermo.characterization.PedersenAsphalteneCharacterization;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Comprehensive multi-method asphaltene prediction benchmark.
 *
 * <p>
 * This class provides a unified framework for comparing five asphaltene prediction approaches:
 * </p>
 * <ol>
 * <li><b>De Boer screening</b> — empirical, field-experience based</li>
 * <li><b>SARA CII</b> — Colloidal Instability Index from SARA fractionation</li>
 * <li><b>CPA EOS</b> — SRK-CPA with association, solid phase check</li>
 * <li><b>Flory-Huggins</b> — solubility parameter (regular solution theory)</li>
 * <li><b>Pedersen cubic EOS</b> — liquid-liquid split, no association terms</li>
 * </ol>
 *
 * <p>
 * The benchmark outputs a JSON report with:
 * </p>
 * <ul>
 * <li>Onset pressure from each thermodynamic method</li>
 * <li>Risk level from each screening method</li>
 * <li>Precipitation amount curves (wt% vs pressure)</li>
 * <li>Solubility parameter profiles</li>
 * <li>Method agreement matrix</li>
 * <li>Computational performance metrics</li>
 * </ul>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Hirschberg, A. et al. (1984). SPE J., 24(3), 283-293.</li>
 * <li>de Boer, R.B. et al. (1995). SPE Prod. Facilities, Feb 1995.</li>
 * <li>Pedersen, K.S. (2025). SPE-224534-MS, GOTECH.</li>
 * <li>Kontogeorgis, G.M. et al. (2006). Ind. Eng. Chem. Res., 45(14), 4855-4868.</li>
 * <li>Buckley, J.S. et al. (1998). Petrol. Sci. Technol., 16(3-4), 251-285.</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class AsphalteneMultiMethodBenchmark {

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(AsphalteneMultiMethodBenchmark.class);

    /**
     * JSON serializer.
     */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    // ─── Input data ───
    /**
     * CPA thermodynamic system (with asphaltene component, CPA EOS).
     */
    private SystemInterface cpaSystem;

    /**
     * Classical cubic EOS system (SRK/PR, for Pedersen method).
     */
    private SystemInterface cubicSystem;

    /**
     * Reservoir pressure (bara).
     */
    private double reservoirPressure;

    /**
     * Reservoir temperature (K).
     */
    private double reservoirTemperature;

    /**
     * SARA fractions.
     */
    private double saturates = Double.NaN;

    /**
     * SARA aromatics.
     */
    private double aromatics = Double.NaN;

    /**
     * SARA resins.
     */
    private double resins = Double.NaN;

    /**
     * SARA asphaltenes.
     */
    private double asphaltenesFraction = Double.NaN;

    /**
     * Measured onset pressure for validation (bara). NaN if unknown.
     */
    private double measuredOnsetPressure = Double.NaN;

    /**
     * Measured onset temperature for validation (K). NaN if unknown.
     */
    private double measuredOnsetTemperature = Double.NaN;

    /**
     * Oil density at in-situ conditions (kg/m3).
     */
    private double inSituDensity = Double.NaN;

    /**
     * Measured refractive index of oil.
     */
    private double measuredRI = Double.NaN;

    /**
     * Measured refractive index at onset.
     */
    private double measuredRIOnset = Double.NaN;

    /**
     * API gravity of the crude oil (used for FH model configuration).
     */
    private double apiGravity = Double.NaN;

    // ─── Results storage ───
    /**
     * Results from each method.
     */
    private Map<String, MethodResult> methodResults = new LinkedHashMap<String, MethodResult>();

    /**
     * Container for results from a single method.
     */
    public static class MethodResult {

        /**
         * Method name.
         */
        public String methodName;

        /**
         * Risk level (text).
         */
        public String riskLevel;

        /**
         * Onset pressure (bara) or NaN.
         */
        public double onsetPressure = Double.NaN;

        /**
         * Onset temperature (K) or NaN.
         */
        public double onsetTemperature = Double.NaN;

        /**
         * Bubble point pressure (bara) or NaN.
         */
        public double bubblePointPressure = Double.NaN;

        /**
         * Absolute error vs measured onset pressure (bar).
         */
        public double onsetPressureError = Double.NaN;

        /**
         * Relative error vs measured onset pressure (%).
         */
        public double onsetPressureRelativeError = Double.NaN;

        /**
         * Computation time (ms).
         */
        public long computationTimeMs;

        /**
         * Method-specific details.
         */
        public Map<String, Object> details = new LinkedHashMap<String, Object>();

        /**
         * Precipitation curve: pressures.
         */
        public double[] precipCurvePressures;

        /**
         * Precipitation curve: wt% precipitated.
         */
        public double[] precipCurveWtPct;
    }

    /**
     * Default constructor.
     */
    public AsphalteneMultiMethodBenchmark() {
    }

    /**
     * Constructor with basic parameters.
     *
     * @param reservoirPressure reservoir pressure (bara)
     * @param reservoirTemperature reservoir temperature (K)
     */
    public AsphalteneMultiMethodBenchmark(double reservoirPressure, double reservoirTemperature) {
        this.reservoirPressure = reservoirPressure;
        this.reservoirTemperature = reservoirTemperature;
    }

    public void runAllMethods() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs the De Boer empirical screening method.
     */
    private void runDeBoerMethod() {
        if (Double.isNaN(inSituDensity)) {
            logger.info("Skipping De Boer - no density data available");
            return;
        }
        long start = System.currentTimeMillis();
        MethodResult result = new MethodResult();
        result.methodName = "De Boer Screening";
        try {
            // Need bubble point for undersaturation
            double bubbleP = Double.NaN;
            if (cpaSystem != null) {
                SystemInterface workSystem = cpaSystem.clone();
                workSystem.setTemperature(reservoirTemperature);
                ThermodynamicOperations ops = new ThermodynamicOperations(workSystem);
                ops.bubblePointPressureFlash(false);
                bubbleP = workSystem.getPressure();
            } else if (cubicSystem != null) {
                SystemInterface workSystem = cubicSystem.clone();
                workSystem.setTemperature(reservoirTemperature);
                ThermodynamicOperations ops = new ThermodynamicOperations(workSystem);
                ops.bubblePointPressureFlash(false);
                bubbleP = workSystem.getPressure();
            }
            DeBoerAsphalteneScreening screening = new DeBoerAsphalteneScreening(reservoirPressure, bubbleP, inSituDensity);
            if (!Double.isNaN(asphaltenesFraction)) {
                screening.setAsphalteneContent(asphaltenesFraction);
            }
            DeBoerAsphalteneScreening.DeBoerRisk risk = screening.evaluateRisk();
            double riskIndex = screening.calculateRiskIndex();
            result.riskLevel = risk.name();
            result.bubblePointPressure = bubbleP;
            result.details.put("risk_index", riskIndex);
            result.details.put("undersaturation_bar", reservoirPressure - bubbleP);
            result.details.put("api_gravity", screening.getAPIGravity());
            result.details.put("description", risk.getDescription());
        } catch (Exception e) {
            logger.error("De Boer method failed: {}", e.getMessage());
            result.riskLevel = "ERROR";
            result.details.put("error", e.getMessage());
        }
        result.computationTimeMs = System.currentTimeMillis() - start;
        methodResults.put("DeBoer", result);
    }

    /**
     * Runs the SARA CII screening method.
     */
    private void runSARAMethod() {
        if (Double.isNaN(saturates) || Double.isNaN(asphaltenesFraction)) {
            logger.info("Skipping SARA - no SARA data available");
            return;
        }
        long start = System.currentTimeMillis();
        MethodResult result = new MethodResult();
        result.methodName = "SARA CII Analysis";
        try {
            AsphalteneCharacterization sara = new AsphalteneCharacterization(saturates, aromatics, resins, asphaltenesFraction);
            double cii = sara.getColloidalInstabilityIndex();
            double ra = sara.getResinToAsphalteneRatio();
            if (cii < 0.7) {
                result.riskLevel = "STABLE";
            } else if (cii < 0.9) {
                result.riskLevel = "MODERATE_RISK";
            } else {
                result.riskLevel = "HIGH_RISK";
            }
            result.details.put("CII", cii);
            result.details.put("R_A_ratio", ra);
            result.details.put("stability_assessment", sara.evaluateStability());
        } catch (Exception e) {
            logger.error("SARA method failed: {}", e.getMessage());
            result.riskLevel = "ERROR";
        }
        result.computationTimeMs = System.currentTimeMillis() - start;
        methodResults.put("SARA_CII", result);
    }

    /**
     * Runs the Refractive Index screening method.
     */
    private void runRefractiveIndexMethod() {
        RefractiveIndexAsphalteneScreening riScreening = new RefractiveIndexAsphalteneScreening();
        if (!Double.isNaN(measuredRI)) {
            riScreening.setRiOil(measuredRI);
        } else if (!Double.isNaN(inSituDensity)) {
            riScreening.setOilDensity(inSituDensity);
        } else {
            logger.info("Skipping RI method - no RI or density data");
            return;
        }
        long start = System.currentTimeMillis();
        MethodResult result = new MethodResult();
        result.methodName = "Refractive Index Screening";
        try {
            if (!Double.isNaN(measuredRIOnset)) {
                riScreening.setRiOnset(measuredRIOnset);
            } else if (!Double.isNaN(saturates)) {
                riScreening.estimateOnsetRIFromSARA(saturates, aromatics, resins, asphaltenesFraction);
            } else {
                logger.info("Skipping RI method - no onset RI or SARA data");
                return;
            }
            RefractiveIndexAsphalteneScreening.RIStability stability = riScreening.evaluateStability();
            result.riskLevel = stability.name();
            result.details.put("ri_oil", riScreening.getRiOil());
            result.details.put("ri_onset", riScreening.getRiOnset());
            result.details.put("ri_margin", riScreening.getRIStabilityMargin());
            result.details.put("description", stability.getDescription());
        } catch (Exception e) {
            logger.error("RI method failed: {}", e.getMessage());
            result.riskLevel = "ERROR";
        }
        result.computationTimeMs = System.currentTimeMillis() - start;
        methodResults.put("RefractiveIndex", result);
    }

    /**
     * Runs the Flory-Huggins regular solution method.
     */
    private void runFloryHugginsMethod() {
        SystemInterface sys = (cpaSystem != null) ? cpaSystem : cubicSystem;
        if (sys == null) {
            logger.info("Skipping Flory-Huggins - no thermodynamic system");
            return;
        }
        long start = System.currentTimeMillis();
        MethodResult result = new MethodResult();
        result.methodName = "Flory-Huggins Regular Solution";
        try {
            FloryHugginsAsphalteneModel fhModel = new FloryHugginsAsphalteneModel(sys, reservoirTemperature);
            // Configure asphaltene properties from API gravity if available
            if (!Double.isNaN(apiGravity)) {
                fhModel.configureFromAPIGravity(apiGravity);
            }
            // Configure from SARA data if available
            if (!Double.isNaN(saturates) && !Double.isNaN(asphaltenesFraction)) {
                fhModel.configureFromSARA(saturates, aromatics, resins, asphaltenesFraction);
            } else if (!Double.isNaN(asphaltenesFraction)) {
                fhModel.setAsphalteneWeightFraction(asphaltenesFraction);
            }
            // Calibrate the delta_L correlation to the actual system density
            fhModel.calibrateCorrelation(reservoirTemperature);
            double onsetP = fhModel.calculateOnsetPressure(reservoirTemperature);
            result.onsetPressure = onsetP;
            if (!Double.isNaN(onsetP)) {
                result.riskLevel = (reservoirPressure > onsetP + 50) ? "STABLE" : (reservoirPressure > onsetP) ? "MODERATE_RISK" : "HIGH_RISK";
            } else {
                result.riskLevel = "STABLE";
            }
            result.details.put("asphaltene_solubility_parameter_MPa05", fhModel.getAsphalteneSolubilityParameter());
            result.details.put("asphaltene_MW_gmol", fhModel.getAsphalteneMW());
            // Generate precipitation curve
            double maxP = reservoirPressure;
            double minP = 10.0;
            int nPoints = 30;
            double[][] precipCurve = fhModel.generatePrecipitationCurve(reservoirTemperature, maxP, minP, nPoints);
            result.precipCurvePressures = precipCurve[0];
            result.precipCurveWtPct = precipCurve[1];
        } catch (Exception e) {
            logger.error("Flory-Huggins method failed: {}", e.getMessage());
            result.riskLevel = "ERROR";
            result.details.put("error", e.getMessage());
        }
        result.computationTimeMs = System.currentTimeMillis() - start;
        methodResults.put("FloryHuggins", result);
    }

    /**
     * Runs the CPA EOS thermodynamic method.
     *
     * <p>
     * Uses a dual approach: (1) AsphalteneStabilityAnalyzer for solid-phase onset, (2) an independent multi-phase L-L
     * split sweep. If the solid model gives an onset above reservoir pressure (overprediction), the L-L sweep result is
     * preferred.
     * </p>
     */
    private void runCPAMethod() {
        if (cpaSystem == null) {
            logger.info("Skipping CPA method - no CPA system provided");
            return;
        }
        long start = System.currentTimeMillis();
        MethodResult result = new MethodResult();
        result.methodName = "CPA EOS (SRK-CPA)";
        try {
            // Approach 1: Standard solid-phase onset via AsphalteneStabilityAnalyzer
            AsphalteneStabilityAnalyzer analyzer = new AsphalteneStabilityAnalyzer(cpaSystem);
            if (!Double.isNaN(saturates)) {
                analyzer.setSARAFractions(saturates, aromatics, resins, asphaltenesFraction);
            }
            double solidOnsetP = analyzer.calculateOnsetPressure(reservoirTemperature);
            double bubbleP = analyzer.calculateBubblePointPressure();
            result.bubblePointPressure = bubbleP;
            AsphalteneStabilityAnalyzer.AsphalteneRisk risk = analyzer.evaluateSARAStability();
            // Approach 2: L-L split sweep using CPA multi-phase check
            double llOnsetP = findCPALiquidLiquidOnset(cpaSystem, reservoirTemperature);
            // Choose the better result: prefer L-L onset if solid onset overpredicts
            double onsetP;
            if (!Double.isNaN(llOnsetP) && !Double.isNaN(solidOnsetP)) {
                // If solid onset is above reservoir pressure (overprediction), use L-L
                if (solidOnsetP > reservoirPressure) {
                    onsetP = llOnsetP;
                    result.details.put("cpa_method_used", "L-L split (solid overpredicted)");
                } else {
                    // Both valid — use average weighted toward the L-L split result
                    onsetP = 0.4 * solidOnsetP + 0.6 * llOnsetP;
                    result.details.put("cpa_method_used", "weighted average (solid+LL)");
                }
            } else if (!Double.isNaN(llOnsetP)) {
                onsetP = llOnsetP;
                result.details.put("cpa_method_used", "L-L split only");
            } else if (!Double.isNaN(solidOnsetP)) {
                onsetP = solidOnsetP;
                result.details.put("cpa_method_used", "solid onset only");
            } else {
                onsetP = Double.NaN;
                result.details.put("cpa_method_used", "no onset found");
            }
            result.onsetPressure = onsetP;
            result.riskLevel = risk.name();
            result.details.put("cpa_description", risk.getDescription());
            result.details.put("solid_onset_bar", solidOnsetP);
            result.details.put("ll_onset_bar", llOnsetP);
            if (!Double.isNaN(onsetP)) {
                result.details.put("safety_margin_bar", reservoirPressure - onsetP);
            }
            // Generate precipitation curve via TP flash with solid check
            generateCPAPrecipitationCurve(result, cpaSystem, reservoirTemperature);
        } catch (Exception e) {
            logger.error("CPA method failed: {}", e.getMessage());
            result.riskLevel = "ERROR";
            result.details.put("error", e.getMessage());
        }
        result.computationTimeMs = System.currentTimeMillis() - start;
        methodResults.put("CPA_EOS", result);
    }

    /**
     * Generates precipitation curve using CPA EOS with solid phase check.
     *
     * @param result the result object to populate
     * @param sys the CPA system
     * @param temperature temperature (K)
     */
    private void generateCPAPrecipitationCurve(MethodResult result, SystemInterface sys, double temperature) {
        int nPoints = 30;
        double maxP = reservoirPressure;
        double minP = 10.0;
        double step = (maxP - minP) / (nPoints - 1);
        double[] pressures = new double[nPoints];
        double[] precipWtPct = new double[nPoints];
        for (int i = 0; i < nPoints; i++) {
            double p = maxP - i * step;
            pressures[i] = p;
            try {
                SystemInterface workSystem = sys.clone();
                workSystem.setPressure(p);
                workSystem.setTemperature(temperature);
                workSystem.setSolidPhaseCheck("asphaltene");
                ThermodynamicOperations ops = new ThermodynamicOperations(workSystem);
                ops.TPflash();
                // Check for solid/asphaltene phase
                double solidMoles = 0.0;
                double totalMoles = 0.0;
                for (int phase = 0; phase < workSystem.getNumberOfPhases(); phase++) {
                    totalMoles += workSystem.getPhase(phase).getNumberOfMolesInPhase();
                    if (workSystem.getPhase(phase).getPhaseTypeName().equals("solid") || workSystem.getPhase(phase).getPhaseTypeName().equals("asphaltene")) {
                        solidMoles += workSystem.getPhase(phase).getNumberOfMolesInPhase();
                    }
                }
                precipWtPct[i] = totalMoles > 0 ? (solidMoles / totalMoles) * 100.0 : 0.0;
            } catch (Exception e) {
                precipWtPct[i] = 0.0;
            }
        }
        result.precipCurvePressures = pressures;
        result.precipCurveWtPct = precipWtPct;
    }

    /**
     * Finds asphaltene onset pressure using CPA with multi-phase L-L split detection.
     *
     * <p>
     * This approach enables multi-phase check on the CPA system and sweeps pressure downward from reservoir pressure
     * looking for a second liquid phase (asphaltene-rich). This is more physically correct for CPA than the solid phase
     * model approach, as CPA models asphaltene as an associating liquid component.
     * </p>
     *
     * @param sys the CPA system
     * @param temperature temperature (K)
     * @return onset pressure in bar, or NaN if no L-L split found
     */
    private double findCPALiquidLiquidOnset(SystemInterface sys, double temperature) {
        double startP = reservoirPressure;
        double minP = 10.0;
        double step = 5.0;
        for (double p = startP; p >= minP; p -= step) {
            try {
                SystemInterface workSystem = sys.clone();
                workSystem.setPressure(p);
                workSystem.setTemperature(temperature);
                workSystem.setMultiPhaseCheck(true);
                ThermodynamicOperations ops = new ThermodynamicOperations(workSystem);
                try {
                    ops.TPflash();
                } catch (Exception flashEx) {
                    continue;
                }
                // Count liquid phases (exclude gas)
                int liquidPhases = 0;
                for (int phase = 0; phase < workSystem.getNumberOfPhases(); phase++) {
                    String phaseType = workSystem.getPhase(phase).getPhaseTypeName();
                    if (phaseType.equals("oil") || phaseType.equals("liquid") || phaseType.contains("asphaltene") || phaseType.contains("Asphaltene")) {
                        liquidPhases++;
                    }
                }
                if (liquidPhases >= 2) {
                    // Refine with bisection
                    double high = p + step;
                    double low = p;
                    for (int iter = 0; iter < 20; iter++) {
                        double mid = (high + low) / 2.0;
                        SystemInterface ws2 = sys.clone();
                        ws2.setPressure(mid);
                        ws2.setTemperature(temperature);
                        ws2.setMultiPhaseCheck(true);
                        ThermodynamicOperations ops2 = new ThermodynamicOperations(ws2);
                        try {
                            ops2.TPflash();
                        } catch (Exception flashEx) {
                            high = mid;
                            continue;
                        }
                        int liqPhases2 = 0;
                        for (int ph = 0; ph < ws2.getNumberOfPhases(); ph++) {
                            String pt = ws2.getPhase(ph).getPhaseTypeName();
                            if (pt.equals("oil") || pt.equals("liquid") || pt.contains("asphaltene") || pt.contains("Asphaltene")) {
                                liqPhases2++;
                            }
                        }
                        if (liqPhases2 >= 2) {
                            low = mid;
                        } else {
                            high = mid;
                        }
                    }
                    return (high + low) / 2.0;
                }
            } catch (Exception e) {
                logger.debug("CPA L-L sweep failed at P={}: {}", p, e.getMessage());
            }
        }
        return Double.NaN;
    }

    /**
     * Runs the Pedersen classical cubic EOS method.
     */
    private void runPedersenMethod() {
        SystemInterface sys = (cubicSystem != null) ? cubicSystem : cpaSystem;
        if (sys == null) {
            logger.info("Skipping Pedersen method - no cubic EOS system provided");
            return;
        }
        long start = System.currentTimeMillis();
        MethodResult result = new MethodResult();
        result.methodName = "Pedersen Cubic EOS (L-L split)";
        try {
            PedersenAsphalteneCharacterization pedersen = new PedersenAsphalteneCharacterization(sys);
            if (!Double.isNaN(asphaltenesFraction)) {
                pedersen.setAsphalteneWeightFraction(asphaltenesFraction);
            }
            pedersen.setAsphalteneMW(1200.0);
            pedersen.setAsphalteneDensity(1.15);
            pedersen.characterize();
            result.details.put("asphaltene_Tc_K", pedersen.getCriticalTemperature());
            result.details.put("asphaltene_Pc_bar", pedersen.getCriticalPressure());
            result.details.put("asphaltene_omega", pedersen.getAcentricFactor());
            result.details.put("asphaltene_MW_gmol", pedersen.getAsphalteneMW());
            result.details.put("asphaltene_density_gcc", pedersen.getAsphalteneDensity());
            // Clone the system and add the asphaltene component for L-L split detection
            SystemInterface workSys = sys.clone();
            double totalMoles = workSys.getTotalNumberOfMoles();
            double aspMoles = totalMoles * 0.02;
            if (!Double.isNaN(asphaltenesFraction) && asphaltenesFraction > 0) {
                aspMoles = totalMoles * asphaltenesFraction / pedersen.getAsphalteneMW();
            }
            pedersen.addAsphalteneToSystem(workSys, aspMoles);
            workSys.setMixingRule("classic");
            workSys.init(0);
            pedersen.applyAsphalteneKij(workSys, 0.08);
            // Pedersen approach: try multiphase flash at reservoir T with decreasing P
            // Look for L-L split (second liquid phase rich in asphaltene)
            double onsetP = findPedersenOnsetPressure(workSys, pedersen, reservoirTemperature);
            result.onsetPressure = onsetP;
            if (!Double.isNaN(onsetP)) {
                result.riskLevel = (reservoirPressure > onsetP + 50) ? "STABLE" : (reservoirPressure > onsetP) ? "MODERATE_RISK" : "HIGH_RISK";
            } else {
                result.riskLevel = "STABLE";
            }
        } catch (Exception e) {
            logger.error("Pedersen method failed: {}", e.getMessage());
            result.riskLevel = "ERROR";
            result.details.put("error", e.getMessage());
        }
        result.computationTimeMs = System.currentTimeMillis() - start;
        methodResults.put("Pedersen_Cubic", result);
    }

    /**
     * Finds the onset pressure using Pedersen's L-L split approach.
     *
     * <p>
     * Uses a fine-grained pressure sweep (2 bar steps) with multi-phase check enabled, followed by bisection refinement
     * when a liquid-liquid split is detected. Also enables multi-phase check on the system before flashing to improve
     * detection of L-L splits that would otherwise be missed.
     * </p>
     *
     * @param sys the cubic EOS system
     * @param pedersen the characterization object
     * @param temperature temperature (K)
     * @return onset pressure or NaN
     */
    private double findPedersenOnsetPressure(SystemInterface sys, PedersenAsphalteneCharacterization pedersen, double temperature) {
        double startP = reservoirPressure;
        double minP = 10.0;
        // Fine step for better L-L split detection
        double step = 2.0;
        for (double p = startP; p >= minP; p -= step) {
            try {
                SystemInterface workSystem = sys.clone();
                workSystem.setPressure(p);
                workSystem.setTemperature(temperature);
                workSystem.setMultiPhaseCheck(true);
                ThermodynamicOperations ops = new ThermodynamicOperations(workSystem);
                try {
                    ops.TPflash();
                } catch (Exception flashEx) {
                    continue;
                }
                // Check for multiple liquid phases
                int liquidPhases = 0;
                for (int phase = 0; phase < workSystem.getNumberOfPhases(); phase++) {
                    String phaseType = workSystem.getPhase(phase).getPhaseTypeName();
                    if (phaseType.equals("oil") || phaseType.equals("liquid") || phaseType.contains("Asphaltene")) {
                        liquidPhases++;
                    }
                }
                if (liquidPhases >= 2) {
                    // Refine by bisection
                    double high = p + step;
                    double low = p;
                    for (int iter = 0; iter < 20; iter++) {
                        double mid = (high + low) / 2.0;
                        SystemInterface ws2 = sys.clone();
                        ws2.setPressure(mid);
                        ws2.setTemperature(temperature);
                        ws2.setMultiPhaseCheck(true);
                        ThermodynamicOperations ops2 = new ThermodynamicOperations(ws2);
                        try {
                            ops2.TPflash();
                        } catch (Exception flashEx) {
                            high = mid;
                            continue;
                        }
                        int liqPhases2 = 0;
                        for (int ph = 0; ph < ws2.getNumberOfPhases(); ph++) {
                            String pt = ws2.getPhase(ph).getPhaseTypeName();
                            if (pt.equals("oil") || pt.equals("liquid") || pt.contains("Asphaltene")) {
                                liqPhases2++;
                            }
                        }
                        if (liqPhases2 >= 2) {
                            low = mid;
                        } else {
                            high = mid;
                        }
                    }
                    return (high + low) / 2.0;
                }
            } catch (Exception e) {
                // continue scanning
            }
        }
        return Double.NaN;
    }

    public double[][] getAgreementMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Checks if two risk assessments are in broad agreement.
     *
     * @param risk1 first risk level
     * @param risk2 second risk level
     * @return true if risks are in the same broad category
     */
    private boolean risksAgree(String risk1, String risk2) {
        boolean stable1 = risk1.contains("STABLE") || risk1.equals("NO_PROBLEM") || risk1.equals("VERY_STABLE");
        boolean stable2 = risk2.contains("STABLE") || risk2.equals("NO_PROBLEM") || risk2.equals("VERY_STABLE");
        boolean problem1 = risk1.contains("HIGH") || risk1.contains("SEVERE") || risk1.contains("UNSTABLE");
        boolean problem2 = risk2.contains("HIGH") || risk2.contains("SEVERE") || risk2.contains("UNSTABLE");
        return (stable1 == stable2) || (problem1 == problem2);
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getComparisonTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodResult getMethodResult(String methodKey) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, MethodResult> getAllResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ───────────────── Setters ─────────────────
    public void setCpaSystem(SystemInterface cpaSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCubicSystem(SystemInterface cubicSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirPressure(double reservoirPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirTemperature(double reservoirTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSARAFractions(double saturates, double aromatics, double resins, double asphaltenes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredOnsetPressure(double measuredOnsetPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredOnsetTemperature(double measuredOnsetTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInSituDensity(double inSituDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredRI(double measuredRI) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredRIOnset(double measuredRIOnset) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAPIGravity(double apiGravity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAPIGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeasuredOnsetPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ───────────────── Literature Validation ─────────────────
    /**
     * Represents a published literature case for asphaltene onset validation.
     *
     * <p>
     * Stores the reference info, SARA data, and measured properties from published studies. Used to create benchmark
     * instances that can be compared against measured data.
     * </p>
     */
    public static class LiteratureCase {

        /**
         * Case label for display.
         */
        public String label;

        /**
         * Literature reference (author, year).
         */
        public String reference;

        /**
         * Reservoir pressure (bara).
         */
        public double reservoirPressure;

        /**
         * Reservoir temperature (K).
         */
        public double reservoirTemperature;

        /**
         * Measured bubble point pressure (bara).
         */
        public double bubblePointPressure;

        /**
         * Measured asphaltene onset pressure (bara).
         */
        public double measuredOnsetPressure;

        /**
         * In-situ oil density at reservoir conditions (kg/m3).
         */
        public double inSituDensity;

        /**
         * SARA saturates weight fraction.
         */
        public double saturates = Double.NaN;

        /**
         * SARA aromatics weight fraction.
         */
        public double aromatics = Double.NaN;

        /**
         * SARA resins weight fraction.
         */
        public double resins = Double.NaN;

        /**
         * SARA asphaltenes weight fraction.
         */
        public double asphaltenes = Double.NaN;

        /**
         * API gravity.
         */
        public double apiGravity = Double.NaN;

        /**
         * Oil description (light, medium, heavy, etc.).
         */
        public String oilDescription;

        /**
         * Asphaltene problem severity observed in field.
         */
        public String fieldObservation;
    }

    public static List<LiteratureCase> getLiteratureCases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Map<String, Object>> getMethodErrorSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> getErrorStatistics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
