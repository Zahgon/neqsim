package neqsim.process.equipment.distillation;

/**
 * Immutable summary of a distillation column solve.
 *
 * <p>
 * The result captures convergence metrics immediately after a solver strategy completes. It is an internal boundary
 * object used by {@link ColumnSolver}; public callers should continue to use the existing metric getters on
 * {@link DistillationColumn}.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
final class ColumnSolveResult {

    /**
     * Solver used for the run.
     */
    private final DistillationColumn.SolverType solverType;

    /**
     * Whether the column satisfies its convergence contract.
     */
    private final boolean solved;

    /**
     * Number of outer iterations run by the solver.
     */
    private final int iterationCount;

    /**
     * Latest temperature residual in Kelvin.
     */
    private final double temperatureResidual;

    /**
     * Latest relative mass residual.
     */
    private final double massResidual;

    /**
     * Latest relative energy residual.
     */
    private final double energyResidual;

    /**
     * Latest MESH residual infinity norm.
     */
    private final double meshResidualNorm;

    /**
     * Latest product-draw residual infinity norm.
     */
    private final double productDrawResidualNorm;

    /**
     * Solver wall time in seconds.
     */
    private final double solveTimeSeconds;

    /**
     * Create a solve result.
     *
     * @param solverType solver used for the run
     * @param solved whether the column satisfies its convergence contract
     * @param iterationCount number of iterations used
     * @param temperatureResidual latest temperature residual in Kelvin
     * @param massResidual latest relative mass residual
     * @param energyResidual latest relative energy residual
     * @param meshResidualNorm latest MESH residual infinity norm
     * @param productDrawResidualNorm latest product-draw residual infinity norm
     * @param solveTimeSeconds solver wall time in seconds
     */
    private ColumnSolveResult(DistillationColumn.SolverType solverType, boolean solved, int iterationCount, double temperatureResidual, double massResidual, double energyResidual, double meshResidualNorm, double productDrawResidualNorm, double solveTimeSeconds) {
        this.solverType = solverType;
        this.solved = solved;
        this.iterationCount = iterationCount;
        this.temperatureResidual = temperatureResidual;
        this.massResidual = massResidual;
        this.energyResidual = energyResidual;
        this.meshResidualNorm = meshResidualNorm;
        this.productDrawResidualNorm = productDrawResidualNorm;
        this.solveTimeSeconds = solveTimeSeconds;
    }

    static ColumnSolveResult from(DistillationColumn column, DistillationColumn.SolverType solverType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    DistillationColumn.SolverType getSolverType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    boolean isSolved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    int getIterationCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double getTemperatureResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double getMassResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double getEnergyResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double getMeshResidualNorm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double getProductDrawResidualNorm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double getSolveTimeSeconds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
