package neqsim.process.chemistry.wax;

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
 * Performance model for paraffin (wax) inhibitors.
 *
 * <p>
 * The model captures the two effects measured in field trials:
 * </p>
 * <ul>
 * <li><strong>Pour-point depression (PPD).</strong> The reduction of the pour point achieved by an EVA / poly-acrylate
 * / vinyl-acetate-class inhibitor at a given dose. Linear dose response saturating at the maximum efficacy.</li>
 * <li><strong>Yield-stress reduction.</strong> Fraction by which the cold-restart yield stress is reduced — typically
 * 60–95% for a well-fit inhibitor.</li>
 * </ul>
 *
 * <p>
 * Inputs come from the user (lab data preferred) or default literature ranges. The class is intentionally light-weight;
 * for rigorous wax appearance temperature use NeqSim's {@code WaxCurveCalculator}, then bridge here for the dose
 * response.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class WaxInhibitorPerformance implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Inhibitor chemistry.
     */
    public enum InhibitorChemistry {

        /**
         * Ethylene-vinyl-acetate copolymer.
         */
        EVA,
        /**
         * Poly-acrylate-ester.
         */
        POLY_ACRYLATE,
        /**
         * Olefin-ester copolymer.
         */
        OLEFIN_ESTER,
        /**
         * Maleic-anhydride / vinyl-ester copolymer.
         */
        MALEIC_VINYL_ESTER
    }

    // ─── Inputs ─────────────────────────────────────────────
    private InhibitorChemistry chemistry = InhibitorChemistry.EVA;

    private double basePourPointC = 25.0;

    private double baseWaxAppearanceTemperatureC = 35.0;

    private double doseMgL = 200.0;

    private double maxPourPointDepressionC = 25.0;

    private double doseAt50PctEfficacyMgL = 150.0;

    // ─── Outputs ────────────────────────────────────────────
    private double inhibitedPourPointC;

    private double inhibitedWaxAppearanceTemperatureC;

    private double pourPointDepressionC;

    private double yieldStressReductionFraction;

    private double efficacyFraction;

    private boolean evaluated = false;

    private final List<String> warnings = new ArrayList<String>();

    /**
     * Default constructor.
     */
    public WaxInhibitorPerformance() {
    }

    public void setInhibitorChemistry(InhibitorChemistry chemistry) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBasePourPointC(double tC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBaseWaxAppearanceTemperatureC(double tC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseMgL(double mgL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxPourPointDepressionC(double dT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseAt50PctEfficacyMgL(double mgL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void evaluate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInhibitedPourPointC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInhibitedWaxAppearanceTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPourPointDepressionC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getYieldStressReductionFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficacyFraction() {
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
