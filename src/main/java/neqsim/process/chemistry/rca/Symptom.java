package neqsim.process.chemistry.rca;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Symptom describing an observed problem in well, flow assurance or process operation.
 *
 * <p>
 * A symptom carries a category, a free-text description, optional numeric measurements (deposit mass, temperature, pH,
 * corrosion rate, etc.), and a confidence score. The {@link RootCauseAnalyser} uses these symptoms together with
 * chemistry / process context to rank candidate root causes.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class Symptom implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Symptom category.
     */
    public enum Category {

        /**
         * Solid deposit observed (filter cake, plug, scale).
         */
        DEPOSIT,
        /**
         * Pipe / vessel wall thinning observed in inspection.
         */
        CORROSION,
        /**
         * Stable oil/water emulsion at separator.
         */
        EMULSION,
        /**
         * pH excursion (low or high).
         */
        PH_EXCURSION,
        /**
         * Pressure drop or flow restriction.
         */
        FLOW_RESTRICTION,
        /**
         * H2S detected at outlet above target.
         */
        H2S_BREAKTHROUGH,
        /**
         * Unexpected colour / appearance of fluid sample.
         */
        SAMPLE_APPEARANCE,
        /**
         * Off-spec product (BS&amp;W, salt, RVP).
         */
        OFF_SPEC,
        /**
         * Other.
         */
        OTHER
    }

    private final Category category;

    private final String description;

    private final Map<String, Double> measurements;

    private double confidence = 1.0;

    /**
     * Builds a symptom.
     *
     * @param category symptom category
     * @param description plain-language description
     */
    public Symptom(Category category, String description) {
        this.category = category;
        this.description = description;
        this.measurements = new LinkedHashMap<String, Double>();
    }

    public Symptom withMeasurement(String key, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Symptom withConfidence(double confidence) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Category getCategory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeasurement(String key) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getMeasurements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConfidence() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<Symptom> of(Symptom... symptoms) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
