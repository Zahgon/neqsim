package neqsim.process.chemistry.acid;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Simple stoichiometric simulator for acid stimulation / cleaning treatments.
 *
 * <p>
 * Models the reaction of mineral and organic acids with carbonate/sulphate scale and the resulting spent acid
 * composition. Used for screening:
 * </p>
 * <ul>
 * <li>How much scale a given acid volume can dissolve.</li>
 * <li>The CO2 produced (carbonate dissolution) and gas evolution risk.</li>
 * <li>The pH and Ca content of the spent acid (returns / disposal).</li>
 * <li>Whether a corrosion inhibitor is required (HCl &gt; 5 wt% on carbon steel above 60 C).</li>
 * </ul>
 *
 * <p>
 * Reactions implemented:
 * </p>
 *
 * <pre>
 * {@code
 * 2 HCl + CaCO3   -> CaCl2 + H2O + CO2    (calcite dissolution)
 * 2 HCl + MgCO3   -> MgCl2 + H2O + CO2    (dolomite dissolution, partial)
 * 2 HCl + Fe(OH)3 -> FeCl3 + 3 H2O        (iron oxide / rust)
 * HF + CaCO3      -> CaF2 + H2O + CO2     (mud acid carbonate side)
 * HOAc + CaCO3    -> Ca(OAc)2 + H2O + CO2 (organic acid)
 * }
 * </pre>
 *
 * <p>
 * Limitations: kinetics are not modelled. The simulator assumes complete reaction subject to stoichiometric
 * availability of reactants. Use vendor lab data for live-acid kinetic studies.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class AcidTreatmentSimulator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Acid type.
     */
    public enum AcidType {

        /**
         * Hydrochloric acid (HCl).
         */
        HCL,
        /**
         * Hydrofluoric acid (HF) — usually mud acid blend.
         */
        HF,
        /**
         * Acetic acid (HOAc).
         */
        ACETIC,
        /**
         * Formic acid (HCOOH).
         */
        FORMIC
    }

    // ─── Inputs ─────────────────────────────────────────────
    private AcidType acidType = AcidType.HCL;

    private double acidStrengthWtPct = 15.0;

    private double acidVolumeM3 = 10.0;

    // 15% HCl
    private double acidDensityKgM3 = 1075.0;

    private double scaleMassKgCaCO3 = 100.0;

    private double scaleMassKgMgCO3 = 0.0;

    private double scaleMassKgFeOH3 = 0.0;

    private double temperatureC = 60.0;

    private String tubularMaterial = "carbon_steel";

    private boolean inhibitorPresent = false;

    // ─── Outputs ────────────────────────────────────────────
    private double dissolvableScaleKg = 0.0;

    private double scaleDissolvedKg = 0.0;

    private double dissolutionFractionPct = 0.0;

    private double co2GeneratedKg = 0.0;

    private double spentAcidPH = 0.0;

    private double spentCalciumMgL = 0.0;

    private double residualAcidWtPct = 0.0;

    private final Map<String, String> warnings = new LinkedHashMap<String, String>();

    private boolean evaluated = false;

    // Molar masses
    private static final double M_HCL = 36.46;

    private static final double M_HF = 20.01;

    private static final double M_HOAC = 60.05;

    private static final double M_HCOOH = 46.03;

    private static final double M_CACO3 = 100.09;

    private static final double M_MGCO3 = 84.31;

    private static final double M_FEOH3 = 106.87;

    private static final double M_CO2 = 44.01;

    private static final double M_CA = 40.08;

    // ─── Setters ────────────────────────────────────────────
    public void setAcidType(AcidType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAcidStrengthWtPct(double wtPct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAcidVolumeM3(double m3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAcidDensityKgM3(double kgM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setScaleCaCO3Kg(double kg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setScaleMgCO3Kg(double kg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setScaleFeOH3Kg(double kg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureCelsius(double tC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubularMaterial(String material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInhibitorPresent(boolean present) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ─── Evaluation ─────────────────────────────────────────
    public void evaluate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the molar mass of the active acid.
     *
     * @return molar mass in g/mol
     */
    private double acidMolarMass() {
        switch(acidType) {
            case HCL:
                return M_HCL;
            case HF:
                return M_HF;
            case ACETIC:
                return M_HOAC;
            case FORMIC:
                return M_HCOOH;
            default:
                return M_HCL;
        }
    }

    // ─── Getters ────────────────────────────────────────────
    public double getDissolvableScaleKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getScaleDissolvedKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDissolutionFractionPct() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2GeneratedKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpentAcidPH() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpentCalciumMgL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getResidualAcidWtPct() {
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
