package neqsim.physicalproperties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.physicalproperties.system.PhysicalPropertyModel;
import neqsim.physicalproperties.system.commonphasephysicalproperties.DefaultPhysicalProperties;
import neqsim.physicalproperties.system.gasphysicalproperties.GasPhysicalProperties;
import neqsim.physicalproperties.system.liquidphysicalproperties.AminePhysicalProperties;
import neqsim.physicalproperties.system.liquidphysicalproperties.CO2waterPhysicalProperties;
import neqsim.physicalproperties.system.liquidphysicalproperties.GlycolPhysicalProperties;
import neqsim.physicalproperties.system.liquidphysicalproperties.LiquidPhysicalProperties;
import neqsim.physicalproperties.system.liquidphysicalproperties.SaltWaterPhysicalProperties;
import neqsim.physicalproperties.system.liquidphysicalproperties.WaterPhysicalProperties;
import neqsim.physicalproperties.system.solidphysicalproperties.SolidPhysicalProperties;
import neqsim.thermo.phase.PhaseInterface;

/**
 * PhysicalPropertyHandler class. Containing the physical property functions for all kinds of phasetypes. WAX, HYDRATE,
 * SOLID and SOLIDCOMPLEX are all considered as solid phases.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class PhysicalPropertyHandler implements Cloneable, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhysicalPropertyHandler.class);

    private PhysicalProperties gasPhysicalProperties = null;

    private PhysicalProperties oilPhysicalProperties = null;

    private PhysicalProperties aqueousPhysicalProperties = null;

    private PhysicalProperties solidPhysicalProperties = null;

    private neqsim.physicalproperties.mixingrule.PhysicalPropertyMixingRule mixingRule = null;

    /**
     * Constructor for PhysicalPropertyHandler.
     */
    public PhysicalPropertyHandler() {
    }

    public void setPhysicalProperties(PhaseInterface phase, PhysicalPropertyModel ppm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PhysicalProperties getPhysicalProperties(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhysicalPropertyHandler clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
