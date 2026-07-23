package neqsim.process.equipment.util;

import java.util.UUID;
import java.util.function.Function;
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
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SetPoint class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SetPoint extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SetPoint.class);

    ProcessEquipmentInterface sourceEquipment = null;

    ProcessEquipmentInterface targetEquipment = null;

    String sourceVariable = "";

    String targetVariable = "";

    String targetPhase = "";

    String targetComponent = "";

    double targetValue = 0.0;

    String targetUnit = "";

    double inputValue = 0.0;

    double oldInputValue = 0.0;

    private transient Function<ProcessEquipmentInterface, Double> sourceValueCalculator;

    /**
     * Constructor for SetPoint.
     */
    @Deprecated
    public SetPoint() {
        this("SetPoint");
    }

    /**
     * Constructor for SetPoint.
     *
     * @param name a {@link java.lang.String} object
     */
    public SetPoint(String name) {
        super(name);
    }

    /**
     * Constructor for SetPoint.
     *
     * @param name a {@link java.lang.String} object
     * @param targetEquipment a {@link neqsim.process.equipment.ProcessEquipmentInterface} object
     * @param targetVariable a {@link java.lang.String} object
     * @param sourceEquipment a {@link neqsim.process.equipment.ProcessEquipmentInterface} object
     */
    public SetPoint(String name, ProcessEquipmentInterface targetEquipment, String targetVariable, ProcessEquipmentInterface sourceEquipment) {
        this(name);
        this.targetEquipment = targetEquipment;
        this.targetVariable = targetVariable;
        this.sourceEquipment = sourceEquipment;
        // run();
    }

    public void setSourceVariable(ProcessEquipmentInterface adjustedEquipment, String adjstedVariable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSourceVariable(ProcessEquipmentInterface adjustedEquipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetVariable(ProcessEquipmentInterface targetEquipment, String targetVariable, double targetValue, String targetUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetVariable(ProcessEquipmentInterface targetEquipment, String targetVariable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetVariable(ProcessEquipmentInterface targetEquipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetVariable(ProcessEquipmentInterface targetEquipment, String targetVariable, double targetValue, String targetUnit, String targetPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetVariable(ProcessEquipmentInterface targetEquipment, String targetVariable, double targetValue, String targetUnit, String targetPhase, String targetComponent) {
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

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSourceValueCalculator(Function<ProcessEquipmentInterface, Double> sourceValueCalculator) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
