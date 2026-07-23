package neqsim.process.equipment.util;

import java.util.ArrayList;
import java.util.UUID;
import java.util.function.BiConsumer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.splitter.Splitter;

/**
 * Calculator class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class Calculator extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Calculator.class);

    ArrayList<ProcessEquipmentInterface> inputVariable = new ArrayList<ProcessEquipmentInterface>();

    private ProcessEquipmentInterface outputVariable;

    private transient BiConsumer<ArrayList<ProcessEquipmentInterface>, ProcessEquipmentInterface> calculationMethod;

    private Runnable simpleCalculationMethod;

    String type = "sumTEG";

    /**
     * Anti-surge: emit a warning if compressor stays below this fraction of surge after update.
     */
    private static final double ANTI_SURGE_STUCK_THRESHOLD = 0.98;

    /**
     * Anti-surge: absolute upper bound on the recycle flow expressed as a multiple of the compressor surge flow. Holding
     * a compressor on its surge line never requires recycling more than the surge flow itself (recycle = surgeFlow -
     * freshFeed, and freshFeed &ge; 0), so this generous multiple caps the recycle setpoint. It breaks the pathological
     * runaway where the per-iteration percentage step compounds geometrically and inflates the recycle to physically
     * impossible values, which otherwise prevents the outer recycle loop from ever converging.
     */
    private static final double ANTI_SURGE_MAX_RECYCLE_FACTOR = 2.0;

    /**
     * Constructor for Calculator.
     *
     * @param name a {@link java.lang.String} object
     */
    public Calculator(String name) {
        super(name);
    }

    public void addInputVariable(ProcessEquipmentInterface unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addInputVariable(ProcessEquipmentInterface... units) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<ProcessEquipmentInterface> getInputVariable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface getOutputVariable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runAntiSurgeCalc(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutputVariable(ProcessEquipmentInterface outputVariable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalculationMethod(BiConsumer<ArrayList<ProcessEquipmentInterface>, ProcessEquipmentInterface> calculationMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalculationMethod(Runnable calculationMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
