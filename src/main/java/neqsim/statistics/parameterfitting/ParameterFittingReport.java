package neqsim.statistics.parameterfitting;

import java.io.IOException;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Lightweight serializable report for a completed parameter fitting study.
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ParameterFittingReport implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private final String studyName;

    private final String dataSetName;

    private final ExperimentType experimentType;

    private final ObjectiveFunctionType objectiveFunctionType;

    private final String[] parameterNames;

    private final double[] fittedParameters;

    private final double rootMeanSquareError;

    private final double meanAbsoluteError;

    private final double weightedRootMeanSquareError;

    private final double validationRootMeanSquareError;

    private final double reducedChiSquare;

    private final boolean converged;

    private final String convergenceReason;

    /**
     * Creates a fitting report from a completed study.
     *
     * @param study completed parameter fitting study
     * @throws IllegalArgumentException if the study has not been run
     */
    public ParameterFittingReport(ParameterFittingStudy study) {
        if (study == null || study.getResult() == null) {
            throw new IllegalArgumentException("study must have a completed result");
        }
        ParameterFittingStudy.Result result = study.getResult();
        ParameterFittingSpec spec = study.getSpec();
        this.studyName = spec == null ? study.getDataSet().getName() : spec.getName();
        this.dataSetName = study.getDataSet().getName();
        this.experimentType = spec == null ? ExperimentType.GENERIC : spec.getExperimentType();
        this.objectiveFunctionType = result.getObjectiveFunctionType();
        this.parameterNames = result.getParameterNames();
        this.fittedParameters = result.getFittedParameters();
        this.rootMeanSquareError = result.getRootMeanSquareError();
        this.meanAbsoluteError = result.getMeanAbsoluteError();
        this.weightedRootMeanSquareError = result.getWeightedRootMeanSquareError();
        this.validationRootMeanSquareError = result.getValidationRootMeanSquareError();
        this.reducedChiSquare = result.getReducedChiSquare();
        this.converged = result.isConverged();
        this.convergenceReason = result.getOptimizerResult().getConvergenceReason().name();
    }

    public String toJson() throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toMarkdown() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
