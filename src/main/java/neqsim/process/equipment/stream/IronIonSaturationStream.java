/*
 * IronIonSaturationStream.java
 *
 * Created on 12. mars 2001, 13:11
 */
package neqsim.process.equipment.stream;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.exception.InvalidInputException;

/**
 * IronIonSaturationStream class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class IronIonSaturationStream extends Stream {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(IronIonSaturationStream.class);

    protected SystemInterface reactiveThermoSystem;

    /**
     * Constructor for IronIonSaturationStream.
     *
     * @param name name of stream
     */
    public IronIonSaturationStream(String name) {
        super(name);
    }

    /**
     * Constructor for IronIonSaturationStream.
     *
     * @param name name of stream
     * @param stream input stream
     */
    public IronIonSaturationStream(String name, StreamInterface stream) {
        super(name, stream);
    }

    /**
     * Constructor for IronIonSaturationStream.
     *
     * @param name a {@link java.lang.String} object
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public IronIonSaturationStream(String name, SystemInterface thermoSystem) {
        super(name, thermoSystem);
    }

    @Override
    public IronIonSaturationStream clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public IronIonSaturationStream clone(String name) {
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
