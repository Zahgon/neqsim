package neqsim.process.mechanicaldesign.expander;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds the result of evaluating a fixed turbo-expander-compressor mechanical design against a set of operating
 * conditions (pressures, temperatures, flows, compositions).
 *
 * <p>
 * Each margin is expressed as a fraction (positive = within limit, negative = exceeded). Warnings are raised when
 * margin &lt; 15 %, failures when margin &lt; 0 %.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class DesignEvaluationResult implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Warning threshold: margin below this fraction triggers a warning.
     */
    private static final double WARNING_THRESHOLD = 0.15;

    // ============================================================================
    // Margins (positive = safe, negative = violated)
    // ============================================================================
    /**
     * Expander tip-speed margin relative to material limit.
     */
    private double expanderTipSpeedMargin = 1.0;

    /**
     * Compressor tip-speed margin relative to material limit.
     */
    private double compressorTipSpeedMargin = 1.0;

    /**
     * Expander casing pressure margin relative to design pressure.
     */
    private double expanderCasingPressureMargin = 1.0;

    /**
     * Compressor casing pressure margin relative to design pressure.
     */
    private double compressorCasingPressureMargin = 1.0;

    /**
     * Shaft torsional-stress margin relative to allowable stress.
     */
    private double shaftStressMargin = 1.0;

    /**
     * Critical-speed separation margin per API 617.
     */
    private double criticalSpeedSeparationMargin = 1.0;

    /**
     * Compressor surge margin (flow above surge line).
     */
    private double compressorSurgeMargin = 1.0;

    /**
     * Expander choke margin (flow below choke).
     */
    private double expanderChokeMargin = 1.0;

    /**
     * Compressor discharge temperature margin to material limit.
     */
    private double dischargeTemperatureMargin = 1.0;

    /**
     * Thrust bearing load margin.
     */
    private double thrustBearingLoadMargin = 1.0;

    /**
     * Shear pin torque margin (operating torque vs breaking torque).
     */
    private double shearPinTorqueMargin = 1.0;

    /**
     * Seal gas differential pressure margin.
     */
    private double sealGasDpMargin = 1.0;

    /**
     * Anti-surge margin (operating flow vs surge control line).
     */
    private double antiSurgeMargin = 1.0;

    /**
     * Whether thrust direction has reversed compared to design.
     */
    private boolean thrustReversalDetected = false;

    /**
     * Net axial thrust [N] — positive = towards compressor, negative = towards expander.
     */
    private double netAxialThrustN = 0.0;

    /**
     * Expander-side axial thrust [N].
     */
    private double expanderAxialThrustN = 0.0;

    /**
     * Compressor-side axial thrust [N].
     */
    private double compressorAxialThrustN = 0.0;

    /**
     * Overall result: true if every margin is &ge; 0.
     */
    private boolean acceptable = true;

    /**
     * Scenario name for multi-scenario evaluation.
     */
    private String scenarioName = "";

    /**
     * Warnings (margin &lt; 15 % but &ge; 0 %).
     */
    private final List<String> warnings = new ArrayList<String>();

    /**
     * Failures (margin &lt; 0 %).
     */
    private final List<String> failures = new ArrayList<String>();

    /**
     * Construct an empty evaluation result.
     */
    public DesignEvaluationResult() {
    }

    // ============================================================================
    // Margin setters with automatic warning / failure detection
    // ============================================================================
    public void setExpanderTipSpeedMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorTipSpeedMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderCasingPressureMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorCasingPressureMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShaftStressMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCriticalSpeedSeparationMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressorSurgeMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExpanderChokeMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDischargeTemperatureMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThrustBearingLoadMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShearPinTorqueMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSealGasDpMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAntiSurgeMargin(double margin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThrustBalanceDetails(double expanderThrustN, double compressorThrustN, double netThrustN, boolean reversalDetected) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Getters
    // ============================================================================
    public boolean isAcceptable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getScenarioName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setScenarioName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderTipSpeedMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorTipSpeedMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderCasingPressureMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorCasingPressureMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShaftStressMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalSpeedSeparationMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorSurgeMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderChokeMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDischargeTemperatureMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThrustBearingLoadMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShearPinTorqueMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSealGasDpMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAntiSurgeMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isThrustReversalDetected() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNetAxialThrustN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExpanderAxialThrustN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressorAxialThrustN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getFailures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getMargins() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Internal helpers
    // ============================================================================
    /**
     * Check a margin against thresholds and record warnings / failures.
     *
     * @param name human-readable name of the parameter
     * @param margin fractional margin
     */
    private void checkMargin(String name, double margin) {
        if (margin < 0.0) {
            acceptable = false;
            failures.add(name + " exceeded (margin = " + String.format("%.1f", margin * 100) + " %)");
        } else if (margin < WARNING_THRESHOLD) {
            warnings.add(name + " near limit (margin = " + String.format("%.1f", margin * 100) + " %)");
        }
    }
}
