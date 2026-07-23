package neqsim.process.safety.mdmt;

import java.io.Serializable;

/**
 * Minimum Design Metal Temperature (MDMT) screening calculator for pressure equipment.
 *
 * <p>
 * Implements a simplified Procedure based on API 579-1 / ASME FFS-1 Part 3 (brittle fracture assessment) and ASME B31.3
 * / Section VIII Div. 1 UCS-66 / UHA-51 impact-test exemption curves. Used to verify that a vessel exposed to cold
 * blowdown (Joule–Thomson cooling) will not become susceptible to brittle fracture.
 *
 * <p>
 * Inputs: material toughness curve (A/B/C/D per UCS-66 Fig.), governing thickness, design stress ratio, and minimum
 * operating temperature. Returns: MDMT in °C and PASS/FAIL verdict.
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>API 579-1 / ASME FFS-1 Part 3 — Brittle Fracture</li>
 * <li>ASME Section VIII Div. 1, UCS-66 / UCS-66.1 / Fig. UCS-66</li>
 * <li>BS 7910 Annex K (toughness from Charpy correlation)</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class MDMTCalculator implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * UCS-66 impact test exemption curves. Selection per Fig. UCS-66 based on material grade and thickness.
     */
    public enum MaterialCurve {

        /**
         * Curve A — most restrictive (e.g., SA-516 Gr 60 as-rolled).
         */
        A,
        /**
         * Curve B — common carbon steels (e.g., SA-516 Gr 70 as-rolled, SA-105).
         */
        B,
        /**
         * Curve C — normalized carbon steels (e.g., SA-516 Gr 70 normalized).
         */
        C,
        /**
         * Curve D — quenched and tempered or fine-grain steels.
         */
        D
    }

    private final MaterialCurve curve;

    private final double governingThicknessMm;

    // applied stress / allowable
    private double stressRatio = 1.0;

    /**
     * Construct an MDMT calculator.
     *
     * @param curve material toughness curve from UCS-66
     * @param governingThicknessMm governing thickness per UCS-66.3 in mm
     */
    public MDMTCalculator(MaterialCurve curve, double governingThicknessMm) {
        if (curve == null) {
            throw new IllegalArgumentException("curve must not be null");
        }
        if (governingThicknessMm <= 0.0) {
            throw new IllegalArgumentException("governingThicknessMm must be positive");
        }
        this.curve = curve;
        this.governingThicknessMm = governingThicknessMm;
    }

    public MDMTCalculator setStressRatio(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMDMT_C() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAcceptable(double minOperatingTempC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String report(double minOperatingTempC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
