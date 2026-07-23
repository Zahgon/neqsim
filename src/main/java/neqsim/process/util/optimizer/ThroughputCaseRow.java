package neqsim.process.util.optimizer;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One evaluated case in a process-model throughput-to-bottleneck study.
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ThroughputCaseRow implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Case sequence number.
     */
    private final int caseNumber;

    /**
     * Scalar throughput multiplier used for this case.
     */
    private final double throughputMultiplier;

    /**
     * Producer multipliers used for this case.
     */
    private final Map<String, Double> producerMultipliers;

    /**
     * Raw objective value reported by the evaluator.
     */
    private final double objectiveValue;

    /**
     * Feasibility flag.
     */
    private final boolean feasible;

    /**
     * Simulation convergence flag.
     */
    private final boolean simulationConverged;

    /**
     * Active bottleneck area name.
     */
    private final String activeArea;

    /**
     * Active bottleneck equipment name.
     */
    private final String activeEquipment;

    /**
     * Active bottleneck constraint name.
     */
    private final String activeConstraint;

    /**
     * Active bottleneck utilization.
     */
    private final double utilization;

    /**
     * Current bottleneck load.
     */
    private final double currentValue;

    /**
     * Bottleneck design value.
     */
    private final double designValue;

    /**
     * Remaining capacity in engineering units.
     */
    private final double capacityMargin;

    /**
     * Remaining utilization margin.
     */
    private final double utilizationMargin;

    /**
     * Bottleneck unit.
     */
    private final String unit;

    /**
     * Error message if the case failed.
     */
    private final String errorMessage;

    /**
     * Evaluation wall-clock time in milliseconds.
     */
    private final long evaluationTimeMs;

    /**
     * Creates a throughput case row.
     *
     * @param caseNumber case sequence number
     * @param throughputMultiplier scalar throughput multiplier
     * @param producerMultipliers producer multipliers used in the case
     * @param objectiveValue raw objective value
     * @param feasible true when all hard constraints are satisfied
     * @param simulationConverged true when the model converged
     * @param activeArea active bottleneck area name
     * @param activeEquipment active bottleneck equipment name
     * @param activeConstraint active bottleneck constraint name
     * @param utilization active bottleneck utilization
     * @param currentValue current bottleneck load
     * @param designValue bottleneck design value
     * @param capacityMargin remaining capacity in engineering units
     * @param utilizationMargin remaining utilization margin
     * @param unit bottleneck unit
     * @param errorMessage error message if the case failed
     * @param evaluationTimeMs evaluation wall-clock time in milliseconds
     */
    public ThroughputCaseRow(int caseNumber, double throughputMultiplier, Map<String, Double> producerMultipliers, double objectiveValue, boolean feasible, boolean simulationConverged, String activeArea, String activeEquipment, String activeConstraint, double utilization, double currentValue, double designValue, double capacityMargin, double utilizationMargin, String unit, String errorMessage, long evaluationTimeMs) {
        this.caseNumber = caseNumber;
        this.throughputMultiplier = throughputMultiplier;
        this.producerMultipliers = new LinkedHashMap<String, Double>(producerMultipliers);
        this.objectiveValue = objectiveValue;
        this.feasible = feasible;
        this.simulationConverged = simulationConverged;
        this.activeArea = activeArea;
        this.activeEquipment = activeEquipment;
        this.activeConstraint = activeConstraint;
        this.utilization = utilization;
        this.currentValue = currentValue;
        this.designValue = designValue;
        this.capacityMargin = capacityMargin;
        this.utilizationMargin = utilizationMargin;
        this.unit = unit;
        this.errorMessage = errorMessage;
        this.evaluationTimeMs = evaluationTimeMs;
    }

    public static ThroughputCaseRow fromEvaluation(int caseNumber, double throughputMultiplier, Map<String, Double> producerMultipliers, ProcessModelSimulationEvaluator.EvaluationResult evaluation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getCaseNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThroughputMultiplier() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getProducerMultipliers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getObjectiveValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFeasible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSimulationConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getActiveArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getActiveEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getActiveConstraint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCurrentValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCapacityMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUtilizationMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getErrorMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getEvaluationTimeMs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
