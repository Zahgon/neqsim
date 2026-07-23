package neqsim.process.mechanicaldesign;

import java.io.Serializable;
import com.google.gson.GsonBuilder;

/**
 * Lightweight holder for the explicit nameplate design conditions of a piece of process equipment.
 *
 * <p>
 * Where {@link MechanicalDesign} carries the <em>computed</em> mechanical result of a sizing run (wall thickness,
 * weight, sized diameters), this class carries the small set of <em>declared</em> engineering-data-sheet values that a
 * P&amp;ID-driven HAZOP or safety review needs regardless of whether a sizing calculation has been run:
 * </p>
 *
 * <ul>
 * <li><b>Design pressure</b> — the maximum allowable working pressure (MAWP) from the data sheet.</li>
 * <li><b>Maximum / minimum design temperature</b> — the upper design temperature and the minimum design metal
 * temperature (MDMT) the material remains tough at.</li>
 * <li><b>Relief set pressure</b> — the set pressure of the protecting pressure safety valve (PSV).</li>
 * <li><b>Construction material</b> — the nameplate material specification.</li>
 * <li><b>Corrosion allowance</b> — the corrosion allowance from the data sheet.</li>
 * <li><b>Failure action</b> — the fail-safe position of a valve actuator on loss of motive power/signal.</li>
 * </ul>
 *
 * <p>
 * Every value is optional. Numeric values default to {@link Double#NaN} and {@code isXxxSet()} helpers report whether a
 * value has been supplied, so a consumer (for example the DEXPI writer) can export only the populated attributes. The
 * holder is {@link Serializable} so it can be stored directly on a process equipment item and survive cloning.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class DesignConditions implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Fail-safe position a valve actuator moves to on loss of motive power or control signal.
     */
    public enum FailureAction {

        /**
         * Valve closes on failure (fail-closed).
         */
        FAIL_CLOSED,
        /**
         * Valve opens on failure (fail-open).
         */
        FAIL_OPEN,
        /**
         * Valve stays in its last position on failure (fail-last / fail-as-is).
         */
        FAIL_LAST,
        /**
         * Failure action is known to be undefined / indeterminate.
         */
        FAIL_INDETERMINATE,
        /**
         * No failure action has been specified.
         */
        NOT_SPECIFIED
    }

    private double designPressureBara = Double.NaN;

    private double maxDesignTemperatureC = Double.NaN;

    private double minDesignTemperatureC = Double.NaN;

    private double reliefSetPressureBara = Double.NaN;

    private double corrosionAllowanceMm = Double.NaN;

    private String constructionMaterial = null;

    private FailureAction failureAction = FailureAction.NOT_SPECIFIED;

    /**
     * Construct an empty design-conditions holder with no values set.
     */
    public DesignConditions() {
    }

    public DesignConditions setDesignPressure(double bara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDesignPressureSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignConditions setMaxDesignTemperature(double celsius) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxDesignTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMaxDesignTemperatureSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignConditions setMinDesignTemperature(double celsius) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinDesignTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMinDesignTemperatureSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignConditions setReliefSetPressure(double bara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliefSetPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isReliefSetPressureSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignConditions setCorrosionAllowance(double millimetre) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorrosionAllowance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCorrosionAllowanceSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignConditions setConstructionMaterial(String material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConstructionMaterial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isConstructionMaterialSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignConditions setFailureAction(FailureAction action) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FailureAction getFailureAction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFailureActionSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEmpty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
