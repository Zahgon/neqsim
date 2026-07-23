package neqsim.process.equipment.powergeneration;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * FuelCell class representing a simple hydrogen fuel cell.
 *
 * @author OpenAI
 */
public class FuelCell extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FuelCell.class);

    private StreamInterface oxidantStream;

    private double efficiency = 0.6;

    private double power = 0.0;

    private double heatLoss = 0.0;

    /**
     * Constructor for FuelCell.
     */
    public FuelCell() {
        this("FuelCell");
    }

    /**
     * Constructor for FuelCell.
     *
     * @param name name of unit operation
     */
    public FuelCell(String name) {
        super(name);
    }

    /**
     * Constructor for FuelCell.
     *
     * @param name name of unit operation
     * @param fuelStream inlet fuel stream
     * @param oxidantStream inlet oxidant stream
     */
    public FuelCell(String name, StreamInterface fuelStream, StreamInterface oxidantStream) {
        super(name, fuelStream);
        this.oxidantStream = oxidantStream;
    }

    public void setOxidantStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOxidantStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.util.List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatLoss() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
