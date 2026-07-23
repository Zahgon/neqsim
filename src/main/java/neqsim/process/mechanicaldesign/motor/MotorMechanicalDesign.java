package neqsim.process.mechanicaldesign.motor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.GsonBuilder;
import neqsim.process.electricaldesign.ElectricalDesign;
import neqsim.process.electricaldesign.components.ElectricalMotor;

/**
 * Mechanical design of electric motors per IEC 60034, IEEE 841, and NORSOK E-001.
 *
 * <p>
 * Covers the physical/mechanical aspects of electric motor design:
 * </p>
 * <ul>
 * <li>Foundation loads (static + dynamic) per IEC 60034-14</li>
 * <li>Cooling system classification per IEC 60034-6 (IC codes)</li>
 * <li>Bearing selection and L10 life per ISO 281</li>
 * <li>Vibration limits per ISO 10816-3 / IEC 60034-14</li>
 * <li>Noise limits per IEC 60034-9 and NORSOK S-002</li>
 * <li>Enclosure and IP protection per IEC 60034-5</li>
 * <li>Environmental derating per IEC 60034-1 (altitude, temperature)</li>
 * <li>Motor weight and dimensional estimation</li>
 * </ul>
 *
 * <p>
 * This class is designed to work alongside the {@link ElectricalDesign} which handles the electrical sizing (power,
 * voltage, current, efficiency class). Together they provide a complete motor specification.
 * </p>
 *
 * <p>
 * <strong>Standards Reference</strong>
 * </p>
 * <table>
 * <caption>Applicable standards for motor mechanical design</caption>
 * <tr>
 * <th>Standard</th>
 * <th>Scope</th>
 * </tr>
 * <tr>
 * <td>IEC 60034-1</td>
 * <td>Rating and performance</td>
 * </tr>
 * <tr>
 * <td>IEC 60034-5</td>
 * <td>Degrees of protection (IP code)</td>
 * </tr>
 * <tr>
 * <td>IEC 60034-6</td>
 * <td>Methods of cooling (IC code)</td>
 * </tr>
 * <tr>
 * <td>IEC 60034-9</td>
 * <td>Noise limits</td>
 * </tr>
 * <tr>
 * <td>IEC 60034-14</td>
 * <td>Mechanical vibration</td>
 * </tr>
 * <tr>
 * <td>IEC 60034-30-1</td>
 * <td>Efficiency classes (IE1-IE4)</td>
 * </tr>
 * <tr>
 * <td>IEEE 841</td>
 * <td>Petroleum/chemical industry motors</td>
 * </tr>
 * <tr>
 * <td>ISO 10816-3</td>
 * <td>Vibration evaluation (industrial machines)</td>
 * </tr>
 * <tr>
 * <td>ISO 281</td>
 * <td>Rolling bearing life calculation</td>
 * </tr>
 * <tr>
 * <td>NORSOK E-001</td>
 * <td>Electrical systems</td>
 * </tr>
 * <tr>
 * <td>NORSOK S-002</td>
 * <td>Working environment (noise limits)</td>
 * </tr>
 * </table>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class MotorMechanicalDesign implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    // ============================================================================
    // IEC 60034-9 Sound Power Level Limits (dB(A)) for TEFC, 4-pole at 50 Hz
    // ============================================================================
    /**
     * Sound power limits for small motors in dB(A).
     */
    private static final double[][] NOISE_LIMITS_4P_50HZ = { // {maxPowerKW, soundPowerLevelDbA}
    { 1.1, 73 }, { 2.2, 78 }, { 5.5, 83 }, { 11, 87 }, { 22, 90 }, { 37, 93 }, { 55, 95 }, { 90, 97 }, { 132, 99 }, { 200, 101 }, { 315, 103 }, { 500, 105 }, { 1000, 108 }, { 5000, 113 }, { 10000, 116 } };

    // ============================================================================
    // ISO 10816-3 Vibration Severity Zones
    // ============================================================================
    /**
     * Zone A/B boundary for Group 2 (15-300 kW) in mm/s RMS.
     */
    private static final double VIB_GROUP2_ZONE_AB = 2.3;

    /**
     * Zone B/C boundary for Group 2 in mm/s RMS.
     */
    private static final double VIB_GROUP2_ZONE_BC = 4.5;

    /**
     * Zone C/D boundary for Group 2 in mm/s RMS.
     */
    private static final double VIB_GROUP2_ZONE_CD = 7.1;

    /**
     * Zone A/B boundary for Group 1 (above 300 kW) in mm/s RMS.
     */
    private static final double VIB_GROUP1_ZONE_AB = 3.5;

    /**
     * Zone B/C boundary for Group 1 in mm/s RMS.
     */
    private static final double VIB_GROUP1_ZONE_BC = 7.1;

    /**
     * Zone C/D boundary for Group 1 in mm/s RMS.
     */
    private static final double VIB_GROUP1_ZONE_CD = 11.0;

    // ============================================================================
    // Design Input
    // ============================================================================
    /**
     * Shaft power required from the driven equipment in kW.
     */
    private double shaftPowerKW = 0.0;

    /**
     * Rated speed in RPM.
     */
    private double ratedSpeedRPM = 1475.0;

    /**
     * Number of poles (2, 4, 6, 8).
     */
    private int poles = 4;

    /**
     * Supply frequency in Hz.
     */
    private double frequencyHz = 50.0;

    /**
     * Ambient temperature in Celsius.
     */
    private double ambientTemperatureC = 40.0;

    /**
     * Installation altitude in meters above sea level.
     */
    private double altitudeM = 0.0;

    /**
     * Whether the motor has a VFD.
     */
    private boolean hasVFD = false;

    /**
     * Motor standard: "IEC" or "NEMA".
     */
    private String motorStandard = "IEC";

    /**
     * Hazardous area zone (-1 = non-hazardous, 0, 1, 2).
     */
    private int hazardousZone = -1;

    /**
     * Gas group for Ex classification (IIA, IIB, IIC).
     */
    private String gasGroup = "IIA";

    // ============================================================================
    // Design Outputs — Foundation
    // ============================================================================
    /**
     * Motor weight in kg.
     */
    private double motorWeightKg = 0.0;

    /**
     * Static foundation load in kN.
     */
    private double staticFoundationLoadKN = 0.0;

    /**
     * Dynamic foundation load in kN (due to unbalance).
     */
    private double dynamicFoundationLoadKN = 0.0;

    /**
     * Total foundation load in kN (static + dynamic).
     */
    private double totalFoundationLoadKN = 0.0;

    /**
     * Minimum foundation weight ratio (concrete/motor per IEEE 841).
     */
    private double foundationWeightRatio = 3.0;

    /**
     * Required foundation mass in kg.
     */
    private double requiredFoundationMassKg = 0.0;

    /**
     * Foundation type recommendation.
     */
    private String foundationType = "";

    // ============================================================================
    // Design Outputs — Vibration
    // ============================================================================
    /**
     * Vibration grade per IEC 60034-14 (A or B).
     */
    private String vibrationGrade = "A";

    /**
     * Maximum vibration velocity in mm/s RMS at bearing housing.
     */
    private double maxVibrationMmS = 0.0;

    /**
     * Vibration zone per ISO 10816-3 (A, B, C, or D).
     */
    private String vibrationZone = "";

    // ============================================================================
    // Design Outputs — Cooling
    // ============================================================================
    /**
     * IC code per IEC 60034-6.
     */
    private String coolingCode = "IC411";

    /**
     * Cooling method description.
     */
    private String coolingDescription = "";

    /**
     * Heat dissipation in kW.
     */
    private double heatDissipationKW = 0.0;

    /**
     * Cooling air flow required in m3/s (for fan-cooled).
     */
    private double coolingAirFlowM3s = 0.0;

    // ============================================================================
    // Design Outputs — Bearings
    // ============================================================================
    /**
     * Bearing type.
     */
    private String bearingType = "deep groove ball";

    /**
     * Drive-end bearing designation.
     */
    private String deBearingDesignation = "";

    /**
     * Non-drive-end bearing designation.
     */
    private String ndeBearingDesignation = "";

    /**
     * Calculated L10 bearing life in hours.
     */
    private double bearingL10LifeHours = 0.0;

    /**
     * Minimum L10 bearing life requirement per IEEE 841 (hours).
     */
    // 3 years
    private double minBearingLifeHours = 26280.0;

    /**
     * Lubrication recommendation.
     */
    private String lubricationMethod = "grease";

    /**
     * Re-greasing interval in hours.
     */
    private double regreaseIntervalHours = 0.0;

    // ============================================================================
    // Design Outputs — Noise
    // ============================================================================
    /**
     * Sound power level in dB(A).
     */
    private double soundPowerLevelDbA = 0.0;

    /**
     * Sound pressure level at 1m in dB(A).
     */
    private double soundPressureLevelAt1mDbA = 0.0;

    /**
     * IEC 60034-9 noise limit in dB(A).
     */
    private double noiseLimitDbA = 0.0;

    /**
     * Whether noise meets IEC 60034-9 limit.
     */
    private boolean noiseWithinLimit = true;

    /**
     * Whether noise meets NORSOK S-002 limit (83 dB(A) at 1m).
     */
    private boolean noiseWithinNorsokLimit = true;

    // ============================================================================
    // Design Outputs — Enclosure / Protection
    // ============================================================================
    /**
     * IP protection rating per IEC 60034-5.
     */
    private String ipRating = "IP55";

    /**
     * Enclosure type description.
     */
    private String enclosureType = "TEFC";

    /**
     * Ex protection marking (empty if non-hazardous).
     */
    private String exMarking = "";

    // ============================================================================
    // Design Outputs — Derating
    // ============================================================================
    /**
     * Altitude derating factor (1.0 = no derating).
     */
    private double altitudeDeratingFactor = 1.0;

    /**
     * Temperature derating factor (1.0 = no derating).
     */
    private double temperatureDeratingFactor = 1.0;

    /**
     * Combined derating factor.
     */
    private double combinedDeratingFactor = 1.0;

    /**
     * Derated motor output power in kW.
     */
    private double deratedPowerKW = 0.0;

    // ============================================================================
    // Design Outputs — Overall
    // ============================================================================
    /**
     * Motor length in mm (estimated).
     */
    private double motorLengthMm = 0.0;

    /**
     * Motor width in mm (estimated).
     */
    private double motorWidthMm = 0.0;

    /**
     * Motor height in mm (estimated).
     */
    private double motorHeightMm = 0.0;

    /**
     * Shaft height in mm (center of shaft above base).
     */
    private double shaftHeightMm = 0.0;

    /**
     * List of applied standards.
     */
    private List<String> appliedStandards = new ArrayList<String>();

    /**
     * List of design notes/warnings.
     */
    private List<String> designNotes = new ArrayList<String>();

    /**
     * Default constructor.
     */
    public MotorMechanicalDesign() {
    }

    /**
     * Constructor with shaft power.
     *
     * @param shaftPowerKW required shaft power in kW
     */
    public MotorMechanicalDesign(double shaftPowerKW) {
        this.shaftPowerKW = shaftPowerKW;
    }

    /**
     * Construct from an existing ElectricalDesign (reads motor data).
     *
     * @param electricalDesign the electrical design to read motor params from
     */
    public MotorMechanicalDesign(ElectricalDesign electricalDesign) {
        if (electricalDesign != null && electricalDesign.getMotor() != null) {
            ElectricalMotor motor = electricalDesign.getMotor();
            this.shaftPowerKW = motor.getRatedPowerKW();
            this.ratedSpeedRPM = motor.getRatedSpeedRPM();
            this.poles = motor.getPoles();
            this.frequencyHz = motor.getFrequencyHz();
            this.hasVFD = electricalDesign.isUseVFD();
        }
    }

    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate environmental derating per IEC 60034-1.
     *
     * <p>
     * Standard rating is for ambient max 40 deg C at altitudes up to 1000m. Above these limits, the motor output must be
     * derated.
     * </p>
     */
    private void calcDerating() {
        // Altitude derating per IEC 60034-1 Clause 6
        if (altitudeM > 1000.0) {
            // Approximately 1% per 100m above 1000m
            altitudeDeratingFactor = 1.0 - 0.01 * ((altitudeM - 1000.0) / 100.0);
            // practical limit
            altitudeDeratingFactor = Math.max(altitudeDeratingFactor, 0.7);
            designNotes.add("Motor derated for altitude " + altitudeM + "m per IEC 60034-1 Clause 6");
        } else {
            altitudeDeratingFactor = 1.0;
        }
        // Temperature derating per IEC 60034-1
        // Standard is 40 deg C ambient; above this derate ~2.5% per degree above 40 C
        if (ambientTemperatureC > 40.0) {
            temperatureDeratingFactor = 1.0 - 0.025 * (ambientTemperatureC - 40.0);
            temperatureDeratingFactor = Math.max(temperatureDeratingFactor, 0.6);
            designNotes.add("Motor derated for ambient " + ambientTemperatureC + " deg C per IEC 60034-1");
        } else {
            temperatureDeratingFactor = 1.0;
        }
        combinedDeratingFactor = altitudeDeratingFactor * temperatureDeratingFactor;
        deratedPowerKW = shaftPowerKW / combinedDeratingFactor;
    }

    /**
     * Estimate motor dimensions and weight based on rated power.
     *
     * <p>
     * Approximations based on IEC frame sizes with TEFC enclosure.
     * </p>
     */
    private void calcMotorDimensions() {
        // Weight estimation (kg) — industry correlations
        if (shaftPowerKW <= 7.5) {
            motorWeightKg = shaftPowerKW * 5.0 + 15.0;
        } else if (shaftPowerKW <= 75) {
            motorWeightKg = shaftPowerKW * 3.5 + 26.0;
        } else if (shaftPowerKW <= 375) {
            motorWeightKg = shaftPowerKW * 2.5 + 100.0;
        } else if (shaftPowerKW <= 2000) {
            motorWeightKg = shaftPowerKW * 1.8 + 362.0;
        } else {
            motorWeightKg = shaftPowerKW * 1.5 + 962.0;
        }
        // Shaft height (center of shaft above base) per IEC frame size
        if (shaftPowerKW <= 1.5) {
            shaftHeightMm = 90;
        } else if (shaftPowerKW <= 5.5) {
            shaftHeightMm = 132;
        } else if (shaftPowerKW <= 22) {
            shaftHeightMm = 180;
        } else if (shaftPowerKW <= 90) {
            shaftHeightMm = 280;
        } else if (shaftPowerKW <= 315) {
            shaftHeightMm = 355;
        } else if (shaftPowerKW <= 1000) {
            shaftHeightMm = 450;
        } else {
            shaftHeightMm = 560;
        }
        // Approximate overall dimensions
        motorHeightMm = shaftHeightMm * 1.5;
        motorWidthMm = shaftHeightMm * 1.2;
        motorLengthMm = shaftHeightMm * 2.5;
        // For high-speed 2-pole motors, length is longer relative to height
        if (poles == 2) {
            motorLengthMm *= 1.2;
            motorWidthMm *= 0.9;
        }
        // For low-speed 6/8-pole motors, wider but shorter
        if (poles >= 6) {
            motorLengthMm *= 0.9;
            motorWidthMm *= 1.15;
        }
    }

    /**
     * Calculate foundation loads per IEC 60034-14 and IEEE 841.
     */
    private void calcFoundation() {
        // Static load: motor weight
        staticFoundationLoadKN = motorWeightKg * 9.81 / 1000.0;
        // Dynamic load: unbalance force at running speed
        // Residual unbalance per IEC 60034-14 Grade A:
        // e_per = 6300 / speed (microns) for Grade A
        double ePerMicrons = 6300.0 / ratedSpeedRPM;
        // Unbalance force F = m * e * omega^2
        // rotor ~30% of total weight
        double rotorMass = motorWeightKg * 0.3;
        double omega = 2.0 * Math.PI * ratedSpeedRPM / 60.0;
        double unbalanceForce = rotorMass * (ePerMicrons * 1e-6) * omega * omega;
        dynamicFoundationLoadKN = unbalanceForce / 1000.0;
        // Total foundation load
        totalFoundationLoadKN = staticFoundationLoadKN + dynamicFoundationLoadKN;
        // Foundation mass per IEEE 841 minimum 3:1 ratio
        requiredFoundationMassKg = motorWeightKg * foundationWeightRatio;
        // Foundation type recommendation
        if (shaftPowerKW <= 37) {
            foundationType = "Steel baseplate on concrete pad";
        } else if (shaftPowerKW <= 315) {
            foundationType = "Concrete block foundation";
        } else {
            foundationType = "Reinforced concrete block with dynamic analysis";
            designNotes.add("Large motor (" + shaftPowerKW + " kW) — dynamic foundation analysis recommended");
        }
    }

    /**
     * Calculate cooling requirements per IEC 60034-6.
     */
    private void calcCooling() {
        // Estimate motor efficiency for loss calculation
        double efficiency = 0.90;
        if (shaftPowerKW > 7.5) {
            efficiency = 0.93;
        }
        if (shaftPowerKW > 75) {
            efficiency = 0.95;
        }
        if (shaftPowerKW > 375) {
            efficiency = 0.96;
        }
        // Heat dissipation = input power - shaft power = shaft power * (1/eff - 1)
        heatDissipationKW = shaftPowerKW * (1.0 / efficiency - 1.0);
        // Cooling air flow for TEFC motors
        // Rough estimate: 0.05 m3/s per kW of losses for 30 C temp rise
        coolingAirFlowM3s = heatDissipationKW * 0.05;
        // Select cooling code per IEC 60034-6
        if (shaftPowerKW <= 315) {
            // Surface-cooled by frame-mounted fan
            coolingCode = "IC411";
            coolingDescription = "Totally enclosed fan-cooled (TEFC)";
        } else if (shaftPowerKW <= 2000) {
            // Air-to-air heat exchanger (TEAAC)
            coolingCode = "IC611";
            coolingDescription = "Totally enclosed air-to-air cooled (TEAAC)";
        } else {
            // Water-cooled
            coolingCode = "IC81W";
            coolingDescription = "Totally enclosed water-cooled (TEWC)";
            designNotes.add("Water cooling required — ensure CW supply at design conditions");
        }
        // VFD operation reduces fan cooling at low speed
        if (hasVFD && "IC411".equals(coolingCode)) {
            designNotes.add("VFD operation — consider independent fan (IC416) for operation below 50% speed");
        }
    }

    /**
     * Calculate bearing selection and L10 life per ISO 281.
     */
    private void calcBearings() {
        // Bearing type selection based on motor size
        if (shaftPowerKW <= 150) {
            bearingType = "deep groove ball";
            deBearingDesignation = estimateBallBearing(shaftPowerKW, true);
            ndeBearingDesignation = estimateBallBearing(shaftPowerKW, false);
            lubricationMethod = "grease";
        } else if (shaftPowerKW <= 1000) {
            bearingType = "deep groove ball (DE) / cylindrical roller (NDE)";
            deBearingDesignation = estimateBallBearing(shaftPowerKW, true);
            ndeBearingDesignation = estimateRollerBearing(shaftPowerKW);
            lubricationMethod = "grease";
        } else {
            bearingType = "sleeve / tilting-pad";
            deBearingDesignation = "Sleeve bearing";
            ndeBearingDesignation = "Sleeve bearing";
            lubricationMethod = "forced oil";
            designNotes.add("Large motor — oil lubrication system required per IEEE 841");
        }
        // L10 life calculation per ISO 281 (simplified)
        // L10h = (C/P)^p * 10^6 / (60 * n) where p=3 for ball, p=10/3 for roller
        double dynamicLoadRatingC = estimateDynamicLoadRating(shaftPowerKW);
        // N, rough approx
        double equivalentLoadP = staticFoundationLoadKN * 1000.0 * 0.5;
        // minimum
        equivalentLoadP = Math.max(equivalentLoadP, 100.0);
        double exponent = "deep groove ball".equals(bearingType) ? 3.0 : (10.0 / 3.0);
        double loadRatio = dynamicLoadRatingC / equivalentLoadP;
        bearingL10LifeHours = Math.pow(loadRatio, exponent) * 1.0e6 / (60.0 * ratedSpeedRPM);
        // practical cap
        bearingL10LifeHours = Math.min(bearingL10LifeHours, 200000);
        // Check against IEEE 841 minimum (3 years = 26280 hours)
        if (bearingL10LifeHours < minBearingLifeHours) {
            designNotes.add("Bearing L10 life (" + (int) bearingL10LifeHours + " h) below IEEE 841 minimum (" + (int) minBearingLifeHours + " h)");
        }
        // Re-greasing interval (rule of thumb)
        if ("grease".equals(lubricationMethod)) {
            // Approx: re-grease interval = 10000 / (speed/1000)^2 hours
            double speedFactor = ratedSpeedRPM / 1000.0;
            regreaseIntervalHours = 10000.0 / (speedFactor * speedFactor);
            regreaseIntervalHours = Math.max(regreaseIntervalHours, 2000);
            regreaseIntervalHours = Math.min(regreaseIntervalHours, 20000);
        }
    }

    /**
     * Estimate ball bearing designation based on motor power.
     *
     * @param powerKW motor power in kW
     * @param isDriveEnd true for drive end, false for non-drive end
     * @return bearing designation string
     */
    private String estimateBallBearing(double powerKW, boolean isDriveEnd) {
        // Approximate bore size from shaft diameter estimate
        if (powerKW <= 7.5) {
            return isDriveEnd ? "6207" : "6205";
        } else if (powerKW <= 30) {
            return isDriveEnd ? "6310" : "6308";
        } else if (powerKW <= 90) {
            return isDriveEnd ? "6314" : "6312";
        } else if (powerKW <= 200) {
            return isDriveEnd ? "6318" : "6316";
        } else {
            return isDriveEnd ? "6322" : "6320";
        }
    }

    /**
     * Estimate roller bearing designation for NDE.
     *
     * @param powerKW motor power in kW
     * @return bearing designation string
     */
    private String estimateRollerBearing(double powerKW) {
        if (powerKW <= 200) {
            return "NU314";
        } else if (powerKW <= 500) {
            return "NU318";
        } else {
            return "NU322";
        }
    }

    /**
     * Estimate bearing dynamic load rating in N.
     *
     * @param powerKW motor power in kW
     * @return dynamic load rating in N
     */
    private double estimateDynamicLoadRating(double powerKW) {
        if (powerKW <= 7.5) {
            return 25000.0;
        } else if (powerKW <= 30) {
            return 52000.0;
        } else if (powerKW <= 90) {
            return 95000.0;
        } else if (powerKW <= 200) {
            return 143000.0;
        } else if (powerKW <= 500) {
            return 208000.0;
        } else {
            return 300000.0;
        }
    }

    /**
     * Calculate vibration limits per IEC 60034-14 and ISO 10816-3.
     */
    private void calcVibration() {
        // IEC 60034-14 maximum vibration velocity for Grade A
        if (shaftPowerKW <= 15) {
            // Grade A, rigid mounting
            maxVibrationMmS = 1.6;
        } else if (shaftPowerKW <= 300) {
            // Grade A
            maxVibrationMmS = 2.5;
        } else {
            // Grade A for large machines
            maxVibrationMmS = 3.5;
        }
        // Determine ISO 10816-3 vibration zone
        if (shaftPowerKW <= 300) {
            // Group 2: 15-300 kW
            if (maxVibrationMmS <= VIB_GROUP2_ZONE_AB) {
                vibrationZone = "A";
            } else if (maxVibrationMmS <= VIB_GROUP2_ZONE_BC) {
                vibrationZone = "B";
            } else if (maxVibrationMmS <= VIB_GROUP2_ZONE_CD) {
                vibrationZone = "C";
            } else {
                vibrationZone = "D";
            }
        } else {
            // Group 1: above 300 kW
            if (maxVibrationMmS <= VIB_GROUP1_ZONE_AB) {
                vibrationZone = "A";
            } else if (maxVibrationMmS <= VIB_GROUP1_ZONE_BC) {
                vibrationZone = "B";
            } else if (maxVibrationMmS <= VIB_GROUP1_ZONE_CD) {
                vibrationZone = "C";
            } else {
                vibrationZone = "D";
            }
        }
        // IEC 60034-14 Grade A per NORSOK E-001
        vibrationGrade = "A";
    }

    /**
     * Calculate noise levels per IEC 60034-9 and check NORSOK S-002.
     */
    private void calcNoise() {
        // Estimate sound power level from IEC 60034-9 limits for TEFC, 4-pole, 50 Hz
        noiseLimitDbA = 73.0;
        for (double[] entry : NOISE_LIMITS_4P_50HZ) {
            if (shaftPowerKW <= entry[0]) {
                noiseLimitDbA = entry[1];
                break;
            }
        }
        // For 2-pole motors, add approximately 7 dB
        // For 6-pole motors, subtract approximately 3 dB
        double poleCorrection = 0.0;
        if (poles == 2) {
            poleCorrection = 7.0;
        } else if (poles == 6) {
            poleCorrection = -3.0;
        } else if (poles == 8) {
            poleCorrection = -5.0;
        }
        // Estimated sound power level (assume motor is near the limit)
        soundPowerLevelDbA = noiseLimitDbA + poleCorrection;
        // Sound pressure level at 1m distance
        // Lp = Lw - 10*log10(2*pi*r^2) ≈ Lw - 8 for r=1m
        soundPressureLevelAt1mDbA = soundPowerLevelDbA - 8.0;
        noiseWithinLimit = soundPowerLevelDbA <= (noiseLimitDbA + poleCorrection);
        noiseWithinNorsokLimit = soundPressureLevelAt1mDbA <= 83.0;
        if (!noiseWithinNorsokLimit) {
            designNotes.add("Noise level (" + String.format("%.0f", soundPressureLevelAt1mDbA) + " dB(A) at 1m) exceeds NORSOK S-002 limit of 83 dB(A)");
        }
        if (hasVFD) {
            designNotes.add("VFD may increase motor noise by 3-8 dB(A) due to harmonic excitation " + "— consider output filter or dU/dt reactor");
        }
    }

    /**
     * Determine enclosure and protection rating.
     */
    private void calcEnclosure() {
        // Base enclosure
        enclosureType = "TEFC";
        ipRating = "IP55";
        // Hazardous area — select appropriate Ex protection
        if (hazardousZone == 0) {
            exMarking = "Ex d " + gasGroup + " T3 Gb";
            ipRating = "IP66";
            enclosureType = "Flameproof (Ex d)";
            designNotes.add("Zone 0 — Ex d flameproof motor required per IEC 60079-1");
        } else if (hazardousZone == 1) {
            exMarking = "Ex d " + gasGroup + " T3 Gb";
            ipRating = "IP55";
            enclosureType = "Flameproof (Ex d)";
        } else if (hazardousZone == 2) {
            exMarking = "Ex nA " + gasGroup + " T3 Gc";
            ipRating = "IP55";
            enclosureType = "Non-sparking (Ex nA)";
        }
        // IEEE 841 requirements for petroleum industry
        if (shaftPowerKW >= 0.75 && hazardousZone < 0) {
            // minimum per IEEE 841
            ipRating = "IP55";
        }
        // Outdoor / marine environment
        if (ambientTemperatureC > 40.0 || altitudeM > 0) {
            designNotes.add("IP55 minimum per IEEE 841 for petroleum/chemical service");
        }
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Getters and Setters
    // ============================================================================
    public double getShaftPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShaftPowerKW(double shaftPowerKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatedSpeedRPM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedSpeedRPM(double ratedSpeedRPM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getPoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPoles(int poles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAmbientTemperatureC(double ambientTemperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAltitudeM(double altitudeM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAltitudeM() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHasVFD(boolean hasVFD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isHasVFD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMotorStandard(String motorStandard) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMotorStandard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHazardousZone(int hazardousZone) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasGroup(String gasGroup) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMotorWeightKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalFoundationLoadKN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRequiredFoundationMassKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFoundationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getVibrationZone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxVibrationMmS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCoolingCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDissipationKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBearingL10LifeHours() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSoundPressureLevelAt1mDbA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isNoiseWithinNorsokLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getIpRating() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getExMarking() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCombinedDeratingFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeratedPowerKW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAppliedStandards() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getDesignNotes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFrequencyHz(double frequencyHz) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFoundationWeightRatio(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getBearingType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEnclosureType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCoolingDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSoundPowerLevelDbA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
