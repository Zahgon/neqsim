package neqsim.process.equipment.reservoir;

import java.util.UUID;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * ReservoirTPsim class.
 *
 * @author Even Solbraa
 * @version $Id: ReservoirTPsim.java 1234 2024-05-31 10:00:00Z esolbraa $
 */
public class ReservoirTPsim extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private SystemInterface reservoirFluid = null;

    private StreamInterface outStream = null;

    private double pressure = 100.0;

    private double temperature = 100.0;

    private double flowRate = 100.0;

    private String flowUnit = "kg/hr";

    private String tUnit = "K";

    private String pUnit = "bar";

    private String prodPhaseName = "gas";

    public SystemInterface getReserervourFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for ReservoirTPsim.
     *
     * @param name a {@link java.lang.String} object
     * @param reservoirFluid a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ReservoirTPsim(String name, SystemInterface reservoirFluid) {
        super(name);
        this.reservoirFluid = reservoirFluid;
        outStream = new Stream(getName() + "_out", reservoirFluid.clone());
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double reservoirPressure, String pUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double reservoirTemperature, String tUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getProdPhaseName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProdPhaseName(String prodPhaseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowRate(double flowRate, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
