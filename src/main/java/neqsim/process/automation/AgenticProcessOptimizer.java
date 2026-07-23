package neqsim.process.automation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Closed-loop, derivative-free optimizer that drives a process simulation through the string-addressable
 * {@link ProcessAutomation#evaluate(Map, String, java.util.List)} primitive.
 *
 * <p>
 * This class is purpose-built for <strong>machine-learning and agentic workflows</strong>. Unlike the classic optimizer
 * classes in {@code neqsim.process.util.optimizer} (which take a {@code Function<double[], Double>} over an opaque
 * {@link neqsim.process.processmodel.ProcessSystem ProcessSystem}), {@code AgenticProcessOptimizer} works entirely in
 * terms of:
 * </p>
 * <ul>
 * <li><strong>Stable string addresses</strong> &mdash; decision variables, the objective, and constraints are all named
 * with dot-notation paths (or area-qualified paths for a {@link neqsim.process.processmodel.ProcessModel
 * ProcessModel}). No Java object navigation is required, so an LLM agent can construct a problem purely from
 * {@link ProcessAutomation#getAdjustableParametersJson()} output.</li>
 * <li><strong>A never-throwing, schema-versioned JSON contract</strong> &mdash; every trial is one gated
 * {@code evaluate()} call (apply setpoints &rarr; run to convergence &rarr; gate feasibility &rarr; read back
 * objectives). A malformed candidate degrades a single trial instead of crashing the loop, and {@link #optimize()}
 * itself never throws.</li>
 * <li><strong>A full, replayable trajectory</strong> &mdash; every evaluated point is logged with its setpoints,
 * read-backs, raw objective, penalty, feasibility, and minimized score. This is the (state, action, reward) tape that
 * offline reinforcement learning, surrogate-model fitting, and agent post-mortems consume.</li>
 * </ul>
 *
 * <p>
 * <strong>Algorithm.</strong> A bounded Nelder&ndash;Mead simplex search with deterministic random seeding. A process
 * flowsheet exposed through {@code evaluate()} is a noisy, feasibility-gated black box with no usable analytic
 * gradient, so a derivative-free method is the appropriate choice. Hard constraints are folded into the scalar score as
 * quadratic penalties, and any infeasible run (failed convergence or a failed unit) is pushed to the back of the
 * ordering with a large additive penalty while still being logged.
 * </p>
 *
 * <p>
 * <strong>ML / agentic readiness.</strong> Call {@link #getReadinessJson()} for a machine-readable self-assessment of
 * how this optimizer fits ML and agentic pipelines (deterministic seeding, never-throw guarantee, bounded action space,
 * reward shaping, trajectory logging, JSON I/O).
 * </p>
 *
 * <p>
 * <strong>Example.</strong>
 * </p>
 *
 * <pre>
 * ProcessAutomation auto = plant.getAutomation();
 * AgenticProcessOptimizer opt = auto.newOptimizer();
 * opt.addVariable("Separation::Oil Heater.outletTemperature", 45.0, 95.0, "C");
 * opt.minimize("Compression::Export Compressor.power", "kW");
 * opt.addConstraintLessOrEqual("Export Oil.RVP", 0.90, "bara", 1.0e4);
 * opt.setSeed(42).setMaxEvaluations(80);
 * AgenticProcessOptimizer.OptimizationResult result = opt.optimize();
 * String json = result.toJson();
 * </pre>
 *
 * @author NeqSim
 * @version 1.0
 */
public class AgenticProcessOptimizer implements Serializable {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Stable schema version for JSON produced by this optimizer.
     */
    public static final String SCHEMA_VERSION = "1.0";

    /**
     * Additive score penalty applied to any infeasible trial (failed run or failed unit).
     */
    private static final double INFEASIBLE_PENALTY = 1.0e9;

    /**
     * Additive score penalty applied when an objective or constraint read-back is unavailable.
     */
    private static final double MISSING_READBACK_PENALTY = 1.0e8;

    /**
     * Nelder&ndash;Mead reflection coefficient.
     */
    private static final double ALPHA = 1.0;

    /**
     * Nelder&ndash;Mead expansion coefficient.
     */
    private static final double GAMMA = 2.0;

    /**
     * Nelder&ndash;Mead contraction coefficient.
     */
    private static final double RHO = 0.5;

    /**
     * Nelder&ndash;Mead shrink coefficient.
     */
    private static final double SIGMA = 0.5;

    /**
     * Optimization sense for an address-based objective.
     */
    public enum Sense {

        /**
         * Minimize the objective read-back.
         */
        MINIMIZE,
        /**
         * Maximize the objective read-back.
         */
        MAXIMIZE
    }

    /**
     * Comparison direction for a hard inequality constraint.
     */
    public enum ConstraintType {

        /**
         * Constrain the read-back to be less than or equal to the limit.
         */
        LESS_OR_EQUAL,
        /**
         * Constrain the read-back to be greater than or equal to the limit.
         */
        GREATER_OR_EQUAL
    }

    /**
     * The automation facade that backs every trial.
     */
    private final transient ProcessAutomation automation;

    /**
     * Decision variables (degrees of freedom) in registration order.
     */
    private final List<DecisionVariable> variables = new ArrayList<DecisionVariable>();

    /**
     * Hard inequality constraints folded into the score as penalties.
     */
    private final List<Constraint> constraints = new ArrayList<Constraint>();

    /**
     * Extra addresses (with units) read every trial and exposed to custom objective functions.
     */
    private final Map<String, String> watches = new LinkedHashMap<String, String>();

    /**
     * Address of the objective read-back (mode A); {@code null} when a custom function is used.
     */
    private String objectiveAddress = null;

    /**
     * Unit for the objective read-back.
     */
    private String objectiveUnit = null;

    /**
     * Sense applied to the objective read-back.
     */
    private Sense objectiveSense = Sense.MINIMIZE;

    /**
     * Custom objective function (mode B): receives a map of {@code address -> value} (decision variables, constraint
     * read-backs and watches) and returns a scalar cost to MINIMIZE. When set, it overrides the address-based objective.
     */
    private transient Function<Map<String, Double>, Double> objectiveFunction = null;

    /**
     * Approximate maximum number of {@code evaluate()} calls.
     */
    private int maxEvaluations = 100;

    /**
     * Inner convergence iteration cap passed to {@code evaluate()}.
     */
    private int innerMaxIterations = 30;

    /**
     * Inner convergence tolerance passed to {@code evaluate()}.
     */
    private double innerTolerance = 5.0e-3;

    /**
     * Relative simplex-size tolerance used to declare convergence of the outer search.
     */
    private double convergenceTolerance = 1.0e-3;

    /**
     * Seed for the deterministic random number generator used for seeding the simplex.
     */
    private long seed = 42L;

    /**
     * Running evaluation counter.
     */
    private transient int evaluations = 0;

    /**
     * Best feasible trial found so far (or null if none feasible).
     */
    private transient Trial bestFeasible = null;

    /**
     * Best (lowest-score) trial found so far regardless of feasibility.
     */
    private transient Trial bestOverall = null;

    /**
     * Recorded trajectory of every evaluated point.
     */
    private transient List<Trial> trajectory = new ArrayList<Trial>();

    /**
     * Creates an optimizer bound to an automation facade.
     *
     * @param automation the automation facade wrapping the process to optimize; must not be null
     * @throws IllegalArgumentException if {@code automation} is null
     */
    public AgenticProcessOptimizer(ProcessAutomation automation) {
        if (automation == null) {
            throw new IllegalArgumentException("automation must not be null");
        }
        this.automation = automation;
    }

    public AgenticProcessOptimizer addVariable(String address, double lowerBound, double upperBound, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int useAdjustableParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer minimize(String address, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer maximize(String address, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer setObjective(String address, Sense sense, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer setObjectiveFunction(Function<Map<String, Double>, Double> objectiveFunction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer addConstraintLessOrEqual(String address, double limit, String unit, double penaltyWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer addConstraintGreaterOrEqual(String address, double limit, String unit, double penaltyWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer addConstraint(String address, ConstraintType type, double limit, String unit, double penaltyWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer addWatch(String address, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer setMaxEvaluations(int maxEvaluations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer setInnerConvergence(int innerMaxIterations, double innerTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer setConvergenceTolerance(double convergenceTolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AgenticProcessOptimizer setSeed(long seed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OptimizationResult optimize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String optimizeToJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Executes the bounded Nelder&ndash;Mead search. Mutates {@link #bestFeasible}, {@link #bestOverall},
     * {@link #trajectory} and {@link #evaluations}.
     */
    private void runNelderMead() {
        int n = variables.size();
        double[] lo = new double[n];
        double[] hi = new double[n];
        for (int i = 0; i < n; i++) {
            lo[i] = variables.get(i).lowerBound;
            hi[i] = variables.get(i).upperBound;
        }
        Random rng = new Random(seed);
        // Random seeding: sample a fraction of the budget, keep the best start.
        int nSeeds = Math.max(1, Math.min(2 * n + 1, maxEvaluations / 3));
        double[] start = new double[n];
        for (int i = 0; i < n; i++) {
            start[i] = 0.5 * (lo[i] + hi[i]);
        }
        double startScore = score(start);
        for (int s = 1; s < nSeeds && evaluations < maxEvaluations; s++) {
            double[] cand = new double[n];
            for (int i = 0; i < n; i++) {
                cand[i] = lo[i] + rng.nextDouble() * (hi[i] - lo[i]);
            }
            double candScore = score(cand);
            if (candScore < startScore) {
                startScore = candScore;
                start = cand;
            }
        }
        // Build the initial simplex (n + 1 vertices).
        double[][] simplex = new double[n + 1][n];
        double[] fvals = new double[n + 1];
        simplex[0] = start.clone();
        fvals[0] = startScore;
        for (int i = 0; i < n; i++) {
            double[] v = start.clone();
            double range = hi[i] - lo[i];
            double step = 0.05 * range;
            if (v[i] + step <= hi[i]) {
                v[i] = v[i] + step;
            } else {
                v[i] = v[i] - step;
            }
            clamp(v, lo, hi);
            simplex[i + 1] = v;
            fvals[i + 1] = evaluations < maxEvaluations ? score(v) : startScore;
        }
        // Outer Nelder-Mead loop.
        while (evaluations < maxEvaluations) {
            sortSimplex(simplex, fvals);
            if (simplexSize(simplex, lo, hi) < convergenceTolerance) {
                break;
            }
            double[] centroid = centroidExcludingWorst(simplex);
            double[] worst = simplex[n];
            double fWorst = fvals[n];
            double fSecondWorst = fvals[n - 1];
            double fBest = fvals[0];
            // Reflection
            double[] xr = combine(centroid, worst, ALPHA);
            clamp(xr, lo, hi);
            double fr = score(xr);
            if (fr < fBest) {
                // Expansion
                if (evaluations < maxEvaluations) {
                    double[] xe = combine(centroid, xr, GAMMA - 1.0);
                    clamp(xe, lo, hi);
                    double fe = score(xe);
                    if (fe < fr) {
                        simplex[n] = xe;
                        fvals[n] = fe;
                    } else {
                        simplex[n] = xr;
                        fvals[n] = fr;
                    }
                } else {
                    simplex[n] = xr;
                    fvals[n] = fr;
                }
            } else if (fr < fSecondWorst) {
                simplex[n] = xr;
                fvals[n] = fr;
            } else {
                // Contraction toward the better of (worst, reflection)
                boolean outside = fr < fWorst;
                double[] target = outside ? xr : worst;
                double[] xc = combine(centroid, target, RHO);
                clamp(xc, lo, hi);
                double fc = evaluations < maxEvaluations ? score(xc) : fWorst;
                double fCompare = outside ? fr : fWorst;
                if (fc < fCompare) {
                    simplex[n] = xc;
                    fvals[n] = fc;
                } else {
                    // Shrink toward the best vertex.
                    double[] xBest = simplex[0];
                    for (int i = 1; i <= n && evaluations < maxEvaluations; i++) {
                        double[] v = new double[n];
                        for (int j = 0; j < n; j++) {
                            v[j] = xBest[j] + SIGMA * (simplex[i][j] - xBest[j]);
                        }
                        clamp(v, lo, hi);
                        simplex[i] = v;
                        fvals[i] = score(v);
                    }
                }
            }
        }
    }

    /**
     * Evaluates one candidate point: applies setpoints, runs the gated convergence step, reads back the objective and
     * constraints, computes the minimized score, logs a {@link Trial}, and updates the best-feasible / best-overall
     * trackers. Never throws.
     *
     * @param x the candidate decision-variable vector (assumed already within bounds)
     * @return the minimized scalar score for {@code x}
     */
    private double score(double[] x) {
        evaluations++;
        Trial trial = new Trial();
        trial.index = evaluations;
        // 1) Apply decision variables, each in its own unit; track rejections.
        boolean anyRejected = false;
        Map<String, Double> decisionMap = new LinkedHashMap<String, Double>();
        for (int i = 0; i < variables.size(); i++) {
            DecisionVariable dv = variables.get(i);
            trial.setpoints.put(dv.address, x[i]);
            decisionMap.put(dv.address, x[i]);
            try {
                automation.setVariableValue(dv.address, x[i], dv.unit);
            } catch (RuntimeException ex) {
                anyRejected = true;
                trial.rejected.put(dv.address, ex.getMessage());
            }
        }
        // 2) Gated run (apply no extra setpoints, no bulk read-back here).
        boolean runFeasible;
        try {
            String runJson = automation.evaluate(EMPTY_SETPOINTS, null, EMPTY_READBACKS, null, innerMaxIterations, innerTolerance);
            JsonObject root = JsonParser.parseString(runJson).getAsJsonObject();
            runFeasible = root.has("feasible") && root.get("feasible").getAsBoolean();
            if (root.has("iterations") && !root.get("iterations").isJsonNull()) {
                trial.iterations = root.get("iterations").getAsInt();
            }
        } catch (RuntimeException ex) {
            runFeasible = false;
            trial.rejected.put("__run__", ex.getMessage());
        }
        trial.runFeasible = runFeasible && !anyRejected;
        // 3) Read objective and constraint values, each in its own unit.
        double penalty = 0.0;
        boolean missingReadback = false;
        boolean constraintsOk = true;
        Map<String, Double> readMap = new LinkedHashMap<String, Double>(decisionMap);
        for (Constraint c : constraints) {
            Double v = readSafe(c.address, c.unit);
            if (v == null) {
                missingReadback = true;
                constraintsOk = false;
                penalty += MISSING_READBACK_PENALTY;
                continue;
            }
            trial.readbacks.put(c.address, v);
            readMap.put(c.address, v);
            double violation = c.violation(v.doubleValue());
            if (violation > 0.0) {
                constraintsOk = false;
                penalty += c.penaltyWeight * violation * violation;
            }
        }
        for (Map.Entry<String, String> w : watches.entrySet()) {
            Double v = readSafe(w.getKey(), w.getValue());
            if (v != null) {
                trial.readbacks.put(w.getKey(), v);
                readMap.put(w.getKey(), v);
            }
        }
        // 4) Objective.
        double objective;
        double signedObjective;
        if (objectiveFunction != null) {
            Double fnVal;
            try {
                fnVal = objectiveFunction.apply(readMap);
            } catch (RuntimeException ex) {
                fnVal = null;
            }
            if (fnVal == null || fnVal.isNaN() || fnVal.isInfinite()) {
                objective = Double.NaN;
                signedObjective = MISSING_READBACK_PENALTY;
                missingReadback = true;
            } else {
                objective = fnVal.doubleValue();
                signedObjective = objective;
            }
        } else {
            Double v = readSafe(objectiveAddress, objectiveUnit);
            if (v == null) {
                objective = Double.NaN;
                signedObjective = MISSING_READBACK_PENALTY;
                missingReadback = true;
            } else {
                trial.readbacks.put(objectiveAddress, v);
                objective = v.doubleValue();
                signedObjective = objectiveSense == Sense.MAXIMIZE ? -objective : objective;
            }
        }
        double score = signedObjective + penalty;
        if (!trial.runFeasible) {
            score += INFEASIBLE_PENALTY;
        }
        if (missingReadback) {
            score += MISSING_READBACK_PENALTY;
        }
        trial.objective = objective;
        trial.penalty = penalty;
        trial.score = score;
        trial.feasible = trial.runFeasible && constraintsOk && !missingReadback;
        trajectory.add(trial);
        if (bestOverall == null || trial.score < bestOverall.score) {
            bestOverall = trial;
        }
        if (trial.feasible && (bestFeasible == null || trial.objective < bestFeasible.objective || (objectiveSense == Sense.MAXIMIZE && objectiveFunction == null && trial.objective > bestFeasible.objective))) {
            // For MAXIMIZE the lower score already corresponds to higher objective, so compare scores.
            if (bestFeasible == null || trial.score < bestFeasible.score) {
                bestFeasible = trial;
            }
        }
        return score;
    }

    /**
     * Reads a variable, returning {@code null} instead of throwing on any failure.
     *
     * @param address the address to read
     * @param unit the unit, or null for the default
     * @return the value, or null if the read failed or was non-finite
     */
    private Double readSafe(String address, String unit) {
        try {
            double v = automation.getVariableValue(address, unit);
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                return null;
            }
            return Double.valueOf(v);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    /**
     * Empty setpoint map reused by {@link #score(double[])}.
     */
    private static final Map<String, Double> EMPTY_SETPOINTS = java.util.Collections.unmodifiableMap(new LinkedHashMap<String, Double>());

    /**
     * Empty read-back list reused by {@link #score(double[])}.
     */
    private static final List<String> EMPTY_READBACKS = java.util.Collections.unmodifiableList(new ArrayList<String>());

    /**
     * Clamps each component of {@code x} to its bounds in place.
     *
     * @param x the vector to clamp
     * @param lo lower bounds
     * @param hi upper bounds
     */
    private static void clamp(double[] x, double[] lo, double[] hi) {
        for (int i = 0; i < x.length; i++) {
            if (x[i] < lo[i]) {
                x[i] = lo[i];
            } else if (x[i] > hi[i]) {
                x[i] = hi[i];
            }
        }
    }

    /**
     * Returns {@code base + coeff * (base - other)} component-wise (reflection/contraction helper).
     *
     * @param base the base vector (typically the centroid)
     * @param other the vector reflected/contracted relative to {@code base}
     * @param coeff the coefficient
     * @return a new combined vector
     */
    private static double[] combine(double[] base, double[] other, double coeff) {
        double[] out = new double[base.length];
        for (int i = 0; i < base.length; i++) {
            out[i] = base[i] + coeff * (base[i] - other[i]);
        }
        return out;
    }

    /**
     * Sorts simplex vertices (and their scores) in ascending score order using a simple insertion sort, which is adequate
     * for the small {@code n + 1} vertex count.
     *
     * @param simplex the simplex vertices, mutated in place
     * @param fvals the matching scores, mutated in place
     */
    private static void sortSimplex(double[][] simplex, double[] fvals) {
        for (int i = 1; i < fvals.length; i++) {
            double key = fvals[i];
            double[] keyV = simplex[i];
            int j = i - 1;
            while (j >= 0 && fvals[j] > key) {
                fvals[j + 1] = fvals[j];
                simplex[j + 1] = simplex[j];
                j--;
            }
            fvals[j + 1] = key;
            simplex[j + 1] = keyV;
        }
    }

    /**
     * Computes the centroid of all simplex vertices except the worst (last) one.
     *
     * @param simplex the sorted simplex
     * @return the centroid vector
     */
    private static double[] centroidExcludingWorst(double[][] simplex) {
        int n = simplex[0].length;
        double[] c = new double[n];
        for (int i = 0; i < simplex.length - 1; i++) {
            for (int j = 0; j < n; j++) {
                c[j] += simplex[i][j];
            }
        }
        for (int j = 0; j < n; j++) {
            c[j] /= (simplex.length - 1);
        }
        return c;
    }

    /**
     * Computes a relative measure of simplex size: the maximum per-dimension vertex spread divided by the per-dimension
     * bound range, maximized over dimensions.
     *
     * @param simplex the simplex vertices
     * @param lo lower bounds
     * @param hi upper bounds
     * @return the relative simplex size
     */
    private static double simplexSize(double[][] simplex, double[] lo, double[] hi) {
        int n = simplex[0].length;
        double maxRel = 0.0;
        for (int j = 0; j < n; j++) {
            double min = simplex[0][j];
            double max = simplex[0][j];
            for (int i = 1; i < simplex.length; i++) {
                if (simplex[i][j] < min) {
                    min = simplex[i][j];
                }
                if (simplex[i][j] > max) {
                    max = simplex[i][j];
                }
            }
            double range = hi[j] - lo[j];
            double rel = range > 0.0 ? (max - min) / range : 0.0;
            if (rel > maxRel) {
                maxRel = rel;
            }
        }
        return maxRel;
    }

    public String getReadinessJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builds a single capability rating JSON object.
     *
     * @param name the capability name
     * @param level the rating level ("full", "partial" or "none")
     * @param note a short rationale
     * @return the rating JSON object
     */
    private static JsonObject rating(String name, String level, String note) {
        JsonObject o = new JsonObject();
        o.addProperty("capability", name);
        o.addProperty("level", level);
        o.addProperty("note", note);
        return o;
    }

    /**
     * Immutable descriptor of a bounded decision variable.
     */
    public static final class DecisionVariable implements Serializable {

        /**
         * Serialization id.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Dot-notation address of the writable input.
         */
        private final String address;

        /**
         * Inclusive lower bound.
         */
        private final double lowerBound;

        /**
         * Inclusive upper bound.
         */
        private final double upperBound;

        /**
         * Unit applied when writing, or null for the default.
         */
        private final String unit;

        /**
         * Creates a decision variable.
         *
         * @param address dot-notation address
         * @param lowerBound inclusive lower bound
         * @param upperBound inclusive upper bound
         * @param unit unit or null
         */
        DecisionVariable(String address, double lowerBound, double upperBound, String unit) {
            this.address = address;
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
            this.unit = unit;
        }

        public String getAddress() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLowerBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getUpperBound() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Immutable descriptor of a hard inequality constraint.
     */
    public static final class Constraint implements Serializable {

        /**
         * Serialization id.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Dot-notation address of the constrained read-back.
         */
        private final String address;

        /**
         * Comparison direction.
         */
        private final ConstraintType type;

        /**
         * The limit value.
         */
        private final double limit;

        /**
         * Unit for the read-back, or null for the default.
         */
        private final String unit;

        /**
         * Non-negative penalty weight multiplying the squared violation.
         */
        private final double penaltyWeight;

        /**
         * Creates a constraint.
         *
         * @param address dot-notation address
         * @param type comparison direction
         * @param limit the limit value
         * @param unit unit or null
         * @param penaltyWeight non-negative penalty weight
         */
        Constraint(String address, ConstraintType type, double limit, String unit, double penaltyWeight) {
            this.address = address;
            this.type = type;
            this.limit = limit;
            this.unit = unit;
            this.penaltyWeight = penaltyWeight;
        }

        double violation(double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getAddress() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ConstraintType getType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getLimit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPenaltyWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Record of one evaluated candidate point: the (state, action, reward) tuple consumed by ML and agentic
     * post-processing.
     */
    public static final class Trial implements Serializable {

        /**
         * Serialization id.
         */
        private static final long serialVersionUID = 1L;

        /**
         * 1-based evaluation index.
         */
        private int index;

        /**
         * Applied decision-variable setpoints (address &rarr; value).
         */
        private final Map<String, Double> setpoints = new LinkedHashMap<String, Double>();

        /**
         * Read-back values (address &rarr; value).
         */
        private final Map<String, Double> readbacks = new LinkedHashMap<String, Double>();

        /**
         * Per-address rejection reasons, if any.
         */
        private final Map<String, String> rejected = new LinkedHashMap<String, String>();

        /**
         * Raw objective value (sense not applied).
         */
        private double objective = Double.NaN;

        /**
         * Total constraint penalty added to the score.
         */
        private double penalty = 0.0;

        /**
         * Minimized scalar score.
         */
        private double score = Double.NaN;

        /**
         * True when the gated run converged and no setpoint was rejected.
         */
        private boolean runFeasible;

        /**
         * True when the run is feasible and all constraints are satisfied.
         */
        private boolean feasible;

        /**
         * Inner convergence iterations reported by evaluate().
         */
        private int iterations = -1;

        public int getIndex() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getSetpoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getReadbacks() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getObjective() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getScore() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        JsonObject toJsonObject() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Outcome of an optimization run, including the best point and the full trajectory.
     */
    public static final class OptimizationResult implements Serializable {

        /**
         * Serialization id.
         */
        private static final long serialVersionUID = 1L;

        /**
         * True when at least one point was evaluated successfully.
         */
        private boolean success;

        /**
         * True when a feasible optimum was found.
         */
        private boolean feasible;

        /**
         * Human-readable status message.
         */
        private String message = "";

        /**
         * Number of objective evaluations performed.
         */
        private int evaluations;

        /**
         * Best decision-variable setpoints (address &rarr; value).
         */
        private Map<String, Double> bestSetpoints = new LinkedHashMap<String, Double>();

        /**
         * Read-backs at the best point.
         */
        private Map<String, Double> bestReadbacks = new LinkedHashMap<String, Double>();

        /**
         * Raw objective value at the best point.
         */
        private double bestObjective = Double.NaN;

        /**
         * Minimized score at the best point.
         */
        private double bestScore = Double.NaN;

        /**
         * Full trajectory of evaluated points.
         */
        private List<Trial> trajectory = new ArrayList<Trial>();

        public boolean isSuccess() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getMessage() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getEvaluations() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getBestSetpoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getBestReadbacks() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBestObjective() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBestScore() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Trial> getTrajectory() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Adds a numeric property, writing JSON null for non-finite values.
     *
     * @param o the target object
     * @param key the property name
     * @param value the value
     */
    private static void addNumber(JsonObject o, String key, double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            o.add(key, com.google.gson.JsonNull.INSTANCE);
        } else {
            o.addProperty(key, value);
        }
    }

    /**
     * Serializes a string-to-double map to a JSON object, writing JSON null for non-finite values.
     *
     * @param map the map to serialize
     * @return the JSON object
     */
    private static JsonObject mapToJson(Map<String, Double> map) {
        JsonObject o = new JsonObject();
        for (Map.Entry<String, Double> e : map.entrySet()) {
            addNumber(o, e.getKey(), e.getValue() == null ? Double.NaN : e.getValue().doubleValue());
        }
        return o;
    }

    public Set<String> getReadbackAddresses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<DecisionVariable> getVariables() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Constraint> getConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getVariableAddresses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
