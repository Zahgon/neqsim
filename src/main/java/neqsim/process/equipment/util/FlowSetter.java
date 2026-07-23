package neqsim.process.equipment.util;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.separator.ThreePhaseSeparator;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.exception.InvalidInputException;

/**
 * FlowSetter class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FlowSetter extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private static final Logger logger = LogManager.getLogger(FlowSetter.class);

    double[] pressure = new double[] { 1.01325 };

    double[] temperature = new double[] { 15.0 };

    String unitT = "C";

    String unitP = "bara";

    private double gasFlowRate;

    private double oilFlowRate;

    private double waterFlowRate;

    String unitGasFlowRate = "Sm3/day";

    String unitOilFlowRate = "m3/hr";

    String unitWaterFlowRate = "m3/hr";

    ProcessSystem referenceProcess = null;

    /**
     * Constructor for FlowSetter.
     *
     * @param name a {@link java.lang.String} object
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public FlowSetter(String name, StreamInterface stream) {
        super(name, stream);
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasFlowRate(double flowRate, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasFlowRate(String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilFlowRate(double flowRate, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilFlowRate(String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterFlowRate(double flowRate, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterFlowRate(String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem createReferenceProcess(StreamInterface feedStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem getReferenceProcess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSeparationPT(double[] pressure, String unitP, double[] temperature, String unitT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
