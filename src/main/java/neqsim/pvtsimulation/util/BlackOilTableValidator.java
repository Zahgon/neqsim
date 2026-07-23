package neqsim.pvtsimulation.util;

/**
 * Utility class for validating black-oil PVT tables per Whitson wiki guidelines.
 *
 * <p>
 * Black-oil tables (Bo, Rs, Bg, μo, μg) must satisfy certain physical constraints for valid reservoir simulation. This
 * class provides validation methods to ensure table consistency.
 * </p>
 *
 * <p>
 * Reference: Whitson wiki (https://wiki.whitson.com/bopvt/black_oil/)
 * </p>
 *
 * <h2>Key Validation Criteria:</h2>
 * <ul>
 * <li><b>Bo</b> - Must decrease monotonically below bubble point</li>
 * <li><b>Rs</b> - Must decrease monotonically below bubble point</li>
 * <li><b>Bg</b> - Must increase monotonically with decreasing pressure</li>
 * <li><b>μo</b> - Must increase with decreasing pressure (more gas liberated)</li>
 * <li><b>μg</b> - Should increase with decreasing pressure</li>
 * </ul>
 *
 * <h2>Usage Example:</h2>
 *
 * <pre>
 * {@code
 * double[] pressures = { 300, 250, 200, 150, 100 };
 * double[] Bo = { 1.45, 1.40, 1.35, 1.30, 1.25 };
 * double[] Rs = { 200, 170, 140, 110, 80 };
 *
 * ValidationResult result = BlackOilTableValidator.validate(pressures, Bo, Rs, null, null, null);
 * System.out.println(result.isValid());
 * System.out.println(result.getReport());
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public final class BlackOilTableValidator {

    /**
     * Maximum allowed deviation before warning (5%).
     */
    private static final double WARNING_THRESHOLD = 0.05;

    /**
     * Maximum allowed deviation before failure (10%).
     */
    private static final double FAILURE_THRESHOLD = 0.10;

    /**
     * Private constructor to prevent instantiation.
     */
    private BlackOilTableValidator() {
    }

    public static ValidationResult validate(double[] pressures, double[] Bo, double[] Rs, double[] Bg, double[] oilViscosity, double[] gasViscosity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Validate Bo array for monotonicity and physical bounds.
     */
    private static void validateBoArray(double[] pressures, double[] Bo, ValidationResult result) {
        // Check for positive values
        for (int i = 0; i < Bo.length; i++) {
            if (Bo[i] <= 0) {
                result.addError(String.format("Bo[%d] = %.4f is non-positive at P = %.2f bar", i, Bo[i], pressures[i]));
            }
            if (Bo[i] < 1.0) {
                result.addWarning(String.format("Bo[%d] = %.4f is less than 1.0 at P = %.2f bar", i, Bo[i], pressures[i]));
            }
        }
        // Check monotonicity (Bo should decrease with decreasing pressure)
        int nonMonotonic = countMonotonicityViolations(pressures, Bo, true);
        if (nonMonotonic > 0) {
            result.addError(String.format("Bo has %d non-monotonic points (should decrease with pressure)", nonMonotonic));
        } else {
            result.addInfo("Bo monotonicity: PASS");
        }
    }

    /**
     * Validate Rs array for monotonicity and physical bounds.
     */
    private static void validateRsArray(double[] pressures, double[] Rs, ValidationResult result) {
        // Check for non-negative values
        for (int i = 0; i < Rs.length; i++) {
            if (Rs[i] < 0) {
                result.addError(String.format("Rs[%d] = %.4f is negative at P = %.2f bar", i, Rs[i], pressures[i]));
            }
        }
        // Rs at lowest pressure should approach zero (for DLE going to stock-tank)
        int lastIdx = Rs.length - 1;
        if (pressures[lastIdx] < 2.0 && Rs[lastIdx] > 1.0) {
            result.addWarning(String.format("Rs = %.2f at P = %.2f bar; expected near zero at stock-tank conditions", Rs[lastIdx], pressures[lastIdx]));
        }
        // Check monotonicity (Rs should decrease with decreasing pressure)
        int nonMonotonic = countMonotonicityViolations(pressures, Rs, true);
        if (nonMonotonic > 0) {
            result.addError(String.format("Rs has %d non-monotonic points (should decrease with pressure)", nonMonotonic));
        } else {
            result.addInfo("Rs monotonicity: PASS");
        }
    }

    /**
     * Validate Bg array for monotonicity and physical bounds.
     */
    private static void validateBgArray(double[] pressures, double[] Bg, ValidationResult result) {
        // Check for positive values where Bg is defined
        for (int i = 0; i < Bg.length; i++) {
            if (Bg[i] < 0) {
                result.addError(String.format("Bg[%d] = %.6f is negative at P = %.2f bar", i, Bg[i], pressures[i]));
            }
        }
        // Check monotonicity (Bg should increase with decreasing pressure)
        int nonMonotonic = 0;
        for (int i = 1; i < Bg.length; i++) {
            // Only check where both values are positive (gas exists)
            if (Bg[i] > 0 && Bg[i - 1] > 0) {
                if (pressures[i] < pressures[i - 1] && Bg[i] < Bg[i - 1]) {
                    nonMonotonic++;
                }
            }
        }
        if (nonMonotonic > 0) {
            result.addWarning(String.format("Bg has %d non-monotonic points (should increase as pressure decreases)", nonMonotonic));
        } else {
            result.addInfo("Bg monotonicity: PASS");
        }
    }

    /**
     * Validate oil viscosity array.
     */
    private static void validateOilViscosityArray(double[] pressures, double[] oilVisc, ValidationResult result) {
        // Check for positive values
        for (int i = 0; i < oilVisc.length; i++) {
            if (oilVisc[i] <= 0) {
                result.addError(String.format("Oil viscosity[%d] = %.4f is non-positive at P = %.2f bar", i, oilVisc[i], pressures[i]));
            }
        }
        // Oil viscosity typically increases as gas liberates (pressure decreases)
        int nonMonotonic = 0;
        for (int i = 1; i < oilVisc.length; i++) {
            if (pressures[i] < pressures[i - 1] && oilVisc[i] < oilVisc[i - 1]) {
                nonMonotonic++;
            }
        }
        if (nonMonotonic > oilVisc.length / 4) {
            // Allow some tolerance
            result.addWarning(String.format("Oil viscosity has %d points where it decreases with pressure (usually increases)", nonMonotonic));
        }
    }

    /**
     * Validate gas viscosity array.
     *
     * @param pressures the pressure array in bar
     * @param gasVisc the gas viscosity array
     * @param result the validation result to update
     */
    private static void validateGasViscosityArray(double[] pressures, double[] gasVisc, ValidationResult result) {
        // Check for positive values
        for (int i = 0; i < gasVisc.length; i++) {
            if (gasVisc[i] <= 0) {
                result.addError(String.format("Gas viscosity[%d] = %.6f is non-positive at P = %.2f bar", i, gasVisc[i], pressures[i]));
            }
        }
        // Gas viscosity typically decreases with decreasing pressure (composition effect)
        result.addInfo("Gas viscosity bounds check: PASS");
    }

    /**
     * Validate consistency between Bo and Rs.
     *
     * <p>
     * At stock-tank conditions (Rs ≈ 0), Bo should approach a minimum value (dead oil FVF). The relationship between Bo
     * and Rs should be smooth.
     * </p>
     *
     * @param pressures the pressure array in bar
     * @param Bo the oil formation volume factor array
     * @param Rs the solution gas-oil ratio array
     * @param result the validation result to update
     */
    private static void validateBoRsConsistency(double[] pressures, double[] Bo, double[] Rs, ValidationResult result) {
        // Calculate dBo/dRs (should be positive - more gas means higher Bo)
        for (int i = 1; i < Bo.length; i++) {
            double dBo = Bo[i] - Bo[i - 1];
            double dRs = Rs[i] - Rs[i - 1];
            if (dRs != 0) {
                double dBodRs = dBo / dRs;
                if (dBodRs < 0) {
                    result.addWarning(String.format("Inconsistent Bo-Rs relationship at P = %.2f bar (dBo/dRs = %.6f)", pressures[i], dBodRs));
                }
            }
        }
        // At minimum Rs, Bo should be positive and greater than 1
        int minRsIdx = 0;
        double minRs = Rs[0];
        for (int i = 1; i < Rs.length; i++) {
            if (Rs[i] < minRs) {
                minRs = Rs[i];
                minRsIdx = i;
            }
        }
        if (Bo[minRsIdx] < 1.0) {
            result.addWarning(String.format("Bo = %.4f at minimum Rs; expected Bo >= 1.0", Bo[minRsIdx]));
        }
        result.addInfo("Bo-Rs consistency check: PASS");
    }

    /**
     * Count monotonicity violations.
     *
     * @param pressures pressure array (assumed decreasing)
     * @param values property values
     * @param shouldDecrease true if property should decrease with decreasing pressure
     * @return number of monotonicity violations
     */
    private static int countMonotonicityViolations(double[] pressures, double[] values, boolean shouldDecrease) {
        int violations = 0;
        for (int i = 1; i < values.length; i++) {
            boolean pressureDecreasing = pressures[i] < pressures[i - 1];
            boolean valueDecreasing = values[i] < values[i - 1];
            if (pressureDecreasing) {
                if (shouldDecrease && !valueDecreasing) {
                    violations++;
                } else if (!shouldDecrease && valueDecreasing) {
                    violations++;
                }
            }
        }
        return violations;
    }

    public static double interpolate(double[] pressures, double[] values, double targetPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Validation result container.
     */
    public static class ValidationResult {

        private boolean hasErrors = false;

        private boolean hasWarnings = false;

        private final StringBuilder report = new StringBuilder();

        public void addError(String message) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void addWarning(String message) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void addInfo(String message) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isValid() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean hasWarnings() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getReport() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
