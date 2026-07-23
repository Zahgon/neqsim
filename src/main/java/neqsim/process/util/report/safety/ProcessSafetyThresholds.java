package neqsim.process.util.report.safety;

/**
 * Configuration object containing threshold values that drive severity grading for safety reporting.
 */
public class ProcessSafetyThresholds {

    // kJ/K
    private double entropyChangeWarning = 5.0;

    // kJ/K
    private double entropyChangeCritical = 10.0;

    // kJ
    private double exergyChangeWarning = 1.0e3;

    // kJ
    private double exergyChangeCritical = 2.0e3;

    // 15 % remaining margin
    private double minSafetyMarginWarning = 0.15;

    // 5 % remaining margin
    private double minSafetyMarginCritical = 0.05;

    // 50 % open
    private double reliefUtilisationWarning = 0.5;

    // 80 % open
    private double reliefUtilisationCritical = 0.8;

    /**
     * Create an instance with default thresholds.
     */
    public ProcessSafetyThresholds() {
    }

    /**
     * Copy constructor.
     *
     * @param other thresholds to copy
     */
    public ProcessSafetyThresholds(ProcessSafetyThresholds other) {
        if (other != null) {
            entropyChangeWarning = other.entropyChangeWarning;
            entropyChangeCritical = other.entropyChangeCritical;
            exergyChangeWarning = other.exergyChangeWarning;
            exergyChangeCritical = other.exergyChangeCritical;
            minSafetyMarginWarning = other.minSafetyMarginWarning;
            minSafetyMarginCritical = other.minSafetyMarginCritical;
            reliefUtilisationWarning = other.reliefUtilisationWarning;
            reliefUtilisationCritical = other.reliefUtilisationCritical;
        }
    }

    public double getEntropyChangeWarning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setEntropyChangeWarning(double entropyChangeWarning) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEntropyChangeCritical() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setEntropyChangeCritical(double entropyChangeCritical) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyChangeWarning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setExergyChangeWarning(double exergyChangeWarning) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExergyChangeCritical() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setExergyChangeCritical(double exergyChangeCritical) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinSafetyMarginWarning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setMinSafetyMarginWarning(double minSafetyMarginWarning) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinSafetyMarginCritical() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setMinSafetyMarginCritical(double minSafetyMarginCritical) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliefUtilisationWarning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setReliefUtilisationWarning(double reliefUtilisationWarning) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliefUtilisationCritical() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSafetyThresholds setReliefUtilisationCritical(double reliefUtilisationCritical) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
