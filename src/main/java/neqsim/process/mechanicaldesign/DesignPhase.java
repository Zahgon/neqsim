package neqsim.process.mechanicaldesign;

/**
 * Enumeration of field development design phases with associated accuracy requirements.
 *
 * <p>
 * Each phase represents a stage in the project lifecycle with specific deliverables and accuracy expectations for
 * sizing, weight, and cost estimates.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public enum DesignPhase {

    /**
     * Screening/Opportunity phase. Rough order of magnitude estimates. Accuracy: ±40-50%.
     */
    SCREENING("Screening", 0.40, 0.50, "Order of magnitude estimates for initial screening"),
    /**
     * Concept Select phase. Preliminary sizing and layout. Accuracy: ±30%.
     */
    CONCEPT_SELECT("Concept Select", 0.25, 0.35, "Preliminary sizing for concept evaluation"),
    /**
     * Pre-FEED phase. More refined estimates for concept selection. Accuracy: ±25%.
     */
    PRE_FEED("Pre-FEED", 0.20, 0.30, "Refined estimates for concept selection"),
    /**
     * FEED (Front End Engineering Design) phase. Detailed sizing for sanction. Accuracy: ±15-20%.
     */
    FEED("FEED", 0.15, 0.20, "Detailed design for project sanction"),
    /**
     * Detail Design phase. Final design for procurement. Accuracy: ±10%.
     */
    DETAIL_DESIGN("Detail Design", 0.10, 0.15, "Final design for procurement and construction"),
    /**
     * As-Built phase. Actual installed equipment data. Accuracy: ±5%.
     */
    AS_BUILT("As-Built", 0.00, 0.05, "Actual installed equipment data");

    private final String displayName;

    private final double minAccuracy;

    private final double maxAccuracy;

    private final String description;

    /**
     * Constructor.
     *
     * @param displayName human-readable name
     * @param minAccuracy minimum expected accuracy (as fraction, e.g., 0.15 = 15%)
     * @param maxAccuracy maximum expected accuracy
     * @param description phase description
     */
    DesignPhase(String displayName, double minAccuracy, double maxAccuracy, String description) {
        this.displayName = displayName;
        this.minAccuracy = minAccuracy;
        this.maxAccuracy = maxAccuracy;
        this.description = description;
    }

    public String getDisplayName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinAccuracy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxAccuracy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getAccuracyRange() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean requiresDetailedCompliance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean requiresFullMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
