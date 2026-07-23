package neqsim.process.equipment.util;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.mixer.StaticMixer;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Adjuster class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class FlowRateAdjuster extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FlowRateAdjuster.class);

    String name = "Flow Rate Adjuster";

    public double desiredGasFlow;

    public double desiredOilFlow;

    public double desiredWaterFlow;

    private String unit;

    ProcessEquipmentInterface adjustedEquipment = null;

    ProcessEquipmentInterface targetEquipment = null;

    String adjustedVariable = "";

    String adjustedVariableUnit = "";

    double maxAdjustedValue = 1e10;

    double minAdjustedValue = -1e10;

    String targetVariable = "";

    String targetPhase = "";

    String targetComponent = "";

    double targetValue = 0.0;

    String targetUnit = "";

    private double tolerance = 1e-6;

    double inputValue = 0.0;

    double oldInputValue = 0.0;

    private double error = 1e6;

    private double oldError = 1.0e6;

    int iterations = 0;

    private boolean activateWhenLess = false;

    Stream waterStream;

    double waterDensity;

    /**
     * Constructor for FlowRateAdjuster.
     *
     * @param name a {@link java.lang.String} object
     */
    public FlowRateAdjuster(String name) {
        super(name);
    }

    /**
     * Constructor for FlowRateAdjuster.
     *
     * @param name a {@link java.lang.String} object
     * @param inStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public FlowRateAdjuster(String name, StreamInterface inStream) {
        super(name, inStream);
    }

    public void setAdjustedFlowRates(Double desiredGasFlow, Double desiredOilFlow, Double desiredWaterFlow, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdjustedFlowRates(Double desiredGasFlow, Double desiredOilFlow, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
