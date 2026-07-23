package neqsim.process.processmodel;

import java.util.UUID;
import neqsim.process.equipment.EquipmentEnum;
import neqsim.process.equipment.ProcessEquipmentBaseClass;

/**
 * Lightweight placeholder for equipment imported from a DEXPI XML file.
 */
public class DexpiProcessUnit extends ProcessEquipmentBaseClass {

    private static final long serialVersionUID = 1L;

    private final String dexpiClass;

    private final EquipmentEnum mappedEquipment;

    private final String lineNumber;

    private final String fluidCode;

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
}
