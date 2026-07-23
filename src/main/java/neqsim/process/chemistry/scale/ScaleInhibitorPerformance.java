package neqsim.process.chemistry.scale;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Empirical performance model for oilfield scale inhibitors.
 *
 * <p>
 * Predicts the Minimum Inhibitor Concentration (MIC) required to suppress mineral scale precipitation as a function of:
 * </p>
 * <ul>
 * <li>Scale type (CaCO3, BaSO4, SrSO4, CaSO4, FeCO3)</li>
 * <li>Inhibitor chemistry (phosphonate, polymaleate, polyacrylate, phosphate ester)</li>
 * <li>Saturation Ratio (SR) of the produced water</li>
 * <li>Operating temperature and brine ionic strength (TDS)</li>
 * </ul>
 *
 * <p>
 * The model uses literature-derived correlations of the form:
 * </p>
 *
 * <pre>
 * {@code
 * MIC = MIC_base * f_T(T) * f_TDS(TDS) * f_SR(SR)
 * }
 * </pre>
 *
 * <p>
 * Default base concentrations and exponents come from SPE 130901 (Kan and Tomson, 2010), SPE 169787 (Sorbie and Mackay,
 * 2000) and BP/Statoil internal correlations as compiled in NACE TM 0374. The model is intended for screening; vendor
 * static / dynamic tube blocking tests remain the deployment basis.
 * </p>
 *
 * <p>
 * Once the operating conditions are set, call {@link #evaluate()} and read the results via
 * {@link #getRecommendedDoseMgL()}, {@link #getEfficiency()} or {@link #toMap()}.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class ScaleInhibitorPerformance implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Mineral scale type.
     */
    public enum ScaleType {

        /**
         * Calcite (calcium carbonate).
         */
        CACO3,
        /**
         * Barite (barium sulphate).
         */
        BASO4,
        /**
         * Celestite (strontium sulphate).
         */
        SRSO4,
        /**
         * Anhydrite / gypsum (calcium sulphate).
         */
        CASO4,
        /**
         * Siderite (iron carbonate).
         */
        FECO3
    }

    /**
     * Scale inhibitor chemistry family.
     */
    public enum InhibitorChemistry {

        /**
         * Phosphonate (DTPMP, ATMP, HEDP) — most common, broad spectrum.
         */
        PHOSPHONATE,
        /**
         * Polymaleate / polymaleic acid — high temperature, low pH.
         */
        POLYMALEATE,
        /**
         * Polyacrylate / polyacrylic acid — calcium tolerant.
         */
        POLYACRYLATE,
        /**
         * Phosphate ester — high temperature, oil-soluble.
         */
        PHOSPHATE_ESTER,
        /**
         * Vinyl sulphonate copolymer.
         */
        VINYL_SULPHONATE
    }

    // ─── Inputs ─────────────────────────────────────────────
    private ScaleType scaleType = ScaleType.CACO3;

    private InhibitorChemistry chemistry = InhibitorChemistry.PHOSPHONATE;

    private double temperatureC = 60.0;

    // SR = IAP/Ksp (ratio, not log)
    private double saturationRatio = 5.0;

    private double tdsMgL = 50000.0;

    private double calciumMgL = 1000.0;

    private double availableDoseMgL = 0.0;

    // ─── Outputs ────────────────────────────────────────────
    private double minimumInhibitorConcentrationMgL = 0.0;

    private double recommendedDoseMgL = 0.0;

    private double efficiency = 0.0;

    private boolean adequate = false;

    private final Map<String, String> warnings = new LinkedHashMap<String, String>();

    private boolean evaluated = false;

    // ─── Setters ────────────────────────────────────────────
    public void setScaleType(ScaleType scaleType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInhibitorChemistry(InhibitorChemistry chemistry) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureCelsius(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSaturationRatio(double saturationRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTdsMgL(double tdsMgL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalciumMgL(double calciumMgL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAvailableDoseMgL(double availableDoseMgL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ─── Evaluation ─────────────────────────────────────────
    public void evaluate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Base MIC at standard reference conditions (60 C, TDS 50 g/L, SR=5, Ca=1000 mg/L).
     *
     * @param scale scale type
     * @param chem inhibitor chemistry
     * @return base MIC in mg/L
     */
    private static double baseMic(ScaleType scale, InhibitorChemistry chem) {
        double base;
        switch(scale) {
            case CACO3:
                base = 5.0;
                break;
            case BASO4:
                base = 10.0;
                break;
            case SRSO4:
                base = 8.0;
                break;
            case CASO4:
                base = 6.0;
                break;
            case FECO3:
                base = 12.0;
                break;
            default:
                base = 10.0;
        }
        double chemFactor;
        switch(chem) {
            case PHOSPHONATE:
                chemFactor = 1.0;
                break;
            case POLYMALEATE:
                chemFactor = 1.2;
                break;
            case POLYACRYLATE:
                chemFactor = 1.4;
                break;
            case PHOSPHATE_ESTER:
                chemFactor = 1.1;
                break;
            case VINYL_SULPHONATE:
                chemFactor = 1.3;
                break;
            default:
                chemFactor = 1.5;
        }
        // Specific scale-chemistry preferences
        if (scale == ScaleType.BASO4 && chem == InhibitorChemistry.PHOSPHONATE) {
            chemFactor *= 0.8;
        }
        if (scale == ScaleType.CACO3 && chem == InhibitorChemistry.POLYMALEATE) {
            chemFactor *= 0.9;
        }
        return base * chemFactor;
    }

    /**
     * Temperature scaling factor (Arrhenius-like ramp above an inhibitor-specific knee).
     *
     * @param chem inhibitor chemistry
     * @param tC temperature in Celsius
     * @return multiplier on base MIC
     */
    private static double temperatureFactor(InhibitorChemistry chem, double tC) {
        double knee;
        double slope;
        switch(chem) {
            case PHOSPHONATE:
                knee = 100.0;
                slope = 0.015;
                break;
            case POLYMALEATE:
                knee = 130.0;
                slope = 0.012;
                break;
            case POLYACRYLATE:
                knee = 120.0;
                slope = 0.013;
                break;
            case PHOSPHATE_ESTER:
                knee = 150.0;
                slope = 0.010;
                break;
            default:
                knee = 100.0;
                slope = 0.015;
        }
        if (tC <= knee) {
            return 1.0;
        }
        return Math.exp(slope * (tC - knee));
    }

    /**
     * Ionic strength factor (TDS).
     *
     * @param tdsMgL TDS in mg/L
     * @return multiplier
     */
    private static double ionicStrengthFactor(double tdsMgL) {
        // Reference 50 g/L; mild positive dependence — high salinity makes scaling kinetics faster
        double tdsRef = 50000.0;
        double f = 1.0 + 0.20 * Math.log10(Math.max(1.0, tdsMgL) / tdsRef);
        return Math.max(0.5, f);
    }

    /**
     * Saturation ratio factor (more supersaturation requires more inhibitor).
     *
     * @param sr saturation ratio
     * @return multiplier
     */
    private static double saturationFactor(double sr) {
        // Logarithmic ramp anchored at SR = 5
        return Math.max(0.5, 1.0 + 0.6 * Math.log10(Math.max(1.0, sr) / 5.0));
    }

    /**
     * Calcium tolerance factor (penalises phosphonate in high-Ca brines).
     *
     * @param chem inhibitor chemistry
     * @param caMgL calcium in mg/L
     * @return multiplier
     */
    private static double calciumFactor(InhibitorChemistry chem, double caMgL) {
        if (chem == InhibitorChemistry.PHOSPHONATE && caMgL > 1000.0) {
            return 1.0 + 0.5 * Math.log10(caMgL / 1000.0);
        }
        return 1.0;
    }

    // ─── Getters ────────────────────────────────────────────
    public double getMinimumInhibitorConcentrationMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecommendedDoseMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAdequate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEvaluated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<java.util.Map<String, Object>> getStandardsApplied() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
