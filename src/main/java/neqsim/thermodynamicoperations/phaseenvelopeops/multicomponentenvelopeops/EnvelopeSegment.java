/*
 * EnvelopeSegment.java
 */
package neqsim.thermodynamicoperations.phaseenvelopeops.multicomponentenvelopeops;

import java.io.Serializable;

/**
 * One contiguous branch of a PT phase envelope.
 *
 * <p>
 * Modern envelope tracers emit the envelope as a list of segments instead of flat arrays. Each segment represents a
 * polyline with a known phase type (dew or bubble) so downstream code (plotting, flash initialization, critical-point
 * analysis) does not have to guess where one branch ends and another begins.
 * </p>
 *
 * <p>
 * Segments are produced by splitting the internal per-point lists on NaN sentinel values that the tracer inserts at
 * every branch transition (primary-to-restart pass and critical-point crossings). A segment always contains &ge; 1
 * point and never contains NaN.
 * </p>
 *
 * @author asmund
 * @version 1.0
 */
public final class EnvelopeSegment implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Which side of the envelope this segment belongs to.
     */
    public enum PhaseType {

        /**
         * Dew curve (liquid fraction ~ 0).
         */
        DEW,
        /**
         * Bubble curve (vapor fraction ~ 0).
         */
        BUBBLE
    }

    private final PhaseType phaseType;

    private final double[] temperatures;

    private final double[] pressures;

    private final double[] enthalpies;

    private final double[] densities;

    private final double[] entropies;

    /**
     * Construct an immutable segment.
     *
     * @param phaseType dew or bubble
     * @param temperatures temperatures in Kelvin (length &ge; 1, no NaN)
     * @param pressures pressures in bara (same length as temperatures)
     * @param enthalpies enthalpies in kJ/kg (same length, may be all-zero if not tracked)
     * @param densities densities in kg/m3 (same length, may be all-zero if not tracked)
     * @param entropies entropies in kJ/kg/K (same length, may be all-zero if not tracked)
     */
    public EnvelopeSegment(PhaseType phaseType, double[] temperatures, double[] pressures, double[] enthalpies, double[] densities, double[] entropies) {
        if (phaseType == null) {
            throw new IllegalArgumentException("phaseType must not be null");
        }
        if (temperatures == null || pressures == null) {
            throw new IllegalArgumentException("temperatures and pressures must not be null");
        }
        if (temperatures.length != pressures.length) {
            throw new IllegalArgumentException("temperatures and pressures must have equal length: " + temperatures.length + " vs " + pressures.length);
        }
        this.phaseType = phaseType;
        this.temperatures = temperatures.clone();
        this.pressures = pressures.clone();
        this.enthalpies = enthalpies == null ? new double[temperatures.length] : enthalpies.clone();
        this.densities = densities == null ? new double[temperatures.length] : densities.clone();
        this.entropies = entropies == null ? new double[temperatures.length] : entropies.clone();
    }

    public PhaseType getPhaseType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int size() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getTemperatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getPressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getEnthalpies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDensities() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getEntropies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
