package neqsim.process.mechanicaldesign.designstandards;

import java.util.Objects;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.process.mechanicaldesign.MechanicalDesignMarginResult;

/**
 * DesignStandard class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class DesignStandard implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    public MechanicalDesign equipment = null;

    public String standardName = "";

    /**
     * Constructor for DesignStandard.
     */
    public DesignStandard() {
    }

    /**
     * Constructor for DesignStandard.
     *
     * @param name a {@link java.lang.String} object
     * @param equipmentInn a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public DesignStandard(String name, MechanicalDesign equipmentInn) {
        equipment = equipmentInn;
        standardName = name;
    }

    public void setDesignStandardName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MechanicalDesign getEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEquipment(MechanicalDesign equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStandardName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStandardName(String standardName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MechanicalDesignMarginResult computeSafetyMargins() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
