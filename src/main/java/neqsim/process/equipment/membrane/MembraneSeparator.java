package neqsim.process.equipment.membrane;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Simple membrane separation unit with one inlet stream and two outlet streams (retentate and permeate). Each component
 * can be assigned a permeate fraction representing the fraction of that component transported to the permeate side.
 *
 * @author esol
 */
public class MembraneSeparator extends ProcessEquipmentBaseClass {

    private static final long serialVersionUID = 1000;

    private static final Logger logger = LogManager.getLogger(MembraneSeparator.class);

    private StreamInterface inletStream;

    private StreamInterface permeateStream;

    private StreamInterface retentateStream;

    private final Map<String, Double> permeateFractions = new HashMap<>();

    private final Map<String, Double> permeabilities = new HashMap<>();

    private double defaultPermeateFraction = 0.0;

    // m2
    private double membraneArea = 0.0;

    /**
     * Constructor for MembraneSeparator.
     *
     * @param name a {@link java.lang.String} object
     */
    public MembraneSeparator(String name) {
        super(name);
    }

    /**
     * Constructor for MembraneSeparator.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public MembraneSeparator(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
    }

    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getPermeateStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getInletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getRetentateStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.util.List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.util.List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMembraneArea(double area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMembraneArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPermeability(String component, double permeability) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearPermeateFractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDefaultPermeateFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPermeateFraction(String component, double fraction) {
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

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
