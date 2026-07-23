package neqsim.process.mechanicaldesign.pipeline;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Calculator for pipeline mechanical design based on industry standards.
 *
 * <p>
 * This class provides methods to calculate wall thickness, pressure ratings, and stress analysis according to various
 * pipeline design codes including:
 * </p>
 * <ul>
 * <li>ASME B31.3 - Process Piping</li>
 * <li>ASME B31.4 - Pipeline Transportation of Liquids</li>
 * <li>ASME B31.8 - Gas Transmission and Distribution</li>
 * <li>DNV-OS-F101 - Submarine Pipeline Systems</li>
 * <li>API 5L - Line Pipe Specifications</li>
 * </ul>
 *
 * <h2>Usage Example</h2>
 *
 * <pre>{@code
 * PipeMechanicalDesignCalculator calc = new PipeMechanicalDesignCalculator();
 * calc.setDesignPressure(150.0); // bara
 * calc.setDesignTemperature(80.0); // Celsius
 * calc.setOuterDiameter(0.508); // 20 inch
 * calc.setMaterialGrade("X65");
 * calc.setDesignCode("ASME_B31_8");
 * calc.setLocationClass(2);
 *
 * double wallThickness = calc.calculateMinimumWallThickness();
 * double maop = calc.calculateMAOP();
 * }</pre>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PipeMechanicalDesignCalculator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    // ============ Design Codes ============
    /**
     * ASME B31.3 - Process Piping.
     */
    public static final String ASME_B31_3 = "ASME_B31_3";

    /**
     * ASME B31.4 - Liquid Transportation.
     */
    public static final String ASME_B31_4 = "ASME_B31_4";

    /**
     * ASME B31.8 - Gas Transmission.
     */
    public static final String ASME_B31_8 = "ASME_B31_8";

    /**
     * DNV-OS-F101 - Submarine Pipelines.
     */
    public static final String DNV_OS_F101 = "DNV_OS_F101";

    // ============ Input Parameters ============
    /**
     * Design pressure in MPa.
     */
    private double designPressure = 10.0;

    /**
     * Design temperature in Celsius.
     */
    private double designTemperature = 50.0;

    /**
     * Pipe outer diameter in meters.
     */
    private double outerDiameter = 0.2032;

    /**
     * Pipe inner diameter in meters (calculated).
     */
    private double innerDiameter = 0.0;

    /**
     * Nominal wall thickness in meters.
     */
    private double nominalWallThickness = 0.0;

    /**
     * Corrosion allowance in meters.
     */
    // 3mm default
    private double corrosionAllowance = 0.003;

    /**
     * Fabrication tolerance factor (typically 0.875 for seamless).
     */
    private double fabricationTolerance = 0.875;

    // ============ Material Properties ============
    /**
     * Material grade (e.g., "X52", "X65", "X70").
     */
    private String materialGrade = "X65";

    /**
     * Specified Minimum Yield Strength in MPa.
     */
    // X65 default
    private double smys = 448.0;

    /**
     * Specified Minimum Tensile Strength in MPa.
     */
    // X65 default
    private double smts = 531.0;

    /**
     * Young's modulus in MPa.
     */
    private double youngsModulus = 207000.0;

    /**
     * Poisson's ratio.
     */
    private double poissonsRatio = 0.3;

    /**
     * Thermal expansion coefficient in 1/K.
     */
    private double thermalExpansion = 11.7e-6;

    // ============ Design Factors ============
    /**
     * Design code to use.
     */
    private String designCode = ASME_B31_8;

    /**
     * Location class (1-4 for ASME B31.8).
     */
    private int locationClass = 1;

    /**
     * Design factor (F).
     */
    private double designFactor = 0.72;

    /**
     * Longitudinal joint factor (E).
     */
    private double jointFactor = 1.0;

    /**
     * Temperature derating factor (T).
     */
    private double temperatureDerating = 1.0;

    /**
     * Weld joint efficiency.
     */
    private double weldJointEfficiency = 1.0;

    // ============ Pipeline Physical Properties ============
    /**
     * Pipeline length in meters.
     */
    private double pipelineLength = 1000.0;

    /**
     * Steel density in kg/m3.
     */
    private double steelDensity = 7850.0;

    /**
     * Number of pipe joints (12m standard length).
     */
    private int numberOfJoints = 0;

    /**
     * Number of field welds.
     */
    private int numberOfFieldWelds = 0;

    // ============ Coating and Insulation ============
    /**
     * External coating type (e.g., "3LPE", "FBE", "CTE").
     */
    private String coatingType = "3LPE";

    /**
     * External coating thickness in meters.
     */
    // 3mm default
    private double coatingThickness = 0.003;

    /**
     * Coating density in kg/m3.
     */
    // PE density
    private double coatingDensity = 950.0;

    /**
     * Insulation type (e.g., "PUF", "mineral wool", "none").
     */
    private String insulationType = "none";

    /**
     * Insulation thickness in meters.
     */
    private double insulationThickness = 0.0;

    /**
     * Insulation density in kg/m3.
     */
    private double insulationDensity = 80.0;

    /**
     * Insulation thermal conductivity in W/(m·K).
     */
    private double insulationConductivity = 0.025;

    // ============ Concrete Weight Coating (Subsea) ============
    /**
     * Concrete weight coating thickness in meters.
     */
    private double concreteCoatingThickness = 0.0;

    /**
     * Concrete density in kg/m3.
     */
    // Standard subsea concrete
    private double concreteDensity = 3040.0;

    /**
     * Required negative buoyancy in N/m.
     */
    private double requiredNegativeBuoyancy = 0.0;

    // ============ Installation Parameters ============
    /**
     * Installation method (e.g., "S-lay", "J-lay", "Reel-lay", "Onshore").
     */
    private String installationMethod = "Onshore";

    /**
     * Water depth in meters.
     */
    private double waterDepth = 0.0;

    /**
     * Burial depth in meters.
     */
    private double burialDepth = 1.0;

    /**
     * Ambient temperature in Celsius.
     */
    private double ambientTemperature = 15.0;

    /**
     * Seawater density in kg/m3.
     */
    private double seawaterDensity = 1025.0;

    // ============ Support and Expansion ============
    /**
     * Pipe support spacing in meters.
     */
    private double supportSpacing = 6.0;

    /**
     * Number of pipe supports.
     */
    private int numberOfSupports = 0;

    /**
     * Expansion loop length in meters.
     */
    private double expansionLoopLength = 0.0;

    /**
     * Number of expansion loops required.
     */
    private int numberOfExpansionLoops = 0;

    /**
     * Anchor spacing in meters.
     */
    private double anchorSpacing = 100.0;

    /**
     * Number of anchors.
     */
    private int numberOfAnchors = 0;

    // ============ Flanges and Connections ============
    /**
     * Flange class per ASME B16.5.
     */
    private int flangeClass = 300;

    /**
     * Number of flange pairs.
     */
    private int numberOfFlangePairs = 0;

    /**
     * Number of valves.
     */
    private int numberOfValves = 0;

    /**
     * Valve type (e.g., "Ball", "Gate", "Check").
     */
    private String valveType = "Ball";

    // ============ Calculated Results ============
    /**
     * Calculated minimum wall thickness in meters.
     */
    private double minimumWallThickness = 0.0;

    /**
     * Maximum Allowable Operating Pressure in MPa.
     */
    private double maop = 0.0;

    /**
     * Calculated hoop stress in MPa.
     */
    private double hoopStress = 0.0;

    /**
     * Calculated longitudinal stress in MPa.
     */
    private double longitudinalStress = 0.0;

    /**
     * Calculated von Mises stress in MPa.
     */
    private double vonMisesStress = 0.0;

    // ============ Additional Detailed Design Results ============
    /**
     * External pressure at seabed in MPa.
     */
    private double externalPressure = 0.0;

    /**
     * Collapse pressure in MPa.
     */
    private double collapsePressure = 0.0;

    /**
     * Propagation buckling pressure in MPa.
     */
    private double propagationBucklingPressure = 0.0;

    /**
     * Upheaval buckling force in N.
     */
    private double upheavalBucklingForce = 0.0;

    /**
     * Lateral buckling force in N.
     */
    private double lateralBucklingForce = 0.0;

    /**
     * Span length for free spans in meters.
     */
    private double allowableSpanLength = 0.0;

    /**
     * Fatigue life in years.
     */
    private double fatigueLife = 0.0;

    /**
     * Bending radius for field bends in meters.
     */
    private double minimumBendRadius = 0.0;

    // ============ Weight and Buoyancy Results ============
    /**
     * Pipe steel weight per meter in kg/m.
     */
    private double steelWeightPerMeter = 0.0;

    /**
     * Coating weight per meter in kg/m.
     */
    private double coatingWeightPerMeter = 0.0;

    /**
     * Insulation weight per meter in kg/m.
     */
    private double insulationWeightPerMeter = 0.0;

    /**
     * Concrete weight per meter in kg/m.
     */
    private double concreteWeightPerMeter = 0.0;

    /**
     * Total dry weight per meter in kg/m.
     */
    private double totalDryWeightPerMeter = 0.0;

    /**
     * Content weight per meter in kg/m.
     */
    private double contentWeightPerMeter = 0.0;

    /**
     * Submerged weight per meter in kg/m (negative = buoyant).
     */
    private double submergedWeightPerMeter = 0.0;

    /**
     * Total pipeline dry weight in kg.
     */
    private double totalPipelineWeight = 0.0;

    // ============ Surface Area Results ============
    /**
     * External surface area per meter in m2/m.
     */
    private double externalSurfaceAreaPerMeter = 0.0;

    /**
     * Internal surface area per meter in m2/m.
     */
    private double internalSurfaceAreaPerMeter = 0.0;

    /**
     * Total external surface area in m2.
     */
    private double totalExternalSurfaceArea = 0.0;

    // ============ Cost Estimation Parameters ============
    /**
     * Steel price in USD/kg.
     */
    private double steelPricePerKg = 1.50;

    /**
     * Coating price in USD/m2.
     */
    private double coatingPricePerM2 = 25.0;

    /**
     * Insulation price in USD/m3.
     */
    private double insulationPricePerM3 = 150.0;

    /**
     * Concrete price in USD/m3.
     */
    private double concretePricePerM3 = 200.0;

    /**
     * Field weld cost in USD per weld.
     */
    private double fieldWeldCost = 2500.0;

    /**
     * Flange pair cost in USD.
     */
    private double flangePairCost = 5000.0;

    /**
     * Valve cost in USD.
     */
    private double valveCost = 10000.0;

    /**
     * Support cost in USD each.
     */
    private double supportCost = 500.0;

    /**
     * Anchor cost in USD each.
     */
    private double anchorCost = 2000.0;

    /**
     * Installation cost in USD/m (varies by method).
     */
    private double installationCostPerMeter = 500.0;

    /**
     * Testing and commissioning cost percentage.
     */
    private double testingCostPercentage = 0.05;

    /**
     * Engineering and design cost percentage.
     */
    private double engineeringCostPercentage = 0.10;

    /**
     * Contingency percentage.
     */
    private double contingencyPercentage = 0.15;

    // ============ Cost Estimation Results ============
    /**
     * Steel material cost in USD.
     */
    private double steelMaterialCost = 0.0;

    /**
     * Coating cost in USD.
     */
    private double coatingCost = 0.0;

    /**
     * Insulation cost in USD.
     */
    private double insulationCost = 0.0;

    /**
     * Concrete coating cost in USD.
     */
    private double concreteCost = 0.0;

    /**
     * Welding cost in USD.
     */
    private double weldingCost = 0.0;

    /**
     * Flanges and fittings cost in USD.
     */
    private double flangesAndFittingsCost = 0.0;

    /**
     * Valves cost in USD.
     */
    private double valvesCost = 0.0;

    /**
     * Supports and anchors cost in USD.
     */
    private double supportsAndAnchorsCost = 0.0;

    /**
     * Installation cost in USD.
     */
    private double installationCost = 0.0;

    /**
     * Total direct cost in USD.
     */
    private double totalDirectCost = 0.0;

    /**
     * Engineering cost in USD.
     */
    private double engineeringCost = 0.0;

    /**
     * Testing cost in USD.
     */
    private double testingCost = 0.0;

    /**
     * Contingency cost in USD.
     */
    private double contingencyCost = 0.0;

    /**
     * Total project cost in USD.
     */
    private double totalProjectCost = 0.0;

    // ============ Labor Estimation ============
    /**
     * Welding manhours per joint.
     */
    private double weldingManhoursPerJoint = 8.0;

    /**
     * Installation manhours per meter.
     */
    private double installationManhoursPerMeter = 2.0;

    /**
     * Total labor manhours.
     */
    private double totalLaborManhours = 0.0;

    /**
     * Map of API 5L material grades to SMYS (MPa).
     */
    private static final Map<String, double[]> API_5L_GRADES;

    /**
     * Map of nominal pipe sizes to OD in meters (API 5L / ASME B36.10).
     */
    private static final Map<String, Double> STANDARD_PIPE_SIZES;

    /**
     * Map of ASME B16.5 flange pressure-temperature ratings at 38°C in MPa.
     */
    private static final Map<Integer, Double> FLANGE_CLASS_RATINGS;

    /**
     * Standard pipe joint length in meters.
     */
    // 40 feet
    private static final double STANDARD_JOINT_LENGTH = 12.2;

    static {
        API_5L_GRADES = new HashMap<String, double[]>();
        // Grade -> [SMYS (MPa), SMTS (MPa)] per API 5L 46th Edition
        // 25000 psi yield
        API_5L_GRADES.put("A25", new double[] { 172, 310 });
        // 30000 psi yield
        API_5L_GRADES.put("A", new double[] { 207, 331 });
        // 35000 psi yield
        API_5L_GRADES.put("B", new double[] { 241, 414 });
        // 42000 psi yield
        API_5L_GRADES.put("X42", new double[] { 290, 414 });
        // 46000 psi yield
        API_5L_GRADES.put("X46", new double[] { 317, 434 });
        // 52000 psi yield - common for process
        API_5L_GRADES.put("X52", new double[] { 359, 455 });
        // 56000 psi yield
        API_5L_GRADES.put("X56", new double[] { 386, 490 });
        // 60000 psi yield - high strength
        API_5L_GRADES.put("X60", new double[] { 414, 517 });
        // 65000 psi yield - offshore standard
        API_5L_GRADES.put("X65", new double[] { 448, 531 });
        // 70000 psi yield - high pressure
        API_5L_GRADES.put("X70", new double[] { 483, 565 });
        // 80000 psi yield - very high strength
        API_5L_GRADES.put("X80", new double[] { 552, 621 });
        // 90000 psi yield - ultra high strength
        API_5L_GRADES.put("X90", new double[] { 620, 695 });
        // 100000 psi yield - maximum strength
        API_5L_GRADES.put("X100", new double[] { 690, 760 });
        // 120000 psi yield - extreme applications
        API_5L_GRADES.put("X120", new double[] { 827, 931 });
        // Standard pipe sizes per API 5L / ASME B36.10 (NPS -> OD in meters)
        STANDARD_PIPE_SIZES = new HashMap<String, Double>();
        // 2"
        STANDARD_PIPE_SIZES.put("2", 0.0603);
        // 3"
        STANDARD_PIPE_SIZES.put("3", 0.0889);
        // 4"
        STANDARD_PIPE_SIZES.put("4", 0.1143);
        // 6"
        STANDARD_PIPE_SIZES.put("6", 0.1683);
        // 8"
        STANDARD_PIPE_SIZES.put("8", 0.2191);
        // 10"
        STANDARD_PIPE_SIZES.put("10", 0.2731);
        // 12"
        STANDARD_PIPE_SIZES.put("12", 0.3239);
        // 14"
        STANDARD_PIPE_SIZES.put("14", 0.3556);
        // 16"
        STANDARD_PIPE_SIZES.put("16", 0.4064);
        // 18"
        STANDARD_PIPE_SIZES.put("18", 0.4572);
        // 20"
        STANDARD_PIPE_SIZES.put("20", 0.5080);
        // 24"
        STANDARD_PIPE_SIZES.put("24", 0.6096);
        // 26"
        STANDARD_PIPE_SIZES.put("26", 0.6604);
        // 28"
        STANDARD_PIPE_SIZES.put("28", 0.7112);
        // 30"
        STANDARD_PIPE_SIZES.put("30", 0.7620);
        // 32"
        STANDARD_PIPE_SIZES.put("32", 0.8128);
        // 34"
        STANDARD_PIPE_SIZES.put("34", 0.8636);
        // 36"
        STANDARD_PIPE_SIZES.put("36", 0.9144);
        // 40"
        STANDARD_PIPE_SIZES.put("40", 1.0160);
        // 42"
        STANDARD_PIPE_SIZES.put("42", 1.0668);
        // 44"
        STANDARD_PIPE_SIZES.put("44", 1.1176);
        // 48"
        STANDARD_PIPE_SIZES.put("48", 1.2192);
        // ASME B16.5 flange class ratings at 38°C (100°F) in MPa for carbon steel
        FLANGE_CLASS_RATINGS = new HashMap<Integer, Double>();
        // 280 psi
        FLANGE_CLASS_RATINGS.put(150, 1.93);
        // 735 psi
        FLANGE_CLASS_RATINGS.put(300, 5.07);
        // 980 psi
        FLANGE_CLASS_RATINGS.put(400, 6.76);
        // 1470 psi
        FLANGE_CLASS_RATINGS.put(600, 10.13);
        // 2205 psi
        FLANGE_CLASS_RATINGS.put(900, 15.20);
        // 3675 psi
        FLANGE_CLASS_RATINGS.put(1500, 25.33);
        // 6125 psi
        FLANGE_CLASS_RATINGS.put(2500, 42.22);
    }

    /**
     * Default constructor.
     */
    public PipeMechanicalDesignCalculator() {
    }

    /**
     * Constructor with basic parameters.
     *
     * @param outerDiameter pipe outer diameter in meters
     * @param designPressure design pressure in MPa
     * @param designTemperature design temperature in Celsius
     */
    public PipeMechanicalDesignCalculator(double outerDiameter, double designPressure, double designTemperature) {
        this.outerDiameter = outerDiameter;
        this.designPressure = designPressure;
        this.designTemperature = designTemperature;
    }

    // ============================================================================
    // MAIN CALCULATION METHODS
    // ============================================================================
    public double calculateMinimumWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMAOP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateTestPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // STRESS CALCULATION METHODS
    // ============================================================================
    public double calculateHoopStress(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateLongitudinalStress(double pressure, double deltaT, boolean restrained) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateVonMisesStress(double pressure, double deltaT, boolean restrained) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDesignSafe() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateSafetyMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // WEIGHT AND SURFACE AREA CALCULATIONS
    // ============================================================================
    public void calculateWeightsAndAreas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateSubmergedWeight(double contentDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateRequiredConcreteThickness(double contentDensity, double targetSubmergedWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calculateJointsAndWelds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // DETAILED DESIGN CALCULATIONS
    // ============================================================================
    public double calculateSupportSpacing(double maxDeflection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateExpansionLoopLength(double deltaT, String loopType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMinimumBendRadius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int selectFlangeClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateExternalPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateCollapsePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculatePropagationBucklingPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateAllowableSpanLength(double currentVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double estimateFatigueLife(double stressRange, double numberOfCycles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateInsulationThickness(double inletTemperature, double minArrivalTemperature, double massFlowRate, double specificHeat) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // COST ESTIMATION CALCULATIONS
    // ============================================================================
    public double calculateProjectCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Update installation cost per meter based on installation method.
     */
    private void updateInstallationCostPerMeter() {
        if ("S-lay".equalsIgnoreCase(installationMethod)) {
            installationCostPerMeter = 800.0 + waterDepth * 2.0;
        } else if ("J-lay".equalsIgnoreCase(installationMethod)) {
            installationCostPerMeter = 1200.0 + waterDepth * 3.0;
        } else if ("Reel-lay".equalsIgnoreCase(installationMethod)) {
            installationCostPerMeter = 600.0 + waterDepth * 1.5;
        } else if ("HDD".equalsIgnoreCase(installationMethod)) {
            // Horizontal Directional Drilling
            installationCostPerMeter = 1500.0;
        } else {
            // Onshore conventional
            installationCostPerMeter = 300.0;
            if (burialDepth > 0) {
                installationCostPerMeter += burialDepth * 50.0;
            }
        }
        // Adjust for pipe size
        // Normalize to 20" pipe
        double diameterFactor = outerDiameter / 0.5;
        installationCostPerMeter *= diameterFactor;
    }

    public double calculateLaborManhours() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String selectStandardPipeSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<Map<String, Object>> generateBillOfMaterials() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // PRIVATE CALCULATION METHODS FOR EACH STANDARD
    // ============================================================================
    /**
     * Calculate wall thickness per ASME B31.8 (Gas Transmission).
     *
     * <p>
     * t = P × D / (2 × S × F × E × T)
     * </p>
     *
     * @return minimum wall thickness in meters
     */
    private double calculateWallThicknessASMEB318() {
        return designPressure * outerDiameter / (2.0 * smys * designFactor * jointFactor * temperatureDerating);
    }

    /**
     * Calculate wall thickness per ASME B31.4 (Liquid Transportation).
     *
     * <p>
     * Same formula as B31.8 but different design factors.
     * </p>
     *
     * @return minimum wall thickness in meters
     */
    private double calculateWallThicknessASMEB314() {
        return designPressure * outerDiameter / (2.0 * smys * designFactor * jointFactor * temperatureDerating);
    }

    /**
     * Calculate wall thickness per ASME B31.3 (Process Piping).
     *
     * <p>
     * t = P × D / (2 × (S × E + P × Y))
     * </p>
     *
     * @return minimum wall thickness in meters
     */
    private double calculateWallThicknessASMEB313() {
        // Allowable stress (1/3 of SMYS)
        double S = smys / 3.0;
        // Coefficient for materials below 482°C
        double Y = 0.4;
        return designPressure * outerDiameter / (2.0 * (S * weldJointEfficiency + designPressure * Y));
    }

    /**
     * Calculate wall thickness per DNV-OS-F101 (Submarine Pipelines).
     *
     * <p>
     * Uses characteristic material properties with safety factors.
     * </p>
     *
     * @return minimum wall thickness in meters
     */
    private double calculateWallThicknessDNV() {
        // Material resistance factor
        double gammaM = 1.15;
        // Safety class factor (Medium = 1.04)
        double gammaSC = 1.04;
        // Use 2/3 of SMYS as characteristic strength
        double fy = smys / gammaM;
        return designPressure * outerDiameter * gammaSC / (2.0 * fy * designFactor);
    }

    /**
     * Calculate wall thickness using basic Barlow formula.
     *
     * @param safetyFactor safety factor to apply
     * @return minimum wall thickness in meters
     */
    private double calculateWallThicknessBarlow(double safetyFactor) {
        return designPressure * outerDiameter / (2.0 * smys * safetyFactor);
    }

    // ============================================================================
    // PROPERTY UPDATE METHODS
    // ============================================================================
    /**
     * Update material properties based on material grade.
     */
    private void updateMaterialProperties() {
        if (API_5L_GRADES.containsKey(materialGrade)) {
            double[] props = API_5L_GRADES.get(materialGrade);
            smys = props[0];
            smts = props[1];
        }
        // Temperature derating per ASME B31.8
        if (designTemperature > 121) {
            if (designTemperature <= 149) {
                temperatureDerating = 0.967;
            } else if (designTemperature <= 177) {
                temperatureDerating = 0.933;
            } else if (designTemperature <= 204) {
                temperatureDerating = 0.900;
            } else if (designTemperature <= 232) {
                temperatureDerating = 0.867;
            } else {
                temperatureDerating = 0.833;
            }
        } else {
            temperatureDerating = 1.0;
        }
    }

    /**
     * Update design factors based on design code and location class.
     */
    private void updateDesignFactors() {
        if (ASME_B31_8.equals(designCode)) {
            // Design factor F based on location class
            switch(locationClass) {
                case 1:
                    designFactor = 0.72;
                    break;
                case 2:
                    designFactor = 0.60;
                    break;
                case 3:
                    designFactor = 0.50;
                    break;
                case 4:
                    designFactor = 0.40;
                    break;
                default:
                    designFactor = 0.72;
            }
        } else if (ASME_B31_4.equals(designCode)) {
            // Standard for liquid lines
            designFactor = 0.72;
        } else if (ASME_B31_3.equals(designCode)) {
            // Uses allowable stress approach
            designFactor = 1.0;
        } else if (DNV_OS_F101.equals(designCode)) {
            // Usage factor based on safety class
            // Medium safety class
            designFactor = 0.77;
        }
    }

    public String generateDesignReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS
    // ============================================================================
    public double getDesignPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignPressure(double designPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignTemperature(double designTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOuterDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOuterDiameter(double outerDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOuterDiameter(double diameter, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInnerDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNominalWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNominalWallThickness(double nominalWallThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNominalWallThickness(double thickness, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorrosionAllowance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCorrosionAllowance(double corrosionAllowance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCorrosionAllowance(double allowance, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFabricationTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFabricationTolerance(double fabricationTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMaterialGrade() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaterialGrade(String materialGrade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSmys() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSmys(double smys) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSmts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSmts(double smts) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDesignCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignCode(String designCode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLocationClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLocationClass(int locationClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignFactor(double designFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getJointFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setJointFactor(double jointFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeldJointEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWeldJointEfficiency(double weldJointEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaop(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHoopStress() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVonMisesStress() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getYoungsModulus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setYoungsModulus(double youngsModulus) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPoissonsRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPoissonsRatio(double poissonsRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThermalExpansion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermalExpansion(double thermalExpansion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS - PIPELINE PHYSICAL PROPERTIES
    // ============================================================================
    public double getPipelineLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPipelineLength(double pipelineLength) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSteelDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSteelDensity(double steelDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS - COATING AND INSULATION
    // ============================================================================
    public String getCoatingType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoatingType(String coatingType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoatingThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoatingThickness(double coatingThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getInsulationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInsulationType(String insulationType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInsulationThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInsulationThickness(double insulationThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConcreteCoatingThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConcreteCoatingThickness(double concreteCoatingThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS - INSTALLATION PARAMETERS
    // ============================================================================
    public String getInstallationMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInstallationMethod(String installationMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterDepth(double waterDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBurialDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBurialDepth(double burialDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAmbientTemperature(double ambientTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS - FLANGES AND VALVES
    // ============================================================================
    public int getFlangeClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlangeClass(int flangeClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfFlangePairs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfFlangePairs(int numberOfFlangePairs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfValves() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfValves(int numberOfValves) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getValveType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValveType(String valveType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS - SUPPORTS AND EXPANSION
    // ============================================================================
    public double getAnchorSpacing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAnchorSpacing(double anchorSpacing) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS AND SETTERS - COST ESTIMATION RATES
    // ============================================================================
    public double getSteelPricePerKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSteelPricePerKg(double steelPricePerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoatingPricePerM2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoatingPricePerM2(double coatingPricePerM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFieldWeldCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFieldWeldCost(double fieldWeldCost) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getContingencyPercentage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setContingencyPercentage(double contingencyPercentage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // GETTERS - CALCULATED RESULTS (Read-Only)
    // ============================================================================
    public double getSteelWeightPerMeter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalDryWeightPerMeter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSubmergedWeightPerMeter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalPipelineWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalExternalSurfaceArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfJoints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfFieldWelds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSupportSpacing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfSupports() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCollapsePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFatigueLife() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalProjectCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalDirectCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalLaborManhours() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // JSON EXPORT
    // ============================================================================
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toCompactJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // DATABASE INTEGRATION (DEPRECATED - USE PipelineMechanicalDesign INSTEAD)
    // ============================================================================
    /**
     * Load material properties from database.
     *
     * <p>
     * This method queries the NeqSim process design database for material properties based on the specified material
     * grade. Supported tables: MaterialPipeProperties.
     * </p>
     *
     * @param grade API 5L material grade (e.g., "X52", "X65", "X70")
     * @deprecated Use {@link PipelineMechanicalDesign#loadMaterialFromDatabase(String)} instead. The
     * PipelineMechanicalDesign class provides centralized database access via PipelineMechanicalDesignDataSource,
     * following the same pattern as separators.
     */
    @Deprecated
    public void loadMaterialFromDatabase(String grade) {
        this.materialGrade = grade;
        try (neqsim.util.database.NeqSimProcessDesignDataBase database = new neqsim.util.database.NeqSimProcessDesignDataBase()) {
            String query = "SELECT * FROM MaterialPipeProperties WHERE grade='" + grade + "'";
            try (java.sql.ResultSet dataSet = database.getResultSet(query)) {
                if (dataSet.next()) {
                    String smysStr = dataSet.getString("minimumYeildStrength");
                    if (smysStr != null && !smysStr.trim().isEmpty()) {
                        // Convert from psi to MPa if needed (database may store in psi)
                        double smysValue = Double.parseDouble(smysStr);
                        // Assume database stores in psi, convert to MPa
                        this.smys = smysValue * 0.00689476;
                    }
                    // Try to get SMTS if available
                    try {
                        String smtsStr = dataSet.getString("minimumTensileStrength");
                        if (smtsStr != null && !smtsStr.trim().isEmpty()) {
                            this.smts = Double.parseDouble(smtsStr) * 0.00689476;
                        }
                    } catch (java.sql.SQLException e) {
                        // Column doesn't exist, use default calculation
                        this.smts = smys * 1.15;
                    }
                }
            }
        } catch (Exception e) {
            // Fall back to built-in API 5L data
            updateMaterialProperties();
        }
    }

    /**
     * Load design factors from database based on company identifier.
     *
     * <p>
     * This method queries the TechnicalRequirements_Process table for company-specific design factors.
     * </p>
     *
     * @param company company identifier (e.g., "Equinor", "Statoil")
     * @deprecated Use {@link PipelineMechanicalDesign#loadDesignFactorsFromDatabase()} instead. The
     * PipelineMechanicalDesign class provides centralized database access via PipelineMechanicalDesignDataSource,
     * following the same pattern as separators.
     */
    @Deprecated
    public void loadDesignFactorsFromDatabase(String company) {
        try (neqsim.util.database.NeqSimProcessDesignDataBase database = new neqsim.util.database.NeqSimProcessDesignDataBase()) {
            String query = "SELECT * FROM TechnicalRequirements_Process WHERE EQUIPMENTTYPE='Pipeline'" + " AND Company='" + company + "'";
            try (java.sql.ResultSet dataSet = database.getResultSet(query)) {
                while (dataSet.next()) {
                    String specName = dataSet.getString("SPECIFICATION");
                    String maxValue = dataSet.getString("MAXVALUE");
                    if (specName != null && maxValue != null) {
                        if ("designFactor".equalsIgnoreCase(specName)) {
                            this.designFactor = Double.parseDouble(maxValue);
                        } else if ("jointFactor".equalsIgnoreCase(specName)) {
                            this.jointFactor = Double.parseDouble(maxValue);
                        } else if ("corrosionAllowance".equalsIgnoreCase(specName)) {
                            // mm
                            this.corrosionAllowance = Double.parseDouble(maxValue) / 1000.0;
                            // to
                            // m
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Fall back to defaults, log warning
            org.apache.logging.log4j.LogManager.getLogger(PipeMechanicalDesignCalculator.class).warn("Could not load design factors from database for company: " + company, e);
        }
    }

    /**
     * Load all design data from database.
     *
     * <p>
     * This method loads both material properties and design factors from the database.
     * </p>
     *
     * @param materialGrade API 5L material grade
     * @param company company identifier
     * @deprecated Use {@link PipelineMechanicalDesign#loadFromDatabase()} instead. The PipelineMechanicalDesign class
     * provides centralized database access via PipelineMechanicalDesignDataSource, following the same pattern as
     * separators.
     */
    @Deprecated
    public void loadFromDatabase(String materialGrade, String company) {
        loadMaterialFromDatabase(materialGrade);
        loadDesignFactorsFromDatabase(company);
    }
}
