package neqsim.process.operations.envelope;

import java.io.Serializable;
import com.google.gson.JsonObject;

/**
 * Advisory prediction that a margin may reach its limit within a time horizon.
 *
 * @author ESOL
 * @version 1.0
 */
public final class TripPrediction implements Serializable, Comparable<TripPrediction> {

    private static final long serialVersionUID = 1L;

    /**
     * Prediction severity based on estimated time to limit.
     */
    public enum Severity {

        /**
         * Limit is predicted after more than 30 minutes.
         */
        LOW(1),
        /**
         * Limit is predicted in 10 to 30 minutes.
         */
        MEDIUM(2),
        /**
         * Limit is predicted in 2 to 10 minutes.
         */
        HIGH(3),
        /**
         * Limit is predicted within 2 minutes or already reached.
         */
        IMMINENT(4);

        private final int rank;

        /**
         * Creates a severity with a ranking value.
         *
         * @param rank ranking value where higher values are more severe
         */
        Severity(int rank) {
            this.rank = rank;
        }

        public int getRank() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final String marginKey;

    private final String equipmentName;

    private final String constraintName;

    private final double currentMarginPercent;

    private final double estimatedTimeToLimitSeconds;

    private final double confidence;

    private final Severity severity;

    private final String trendDescription;

    /**
     * Creates a trip prediction.
     *
     * @param margin margin that is trending toward a limit
     * @param estimatedTimeToLimitSeconds estimated time to zero margin in seconds
     * @param confidence confidence from 0.0 to 1.0
     * @param trendDescription short trend description
     */
    public TripPrediction(OperationalMargin margin, double estimatedTimeToLimitSeconds, double confidence, String trendDescription) {
        this.marginKey = margin.getKey();
        this.equipmentName = margin.getEquipmentName();
        this.constraintName = margin.getConstraintName();
        this.currentMarginPercent = margin.getMarginPercent();
        this.estimatedTimeToLimitSeconds = estimatedTimeToLimitSeconds;
        this.confidence = Math.max(0.0, Math.min(1.0, confidence));
        this.severity = classify(estimatedTimeToLimitSeconds);
        this.trendDescription = trendDescription == null ? "" : trendDescription;
    }

    public static Severity classify(double seconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMarginKey() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipmentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConstraintName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCurrentMarginPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedTimeToLimitSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedTimeToLimitMinutes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConfidence() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Severity getSeverity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTrendDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JsonObject toJsonObject() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int compareTo(TripPrediction other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
