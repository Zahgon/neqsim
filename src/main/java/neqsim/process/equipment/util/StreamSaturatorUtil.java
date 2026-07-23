package neqsim.process.equipment.util;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * StreamSaturatorUtil class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class StreamSaturatorUtil extends TwoPortEquipment {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(StreamSaturatorUtil.class);

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface thermoSystem;

    private boolean multiPhase = true;

    private double approachToSaturation = 1.0;

    protected double oldInletFlowRate = 0.0;

    /**
     * Cached inlet composition for needRecalculation check.
     */
    protected double[] lastComposition = null;

    /**
     * Constructor for StreamSaturatorUtil with name only.
     *
     * @param name name of unit operation
     */
    public StreamSaturatorUtil(String name) {
        super(name);
    }

    /**
     * Constructor for StreamSaturatorUtil.
     *
     * @param name name of unit opeation
     * @param inStream input stream
     */
    public StreamSaturatorUtil(String name, StreamInterface inStream) {
        super(name);
        setInletStream(inStream);
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean needRecalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMultiPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMultiPhase(boolean multiPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setApprachToSaturation(double approachToSaturation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
