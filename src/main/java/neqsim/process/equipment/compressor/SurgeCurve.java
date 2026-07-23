package neqsim.process.equipment.compressor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * SurgeCurve defines the compressor surge limit.
 *
 * @author esol
 */
public class SurgeCurve extends BoundaryCurve {

    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SurgeCurve.class);

    /**
     * Default constructor.
     */
    public SurgeCurve() {
    }

    /**
     * Create a surge curve from flow and head arrays.
     *
     * @param flow array of flow values
     * @param head array of head values
     */
    public SurgeCurve(double[] flow, double[] head) {
        super(flow, head);
    }

    public double getSurgeFlow(double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSurge(double head, double flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isLimit(double head, double flow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
