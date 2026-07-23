package neqsim.process.equipment.compressor;

import java.util.Arrays;
import java.util.Objects;

/**
 * CompressorCurve class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class CompressorCurve implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    public double[] flow;

    public double[] flowPolytropicEfficiency;

    public double[] head;

    public double[] polytropicEfficiency;

    public double speed = 1000.0;

    /**
     * Constructor for CompressorCurve.
     */
    public CompressorCurve() {
        flow = new double[] { 453.2, 600.0, 750.0 };
        flowPolytropicEfficiency = Arrays.copyOf(flow, flow.length);
        head = new double[] { 1000.0, 900.0, 800.0 };
        polytropicEfficiency = new double[] { 78.0, 79.0, 78.0 };
    }

    /**
     * Constructor for CompressorCurve.
     *
     * @param speed a double
     * @param flow an array of type double
     * @param head an array of type double
     * @param polytropicEfficiency an array of type double
     */
    public CompressorCurve(double speed, double[] flow, double[] head, double[] polytropicEfficiency) {
        this.speed = speed;
        this.flow = flow;
        flowPolytropicEfficiency = Arrays.copyOf(flow, flow.length);
        this.head = head;
        this.polytropicEfficiency = polytropicEfficiency;
    }

    /**
     * Constructor for CompressorCurve.
     *
     * @param speed a double
     * @param flow an array of type double
     * @param head an array of type double
     * @param flowPolytropicEfficiency an array of type double
     * @param polytropicEfficiency an array of type double
     */
    public CompressorCurve(double speed, double[] flow, double[] head, double[] flowPolytropicEfficiency, double[] polytropicEfficiency) {
        this.speed = speed;
        this.flow = flow;
        this.flowPolytropicEfficiency = flowPolytropicEfficiency;
        this.head = head;
        this.polytropicEfficiency = polytropicEfficiency;
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
