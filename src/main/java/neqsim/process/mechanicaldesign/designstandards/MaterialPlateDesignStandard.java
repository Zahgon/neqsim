package neqsim.process.mechanicaldesign.designstandards;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.mechanicaldesign.MechanicalDesign;

/**
 * MaterialPlateDesignStandard class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MaterialPlateDesignStandard extends DesignStandard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MaterialPlateDesignStandard.class);

    /**
     * Constructor for MaterialPlateDesignStandard.
     */
    public MaterialPlateDesignStandard() {
    }

    /**
     * Constructor for MaterialPlateDesignStandard.
     *
     * @param name a {@link java.lang.String} object
     * @param equipmentInn a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public MaterialPlateDesignStandard(String name, MechanicalDesign equipmentInn) {
        super(name, equipmentInn);
        readMaterialDesignStandard("Carbon Steel Plates and Sheets", "SA-516", "55", 1);
    }

    public double getDivisionClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDivisionClass(double divisionClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    String grade = "";

    String materialName = "";

    String specificationNumber = "";

    int divisionClassNumber = 1;

    private double divisionClass = 425;

    public void readMaterialDesignStandard(String name, String specNo, String grade, int divClassNo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
