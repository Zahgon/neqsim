package neqsim.process.chemistry.asphaltene;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import neqsim.process.chemistry.util.StandardsRegistry;
import neqsim.process.chemistry.util.StandardsRegistry.StandardReference;

/**
 * Performance model for asphaltene inhibitors / dispersants.
 *
 * <p>
 * The model exposes:
 * </p>
 * <ul>
 * <li><strong>Colloidal Instability Index (CII) shift.</strong> The reduction of CII achieved by a polymeric inhibitor
 * at the given dose. CII below 0.7 is generally considered stable; above 0.9 is unstable. The shift is dose-dependent
 * with a Langmuir saturation.</li>
 * <li><strong>Onset-pressure shift.</strong> Approximate downward shift of the asphaltene onset pressure (AOP),
 * enabling the inhibitor to keep production above the new onset.</li>
 * </ul>
 *
 * <p>
 * For the baseline CII / AOP use NeqSim's {@code AsphalteneStabilityAnalyzer}; this class adds the chemistry response.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class AsphalteneInhibitorPerformance implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Inhibitor chemistry.
     */
    public enum InhibitorChemistry {

        /**
         * Alkyl-phenol-formaldehyde resin.
         */
        ALKYLPHENOL_RESIN,
        /**
         * Polyolefin amide alkeneamine.
         */
        POAA,
        /**
         * Surfactant-based dispersant.
         */
        SURFACTANT,
        /**
         * Polymeric ester.
         */
        POLYMERIC_ESTER
    }

    // ─── Inputs ─────────────────────────────────────────────
    private InhibitorChemistry chemistry = InhibitorChemistry.POAA;

    private double baseColloidalInstabilityIndex = 0.95;

    private double baseAsphalteneOnsetPressureBara = 200.0;

    private double doseMgL = 100.0;

    private double maxCiiReduction = 0.30;

    private double maxAopShiftBar = 60.0;

    private double doseAt50PctEfficacyMgL = 75.0;

    // ─── Outputs ────────────────────────────────────────────
    private double inhibitedCii;

    private double inhibitedAopBara;

    private double ciiReduction;

    private double aopShiftBar;

    private double efficacyFraction;

    private boolean stableAfterTreatment;

    private boolean evaluated = false;

    private final List<String> warnings = new ArrayList<String>();

    /**
     * Default constructor.
     */
    public AsphalteneInhibitorPerformance() {
    }

    public void setInhibitorChemistry(InhibitorChemistry chemistry) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBaseColloidalInstabilityIndex(double cii) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBaseAsphalteneOnsetPressureBara(double bara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseMgL(double mgL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxCiiReduction(double dCii) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxAopShiftBar(double bar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseAt50PctEfficacyMgL(double mgL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void evaluate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInhibitedCii() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInhibitedAopBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCiiReduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAopShiftBar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficacyFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isStableAfterTreatment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEvaluated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Map<String, Object>> getStandardsApplied() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
