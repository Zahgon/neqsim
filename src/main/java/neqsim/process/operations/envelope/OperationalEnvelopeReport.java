package neqsim.process.operations.envelope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Report from an operational envelope evaluation.
 *
 * @author ESOL
 * @version 1.0
 */
public final class OperationalEnvelopeReport implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeSpecialFloatingPointValues().create();

    /**
     * Overall operating-envelope status.
     */
    public enum EnvelopeStatus {

        /**
         * All margins are normal.
         */
        NORMAL(0),
        /**
         * One or more margins are narrowing.
         */
        NARROWING(1),
        /**
         * One or more margins are in warning.
         */
        WARNING(2),
        /**
         * One or more margins are critical.
         */
        CRITICAL(3),
        /**
         * One or more margins are violated.
         */
        VIOLATED(4);

        private final int rank;

        /**
         * Creates an envelope status.
         *
         * @param rank severity rank where higher values are more severe
         */
        EnvelopeStatus(int rank) {
            this.rank = rank;
        }

        public int getRank() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final long timestampMillis;

    private final double evaluationTimeSeconds;

    private final EnvelopeStatus overallStatus;

    private final List<OperationalMargin> margins;

    private final List<TripPrediction> tripPredictions;

    private final List<MitigationSuggestion> mitigationSuggestions;

    private final String summary;

    /**
     * Creates a report.
     *
     * @param timestampMillis evaluation timestamp in milliseconds
     * @param evaluationTimeSeconds wall-clock evaluation time in seconds
     * @param margins ranked operating margins
     * @param tripPredictions trip predictions
     * @param mitigationSuggestions mitigation suggestions
     */
    public OperationalEnvelopeReport(long timestampMillis, double evaluationTimeSeconds, List<OperationalMargin> margins, List<TripPrediction> tripPredictions, List<MitigationSuggestion> mitigationSuggestions) {
        this.timestampMillis = timestampMillis;
        this.evaluationTimeSeconds = evaluationTimeSeconds;
        this.margins = copyMargins(margins);
        this.tripPredictions = copyTrips(tripPredictions);
        this.mitigationSuggestions = copyMitigations(mitigationSuggestions);
        this.overallStatus = determineOverallStatus(this.margins);
        this.summary = buildSummary(overallStatus, this.margins, this.tripPredictions);
    }

    public long getTimestampMillis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEvaluationTimeSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EnvelopeStatus getOverallStatus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<OperationalMargin> getMargins() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<TripPrediction> getTripPredictions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<MitigationSuggestion> getMitigationSuggestions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getWarningOrWorseCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasHighUrgencyPrediction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject toJsonObject() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Copies and sorts margin data.
     *
     * @param source source margins
     * @return sorted margin copy
     */
    private static List<OperationalMargin> copyMargins(List<OperationalMargin> source) {
        List<OperationalMargin> copy = source == null ? new ArrayList<OperationalMargin>() : new ArrayList<OperationalMargin>(source);
        Collections.sort(copy);
        return copy;
    }

    /**
     * Copies and sorts trip predictions.
     *
     * @param source source predictions
     * @return sorted prediction copy
     */
    private static List<TripPrediction> copyTrips(List<TripPrediction> source) {
        List<TripPrediction> copy = source == null ? new ArrayList<TripPrediction>() : new ArrayList<TripPrediction>(source);
        Collections.sort(copy);
        return copy;
    }

    /**
     * Copies and sorts mitigation suggestions.
     *
     * @param source source suggestions
     * @return sorted suggestion copy
     */
    private static List<MitigationSuggestion> copyMitigations(List<MitigationSuggestion> source) {
        List<MitigationSuggestion> copy = source == null ? new ArrayList<MitigationSuggestion>() : new ArrayList<MitigationSuggestion>(source);
        Collections.sort(copy);
        return copy;
    }

    /**
     * Determines the overall status from all margins.
     *
     * @param margins margin list
     * @return worst status mapped to envelope status
     */
    private static EnvelopeStatus determineOverallStatus(List<OperationalMargin> margins) {
        EnvelopeStatus status = EnvelopeStatus.NORMAL;
        for (OperationalMargin margin : margins) {
            EnvelopeStatus candidate = mapStatus(margin.getStatus());
            if (candidate.getRank() > status.getRank()) {
                status = candidate;
            }
        }
        return status;
    }

    /**
     * Maps margin status to envelope status.
     *
     * @param status margin status
     * @return envelope status
     */
    private static EnvelopeStatus mapStatus(OperationalMargin.Status status) {
        if (status == OperationalMargin.Status.VIOLATED) {
            return EnvelopeStatus.VIOLATED;
        }
        if (status == OperationalMargin.Status.CRITICAL) {
            return EnvelopeStatus.CRITICAL;
        }
        if (status == OperationalMargin.Status.WARNING) {
            return EnvelopeStatus.WARNING;
        }
        if (status == OperationalMargin.Status.NARROWING) {
            return EnvelopeStatus.NARROWING;
        }
        return EnvelopeStatus.NORMAL;
    }

    /**
     * Builds a short report summary.
     *
     * @param status overall status
     * @param margins ranked margins
     * @param predictions trip predictions
     * @return summary text
     */
    private static String buildSummary(EnvelopeStatus status, List<OperationalMargin> margins, List<TripPrediction> predictions) {
        if (margins.isEmpty()) {
            return "No capacity constraints were available for operational envelope evaluation.";
        }
        StringBuilder builder = new StringBuilder();
        builder.append("Operational envelope status ").append(status.name()).append(" with ").append(margins.size()).append(" evaluated margins");
        if (!predictions.isEmpty()) {
            builder.append(" and ").append(predictions.size()).append(" trip prediction(s)");
        }
        builder.append(".");
        return builder.toString();
    }
}
