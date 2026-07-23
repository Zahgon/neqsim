package neqsim.process.safety.processsafetysystem;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Result from NORSOK S-001 Clause 10.4.7 secondary pressure protection screening.
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class S001SecondaryPressureProtectionResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final double maximumEventPressureBara;

    private final double designPressureBara;

    private final double testPressureBara;

    private final double demandFrequencyPerYear;

    private final double targetFrequencyPerYear;

    private final boolean pressureBasisComplete;

    private final boolean testPressureValid;

    private final boolean pressureWithinTestPressure;

    private final boolean frequencyConfigured;

    private final boolean frequencyCriterionMet;

    private final boolean leakageAssessed;

    private final boolean leakageRoutedSafe;

    private final boolean proofTestConfigured;

    private final boolean proofTestCriterionMet;

    private final boolean acceptable;

    /**
     * Creates a secondary pressure protection result.
     *
     * @param maximumEventPressureBara maximum event pressure in bara
     * @param designPressureBara design pressure in bara
     * @param testPressureBara pressure test pressure in bara
     * @param demandFrequencyPerYear demand frequency per year
     * @param targetFrequencyPerYear target frequency per year
     * @param pressureBasisComplete true when pressure basis is complete
     * @param testPressureValid true when test pressure is at least design pressure
     * @param pressureWithinTestPressure true when event pressure is no higher than test pressure
     * @param frequencyConfigured true when demand and target frequencies are configured
     * @param frequencyCriterionMet true when demand frequency is at or below target
     * @param leakageAssessed true when leakage has been assessed
     * @param leakageRoutedSafe true when leakage is routed to a safe location
     * @param proofTestConfigured true when proof-test interval is configured
     * @param proofTestCriterionMet true when proof-test interval is acceptable
     * @param acceptable true when all configured criteria are acceptable
     */
    public S001SecondaryPressureProtectionResult(double maximumEventPressureBara, double designPressureBara, double testPressureBara, double demandFrequencyPerYear, double targetFrequencyPerYear, boolean pressureBasisComplete, boolean testPressureValid, boolean pressureWithinTestPressure, boolean frequencyConfigured, boolean frequencyCriterionMet, boolean leakageAssessed, boolean leakageRoutedSafe, boolean proofTestConfigured, boolean proofTestCriterionMet, boolean acceptable) {
        this.maximumEventPressureBara = maximumEventPressureBara;
        this.designPressureBara = designPressureBara;
        this.testPressureBara = testPressureBara;
        this.demandFrequencyPerYear = demandFrequencyPerYear;
        this.targetFrequencyPerYear = targetFrequencyPerYear;
        this.pressureBasisComplete = pressureBasisComplete;
        this.testPressureValid = testPressureValid;
        this.pressureWithinTestPressure = pressureWithinTestPressure;
        this.frequencyConfigured = frequencyConfigured;
        this.frequencyCriterionMet = frequencyCriterionMet;
        this.leakageAssessed = leakageAssessed;
        this.leakageRoutedSafe = leakageRoutedSafe;
        this.proofTestConfigured = proofTestConfigured;
        this.proofTestCriterionMet = proofTestCriterionMet;
        this.acceptable = acceptable;
    }

    public boolean isPressureBasisComplete() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPressureWithinTestPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFrequencyConfigured() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFrequencyCriterionMet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isLeakageBasisAcceptable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProofTestCriterionMet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAcceptable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
