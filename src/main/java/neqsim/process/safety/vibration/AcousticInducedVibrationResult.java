package neqsim.process.safety.vibration;

import com.google.gson.GsonBuilder;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Result of an acoustic-induced vibration (AIV) screening for a single piping circuit downstream of a pressure-reducing
 * device.
 *
 * <p>
 * Carries the computed sound power level (PWL), the Carucci &amp; Mueller design-line allowable PWL, the screening
 * margin, the resulting likelihood band and the contributing factors.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class AcousticInducedVibrationResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String circuitName;

    private final double pwlDb;

    private final double allowablePwlDb;

    private final double marginDb;

    private final PipingFivLikelihood likelihood;

    private final Map<String, Double> contributingFactors;

    private final String recommendation;

    /**
     * Creates an AIV screening result.
     *
     * @param circuitName circuit identifier
     * @param pwlDb computed sound power level, dB
     * @param allowablePwlDb Carucci &amp; Mueller design-line allowable PWL, dB
     * @param marginDb screening margin (pwlDb - allowablePwlDb), dB
     * @param likelihood derived likelihood band
     * @param contributingFactors factor name to factor value
     * @param recommendation recommended action
     */
    public AcousticInducedVibrationResult(String circuitName, double pwlDb, double allowablePwlDb, double marginDb, PipingFivLikelihood likelihood, Map<String, Double> contributingFactors, String recommendation) {
        this.circuitName = circuitName;
        this.pwlDb = pwlDb;
        this.allowablePwlDb = allowablePwlDb;
        this.marginDb = marginDb;
        this.likelihood = likelihood;
        this.contributingFactors = new LinkedHashMap<String, Double>(contributingFactors);
        this.recommendation = recommendation;
    }

    public String getCircuitName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPwlDb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAllowablePwlDb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMarginDb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PipingFivLikelihood getLikelihood() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getContributingFactors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRecommendation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
