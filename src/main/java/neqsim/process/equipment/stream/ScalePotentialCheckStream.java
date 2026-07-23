package neqsim.process.equipment.stream;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.exception.InvalidInputException;

/**
 * ScalePotentialCheckStream class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ScalePotentialCheckStream extends Stream {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ScalePotentialCheckStream.class);

    protected SystemInterface reactiveThermoSystem;

    /**
     * Constructor for ScalePotentialCheckStream.
     *
     * @param name name of unit operation
     */
    public ScalePotentialCheckStream(String name) {
        super(name);
    }

    /**
     * Constructor for ScalePotentialCheckStream.
     *
     * @param name name of stream
     * @param stream input stream
     */
    public ScalePotentialCheckStream(String name, StreamInterface stream) {
        super(name, stream);
    }

    /**
     * Constructor for ScalePotentialCheckStream.
     *
     * @param name a {@link java.lang.String} object
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ScalePotentialCheckStream(String name, SystemInterface thermoSystem) {
        super(name, thermoSystem);
    }

    @Override
    public ScalePotentialCheckStream clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ScalePotentialCheckStream clone(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
