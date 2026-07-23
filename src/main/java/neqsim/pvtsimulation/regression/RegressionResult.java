package neqsim.pvtsimulation.regression;

import java.util.List;
import java.util.Map;
import neqsim.thermo.system.SystemInterface;

/**
 * Result of a PVT regression optimization.
 *
 * <p>
 * Contains the tuned fluid, objective function values, optimized parameters, and uncertainty analysis.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class RegressionResult {

    private SystemInterface tunedFluid;

    private Map<ExperimentType, Double> objectiveValues;

    private List<RegressionParameterConfig> parameterConfigs;

    private UncertaintyAnalysis uncertainty;

    private double[] optimizedParameters;

    private double finalChiSquare;

    /**
     * Create a regression result.
     *
     * @param tunedFluid the tuned fluid
     * @param objectiveValues objective function values by experiment type
     * @param parameterConfigs parameter configurations
     * @param uncertainty uncertainty analysis
     * @param optimizedParameters optimized parameter values
     * @param finalChiSquare final chi-square value
     */
    public RegressionResult(SystemInterface tunedFluid, Map<ExperimentType, Double> objectiveValues, List<RegressionParameterConfig> parameterConfigs, UncertaintyAnalysis uncertainty, double[] optimizedParameters, double finalChiSquare) {
        this.tunedFluid = tunedFluid;
        this.objectiveValues = objectiveValues;
        this.parameterConfigs = parameterConfigs;
        this.uncertainty = uncertainty;
        this.optimizedParameters = optimizedParameters;
        this.finalChiSquare = finalChiSquare;
        // Update parameter configs with optimized values
        for (int i = 0; i < parameterConfigs.size() && i < optimizedParameters.length; i++) {
            parameterConfigs.get(i).setOptimizedValue(optimizedParameters[i]);
        }
    }

    public SystemInterface getTunedFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<ExperimentType, Double> getObjectiveValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalObjective() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getObjectiveValue(ExperimentType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<RegressionParameterConfig> getParameterConfigs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOptimizedValue(RegressionParameter parameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public UncertaintyAnalysis getUncertainty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getConfidenceInterval(RegressionParameter parameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalChiSquare() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAverageAbsoluteDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
