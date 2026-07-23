package neqsim.process.mechanicaldesign.heatexchanger;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.heatexchanger.HeatExchanger;
import neqsim.process.mechanicaldesign.heatexchanger.TEMAStandard.BaffleType;
import neqsim.process.mechanicaldesign.heatexchanger.TEMAStandard.RearHeadType;
import neqsim.process.mechanicaldesign.heatexchanger.TEMAStandard.StandardTubeSize;
import neqsim.process.mechanicaldesign.heatexchanger.TEMAStandard.TEMAClass;
import neqsim.process.mechanicaldesign.heatexchanger.TEMAStandard.TEMAConfiguration;
import neqsim.process.mechanicaldesign.heatexchanger.TEMAStandard.TubePitchPattern;
import neqsim.util.database.NeqSimProcessDesignDataBase;

/**
 * Shell and tube heat exchanger design calculator per TEMA standards.
 *
 * <p>
 * This calculator performs detailed mechanical design for shell and tube heat exchangers following TEMA (Tubular
 * Exchanger Manufacturers Association) standards. It calculates:
 * <ul>
 * <li>Tube bundle geometry (tube count, length, passes)</li>
 * <li>Shell dimensions and type selection</li>
 * <li>Baffle configuration and spacing</li>
 * <li>Thermal-hydraulic performance estimates</li>
 * <li>Weight and cost estimates</li>
 * </ul>
 *
 * <h2>TEMA Classes</h2>
 * <ul>
 * <li>Class R: Severe service (refineries, petrochemical)</li>
 * <li>Class C: Moderate service (chemical, process)</li>
 * <li>Class B: General service (HVAC, commercial)</li>
 * </ul>
 *
 * <h2>Usage Example</h2>
 *
 * <pre>{@code
 * ShellAndTubeDesignCalculator calc = new ShellAndTubeDesignCalculator();
 * calc.setTemaDesignation("AES");
 * calc.setTemaClass(TEMAClass.R);
 * calc.setRequiredArea(150.0); // m2
 * calc.setShellSidePressure(30.0); // bara
 * calc.setTubeSidePressure(15.0); // bara
 * calc.setDesignTemperature(200.0); // °C
 * calc.calculate();
 *
 * System.out.println("Shell ID: " + calc.getShellInsideDiameter() + " mm");
 * System.out.println("Tube count: " + calc.getTubeCount());
 * System.out.println("Total weight: " + calc.getTotalWeight() + " kg");
 * }</pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 * @see TEMAStandard
 */
public class ShellAndTubeDesignCalculator {

    // Input parameters
    private String temaDesignation = "AES";

    private TEMAClass temaClass = TEMAClass.R;

    // m2
    private double requiredArea = 100.0;

    // bara
    private double shellSidePressure = 10.0;

    // bara
    private double tubeSidePressure = 10.0;

    // °C
    private double designTemperature = 150.0;

    private String shellMaterial = "Carbon Steel SA-516-70";

    private String tubeMaterial = "Carbon Steel SA-179";

    // mm (1/8")
    private double corrosionAllowanceShell = 3.175;

    // mm
    private double corrosionAllowanceTube = 0.0;

    // Tube parameters
    private StandardTubeSize tubeSize = StandardTubeSize.TUBE_3_4_INCH;

    // mm (BWG 14)
    private double tubeWallThickness = 2.108;

    // mm (20 ft)
    private double tubeLength = 6096.0;

    private int tubePasses = 2;

    private TubePitchPattern pitchPattern = TubePitchPattern.TRIANGULAR_30;

    private double tubePitchRatio = 1.25;

    // Baffle parameters
    private BaffleType baffleType = BaffleType.SINGLE_SEGMENTAL;

    // 25% cut
    private double baffleCut = 0.25;

    // Calculated
    private int baffleCount = 0;

    // Calculated results
    // mm
    private double shellInsideDiameter = 0.0;

    // mm
    private double shellOutsideDiameter = 0.0;

    // mm
    private double shellWallThickness = 0.0;

    private int tubeCount = 0;

    // m2
    private double actualArea = 0.0;

    // mm
    private double baffleSpacing = 0.0;

    // mm
    private double tubePitch = 0.0;

    // Weights (kg)
    private double shellWeight = 0.0;

    private double tubeWeight = 0.0;

    private double tubesheetWeight = 0.0;

    private double headWeight = 0.0;

    private double baffleWeight = 0.0;

    private double totalDryWeight = 0.0;

    private double operatingWeight = 0.0;

    // Cost estimates
    private double materialCost = 0.0;

    private double fabricationCost = 0.0;

    private double totalCost = 0.0;

    // ASME VIII pressure design results
    // mm per UHX-13
    private double tubesheetThicknessUHX = 0.0;

    // mm2 per UG-37
    private double nozzleReinforcementArea = 0.0;

    private boolean nozzleReinforcementAdequate = false;

    // bara back-calculated MAWP
    private double mawpShellSide = 0.0;

    // bara
    private double mawpTubeSide = 0.0;

    // bara per UG-99
    private double hydroTestPressureShell = 0.0;

    // bara
    private double hydroTestPressureTube = 0.0;

    private double shellJointEfficiency = 0.85;

    // Material grade tracking
    private String shellMaterialGrade = "SA-516-70";

    private String tubeMaterialGrade = "SA-179";

    // Material properties from database
    // MPa
    private double shellAllowableStress = 138.0;

    // MPa
    private double tubeAllowableStress = 117.0;

    // W/mK
    private double tubeThermalConductivity = 52.0;

    // MPa
    private double shellSmys = 260.0;

    // MPa
    private double tubeSmys = 228.0;

    // NACE / sour service assessment
    private boolean sourServiceAssessment = false;

    private boolean shellNACECompliant = false;

    private boolean tubeNACECompliant = false;

    // bar
    private double h2sPartialPressure = 0.0;

    private boolean sourServiceRequired = false;

    private int shellMaxHardnessHV = 248;

    private int tubeMaxHardnessHV = 248;

    private List<String> appliedStandards = new ArrayList<String>();

    private List<String> naceIssues = new ArrayList<String>();

    // Nozzle parameters for reinforcement check
    // mm (default 6 inch)
    private double nozzleDiameter = 150.0;

    // mm (Sch 40)
    private double nozzleWallThickness = 7.11;

    // ============================================================================
    // Thermal-hydraulic design (optional - if fluid properties are supplied)
    // ============================================================================
    private ThermalDesignCalculator thermalCalculator;

    private boolean hasThermalData = false;

    // Tube-side fluid properties
    // kg/m3
    private double tubeSideDensity = 0.0;

    // Pa*s
    private double tubeSideViscosity = 0.0;

    // J/(kg*K)
    private double tubeSideCp = 0.0;

    // W/(m*K)
    private double tubeSideConductivity = 0.0;

    // kg/s
    private double tubeSideMassFlowRate = 0.0;

    private boolean tubeSideHeating = true;

    // Shell-side fluid properties
    // kg/m3
    private double shellSideDensity = 0.0;

    // Pa*s
    private double shellSideViscosity = 0.0;

    // J/(kg*K)
    private double shellSideCp = 0.0;

    // W/(m*K)
    private double shellSideConductivity = 0.0;

    // kg/s
    private double shellSideMassFlowRate = 0.0;

    // Fouling resistances (m2*K/W per TEMA)
    private double foulingTube = 0.000176;

    private double foulingShell = 0.000176;

    // Shell-side method
    private ThermalDesignCalculator.ShellSideMethod shellSideMethod = ThermalDesignCalculator.ShellSideMethod.KERN;

    // Vibration screening results
    private VibrationAnalysis.VibrationResult vibrationResult;

    /**
     * Creates a new ShellAndTubeDesignCalculator with default parameters.
     */
    public ShellAndTubeDesignCalculator() {
        // Default constructor
    }

    /**
     * Creates a calculator from existing heat exchanger equipment.
     *
     * @param equipment heat exchanger equipment
     */
    public ShellAndTubeDesignCalculator(ProcessEquipmentInterface equipment) {
        if (equipment instanceof HeatExchanger) {
            HeatExchanger hx = (HeatExchanger) equipment;
            // Extract process conditions
            if (hx.getOutletStream() != null) {
                this.tubeSidePressure = hx.getOutletStream().getPressure();
                this.designTemperature = hx.getOutletStream().getTemperature() - 273.15;
            }
        }
    }

    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates tube bundle parameters.
     */
    private void calculateTubeBundle() {
        double tubeOD = tubeSize.getOuterDiameterMm();
        double tubeID = tubeOD - 2.0 * tubeWallThickness;
        // Tube pitch
        tubePitch = tubeOD * tubePitchRatio;
        // Area per tube (outside surface)
        // m2
        double areaPerTube = Math.PI * tubeOD / 1000.0 * tubeLength / 1000.0;
        // Required tube count
        tubeCount = (int) Math.ceil(requiredArea / areaPerTube);
        // Round to nearest even number for tube passes
        if (tubeCount % tubePasses != 0) {
            tubeCount = ((tubeCount / tubePasses) + 1) * tubePasses;
        }
        // Actual area
        actualArea = tubeCount * areaPerTube;
    }

    /**
     * Calculates shell dimensions.
     *
     * @param config TEMA configuration
     */
    private void calculateShellDimensions(TEMAConfiguration config) {
        double tubeOD = tubeSize.getOuterDiameterMm();
        // Estimate shell diameter from tube count
        // Using tube count layout formula inverted
        double areaPerTube;
        int layoutAngle = pitchPattern.getLayoutAngle();
        if (layoutAngle == 30 || layoutAngle == 60) {
            areaPerTube = tubePitch * tubePitch * Math.sqrt(3.0) / 2.0;
        } else {
            areaPerTube = tubePitch * tubePitch;
        }
        // Pass lane factor
        double passLaneFactor = 1.0 - 0.05 * (tubePasses - 1);
        // Required bundle area
        double bundleArea = tubeCount * areaPerTube / passLaneFactor;
        // Bundle diameter
        double bundleDiameter = 2.0 * Math.sqrt(bundleArea / Math.PI);
        // Shell clearance (depends on rear head type)
        double clearance;
        RearHeadType rearHead = config.getRearHead();
        if (rearHead == RearHeadType.T) {
            // Pull-through floating head
            clearance = 90.0;
        } else if (rearHead == RearHeadType.S) {
            // Split ring floating head
            clearance = 35.0;
        } else if (rearHead == RearHeadType.U) {
            // U-tube
            clearance = 15.0;
        } else {
            // Fixed tubesheet
            clearance = 10.0;
        }
        shellInsideDiameter = bundleDiameter + 2.0 * tubeOD + clearance;
        // Round to standard shell size
        shellInsideDiameter = roundToStandardShellSize(shellInsideDiameter);
        // Shell wall thickness (simplified ASME calculation)
        // 10% margin
        double designPressure = Math.max(shellSidePressure, 1.0) * 1.1;
        double allowableStress = getAllowableStress(shellMaterial, designTemperature);
        // Typical for spot-examined welds
        double jointEfficiency = 0.85;
        // Circumferential stress formula: t = P*R / (S*E - 0.6*P)
        double shellRadius = shellInsideDiameter / 2.0;
        shellWallThickness = (designPressure * 0.1 * shellRadius) / (allowableStress * jointEfficiency - 0.6 * designPressure * 0.1);
        shellWallThickness += corrosionAllowanceShell;
        // Minimum wall thickness per TEMA
        double minWall = temaClass.getMinTubeWallMm();
        shellWallThickness = Math.max(shellWallThickness, minWall);
        // Round up to standard plate thickness
        shellWallThickness = roundToStandardPlateThickness(shellWallThickness);
        shellOutsideDiameter = shellInsideDiameter + 2.0 * shellWallThickness;
    }

    /**
     * Calculates baffle parameters.
     */
    private void calculateBaffles() {
        // Baffle spacing limits
        double minSpacing = TEMAStandard.getMinBaffleSpacing(shellInsideDiameter, temaClass);
        double maxSpacing = TEMAStandard.getMaxBaffleSpacing(shellInsideDiameter);
        double maxTubeSpan = TEMAStandard.getMaxUnsupportedSpan(tubeSize.getOuterDiameterMm(), tubeMaterial);
        // Target spacing (balance heat transfer vs pressure drop)
        // Typically 0.3-0.5 of shell diameter
        double targetSpacing = shellInsideDiameter * 0.4;
        // Constrain to limits
        baffleSpacing = Math.max(minSpacing, Math.min(targetSpacing, maxSpacing));
        baffleSpacing = Math.min(baffleSpacing, maxTubeSpan);
        // Calculate baffle count
        // Tube length minus inlet/outlet spacing
        double effectiveLength = tubeLength - 2.0 * baffleSpacing;
        baffleCount = (int) Math.max(1, Math.floor(effectiveLength / baffleSpacing));
    }

    /**
     * Calculates component weights.
     *
     * @param config TEMA configuration
     */
    private void calculateWeights(TEMAConfiguration config) {
        // kg/m3
        double steelDensity = 7850.0;
        // Shell weight
        double shellVolume = Math.PI / 4.0 * (Math.pow(shellOutsideDiameter / 1000.0, 2) - Math.pow(shellInsideDiameter / 1000.0, 2)) * tubeLength / 1000.0;
        shellWeight = shellVolume * steelDensity;
        // Tube weight
        double tubeOD = tubeSize.getOuterDiameterMm();
        double tubeID = tubeOD - 2.0 * tubeWallThickness;
        double tubeVolume = Math.PI / 4.0 * (Math.pow(tubeOD / 1000.0, 2) - Math.pow(tubeID / 1000.0, 2)) * tubeLength / 1000.0;
        tubeWeight = tubeCount * tubeVolume * steelDensity;
        // Tubesheet weight (2 for fixed, 1 for U-tube)
        double tubesheetThickness = estimateTubesheetThickness();
        double tubesheetVolume = Math.PI / 4.0 * Math.pow(shellOutsideDiameter / 1000.0, 2) * tubesheetThickness / 1000.0;
        int tubesheetCount = (config.getRearHead() == RearHeadType.U) ? 1 : 2;
        tubesheetWeight = tubesheetCount * tubesheetVolume * steelDensity;
        // Head weight (approximate as hemispherical)
        // Hemispherical is thinner
        double headThickness = shellWallThickness * 0.5;
        double headVolume = 2.0 * Math.PI / 3.0 * (Math.pow((shellOutsideDiameter / 2.0 + headThickness) / 1000.0, 3) - Math.pow(shellOutsideDiameter / 2.0 / 1000.0, 3));
        headWeight = 2 * headVolume * steelDensity;
        // Baffle weight
        // 1/4" typical
        double baffleThickness = 6.35;
        double baffleArea = Math.PI / 4.0 * Math.pow(shellInsideDiameter / 1000.0, 2) * (1.0 - baffleCut);
        double baffleVolume = baffleArea * baffleThickness / 1000.0;
        baffleWeight = baffleCount * baffleVolume * steelDensity;
        // Total dry weight
        totalDryWeight = shellWeight + tubeWeight + tubesheetWeight + headWeight + baffleWeight;
        // Operating weight (add water as approximation)
        // kg/m3
        double waterDensity = 1000.0;
        double shellSideVolume = Math.PI / 4.0 * Math.pow(shellInsideDiameter / 1000.0, 2) * tubeLength / 1000.0 - tubeCount * Math.PI / 4.0 * Math.pow(tubeOD / 1000.0, 2) * tubeLength / 1000.0;
        double tubeSideVolume = tubeCount * Math.PI / 4.0 * Math.pow(tubeID / 1000.0, 2) * tubeLength / 1000.0;
        operatingWeight = totalDryWeight + (shellSideVolume + tubeSideVolume) * waterDensity;
    }

    /**
     * Estimates tubesheet thickness per TEMA/ASME.
     *
     * @return tubesheet thickness in mm
     */
    private double estimateTubesheetThickness() {
        // Simplified TEMA formula
        // MPa
        double P = Math.max(shellSidePressure, tubeSidePressure) * 0.1;
        // Gasket diameter ≈ shell ID for simplicity
        double G = shellInsideDiameter;
        double S = getAllowableStress(shellMaterial, designTemperature);
        // TEMA formula: t = G * sqrt(0.785 * P / S)
        double thickness = G * Math.sqrt(0.785 * P / S);
        // Add ligament efficiency factor for tube holes
        thickness /= 0.7;
        // Add corrosion allowance
        thickness += corrosionAllowanceShell;
        // Minimum per TEMA
        // 3/4" for Class R
        double minThickness = 19.05;
        if (temaClass == TEMAClass.C) {
            // 5/8"
            minThickness = 15.875;
        } else if (temaClass == TEMAClass.B) {
            // 1/2"
            minThickness = 12.7;
        }
        return Math.max(thickness, minThickness);
    }

    /**
     * Calculates cost estimates.
     *
     * @param config TEMA configuration
     */
    private void calculateCosts(TEMAConfiguration config) {
        // Material costs ($/kg)
        double carbonSteelPrice = 1.5;
        double stainlessPrice = 5.0;
        double shellMaterialPrice = carbonSteelPrice;
        double tubeMaterialPrice = carbonSteelPrice;
        if (shellMaterial.toUpperCase().contains("STAINLESS")) {
            shellMaterialPrice = stainlessPrice;
        }
        if (tubeMaterial.toUpperCase().contains("STAINLESS")) {
            tubeMaterialPrice = stainlessPrice;
        }
        // Material cost
        materialCost = shellWeight * shellMaterialPrice + tubeWeight * tubeMaterialPrice + (tubesheetWeight + headWeight + baffleWeight) * shellMaterialPrice;
        // Fabrication cost (typically 2-4x material cost for heat exchangers)
        double fabFactor = 2.5 * config.getCostFactor() * temaClass.getCostFactor();
        fabricationCost = materialCost * fabFactor;
        // Total cost
        totalCost = materialCost + fabricationCost;
    }

    /**
     * Gets allowable stress for material at temperature. Uses database value if loaded, otherwise falls back to
     * simplified ASME Section II tables.
     *
     * @param material material name
     * @param temperature temperature in degrees C
     * @return allowable stress in MPa
     */
    private double getAllowableStress(String material, double temperature) {
        double baseStress;
        if (material.equals(shellMaterial)) {
            baseStress = shellAllowableStress;
        } else if (material.equals(tubeMaterial)) {
            baseStress = tubeAllowableStress;
        } else {
            baseStress = 137.9;
        }
        // Temperature derating (simplified ASME II Part D)
        if (temperature > 400) {
            baseStress *= 0.55;
        } else if (temperature > 300) {
            baseStress *= 0.70;
        } else if (temperature > 200) {
            baseStress *= 0.85;
        }
        return baseStress;
    }

    /**
     * Loads material properties from HeatExchangerTubeMaterials database table.
     */
    private void loadMaterialProperties() {
        loadMaterialFromDB(shellMaterialGrade, true);
        loadMaterialFromDB(tubeMaterialGrade, false);
    }

    /**
     * Loads a single material's properties from the database.
     *
     * @param materialGrade the material grade to look up
     * @param isShell true if this is a shell material, false for tube
     */
    private void loadMaterialFromDB(String materialGrade, boolean isShell) {
        try (NeqSimProcessDesignDataBase database = new NeqSimProcessDesignDataBase();
            ResultSet rs = database.getResultSet("SELECT * FROM HeatExchangerTubeMaterials WHERE MaterialGrade='" + materialGrade + "'")) {
            if (rs.next()) {
                double allowable = rs.getDouble("AllowableStress_MPa");
                double smys = rs.getDouble("SMYS_MPa");
                double thermalCond = rs.getDouble("ThermalConductivity_WpmK");
                String naceComp = rs.getString("NACECompliant");
                boolean nace = "Yes".equalsIgnoreCase(naceComp);
                if (isShell) {
                    shellAllowableStress = allowable;
                    shellSmys = smys;
                    shellNACECompliant = nace;
                    shellMaterial = rs.getString("Specification") + " " + materialGrade;
                } else {
                    tubeAllowableStress = allowable;
                    tubeSmys = smys;
                    tubeThermalConductivity = thermalCond;
                    tubeNACECompliant = nace;
                    tubeMaterial = rs.getString("Specification") + " " + materialGrade;
                }
            }
        } catch (Exception ex) {
            // Use default values if database lookup fails
        }
    }

    /**
     * Calculates tubesheet thickness per ASME VIII UHX-13 for fixed tubesheet exchangers.
     */
    private void calculateTubesheetThicknessUHX() {
        // MPa
        double P = Math.max(shellSidePressure, tubeSidePressure) * 0.1;
        // mm gasket diameter
        double G = shellInsideDiameter;
        double S = getAllowableStress(shellMaterial, designTemperature);
        // UHX-13 simplified: t = G * sqrt(F * P / S)
        // F depends on ligament efficiency and fixed vs floating
        double tubeOD = tubeSize.getOuterDiameterMm();
        double ligamentEfficiency = 1.0 - tubeOD / (tubeOD * tubePitchRatio);
        ligamentEfficiency = Math.max(ligamentEfficiency, 0.25);
        double F = 0.785 / ligamentEfficiency;
        double thickness = G * Math.sqrt(F * P / S);
        thickness += corrosionAllowanceShell;
        // TEMA minimums per class
        double minThickness = 19.05;
        if (temaClass == TEMAClass.C) {
            minThickness = 15.875;
        } else if (temaClass == TEMAClass.B) {
            minThickness = 12.7;
        }
        tubesheetThicknessUHX = Math.max(thickness, minThickness);
        appliedStandards.add("ASME VIII Div.1 UHX-13 (Tubesheet)");
    }

    /**
     * Calculates nozzle reinforcement per ASME VIII UG-37.
     */
    private void calculateNozzleReinforcement() {
        // MPa
        double P = Math.max(shellSidePressure, tubeSidePressure) * 0.1;
        double S = getAllowableStress(shellMaterial, designTemperature);
        double E = shellJointEfficiency;
        // Required area removed: A_required = d * t_r * F + 2 * t_n * t_r * (1 - fr)
        // where t_r = required thickness without nozzle, d = nozzle finished diameter
        // F = correction factor (1.0 for internal pressure on shell)
        double t_r = (P * shellInsideDiameter / 2.0) / (S * E - 0.6 * P);
        // finished nozzle ID
        double d = nozzleDiameter;
        double requiredArea = d * t_r * 1.0;
        // Available reinforcement from shell excess thickness:
        // A1 = (E * t - F * t_r) * d (larger of two sides)
        double t = shellWallThickness - corrosionAllowanceShell;
        double A1 = Math.max((t - t_r), 0.0) * d * 2.0;
        // Available reinforcement from nozzle wall:
        // A2 = (t_n - t_rn) * 5t (outward) + (t_n - c_n) * 5t (inward)
        double t_rn = (P * nozzleDiameter / 2.0) / (S * E - 0.6 * P);
        double A2 = Math.max((nozzleWallThickness - t_rn), 0.0) * 2.0 * 2.5 * t;
        double totalAvailable = A1 + A2;
        nozzleReinforcementArea = totalAvailable;
        nozzleReinforcementAdequate = totalAvailable >= requiredArea;
        appliedStandards.add("ASME VIII Div.1 UG-37 (Nozzle Reinforcement)");
    }

    /**
     * Back-calculates Maximum Allowable Working Pressure (MAWP) for shell and tube sides.
     */
    private void calculateMAWP() {
        double S = getAllowableStress(shellMaterial, designTemperature);
        double E = shellJointEfficiency;
        double t_shell = shellWallThickness - corrosionAllowanceShell;
        double R_shell = shellInsideDiameter / 2.0;
        // MAWP shell = S*E*t / (R + 0.6*t) per UG-27
        double mawpMPa = (S * E * t_shell) / (R_shell + 0.6 * t_shell);
        // convert to bara
        mawpShellSide = mawpMPa * 10.0;
        // MAWP tube side (based on tube wall)
        double S_tube = getAllowableStress(tubeMaterial, designTemperature);
        double tubeOD = tubeSize.getOuterDiameterMm();
        double t_tube = tubeWallThickness - corrosionAllowanceTube;
        double R_tube = (tubeOD - 2.0 * tubeWallThickness) / 2.0;
        double mawpTubeMPa = (S_tube * 1.0 * t_tube) / (R_tube + 0.6 * t_tube);
        mawpTubeSide = mawpTubeMPa * 10.0;
        appliedStandards.add("ASME VIII Div.1 UG-27 (MAWP)");
    }

    /**
     * Calculates hydrostatic test pressure per ASME VIII UG-99.
     */
    private void calculateHydroTestPressure() {
        // UG-99(b): P_test = 1.3 * MAWP * (S_test_temp / S_design_temp)
        // For simplicity, ratio of allowable stresses at test vs design temperature ~ 1.0
        // unless design temp is well above ambient
        double stressRatio = 1.0;
        if (designTemperature > 100) {
            // Allowable stress at ambient is typically higher
            stressRatio = getAllowableStress(shellMaterial, 20.0) / getAllowableStress(shellMaterial, designTemperature);
        }
        hydroTestPressureShell = 1.3 * mawpShellSide * stressRatio;
        hydroTestPressureTube = 1.3 * mawpTubeSide * stressRatio;
        appliedStandards.add("ASME VIII Div.1 UG-99 (Hydrostatic Test)");
    }

    /**
     * Performs NACE MR0175/ISO 15156 sour service assessment.
     */
    private void performNACEAssessment() {
        naceIssues.clear();
        // Determine if sour service is required per NACE MR0175
        // Sour service threshold: H2S partial pressure greater than 0.3 kPa (0.003 bar)
        sourServiceRequired = h2sPartialPressure > 0.003;
        if (!sourServiceRequired) {
            appliedStandards.add("NACE MR0175/ISO 15156 (Not Required - H2S pp below threshold)");
            return;
        }
        // Check shell material NACE compliance
        if (!shellNACECompliant) {
            naceIssues.add("Shell material " + shellMaterialGrade + " is not NACE MR0175 compliant for sour service");
        }
        // Check tube material NACE compliance
        if (!tubeNACECompliant) {
            naceIssues.add("Tube material " + tubeMaterialGrade + " is not NACE MR0175 compliant for sour service");
        }
        // Hardness limits per NORSOK M-001 / NACE MR0175
        if (shellMaxHardnessHV > 248) {
            naceIssues.add("Shell hardness " + shellMaxHardnessHV + " HV exceeds 248 HV limit");
        }
        if (tubeMaxHardnessHV > 248) {
            naceIssues.add("Tube hardness " + tubeMaxHardnessHV + " HV exceeds 248 HV limit");
        }
        appliedStandards.add("NACE MR0175/ISO 15156 (Sour Service Assessment)");
        if (!naceIssues.isEmpty()) {
            appliedStandards.add("NORSOK M-001 Rev.6 (Material Hardness Limits)");
        }
    }

    /**
     * Rounds to standard shell sizes (pipe sizes).
     *
     * @param diameter diameter in mm
     * @return standard diameter
     */
    private double roundToStandardShellSize(double diameter) {
        // Standard pipe sizes in mm (NPS converted)
        double[] standardSizes = { 168.3, 219.1, 273.0, 323.9, 355.6, 406.4, 457.2, 508.0, 558.8, 609.6, 660.4, 711.2, 762.0, 812.8, 863.6, 914.4, 965.2, 1016.0, 1066.8, 1117.6, 1168.4, 1219.2, 1270.0, 1320.8, 1371.6, 1422.4, 1473.2, 1524.0, 1574.8, 1625.6, 1676.4, 1727.2, 1778.0, 1828.8, 1879.6, 1930.4, 1981.2, 2032.0 };
        for (double size : standardSizes) {
            if (size >= diameter) {
                return size;
            }
        }
        return standardSizes[standardSizes.length - 1];
    }

    /**
     * Rounds to standard plate thickness.
     *
     * @param thickness thickness in mm
     * @return standard thickness
     */
    private double roundToStandardPlateThickness(double thickness) {
        double[] standardThicknesses = { 3.175, 4.763, 6.35, 7.938, 9.525, 12.7, 15.875, 19.05, 22.225, 25.4, 31.75, 38.1, 44.45, 50.8 };
        for (double t : standardThicknesses) {
            if (t >= thickness) {
                return t;
            }
        }
        return standardThicknesses[standardThicknesses.length - 1];
    }

    /**
     * Performs thermal-hydraulic calculations using the ThermalDesignCalculator. Requires fluid properties to have been
     * set via setTubeSideFluidProperties and setShellSideFluidProperties.
     */
    private void calculateThermalHydraulic() {
        thermalCalculator = new ThermalDesignCalculator();
        // Transfer geometry to thermal calculator (convert mm to m)
        double tubeOD = tubeSize.getOuterDiameterMm();
        double tubeID = tubeOD - 2.0 * tubeWallThickness;
        thermalCalculator.setTubeODm(tubeOD / 1000.0);
        thermalCalculator.setTubeIDm(tubeID / 1000.0);
        thermalCalculator.setTubeLengthm(tubeLength / 1000.0);
        thermalCalculator.setTubeCount(tubeCount);
        thermalCalculator.setTubePasses(tubePasses);
        thermalCalculator.setTubePitchm(tubePitch / 1000.0);
        thermalCalculator.setTriangularPitch(pitchPattern == TubePitchPattern.TRIANGULAR_30 || pitchPattern == TubePitchPattern.TRIANGULAR_60);
        thermalCalculator.setShellIDm(shellInsideDiameter / 1000.0);
        thermalCalculator.setBaffleSpacingm(baffleSpacing / 1000.0);
        thermalCalculator.setBaffleCount(baffleCount);
        thermalCalculator.setBaffleCut(baffleCut);
        thermalCalculator.setTubeWallConductivity(tubeThermalConductivity);
        // Transfer fluid properties
        thermalCalculator.setTubeSideFluid(tubeSideDensity, tubeSideViscosity, tubeSideCp, tubeSideConductivity, tubeSideMassFlowRate, tubeSideHeating);
        thermalCalculator.setShellSideFluid(shellSideDensity, shellSideViscosity, shellSideCp, shellSideConductivity, shellSideMassFlowRate);
        // Transfer fouling
        thermalCalculator.setFoulingTube(foulingTube);
        thermalCalculator.setFoulingShell(foulingShell);
        // Set method
        thermalCalculator.setShellSideMethod(shellSideMethod);
        // Run thermal calculations
        thermalCalculator.calculate();
        appliedStandards.add("Gnielinski correlation (Tube-side HTC)");
        if (shellSideMethod == ThermalDesignCalculator.ShellSideMethod.BELL_DELAWARE) {
            appliedStandards.add("Bell-Delaware method (Shell-side HTC)");
        } else {
            appliedStandards.add("Kern method (Shell-side HTC)");
        }
        // Vibration screening if shell-side gas/liquid properties available
        if (shellSideDensity > 0) {
            performVibrationScreening();
        }
    }

    /**
     * Performs flow-induced vibration screening per TEMA RCB-4.6.
     */
    private void performVibrationScreening() {
        double tubeOD = tubeSize.getOuterDiameterMm() / 1000.0;
        double tubeID = (tubeSize.getOuterDiameterMm() - 2.0 * tubeWallThickness) / 1000.0;
        double span = baffleSpacing / 1000.0;
        // Default material properties for carbon steel tubes
        // Pa (200 GPa)
        double youngsModulus = 200e9;
        // kg/m3
        double tubeMaterialDensity = 7850.0;
        // Estimate crossflow velocity
        double crossflowArea = BellDelawareMethod.calcCrossflowArea(shellInsideDiameter / 1000.0, baffleSpacing / 1000.0, tubeOD, tubePitch / 1000.0);
        double crossflowVelocity = (crossflowArea > 0) ? shellSideMassFlowRate / (shellSideDensity * crossflowArea) : 0.0;
        // Estimate sonic velocity (rough estimate for natural gas / steam)
        // ~ 347 m/s for air-like gas
        double sonicVelocity = Math.sqrt(1.4 * 8314.0 * 300.0 / 29.0);
        // Damping ratio: higher in liquid, lower in gas
        double dampingRatio = (shellSideDensity > 100) ? 0.03 : 0.01;
        vibrationResult = VibrationAnalysis.performScreening(tubeOD, tubeID, span, tubePitch / 1000.0, youngsModulus, tubeMaterialDensity, crossflowVelocity, shellSideDensity, tubeSideDensity, shellInsideDiameter / 1000.0, sonicVelocity, dampingRatio, pitchPattern == TubePitchPattern.TRIANGULAR_30 || pitchPattern == TubePitchPattern.TRIANGULAR_60);
        if (vibrationResult != null && !vibrationResult.passed) {
            appliedStandards.add("TEMA RCB-4.6 (Vibration Screening - FAIL)");
        } else {
            appliedStandards.add("TEMA RCB-4.6 (Vibration Screening - PASS)");
        }
    }

    // ============================================================================
    // Fluid property setters for thermal-hydraulic calculations
    // ============================================================================
    public void setTubeSideFluidProperties(double density, double viscosity, double cp, double conductivity, double massFlowRate, boolean heating) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellSideFluidProperties(double density, double viscosity, double cp, double conductivity, double massFlowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFoulingTube(double fouling) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFoulingShell(double fouling) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellSideMethod(ThermalDesignCalculator.ShellSideMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ThermalDesignCalculator getThermalCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VibrationAnalysis.VibrationResult getVibrationResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasThermalData() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Getters and Setters
    public void setTemaDesignation(String designation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTemaDesignation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemaClass(TEMAClass temaClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TEMAClass getTemaClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRequiredArea(double area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRequiredArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellSidePressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeSidePressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeSize(StandardTubeSize tubeSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubePasses(int passes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShellInsideDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShellOutsideDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShellWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTubeCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getBaffleCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBaffleSpacing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalDryWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOperatingWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // ASME VIII / NACE / Material Getters and Setters
    // ============================================================================
    public double getTubesheetThicknessUHX() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMawpShellSide() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMawpTubeSide() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydroTestPressureShell() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHydroTestPressureTube() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isNozzleReinforcementAdequate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNozzleReinforcementArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellMaterialGrade(String grade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getShellMaterialGrade() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeMaterialGrade(String grade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTubeMaterialGrade() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTubeThermalConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSourServiceAssessment(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSourServiceAssessment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setH2sPartialPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2sPartialPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSourServiceRequired() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getNaceIssues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAppliedStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellJointEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShellJointEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNozzleDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNozzleWallThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isShellNACECompliant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTubeNACECompliant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
