package neqsim.process.mechanicaldesign.designstandards;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.mechanicaldesign.MechanicalDesign;

/**
 * MaterialPipeDesignStandard class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class MaterialPipeDesignStandard extends DesignStandard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MaterialPipeDesignStandard.class);

    /**
     * Constructor for MaterialPipeDesignStandard.
     */
    public MaterialPipeDesignStandard() {
    }

    /**
     * Constructor for MaterialPipeDesignStandard.
     *
     * @param name a {@link java.lang.String} object
     * @param equipmentInn a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public MaterialPipeDesignStandard(String name, MechanicalDesign equipmentInn) {
        super(name, equipmentInn);
        readMaterialDesignStandard("Carbon Steel Pipe", "A25");
    }

    public double getDesignFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignFactor(double designFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEfactor(double Efactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureDeratingFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureDeratingFactor(double temperatureDeratingFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumYeildStrength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinimumYeildStrength(double minimumYeildStrength) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    String grade = "";

    String specName = "";

    String specificationNumber = "";

    private double minimumYeildStrength = 35000 * 0.00689475729;

    private double designFactor = 0.8;

    private double Efactor = 1.0;

    private double temperatureDeratingFactor = 1.0;

    public void readMaterialDesignStandard(String specNo, String grade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
