package neqsim.process.fielddevelopment.concept;

import java.io.Serializable;

/**
 * Stores a P10/P50/P90 range for a field-development assumption.
 *
 * @author ESOL
 * @version 1.0
 */
public final class UncertaintyRange implements Serializable {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final String unit;

    private final double p10;

    private final double p50;

    private final double p90;

    /**
     * Creates an uncertainty range.
     *
     * @param name assumption name
     * @param unit engineering unit for the values
     * @param p10 P10 case value
     * @param p50 P50 case value
     * @param p90 P90 case value
     */
    public UncertaintyRange(String name, String unit, double p10, double p50, double p90) {
        this.name = name == null ? "assumption" : name;
        this.unit = unit == null ? "-" : unit;
        this.p10 = p10;
        this.p50 = p50;
        this.p90 = p90;
    }

    public static UncertaintyRange deterministic(String name, String unit, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getP10() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getP50() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getP90() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpan() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDeterministic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
