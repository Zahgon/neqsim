package neqsim.process.processmodel.dexpi;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import neqsim.process.equipment.EquipmentEnum;
import neqsim.process.equipment.ProcessEquipmentBaseClass;

/**
 * Lightweight placeholder for equipment imported from a DEXPI XML file.
 *
 * <p>
 * This class records the original DEXPI class together with the mapped {@link EquipmentEnum} category and contextual
 * information like line numbers or fluid codes.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class DexpiProcessUnit extends ProcessEquipmentBaseClass {

    private static final long serialVersionUID = 1L;

    private final String dexpiClass;

    private final EquipmentEnum mappedEquipment;

    private final String lineNumber;

    private final String fluidCode;

    private final Map<String, String> sizingAttributes = new LinkedHashMap<>();

    private String dexpiId;

    /**
     * Creates a new DEXPI process unit.
     *
     * @param name the equipment tag name
     * @param dexpiClass the original DEXPI component class
     * @param mappedEquipment the mapped NeqSim equipment type
     * @param lineNumber the line number reference (may be null)
     * @param fluidCode the fluid code reference (may be null)
     */
    public DexpiProcessUnit(String name, String dexpiClass, EquipmentEnum mappedEquipment, String lineNumber, String fluidCode) {
        super(name);
        this.dexpiClass = dexpiClass;
        this.mappedEquipment = mappedEquipment;
        this.lineNumber = lineNumber;
        this.fluidCode = fluidCode;
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDexpiClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EquipmentEnum getMappedEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLineNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFluidCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDexpiId() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDexpiId(String dexpiId) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSizingAttribute(String name, String value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSizingAttribute(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSizingAttributeAsDouble(String name, double defaultValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getSizingAttributes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
