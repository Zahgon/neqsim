package neqsim.process.safety.rupture;

import com.google.gson.GsonBuilder;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Deterministic uncertainty and sensitivity runner for pipe fire-rupture studies.
 *
 * <p>
 * The runner perturbs a small set of high-impact inputs and records the rupture-time spread. It is a lightweight
 * screening tool for agentic handoffs; formal studies should replace the default perturbations with project-specific
 * uncertainty distributions and acceptance criteria.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class PipeFireRuptureUncertaintyRunner implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double timeStepSeconds;

    private final double maxTimeSeconds;

    private final boolean spreadsheetGasThermalMass;

    /**
     * Creates an uncertainty runner.
     *
     * @param timeStepSeconds calculation time step in seconds
     * @param maxTimeSeconds maximum simulation time in seconds
     * @param spreadsheetGasThermalMass true to include spreadsheet gas thermal mass
     */
    public PipeFireRuptureUncertaintyRunner(double timeStepSeconds, double maxTimeSeconds, boolean spreadsheetGasThermalMass) {
        validatePositive(timeStepSeconds, "timeStepSeconds");
        validatePositive(maxTimeSeconds, "maxTimeSeconds");
        this.timeStepSeconds = timeStepSeconds;
        this.maxTimeSeconds = maxTimeSeconds;
        this.spreadsheetGasThermalMass = spreadsheetGasThermalMass;
    }

    public UncertaintySummary run(PipeFireRuptureDataSource dataSource) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs one perturbation case.
     *
     * @param caseName case name
     * @param input perturbed input
     * @param scenario perturbed scenario
     * @param dataSource base data source
     * @return case result
     */
    private CaseResult runCase(String caseName, PipeFireRuptureInput input, PipeFireRuptureScenario scenario, PipeFireRuptureDataSource dataSource) {
        PipeFireRuptureResult result = PipeFireRuptureStudy.builder(input, dataSource.getMaterial(), scenario, dataSource.getPressureProfile()).timeStepSeconds(timeStepSeconds).maxTimeSeconds(maxTimeSeconds).spreadsheetGasThermalMass(spreadsheetGasThermalMass).build().run();
        return new CaseResult(caseName, result.getStatus().name(), result.getRuptureTimeSeconds(), result.getRupturePressureBarg());
    }

    /**
     * Scales nominal wall thickness.
     *
     * @param input base input
     * @param factor wall-thickness factor
     * @return perturbed input
     */
    private static PipeFireRuptureInput scaleWall(PipeFireRuptureInput input, double factor) {
        return input.toBuilder().nominalWallThickness(input.getNominalWallThicknessM() * factor, "m").build();
    }

    /**
     * Adds corrosion allowance.
     *
     * @param input base input
     * @param deltaM added allowance in m
     * @return perturbed input
     */
    private static PipeFireRuptureInput addCorrosionAllowance(PipeFireRuptureInput input, double deltaM) {
        double allowance = Math.max(0.0, input.getCorrosionAllowanceM() + deltaM);
        double maximumAllowance = Math.max(0.0, input.getNominalWallThicknessM() * 0.5);
        return input.toBuilder().corrosionAllowance(Math.min(allowance, maximumAllowance), "m").build();
    }

    /**
     * Shifts initial temperature.
     *
     * @param input base input
     * @param deltaC temperature shift in degrees Celsius
     * @return perturbed input
     */
    private static PipeFireRuptureInput shiftInitialTemperature(PipeFireRuptureInput input, double deltaC) {
        return input.toBuilder().initialTemperatureC(input.getInitialTemperatureC() + deltaC).build();
    }

    /**
     * Scales passive heat-flux factor.
     *
     * @param scenario base scenario
     * @param factor heat-flux factor multiplier
     * @return perturbed scenario
     */
    private static PipeFireRuptureScenario scaleHeatFlux(PipeFireRuptureScenario scenario, double factor) {
        double scaledFactor = Math.max(0.0, Math.min(1.0, scenario.getPassiveProtectionHeatFluxFactor() * factor));
        return scenario.withPassiveProtectionFactor(scaledFactor);
    }

    /**
     * Validates a positive value.
     *
     * @param value value to validate
     * @param name parameter name
     * @throws IllegalArgumentException if value is invalid
     */
    private static void validatePositive(double value, String name) {
        if (value <= 0.0 || Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(name + " must be positive and finite");
        }
    }

    /**
     * One uncertainty case result.
     */
    public static final class CaseResult implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String caseName;

        private final String status;

        private final double ruptureTimeSeconds;

        private final double rupturePressureBarg;

        /**
         * Creates a case result.
         *
         * @param caseName case name
         * @param status result status
         * @param ruptureTimeSeconds rupture time in seconds, or NaN
         * @param rupturePressureBarg rupture pressure in barg, or NaN
         */
        public CaseResult(String caseName, String status, double ruptureTimeSeconds, double rupturePressureBarg) {
            this.caseName = caseName == null ? "" : caseName;
            this.status = status == null ? "" : status;
            this.ruptureTimeSeconds = ruptureTimeSeconds;
            this.rupturePressureBarg = rupturePressureBarg;
        }

        public double getRuptureTimeSeconds() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Object> toMap() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Uncertainty summary for default perturbation cases.
     */
    public static final class UncertaintySummary implements Serializable {

        private static final long serialVersionUID = 1L;

        private final List<CaseResult> cases;

        private final String basis;

        /**
         * Creates an uncertainty summary.
         *
         * @param cases case result list
         * @param basis basis text
         */
        public UncertaintySummary(List<CaseResult> cases, String basis) {
            this.cases = Collections.unmodifiableList(new ArrayList<CaseResult>(cases));
            this.basis = basis == null ? "" : basis;
        }

        public List<CaseResult> getCases() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getP50RuptureTimeSeconds() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Object> toMap() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Calculates a finite rupture-time percentile.
         *
         * @param percentile percentile from 0 to 100
         * @return percentile value or NaN
         */
        private double percentile(double percentile) {
            List<Double> values = new ArrayList<Double>();
            for (CaseResult item : cases) {
                if (Double.isFinite(item.getRuptureTimeSeconds())) {
                    values.add(Double.valueOf(item.getRuptureTimeSeconds()));
                }
            }
            if (values.isEmpty()) {
                return Double.NaN;
            }
            Collections.sort(values, new Comparator<Double>() {

                @Override
                public int compare(Double first, Double second) {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }
            });
            double rank = Math.max(0.0, Math.min(100.0, percentile)) / 100.0 * (values.size() - 1);
            int lower = (int) Math.floor(rank);
            int upper = (int) Math.ceil(rank);
            if (lower == upper) {
                return values.get(lower).doubleValue();
            }
            double fraction = rank - lower;
            return values.get(lower).doubleValue() * (1.0 - fraction) + values.get(upper).doubleValue() * fraction;
        }
    }

    /**
     * Converts finite values to boxed values and non-finite values to null.
     *
     * @param value numeric value
     * @return boxed value or null
     */
    private static Object finiteOrNull(double value) {
        return Double.isFinite(value) ? Double.valueOf(value) : null;
    }
}
