package neqsim.process.equipment.reservoir;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.NamedBaseClass;

/**
 * Well class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class Well extends NamedBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private StreamInterface stream = null;

    double x;

    double y;

    double z;

    /**
     * Constructor for Well.
     *
     * @param name a {@link java.lang.String} object
     */
    public Well(String name) {
        super(name);
    }

    public StreamInterface getStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGOR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStdGasProduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStdOilProduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStdWaterProduction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
