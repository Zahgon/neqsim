package neqsim.process.equipment.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.pump.Pump;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.valve.ThrottlingValve;

/**
 * Setter class.
 *
 * @author esol
 */
public class Setter extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Setter.class);

    // Declare targetEquipment as a list of ProcessEquipmentInterface
    private List<ProcessEquipmentInterface> targetEquipment = new ArrayList<>();

    // Store multiple parameters
    private List<Map<String, Object>> parameters = new ArrayList<>();

    /**
     * Constructor for Setter.
     */
    @Deprecated
    public Setter() {
        this("Setter");
    }

    /**
     * Constructor for Setter.
     *
     * @param name a {@link java.lang.String} object
     */
    public Setter(String name) {
        super(name);
    }

    public void addTargetEquipment(ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addTargetEquipment(List<ProcessEquipmentInterface> equipmentList) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addParameter(String type, String unit, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Map<String, Object>> getParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
