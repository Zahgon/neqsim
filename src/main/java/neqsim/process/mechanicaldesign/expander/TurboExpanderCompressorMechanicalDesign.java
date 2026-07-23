package neqsim.process.mechanicaldesign.expander;

import java.awt.BorderLayout;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.expander.TurboExpanderCompressor;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Mechanical design for a coupled turbo-expander-compressor unit per API 617.
 *
 * <p>
 * Unlike the standalone {@link ExpanderMechanicalDesign} or
 * {@link neqsim.process.mechanicaldesign.compressor.CompressorMechanicalDesign}, this class considers <em>both</em>
 * ends of the shared shaft simultaneously:
 * </p>
 * <ul>
 * <li>Expander wheel sizing (radial inflow, axial, mixed-flow selection)</li>
 * <li>Compressor impeller staging and sizing</li>
 * <li>Shared-shaft diameter from combined torque</li>
 * <li>Coupled rotor-dynamics (critical speeds across full bearing span)</li>
 * <li>Independent casing design for each end (different pressures)</li>
 * <li>Bearing system (journal and thrust) for combined radial and axial loads</li>
 * <li>Seal system (potentially different types at each end)</li>
 * <li>Module weight and footprint</li>
 * </ul>
 *
 * <p>
 * After {@link #calcDesign()} sizes the hardware at design-point conditions, call {@link #evaluateDesignAtConditions}
 * or {@link #evaluateDesignWithFluid} to check whether the <em>fixed</em> design can handle different operating points
 * (turndown, changed compositions, different pressures).
 * </p>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>API 617 - Axial and Centrifugal Compressors and Expander-compressors</li>
 * <li>API 612 - Steam Turbines</li>
 * <li>ASME Section VIII Division 1 - Pressure Vessels</li>
 * <li>ISO 10439 - Petroleum, petrochemical and natural gas industries - Centrifugal compressors</li>
 * </ul>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class TurboExpanderCompressorMechanicalDesign extends MechanicalDesign {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1002L;

    // ============================================================================
    // Design Constants (API 617 / ASME / Industry Practice)
    // ============================================================================
    /**
     * Maximum expander wheel tip speed [m/s] - titanium or high-alloy steel.
     */
    private static final double MAX_EXPANDER_TIP_SPEED = 450.0;

    /**
     * Maximum compressor impeller tip speed [m/s] - carbon steel.
     */
    private static final double MAX_COMPRESSOR_TIP_SPEED = 350.0;

    /**
     * Design pressure margin factor.
     */
    private static final double DESIGN_PRESSURE_MARGIN = 1.10;

    /**
     * Design temperature margin [deg C].
     */
    private static final double DESIGN_TEMPERATURE_MARGIN = 30.0;

    /**
     * Steel density [kg/m^3].
     */
    private static final double STEEL_DENSITY = 7850.0;

    /**
     * Typical radial-inflow turbine velocity ratio.
     */
    private static final double VELOCITY_RATIO = 0.7;

    /**
     * Maximum polytropic head per compressor stage [kJ/kg].
     */
    private static final double MAX_HEAD_PER_STAGE = 30.0;

    /**
     * Minimum API 617 critical speed separation margin [fraction].
     */
    private static final double MIN_CRITICAL_SPEED_SEPARATION = 0.15;

    /**
     * Allowable shear stress for forged alloy steel [Pa].
     */
    private static final double ALLOWABLE_SHEAR_STRESS = 50.0e6;

    /**
     * Maximum compressor discharge temperature [deg C].
     */
    private static final double MAX_DISCHARGE_TEMP_C = 150.0;

    /**
     * Default shear pin safety factor (operating torque should be below break / SF).
     */
    private static final double SHEAR_PIN_SAFETY_FACTOR = 1.5;

    /**
     * Minimum required seal gas differential pressure above process [bar].
     */
    private static final double MIN_SEAL_GAS_DP_BAR = 1.5;

    /**
     * Anti-surge control line margin above surge [fraction].
     */
    private static final double ANTI_SURGE_CONTROL_LINE_MARGIN = 0.10;

    // ============================================================================
    // Expander-side design results
    // ============================================================================
    /**
     * Expander wheel outer diameter [mm].
     */
    private double expanderWheelDiameter = 300.0;

    /**
     * Expander wheel tip speed [m/s].
     */
    private double expanderTipSpeed = 300.0;

    /**
     * Expander type (RADIAL_INFLOW, AXIAL, MIXED_FLOW).
     */
    private String expanderType = "RADIAL_INFLOW";

    /**
     * Number of expander stages.
     */
    private int expanderStages = 1;

    /**
     * Expander design inlet pressure [bara].
     */
    private double expanderDesignInletPressure = 0.0;

    /**
     * Expander design outlet pressure [bara].
     */
    private double expanderDesignOutletPressure = 0.0;

    /**
     * Expander design inlet temperature [deg C].
     */
    private double expanderDesignInletTemperature = 0.0;

    /**
     * Expander design outlet temperature [deg C].
     */
    private double expanderDesignOutletTemperature = 0.0;

    /**
     * Expander casing design pressure [bara].
     */
    private double expanderCasingDesignPressure = 0.0;

    /**
     * Expander casing design temperature [deg C].
     */
    private double expanderCasingDesignTemperature = 0.0;

    /**
     * Expander casing wall thickness [mm].
     */
    private double expanderCasingWallThickness = 20.0;

    /**
     * Expander recovered power [kW].
     */
    private double expanderPowerKW = 0.0;

    /**
     * Expander isentropic enthalpy drop [kJ/kg].
     */
    private double expanderEnthalpyDropKJkg = 0.0;

    /**
     * Expander wheel weight [kg].
     */
    private double expanderWheelWeight = 0.0;

    /**
     * Expander casing weight [kg].
     */
    private double expanderCasingWeight = 0.0;

    // ============================================================================
    // Compressor-side design results
    // ============================================================================
    /**
     * Compressor impeller diameter [mm].
     */
    private double compressorImpellerDiameter = 300.0;

    /**
     * Compressor tip speed [m/s].
     */
    private double compressorTipSpeed = 250.0;

    /**
     * Number of compressor stages.
     */
    private int compressorStages = 1;

    /**
     * Compressor polytropic head [kJ/kg].
     */
    private double compressorPolytropicHead = 0.0;

    /**
     * Head per compressor stage [kJ/kg].
     */
    private double compressorHeadPerStage = 0.0;

    /**
     * Compressor design suction pressure [bara].
     */
    private double compressorDesignSuctionPressure = 0.0;

    /**
     * Compressor design discharge pressure [bara].
     */
    private double compressorDesignDischargePressure = 0.0;

    /**
     * Compressor design suction temperature [deg C].
     */
    private double compressorDesignSuctionTemperature = 0.0;

    /**
     * Compressor design discharge temperature [deg C].
     */
    private double compressorDesignDischargeTemperature = 0.0;

    /**
     * Compressor casing design pressure [bara].
     */
    private double compressorCasingDesignPressure = 0.0;

    /**
     * Compressor casing design temperature [deg C].
     */
    private double compressorCasingDesignTemperature = 0.0;

    /**
     * Compressor casing wall thickness [mm].
     */
    private double compressorCasingWallThickness = 20.0;

    /**
     * Compressor power absorbed [kW].
     */
    private double compressorPowerKW = 0.0;

    /**
     * Compressor impeller weight [kg].
     */
    private double compressorImpellerWeight = 0.0;

    /**
     * Compressor casing weight [kg].
     */
    private double compressorCasingWeight = 0.0;

    /**
     * Compressor casing type description.
     */
    private String compressorCasingType = "VERTICALLY_SPLIT";

    /**
     * Design surge flow [m3/hr].
     */
    private double designSurgeFlowM3hr = 0.0;

    /**
     * Design stonewall flow [m3/hr].
     */
    private double designStonewallFlowM3hr = 0.0;

    /**
     * Design actual volume flow through compressor [m3/hr].
     */
    private double designCompressorVolumeFlowM3hr = 0.0;

    // ============================================================================
    // Shared-shaft design results
    // ============================================================================
    /**
     * Shaft diameter [mm] (sized for combined torque).
     */
    private double shaftDiameter = 60.0;

    /**
     * Shaft weight [kg].
     */
    private double shaftWeight = 0.0;

    /**
     * Matched operating speed [rpm].
     */
    private double operatingSpeed = 0.0;

    /**
     * Maximum continuous speed [rpm].
     */
    private double maxContinuousSpeed = 0.0;

    /**
     * Trip speed [rpm].
     */
    private double tripSpeed = 0.0;

    /**
     * First lateral critical speed [rpm].
     */
    private double firstCriticalSpeed = 0.0;

    /**
     * Second lateral critical speed [rpm].
     */
    private double secondCriticalSpeed = 0.0;

    /**
     * Bearing span [mm].
     */
    private double bearingSpan = 0.0;

    /**
     * Bearing type.
     */
    private String bearingType = "Tilting Pad";

    /**
     * Expander-end seal type.
     */
    private String expanderSealType = "Labyrinth";

    /**
     * Compressor-end seal type.
     */
    private String compressorSealType = "Dry Gas";

    /**
     * Gear ratio (1.0 for direct-coupled).
     */
    private double gearRatio = 1.0;

    /**
     * Combined shaft torque at design [Nm].
     */
    private double designTorqueNm = 0.0;

    /**
     * Shaft torsional stress at design [MPa].
     */
    private double designShaftStressMPa = 0.0;

    /**
     * Maximum expander nozzle throat area for choke estimation [m2].
     */
    private double expanderNozzleThroatArea = 0.0;

    // ============================================================================
    // Shear pin (brytepinner) design parameters
    // ============================================================================
    /**
     * Shear pin breaking torque [Nm].
     */
    private double shearPinBreakingTorqueNm = 0.0;

    /**
     * Number of shear pins.
     */
    private int numberOfShearPins = 2;

    /**
     * Shear pin diameter [mm].
     */
    private double shearPinDiameterMm = 10.0;

    /**
     * Shear pin material (e.g. AISI 316, Inconel 718).
     */
    private String shearPinMaterial = "AISI 316";

    /**
     * Shear pin material ultimate shear strength [MPa].
     */
    private double shearPinShearStrengthMPa = 310.0;

    /**
     * Shear pin radial position from shaft centre [mm].
     */
    private double shearPinRadialPositionMm = 0.0;

    // ============================================================================
    // Thrust balance design parameters
    // ============================================================================
    /**
     * Balance piston (balance drum) diameter [mm].
     */
    private double balancePistonDiameterMm = 0.0;

    /**
     * Thrust bearing rated capacity [N].
     */
    private double thrustBearingCapacityN = 0.0;

    /**
     * Design-point net axial thrust [N] (positive towards compressor).
     */
    private double designNetThrustN = 0.0;

    /**
     * Design thrust direction sign (+1 or -1).
     */
    private double designThrustDirectionSign = 0.0;

    // ============================================================================
    // Seal gas system parameters (tetningsgass for dry gas seals)
    // ============================================================================
    /**
     * Seal gas supply pressure [bara].
     */
    private double sealGasSupplyPressureBara = 0.0;

    /**
     * Required seal gas differential pressure above process [bar].
     */
    private double sealGasRequiredDpBar = MIN_SEAL_GAS_DP_BAR;

    /**
     * Seal gas consumption per seal [Nm3/hr].
     */
    private double sealGasFlowRateNm3hr = 0.0;

    /**
     * Seal gas type (e.g. "Treated process gas", "N2", "Instrument air").
     */
    private String sealGasType = "Treated process gas";

    /**
     * Primary seal arrangement (TANDEM, DOUBLE, SINGLE).
     */
    private String sealArrangement = "TANDEM";

    /**
     * Seal gas filter differential pressure alarm [bar].
     */
    private double sealGasFilterDpAlarmBar = 0.5;

    // ============================================================================
    // Oil seal system parameters (oljetetning for bearing and buffer oil)
    // ============================================================================
    /**
     * Seal oil supply pressure [bara].
     */
    private double sealOilSupplyPressureBara = 0.0;

    /**
     * Seal oil differential pressure above process gas [bar].
     */
    private double sealOilDpAboveProcessBar = 0.0;

    /**
     * Seal oil flow rate [litres/min].
     */
    private double sealOilFlowRateLpm = 0.0;

    /**
     * Seal oil ISO viscosity grade (e.g. ISO VG 32, 46, 68).
     */
    private String sealOilGrade = "ISO VG 32";

    /**
     * Seal oil supply temperature [deg C].
     */
    private double sealOilTemperatureC = 40.0;

    /**
     * Seal oil tank capacity [litres].
     */
    private double sealOilTankCapacityL = 0.0;

    // ============================================================================
    // Anti-surge system parameters
    // ============================================================================
    /**
     * Anti-surge valve Cv.
     */
    private double antiSurgeValveCv = 0.0;

    /**
     * Anti-surge valve full stroke time [seconds].
     */
    private double antiSurgeValveStrokeTimeS = 2.0;

    /**
     * Surge control line margin above surge [fraction, 0.10 = 10 %].
     */
    private double surgeControlLineMarginFrac = ANTI_SURGE_CONTROL_LINE_MARGIN;

    /**
     * Anti-surge controller type (e.g. "PID", "CCC", "Triconex").
     */
    private String antiSurgeControllerType = "PID";

    /**
     * Minimum recycle flow at full anti-surge [m3/hr actual].
     */
    private double minimumRecycleFlowM3hr = 0.0;

    /**
     * Hot gas recycle (true) or cold recycle with aftercooler (false).
     */
    private boolean hotGasRecycle = true;

    // ============================================================================
    // Constructor
    // ============================================================================
    /**
     * Construct a mechanical design for a TurboExpanderCompressor.
     *
     * @param equipment the {@link TurboExpanderCompressor} process equipment
     */
    public TurboExpanderCompressorMechanicalDesign(ProcessEquipmentInterface equipment) {
        super(equipment);
    }

    // ============================================================================
    // Main design calculation
    // ============================================================================
    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Sizing sub-methods
    // ============================================================================
    /**
     * Size the expander wheel per API 617 radial-inflow turbine practice.
     *
     * @param volFlowM3hr inlet volume flow [m3/hr]
     * @param enthalpyDropKJkg isentropic enthalpy drop [kJ/kg]
     */
    private void sizeExpanderWheel(double volFlowM3hr, double enthalpyDropKJkg) {
        if (enthalpyDropKJkg <= 0 || volFlowM3hr <= 0) {
            expanderWheelDiameter = 300.0;
            expanderTipSpeed = 300.0;
            return;
        }
        // Type selection
        if (volFlowM3hr > 100000) {
            expanderType = "AXIAL";
            expanderStages = (int) Math.ceil(enthalpyDropKJkg / 50.0);
        } else {
            expanderType = "RADIAL_INFLOW";
            expanderStages = 1;
        }
        // Spouting velocity: C0 = sqrt(2 * dh_is)
        double enthalpyDropJkg = enthalpyDropKJkg * 1000.0;
        double spoutingVelocity = Math.sqrt(2.0 * enthalpyDropJkg);
        // Optimal tip speed
        expanderTipSpeed = VELOCITY_RATIO * spoutingVelocity;
        expanderTipSpeed = Math.min(expanderTipSpeed, MAX_EXPANDER_TIP_SPEED);
        // Specific speed approach: target Ns ~ 70 for radial inflow
        double volFlowM3s = volFlowM3hr / 3600.0;
        double targetNs = 70.0;
        double enthalpyPerStage = enthalpyDropKJkg / expanderStages;
        double calcSpeed = targetNs * Math.pow(enthalpyPerStage, 0.75) / Math.sqrt(volFlowM3s * 60.0);
        calcSpeed = Math.max(3000, Math.min(100000, calcSpeed));
        // Use matched operating speed if available, otherwise use calculated
        double speedForSizing = operatingSpeed > 0 ? operatingSpeed : calcSpeed;
        // Wheel diameter from tip speed: D = U * 60 / (pi * N) [mm]
        expanderWheelDiameter = (expanderTipSpeed * 60.0) / (Math.PI * speedForSizing) * 1000.0;
        expanderWheelDiameter = Math.max(100.0, Math.min(1500.0, expanderWheelDiameter));
        // Recalculate actual tip speed for the chosen diameter and speed
        expanderTipSpeed = Math.PI * (expanderWheelDiameter / 1000.0) * speedForSizing / 60.0;
    }

    /**
     * Size the compressor impeller per API 617 centrifugal compressor practice.
     *
     * @param volFlowM3hr suction volume flow [m3/hr]
     * @param polytropicHead total polytropic head [kJ/kg]
     */
    private void sizeCompressorImpeller(double volFlowM3hr, double polytropicHead) {
        if (polytropicHead <= 0 || volFlowM3hr <= 0) {
            compressorImpellerDiameter = 300.0;
            compressorStages = 1;
            compressorHeadPerStage = 0.0;
            return;
        }
        // Number of stages
        compressorStages = (int) Math.ceil(polytropicHead / MAX_HEAD_PER_STAGE);
        compressorStages = Math.max(1, compressorStages);
        compressorHeadPerStage = polytropicHead / compressorStages;
        // Work coefficient: U^2 = H / psi
        double workCoefficient = 0.50;
        double headPerStageJkg = compressorHeadPerStage * 1000.0;
        compressorTipSpeed = Math.sqrt(headPerStageJkg / workCoefficient);
        compressorTipSpeed = Math.min(compressorTipSpeed, MAX_COMPRESSOR_TIP_SPEED);
        // Impeller diameter from tip speed and operating speed
        double speedForSizing = operatingSpeed > 0 ? operatingSpeed : 10000.0;
        compressorImpellerDiameter = (compressorTipSpeed * 60.0) / (Math.PI * speedForSizing) * 1000.0;
        compressorImpellerDiameter = Math.max(100.0, Math.min(1500.0, compressorImpellerDiameter));
        // Recalculate actual tip speed
        compressorTipSpeed = Math.PI * (compressorImpellerDiameter / 1000.0) * speedForSizing / 60.0;
        // Casing type
        if (compressorCasingDesignPressure > 100.0) {
            compressorCasingType = "BARREL";
        } else if (compressorCasingDesignPressure > 40.0) {
            compressorCasingType = "HORIZONTALLY_SPLIT";
        } else {
            compressorCasingType = "VERTICALLY_SPLIT";
        }
    }

    /**
     * Size the shared shaft for the combined torque from both ends.
     *
     * @param totalPowerKW total power transmitted through shaft [kW]
     * @param speedRPM shaft speed [rpm]
     */
    private void sizeShaft(double totalPowerKW, double speedRPM) {
        if (speedRPM <= 0 || totalPowerKW <= 0) {
            shaftDiameter = 50.0;
            return;
        }
        // Torque: T [Nm] = P [W] / omega [rad/s]
        designTorqueNm = (totalPowerKW * 1000.0 * 60.0) / (2.0 * Math.PI * speedRPM);
        // Shaft diameter: d = (16T / (pi * tau))^(1/3)
        double d = Math.pow((16.0 * designTorqueNm) / (Math.PI * ALLOWABLE_SHEAR_STRESS), 1.0 / 3.0);
        // m to mm
        shaftDiameter = d * 1000.0;
        // Safety factor for fatigue and dynamic loads
        shaftDiameter *= 1.5;
        // Round up to nearest 5 mm
        shaftDiameter = Math.max(30.0, Math.ceil(shaftDiameter / 5.0) * 5.0);
        // Actual stress at design
        double dMeters = shaftDiameter / 1000.0;
        double polarMoment = Math.PI * Math.pow(dMeters, 4) / 32.0;
        designShaftStressMPa = (designTorqueNm * dMeters / 2.0) / polarMoment / 1.0e6;
    }

    /**
     * Calculate coupled rotor dynamics across the full bearing span.
     */
    private void calculateRotorDynamics() {
        // Bearing span: expander wheel + gap + compressor impellers
        // mm
        double expanderEnd = expanderWheelDiameter * 1.3;
        // mm
        double compressorEnd = compressorStages * compressorImpellerDiameter * 0.8 + compressorImpellerDiameter;
        // 200 mm coupling/gap region
        bearingSpan = expanderEnd + compressorEnd + 200.0;
        // Maximum continuous speed
        maxContinuousSpeed = operatingSpeed * 1.05;
        tripSpeed = maxContinuousSpeed * 1.05;
        // First critical speed (Rayleigh-Ritz simplified)
        double dSh = shaftDiameter / 1000.0;
        double lSpan = bearingSpan / 1000.0;
        double massPerLength = STEEL_DENSITY * Math.PI * dSh * dSh / 4.0;
        if (lSpan > 0 && massPerLength > 0) {
            double stiffness = 48.0 * 2.1e11 * Math.PI * Math.pow(dSh, 4) / 64.0;
            firstCriticalSpeed = (946.0 / (2.0 * Math.PI)) * Math.sqrt(stiffness / (massPerLength * Math.pow(lSpan, 3))) * 60.0;
        }
        // Second critical: roughly 4x first for uniform shaft
        secondCriticalSpeed = firstCriticalSpeed * 4.0;
    }

    /**
     * Select bearing and seal types based on speed and pressure.
     */
    private void selectBearingsAndSeals() {
        // Bearing type based on speed
        if (operatingSpeed > 50000) {
            bearingType = "Active Magnetic";
        } else if (operatingSpeed > 20000) {
            bearingType = "Tilting Pad";
        } else {
            bearingType = "Sleeve";
        }
        // Expander seal: labyrinth for low pressure, dry gas for high
        expanderSealType = expanderCasingDesignPressure > 50.0 ? "Dry Gas" : "Labyrinth";
        // Compressor seal: almost always dry gas
        compressorSealType = compressorCasingDesignPressure > 20.0 ? "Dry Gas" : "Labyrinth";
    }

    /**
     * Calculate expander casing wall thickness per ASME VIII Div.1.
     */
    private void calculateExpanderCasing() {
        // mm
        double casingID = expanderWheelDiameter * 1.3;
        double pressureMPa = expanderCasingDesignPressure * 0.1;
        double allowableStress = getTemperatureDeratedStress(expanderCasingDesignTemperature);
        double jointEfficiency = 0.85;
        expanderCasingWallThickness = (pressureMPa * casingID) / (2.0 * allowableStress * jointEfficiency - 0.6 * pressureMPa);
        // corrosion allowance
        expanderCasingWallThickness += 3.0;
        expanderCasingWallThickness = Math.max(10.0, expanderCasingWallThickness);
    }

    /**
     * Calculate compressor casing wall thickness per ASME VIII Div.1.
     */
    private void calculateCompressorCasing() {
        // mm
        double casingID = compressorImpellerDiameter * 1.3;
        double pressureMPa = compressorCasingDesignPressure * 0.1;
        double allowableStress = getTemperatureDeratedStress(compressorCasingDesignTemperature);
        double jointEfficiency = 0.85;
        compressorCasingWallThickness = (pressureMPa * casingID) / (2.0 * allowableStress * jointEfficiency - 0.6 * pressureMPa);
        // corrosion allowance
        compressorCasingWallThickness += 3.0;
        compressorCasingWallThickness = Math.max(10.0, compressorCasingWallThickness);
    }

    /**
     * Estimate the expander nozzle throat area for choke calculations.
     *
     * @param volFlowM3hr inlet volume flow [m3/hr]
     * @param enthalpyDropKJkg isentropic enthalpy drop [kJ/kg]
     */
    private void estimateExpanderNozzleThroatArea(double volFlowM3hr, double enthalpyDropKJkg) {
        if (volFlowM3hr <= 0 || enthalpyDropKJkg <= 0) {
            // default 100 cm2
            expanderNozzleThroatArea = 0.01;
            return;
        }
        // Nozzle velocity ~ fraction of spouting velocity
        double nozzleVelocity = 0.95 * Math.sqrt(2.0 * enthalpyDropKJkg * 1000.0);
        double volFlowM3s = volFlowM3hr / 3600.0;
        expanderNozzleThroatArea = volFlowM3s / Math.max(nozzleVelocity, 1.0);
        // Add 20% margin for design
        expanderNozzleThroatArea *= 1.2;
    }

    /**
     * Estimate compressor surge and stonewall flows.
     *
     * @param designVolFlowM3hr design actual volume flow [m3/hr]
     */
    private void estimateSurgeStonewall(double designVolFlowM3hr) {
        // Typical surge at 60-70% of design flow for centrifugal
        designSurgeFlowM3hr = designVolFlowM3hr * 0.65;
        // Stonewall at 120-130% of design flow
        designStonewallFlowM3hr = designVolFlowM3hr * 1.25;
    }

    /**
     * Calculate component and total weights.
     */
    private void calculateWeights() {
        // Expander wheel
        double wheelVol = Math.PI * Math.pow(expanderWheelDiameter / 2000.0, 2) * (expanderWheelDiameter / 3000.0);
        expanderWheelWeight = wheelVol * STEEL_DENSITY * 0.7;
        // Compressor impellers (all stages)
        double impVol = compressorStages * Math.PI * Math.pow(compressorImpellerDiameter / 2000.0, 2) * (compressorImpellerDiameter / 3000.0);
        compressorImpellerWeight = impVol * STEEL_DENSITY * 0.7;
        // Shaft
        double shaftLength = bearingSpan * 1.5;
        double shaftVol = Math.PI * Math.pow(shaftDiameter / 2000.0, 2) * (shaftLength / 1000.0);
        shaftWeight = shaftVol * STEEL_DENSITY;
        // Expander casing
        double expCasingOD = expanderWheelDiameter * 1.3 + 2.0 * expanderCasingWallThickness;
        double expCasingID = expanderWheelDiameter * 1.3;
        double expCasingLength = expanderWheelDiameter * 2.0;
        double expCasingVol = Math.PI / 4.0 * (Math.pow(expCasingOD / 1000.0, 2) - Math.pow(expCasingID / 1000.0, 2)) * (expCasingLength / 1000.0);
        expanderCasingWeight = expCasingVol * STEEL_DENSITY * 1.5;
        // Compressor casing
        double compCasingOD = compressorImpellerDiameter * 1.3 + 2.0 * compressorCasingWallThickness;
        double compCasingID = compressorImpellerDiameter * 1.3;
        double compCasingLength = compressorStages * compressorImpellerDiameter * 1.2;
        double compCasingVol = Math.PI / 4.0 * (Math.pow(compCasingOD / 1000.0, 2) - Math.pow(compCasingID / 1000.0, 2)) * (compCasingLength / 1000.0);
        compressorCasingWeight = compCasingVol * STEEL_DENSITY * 1.5;
        // Bundle weight
        double bundleWeight = expanderWheelWeight + compressorImpellerWeight + shaftWeight;
        // add seals, bearings, balance piston
        bundleWeight *= 1.3;
        // Auxiliary systems
        double lubeSystemWeight = 200.0 + (expanderPowerKW + compressorPowerKW) * 0.15;
        double sealSystemWeight = compressorSealType.equals("Dry Gas") ? 500.0 : 100.0;
        double baseplateWeight = (expanderCasingWeight + compressorCasingWeight + bundleWeight) * 0.2;
        double pipingWeight = (expanderCasingWeight + compressorCasingWeight) * 0.15;
        double electricalWeight = 50.0;
        double structuralWeight = (expanderCasingWeight + compressorCasingWeight + bundleWeight) * 0.1;
        // Set base-class weights
        weightVessel = expanderCasingWeight + compressorCasingWeight;
        weigthInternals = bundleWeight;
        weightPiping = pipingWeight + lubeSystemWeight + sealSystemWeight;
        weightElectroInstrument = electricalWeight;
        weightStructualSteel = structuralWeight + baseplateWeight;
        double totalWeight = weightVessel + weigthInternals + weightPiping + weightElectroInstrument + weightStructualSteel;
        setWeightTotal(totalWeight);
    }

    /**
     * Calculate module footprint and height.
     */
    private void calculateModuleDimensions() {
        double expanderLen = expanderWheelDiameter / 1000.0 * 2.5;
        double compressorLen = compressorStages * compressorImpellerDiameter / 1000.0 * 1.2 + 1.0;
        // access space
        moduleLength = expanderLen + compressorLen + 3.0;
        double maxCasingOD = Math.max(expanderWheelDiameter * 1.3 + 2.0 * expanderCasingWallThickness, compressorImpellerDiameter * 1.3 + 2.0 * compressorCasingWallThickness);
        moduleWidth = Math.max(2.5, maxCasingOD / 1000.0 * 2.0 + 1.5);
        moduleHeight = Math.max(2.0, maxCasingOD / 1000.0 + 1.5);
    }

    // ============================================================================
    // Off-design evaluation
    // ============================================================================
    public DesignEvaluationResult evaluateDesignAtConditions(double expInletP, double expOutletP, double expInletT, double compInletP, double compDischargeP, double compInletT, double expMassFlow, double compMassFlow, double expMolarMass, double compMolarMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignEvaluationResult evaluateDesignWithFluid(SystemInterface expanderFluid, double expOutletP, SystemInterface compressorFluid, double compDischargeP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Utility methods
    // ============================================================================
    /**
     * Get allowable stress with temperature derating.
     *
     * @param temperatureC design temperature [deg C]
     * @return allowable stress [MPa]
     */
    private double getTemperatureDeratedStress(double temperatureC) {
        // MPa, SA-516-70
        double baseStress = 137.9;
        if (temperatureC > 200) {
            return baseStress * 0.85;
        } else if (temperatureC < -50) {
            return baseStress * 0.90;
        }
        return baseStress;
    }

    // ============================================================================
    // JSON reporting
    // ============================================================================
    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Display
    // ============================================================================
    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Getters
    // ============================================================================
    public double getExpanderWheelDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderTipSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getExpanderType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getExpanderStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderDesignInletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderDesignOutletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderCasingDesignPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderCasingDesignTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderEnthalpyDropKJkg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorImpellerDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorTipSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getCompressorStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorPolytropicHead() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorHeadPerStage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCompressorCasingType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorDesignSuctionPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorDesignDischargePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorCasingDesignPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorCasingDesignTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShaftDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShaftWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOperatingSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxContinuousSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTripSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFirstCriticalSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSecondCriticalSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBearingSpan() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getBearingType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getExpanderSealType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCompressorSealType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGearRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignTorqueNm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignShaftStressMPa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignSurgeFlowM3hr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignStonewallFlowM3hr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderNozzleThroatArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderWheelWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderCasingWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorImpellerWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorCasingWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Setters — for loading vendor datasheet values
    // ============================================================================
    public void setExpanderWheelDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorImpellerDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorStages(int stages) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderStages(int stages) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOperatingSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxContinuousSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTripSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFirstCriticalSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSecondCriticalSpeed(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShaftDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBearingSpan(double span) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBearingType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderSealType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorSealType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGearRatio(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderCasingDesignPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderCasingDesignTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorCasingDesignPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorCasingDesignTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorCasingType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderDesignInletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderDesignOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderDesignInletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderDesignOutletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorDesignSuctionPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorDesignDischargePressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorDesignSuctionTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorDesignDischargeTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignSurgeFlowM3hr(double flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignStonewallFlowM3hr(double flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignCompressorVolumeFlowM3hr(double flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderNozzleThroatArea(double area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderPowerKW(double power) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorPowerKW(double power) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderEnthalpyDropKJkg(double drop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorPolytropicHead(double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorHeadPerStage(double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Shear pin setters
    // ============================================================================
    public void setShearPinBreakingTorqueNm(double torqueNm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfShearPins(int count) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShearPinDiameterMm(double diameterMm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShearPinMaterial(String material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShearPinShearStrengthMPa(double strengthMPa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShearPinRadialPositionMm(double radiusMm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfShearPins() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShearPinDiameterMm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShearPinShearStrengthMPa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShearPinRadialPositionMm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Thrust balance setters
    // ============================================================================
    public void setBalancePistonDiameterMm(double diameterMm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThrustBearingCapacityN(double capacityN) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignNetThrustN(double netThrustN) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Seal gas system setters (tetningsgass)
    // ============================================================================
    public void setSealGasSupplyPressureBara(double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealGasRequiredDpBar(double dpBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSealGasSupplyPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSealGasRequiredDpBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealGasFlowRateNm3hr(double flowNm3hr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealGasType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealArrangement(String arrangement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealGasFilterDpAlarmBar(double dpBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Oil seal system setters (oljetetning)
    // ============================================================================
    public void setSealOilSupplyPressureBara(double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealOilDpAboveProcessBar(double dpBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealOilFlowRateLpm(double flowLpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealOilGrade(String grade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealOilTemperatureC(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealOilTankCapacityL(double capacityL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Anti-surge system setters
    // ============================================================================
    public void setAntiSurgeValveCv(double cv) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAntiSurgeValveStrokeTimeS(double strokeTimeS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurgeControlLineMarginFrac(double marginFrac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAntiSurgeControllerType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinimumRecycleFlowM3hr(double flowM3hr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHotGasRecycle(boolean hotRecycle) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Datasheet loading — bulk setter for vendor/nameplate data
    // ============================================================================
    public void setFromDatasheet(double expanderWheelDiameterMm, double compressorImpellerDiameterMm, double ratedSpeedRpm, double maxContSpeedRpm, double tripSpeedRpm, double firstCritRpm, double secondCritRpm, double shaftDiameterMm, double bearingSpanMm, double expCasingDesignP, double expCasingDesignT, double compCasingDesignP, double compCasingDesignT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedConditions(double expInletP, double expOutletP, double expInletT, double expOutletT, double compSuctionP, double compDischargeP, double compSuctionT, double compDischargeT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedPerformance(double expanderPower, double compressorPower, double expanderEnthalpyDrop, double compPolytropicHead, double surgeFlow, double stonewallFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Multi-scenario evaluation
    // ============================================================================
    public List<DesignEvaluationResult> evaluateMultipleScenarios(List<String> scenarioNames, List<Map<String, Double>> scenarios) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get a value from a scenario map with a default of 0.0.
     *
     * @param scenario the scenario parameter map
     * @param key the parameter key
     * @return the value, or 0.0 if not present
     */
    private double getScenarioValue(Map<String, Double> scenario, String key) {
        Double val = scenario.get(key);
        return val != null ? val.doubleValue() : 0.0;
    }

    public String evaluationReportToJson(List<String> scenarioNames, List<Map<String, Double>> scenarios) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
