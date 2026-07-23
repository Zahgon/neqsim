package neqsim.process.equipment.heatexchanger;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.util.humidair.HumidAir;

/**
 * Air-cooled heat exchanger (fin-fan cooler) model.
 *
 * <p>
 * Models an air cooler with humid-air side energy balance, fin-tube thermal design (LMTD, UA), bundle geometry, and fan
 * power estimation. Supports ambient temperature correction, fan curve modelling, and number-of-bays sizing.
 * </p>
 *
 * <p>
 * Thermal design follows the API 661 framework: the overall heat transfer coefficient considers air-side (fin) and
 * process-side components. The air-side coefficient uses the Briggs-Young fin-tube correlation, and LMTD correction for
 * cross-flow applies per TEMA.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * AirCooler cooler = new AirCooler("AC-100", hotStream);
 * cooler.setOutletTemperature(40.0, "C");
 * cooler.setAirInletTemperature(25.0, "C");
 * cooler.setNumberOfTubeRows(4);
 * cooler.setFinPitch(2.5e-3);
 * cooler.run();
 * double fanPower = cooler.getFanPower("kW");
 * double faceArea = cooler.getFaceArea();
 * </pre>
 *
 * @author esol
 * @version 2.0
 */
public class AirCooler extends Cooler {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger.
     */
    private static final Logger logger = LogManager.getLogger(AirCooler.class);

    // ======================== Air-side conditions ========================
    /**
     * Air inlet temperature [K].
     */
    private double airInletTemperature = 298.15;

    /**
     * Air outlet temperature [K].
     */
    private double airOutletTemperature = 308.15;

    /**
     * Relative humidity fraction [0-1].
     */
    private double relativeHumidity = 0.6;

    /**
     * Atmospheric pressure [Pa].
     */
    private double atmosphericPressure = 101325.0;

    // ======================== Bundle geometry ========================
    /**
     * Tube outside diameter [m]. Default 25.4 mm (1 inch) per API 661.
     */
    private double tubeOuterDiameter = 0.0254;

    /**
     * Tube wall thickness [m]. Default 2.11 mm (BWG 14).
     */
    private double tubeWallThickness = 0.00211;

    /**
     * Fin height [m]. Default 15.875 mm (5/8 inch).
     */
    private double finHeight = 0.015875;

    /**
     * Fin thickness [m]. Default 0.4 mm (aluminium).
     */
    private double finThickness = 0.0004;

    /**
     * Fin pitch [m]. Default 2.5 mm (394 fpm).
     */
    private double finPitch = 0.0025;

    /**
     * Fin thermal conductivity [W/m-K]. Default 200 for aluminium.
     */
    private double finConductivity = 200.0;

    /**
     * Number of tube rows. Default 4 per API 661 typical.
     */
    private int numberOfTubeRows = 4;

    /**
     * Number of tube passes. Default 2.
     */
    private int numberOfTubePasses = 2;

    /**
     * Transverse tube pitch [m]. Default 60.3 mm (2-3/8 inch).
     */
    private double transversePitch = 0.0603;

    /**
     * Tube length (one bay) [m]. Default 12 m (40 ft standard).
     */
    private double tubeLength = 12.0;

    /**
     * Bay width [m]. Default 3.05 m (10 ft).
     */
    private double bayWidth = 3.05;

    /**
     * Number of bays. Default 1, can be auto-sized.
     */
    private int numberOfBays = 1;

    /**
     * Number of fans per bay. Default 2.
     */
    private int numberOfFansPerBay = 2;

    /**
     * Fan diameter [m]. Default 4.27 m (14 ft).
     */
    private double fanDiameter = 4.27;

    // ======================== Design parameters ========================
    /**
     * Process-side fouling resistance [m2-K/W]. Default 1.76e-4 (API 661 typical).
     */
    private double processFoulingResistance = 1.76e-4;

    /**
     * Air-side fouling resistance [m2-K/W]. Default 0 (clean fins).
     */
    private double airFoulingResistance = 0.0;

    /**
     * LMTD correction factor for cross-flow (F). Default 0.9.
     */
    private double lmtdCorrectionFactor = 0.9;

    /**
     * Fan total efficiency (fan + belt + motor). Default 0.55.
     */
    private double fanEfficiency = 0.55;

    // ======================== Fan curve (cubic polynomial) ========================
    /**
     * Whether a user-defined fan curve is active.
     */
    private boolean fanCurveActive = false;

    /**
     * Fan curve coefficients: dP = a0 + a1*Q + a2*Q^2 + a3*Q^3, Q in m3/s, dP in Pa.
     */
    private double fanCurveA0 = 300.0;

    /**
     * Fan curve coefficient a1.
     */
    private double fanCurveA1 = 0.0;

    /**
     * Fan curve coefficient a2.
     */
    private double fanCurveA2 = -0.005;

    /**
     * Fan curve coefficient a3.
     */
    private double fanCurveA3 = 0.0;

    // ======================== Ambient temperature correction ========================
    /**
     * Design ambient temperature [K] (for ITD-based correction).
     */
    private double designAmbientTemperature = 298.15;

    // ======================== Calculated results ========================
    /**
     * Air mass flow (dry basis) [kg/s].
     */
    private double airMassFlow = 0.0;

    /**
     * Air volume flow at inlet [m3/s].
     */
    private double airVolumeFlow = 0.0;

    /**
     * Overall heat transfer coefficient (bare tube basis) [W/m2-K].
     */
    private double overallU = 0.0;

    /**
     * Required bare-tube area [m2].
     */
    private double requiredArea = 0.0;

    /**
     * Log-mean temperature difference [K].
     */
    private double lmtd = 0.0;

    /**
     * Air-side heat transfer coefficient (bare tube basis) [W/m2-K].
     */
    private double airSideHTC = 0.0;

    /**
     * Process-side heat transfer coefficient [W/m2-K].
     */
    private double processSideHTC = 200.0;

    /**
     * Fin efficiency [-].
     */
    private double finEfficiency = 0.0;

    /**
     * Fan power (total, all fans) [W].
     */
    private double fanPower = 0.0;

    /**
     * Air-side pressure drop [Pa].
     */
    private double airSidePressureDrop = 0.0;

    /**
     * Unit face velocity [m/s].
     */
    private double faceVelocity = 0.0;

    /**
     * Bundle face area [m2].
     */
    private double faceArea = 0.0;

    /**
     * Calculated number of tubes per row.
     */
    private int tubesPerRow = 0;

    /**
     * Total number of tubes.
     */
    private int totalTubes = 0;

    /**
     * Total fin area [m2].
     */
    private double totalFinArea = 0.0;

    /**
     * Bare tube area [m2].
     */
    private double bareTubeArea = 0.0;

    /**
     * Ambient correction factor (duty ratio at different ambient T vs design T).
     */
    private double ambientCorrectionFactor = 1.0;

    /**
     * Initial temperature difference (ITD = T_process_in - T_air_in) [K].
     */
    private double itd = 0.0;

    /**
     * Constructor for AirCooler.
     *
     * @param name equipment name
     */
    public AirCooler(String name) {
        super(name);
    }

    /**
     * Constructor for AirCooler with inlet stream.
     *
     * @param name equipment name
     * @param inStream inlet process stream
     */
    public AirCooler(String name, StreamInterface inStream) {
        super(name, inStream);
    }

    // ======================== Air-side setters ========================
    public void setAirInletTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAirOutletTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRelativeHumidity(double rh) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAtmosphericPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ======================== Geometry setters ========================
    public void setTubeOuterDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeWallThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFinHeight(double height) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFinThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFinPitch(double pitch) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFinConductivity(double conductivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfTubeRows(int rows) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfTubePasses(int passes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTransversePitch(double pitch) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBayWidth(double width) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfBays(int bays) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfFansPerBay(int fans) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFanDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ======================== Design parameter setters ========================
    public void setProcessFoulingResistance(double resistance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAirFoulingResistance(double resistance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLmtdCorrectionFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFanEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProcessSideHTC(double htc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignAmbientTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ======================== Fan curve ========================
    public void setFanCurve(double a0, double a1, double a2, double a3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFanStaticPressure(double volumeFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ======================== Result getters ========================
    public double getAirMassFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAirVolumeFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallU() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRequiredArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLMTD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAirSideHTC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFanPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFanPower(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAirSidePressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFaceVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFaceArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTubesPerRow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTotalTubes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientCorrectionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getITD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfBays() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfTubeRows() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ======================== Calculation methods ========================
    /**
     * Calculate air mass and volume flow from duty and humid-air energy balance.
     *
     * @param duty heat duty [W] (positive = heat rejection)
     */
    private void calcAirFlow(double duty) {
        double W = HumidAir.humidityRatioFromRH(airInletTemperature, atmosphericPressure, relativeHumidity);
        double hin = HumidAir.enthalpy(airInletTemperature, W);
        double hout = HumidAir.enthalpy(airOutletTemperature, W);
        double dh = hout - hin;
        if (Math.abs(dh) < 1e-6) {
            airMassFlow = 0.0;
            airVolumeFlow = 0.0;
            return;
        }
        airMassFlow = duty / (dh * 1000.0);
        double Mda = 28.965e-3;
        double Mw = 18.01528e-3;
        double volumePerKgDryAir = ((1.0 / Mda) + (W / Mw)) * 8.314 * airInletTemperature / atmosphericPressure;
        airVolumeFlow = airMassFlow * volumePerKgDryAir;
    }

    /**
     * Calculate LMTD for cross-flow with F correction. Uses process inlet/outlet and air inlet/outlet temperatures.
     *
     * @param tProcessIn process inlet temperature [K]
     * @param tProcessOut process outlet temperature [K]
     */
    private void calcLMTD(double tProcessIn, double tProcessOut) {
        double dt1 = tProcessIn - airOutletTemperature;
        double dt2 = tProcessOut - airInletTemperature;
        if (dt1 <= 0 || dt2 <= 0) {
            lmtd = Math.max(dt1, dt2);
            if (lmtd <= 0) {
                lmtd = 1.0;
            }
            return;
        }
        if (Math.abs(dt1 - dt2) < 0.01) {
            lmtd = dt1;
        } else {
            lmtd = (dt1 - dt2) / Math.log(dt1 / dt2);
        }
        lmtd *= lmtdCorrectionFactor;
        itd = tProcessIn - airInletTemperature;
    }

    /**
     * Calculate air-side heat transfer coefficient using Briggs-Young correlation for finned tubes.
     *
     * <p>
     * Briggs, D.E. and Young, E.H. (1963), "Convection Heat Transfer and Pressure Drop of Air Flowing Across Triangular
     * Pitch Banks of Finned Tubes", Chemical Engineering Progress Symposium Series 59(41):1-10.
     * </p>
     */
    private void calcAirSideHTC() {
        double finOD = tubeOuterDiameter + 2.0 * finHeight;
        double finSpacing = finPitch - finThickness;
        if (finSpacing <= 0 || finHeight <= 0) {
            airSideHTC = 30.0;
            return;
        }
        // Air properties at mean temperature
        double tMean = (airInletTemperature + airOutletTemperature) / 2.0;
        double rhoAir = atmosphericPressure / (287.05 * tMean);
        double muAir = 1.458e-6 * Math.pow(tMean, 1.5) / (tMean + 110.4);
        double cpAir = 1006.0;
        double kAir = 0.0241 * Math.pow(tMean / 273.15, 0.81);
        double prAir = muAir * cpAir / kAir;
        // Maximum air velocity through minimum flow area
        double aFin = 2.0 * Math.PI / 4.0 * (finOD * finOD - tubeOuterDiameter * tubeOuterDiameter);
        double nFinsPerMeter = 1.0 / finPitch;
        double aFinPerMeter = aFin * nFinsPerMeter;
        double aBareTubePerMeter = Math.PI * tubeOuterDiameter * (1.0 - nFinsPerMeter * finThickness);
        // Minimum free area ratio
        double aMin = transversePitch - tubeOuterDiameter - 2.0 * finHeight * finThickness / finPitch;
        if (aMin <= 0) {
            aMin = transversePitch * 0.3;
        }
        double sigmaRatio = aMin / transversePitch;
        double vMax = 0.0;
        if (faceArea > 0 && airVolumeFlow > 0) {
            double vFace = airVolumeFlow / faceArea;
            vMax = vFace / sigmaRatio;
        } else {
            vMax = 4.0 / sigmaRatio;
        }
        double Re = rhoAir * vMax * tubeOuterDiameter / muAir;
        if (Re < 1.0) {
            Re = 1000.0;
        }
        // Briggs-Young: Nu = 0.134 * Re^0.681 * Pr^(1/3) * (finSpacing/finHeight)^0.2 *
        // (finSpacing/finThickness)^0.1134
        double Nu = 0.134 * Math.pow(Re, 0.681) * Math.pow(prAir, 1.0 / 3.0) * Math.pow(finSpacing / finHeight, 0.2) * Math.pow(finSpacing / finThickness, 0.1134);
        double hAir = Nu * kAir / tubeOuterDiameter;
        // Fin efficiency using annular fin approximation (Schmidt method)
        double r1 = tubeOuterDiameter / 2.0;
        double r2 = finOD / 2.0;
        double m = Math.sqrt(2.0 * hAir / (finConductivity * finThickness));
        double phi = (r2 / r1 - 1.0) * (1.0 + 0.35 * Math.log(r2 / r1));
        double mPhi = m * r1 * phi;
        finEfficiency = (mPhi > 0) ? Math.tanh(mPhi) / mPhi : 1.0;
        finEfficiency = Math.min(finEfficiency, 1.0);
        finEfficiency = Math.max(finEfficiency, 0.3);
        // Weighted surface efficiency
        double aTotal = aFinPerMeter + aBareTubePerMeter;
        double etaO = 1.0 - (aFinPerMeter / aTotal) * (1.0 - finEfficiency);
        // Air-side HTC referenced to bare tube area
        double aBareTubePerMeterTotal = Math.PI * tubeOuterDiameter;
        airSideHTC = hAir * etaO * aTotal / aBareTubePerMeterTotal;
    }

    /**
     * Calculate overall U, required area, and bundle sizing.
     *
     * @param duty heat duty [W]
     */
    private void calcThermalDesign(double duty) {
        if (lmtd <= 0 || duty <= 0) {
            return;
        }
        // Air-side HTC
        calcAirSideHTC();
        // Overall U (bare tube basis): 1/U = 1/h_air + R_air + R_process + 1/h_process
        double resistance = 1.0 / Math.max(airSideHTC, 1.0) + airFoulingResistance + processFoulingResistance + 1.0 / Math.max(processSideHTC, 1.0);
        overallU = 1.0 / resistance;
        // Required area
        requiredArea = duty / (overallU * lmtd);
        // Bundle geometry
        tubesPerRow = (int) Math.ceil(bayWidth / transversePitch);
        if (tubesPerRow < 1) {
            tubesPerRow = 1;
        }
        totalTubes = tubesPerRow * numberOfTubeRows * numberOfBays;
        faceArea = bayWidth * tubeLength * numberOfBays;
        bareTubeArea = Math.PI * tubeOuterDiameter * tubeLength * totalTubes;
        double finOD = tubeOuterDiameter + 2.0 * finHeight;
        double nFinsPerMeter = 1.0 / finPitch;
        double aFinPerTube = 2.0 * Math.PI / 4.0 * (finOD * finOD - tubeOuterDiameter * tubeOuterDiameter) * nFinsPerMeter * tubeLength;
        totalFinArea = aFinPerTube * totalTubes;
        if (faceArea > 0 && airVolumeFlow > 0) {
            faceVelocity = airVolumeFlow / faceArea;
        }
    }

    /**
     * Calculate air-side pressure drop using Robinson-Briggs correlation.
     */
    private void calcAirSidePressureDrop() {
        double tMean = (airInletTemperature + airOutletTemperature) / 2.0;
        double rhoAir = atmosphericPressure / (287.05 * tMean);
        double muAir = 1.458e-6 * Math.pow(tMean, 1.5) / (tMean + 110.4);
        double finOD = tubeOuterDiameter + 2.0 * finHeight;
        double finSpacing = finPitch - finThickness;
        if (finSpacing <= 0) {
            airSidePressureDrop = 100.0 * numberOfTubeRows;
            return;
        }
        double aMin = transversePitch - tubeOuterDiameter - 2.0 * finHeight * finThickness / finPitch;
        if (aMin <= 0) {
            aMin = transversePitch * 0.3;
        }
        double sigmaRatio = aMin / transversePitch;
        double vMax = (faceArea > 0 && airVolumeFlow > 0) ? airVolumeFlow / (faceArea * sigmaRatio) : 4.0 / sigmaRatio;
        double gMax = rhoAir * vMax;
        double Re = gMax * tubeOuterDiameter / muAir;
        if (Re < 1.0) {
            Re = 1000.0;
        }
        // Robinson-Briggs: f = 18.93 * Re^(-0.316) * (Pt/do)^(-0.927) * (Pt/finOD)^0.515
        double f = 18.93 * Math.pow(Re, -0.316) * Math.pow(transversePitch / tubeOuterDiameter, -0.927) * Math.pow(transversePitch / finOD, 0.515);
        airSidePressureDrop = f * numberOfTubeRows * gMax * gMax / (2.0 * rhoAir);
    }

    /**
     * Calculate fan power.
     */
    private void calcFanPower() {
        int totalFans = numberOfBays * numberOfFansPerBay;
        if (totalFans <= 0 || airVolumeFlow <= 0) {
            fanPower = 0.0;
            return;
        }
        double volumePerFan = airVolumeFlow / totalFans;
        if (fanCurveActive) {
            double dP = getFanStaticPressure(volumePerFan);
            dP = Math.max(dP, airSidePressureDrop);
            fanPower = dP * volumePerFan / Math.max(fanEfficiency, 0.1) * totalFans;
        } else {
            double dP = Math.max(airSidePressureDrop, 100.0);
            fanPower = dP * volumePerFan / Math.max(fanEfficiency, 0.1) * totalFans;
        }
    }

    /**
     * Calculate ambient temperature correction factor. Ratio of available duty at actual ambient vs design ambient, based
     * on the mean-temperature-difference method.
     */
    private void calcAmbientCorrection() {
        if (getInletStream() == null) {
            ambientCorrectionFactor = 1.0;
            return;
        }
        double tProcessIn = getInletStream().getTemperature();
        double designITD = tProcessIn - designAmbientTemperature;
        double actualITD = tProcessIn - airInletTemperature;
        if (designITD > 0 && actualITD > 0) {
            ambientCorrectionFactor = actualITD / designITD;
        } else {
            ambientCorrectionFactor = 1.0;
        }
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimate process-side HTC from fluid properties if not explicitly set.
     */
    private void estimateProcessSideHTC() {
        if (getOutletStream() == null) {
            return;
        }
        try {
            SystemInterface fluid = getOutletStream().getFluid();
            if (fluid != null) {
                fluid.initProperties();
                if (fluid.hasPhaseType("gas") && !fluid.hasPhaseType("oil") && !fluid.hasPhaseType("aqueous")) {
                    processSideHTC = 120.0;
                } else if (fluid.hasPhaseType("oil") || fluid.hasPhaseType("aqueous")) {
                    processSideHTC = 500.0;
                }
            }
        } catch (Exception ex) {
            logger.debug("Could not estimate process HTC: " + ex.getMessage());
        }
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
