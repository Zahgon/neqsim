package neqsim.process.equipment.stream;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.exception.InvalidInputException;

/**
 * NeqStream class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class NeqStream extends Stream {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(NeqStream.class);

    /**
     * Constructor for NeqStream.
     *
     * @param name name of stream
     */
    public NeqStream(String name) {
        super(name);
    }

    /**
     * Constructor for NeqStream.
     *
     * @param name name of stream
     * @param stream input stream
     */
    public NeqStream(String name, StreamInterface stream) {
        super(name, stream);
    }

    /**
     * Constructor for NeqStream.
     *
     * @param name a {@link java.lang.String} object
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public NeqStream(String name, SystemInterface thermoSystem) {
        super(name, thermoSystem);
    }

    @Override
    public NeqStream clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public NeqStream clone(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
