package neqsim.process.materials;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Remaining-life and inspection-interval assessment for one material review item.
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class IntegrityLifeAssessment implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Verdict string for the life assessment.
     */
    private String verdict = "NOT_ASSESSED";

    /**
     * Estimated remaining life in years, or -1 when not available.
     */
    private double remainingLifeYears = -1.0;

    /**
     * Wall loss already consumed in millimetres.
     */
    private double consumedWallLossMm = -1.0;

    /**
     * Estimated or predicted corrosion rate in millimetres per year.
     */
    private double corrosionRateMmPerYear = -1.0;

    /**
     * Recommended inspection interval in years.
     */
    private int inspectionIntervalYears = 5;

    /**
     * Notes supporting the assessment.
     */
    private final List<String> notes = new ArrayList<String>();

    /**
     * Creates a not-assessed life result.
     */
    public IntegrityLifeAssessment() {
    }

    public static IntegrityLifeAssessment fromWallThickness(double nominalThicknessMm, double currentThicknessMm, double minimumRequiredThicknessMm, double corrosionRateMmPerYear) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public IntegrityLifeAssessment setVerdict(String verdict) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getVerdict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRemainingLifeYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getInspectionIntervalYears() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public IntegrityLifeAssessment addNote(String note) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Assigns verdict and inspection interval from the remaining life result.
     */
    private void assignVerdictAndInterval() {
        if (remainingLifeYears <= 0.0) {
            verdict = "FAIL";
            inspectionIntervalYears = 1;
            notes.add("Current wall thickness is at or below the minimum required thickness.");
        } else if (remainingLifeYears < 5.0) {
            verdict = "FAIL";
            inspectionIntervalYears = 1;
            notes.add("Predicted remaining life is below five years; prioritize engineering review.");
        } else if (remainingLifeYears < 10.0) {
            verdict = "PASS_WITH_WARNINGS";
            inspectionIntervalYears = 2;
            notes.add("Remaining life is limited; shorten inspection interval.");
        } else if (remainingLifeYears < 20.0) {
            verdict = "PASS_WITH_WARNINGS";
            inspectionIntervalYears = 3;
            notes.add("Remaining life is acceptable but should be tracked.");
        } else {
            verdict = "PASS";
            inspectionIntervalYears = 5;
            notes.add("Remaining life is above 20 years for the supplied assumptions.");
        }
    }
}
