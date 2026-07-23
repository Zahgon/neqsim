package neqsim.fluidmechanics.geometrydefinitions.reactor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.geometrydefinitions.GeometryDefinition;

/**
 * ReactorData class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class ReactorData extends GeometryDefinition {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ReactorData.class);

    /**
     * Constructor for ReactorData.
     */
    public ReactorData() {
    }

    /**
     * Constructor for ReactorData.
     *
     * @param diameter a double
     */
    public ReactorData(double diameter) {
        super(diameter);
    }

    /**
     * Constructor for ReactorData.
     *
     * @param diameter a double
     * @param roughness a double
     */
    public ReactorData(double diameter, double roughness) {
        super(diameter, roughness);
        packing = new neqsim.fluidmechanics.geometrydefinitions.internalgeometry.packings.PallRingPacking();
    }

    /**
     * Constructor for ReactorData.
     *
     * @param diameter a double
     * @param packingType a int
     */
    public ReactorData(double diameter, int packingType) {
        super(diameter);
        setPackingType(packingType);
    }

    @Override
    public void setPackingType(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPackingType(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPackingType(String name, String material, int size) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ReactorData clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
