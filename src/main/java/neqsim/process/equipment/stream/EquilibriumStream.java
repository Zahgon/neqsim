package neqsim.process.equipment.stream;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.exception.InvalidInputException;

/**
 * EquilibriumStream class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class EquilibriumStream extends Stream {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(EquilibriumStream.class);

    /**
     * Constructor for EquilibriumStream.
     *
     * @param name name of stream
     */
    public EquilibriumStream(String name) {
        super(name);
    }

    /**
     * Constructor for EquilibriumStream.
     *
     * @param name a {@link java.lang.String} object
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public EquilibriumStream(String name, SystemInterface thermoSystem) {
        super(name, thermoSystem);
    }

    @Override
    public EquilibriumStream clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EquilibriumStream clone(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
