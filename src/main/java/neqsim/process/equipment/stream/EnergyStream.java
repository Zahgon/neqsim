package neqsim.process.equipment.stream;

import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * EnergyStream class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class EnergyStream implements java.io.Serializable, Cloneable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(EnergyStream.class);

    private String name = "";

    private double duty = 0.0;

    /**
     * Constructor for EnergyStream.
     */
    public EnergyStream() {
    }

    /**
     * Constructor for EnergyStream.
     *
     * @param name a {@link java.lang.String} object
     */
    public EnergyStream(String name) {
        this.name = name;
    }

    @Override
    public EnergyStream clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDuty(double duty) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
