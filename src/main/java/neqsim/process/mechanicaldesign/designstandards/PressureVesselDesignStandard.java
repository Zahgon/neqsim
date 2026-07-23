package neqsim.process.mechanicaldesign.designstandards;

import neqsim.process.equipment.separator.Separator;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.process.mechanicaldesign.MechanicalDesignMarginResult;

/**
 * PressureVesselDesignStandard class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PressureVesselDesignStandard extends DesignStandard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private final MechanicalDesignMarginResult safetyMargins;

    /**
     * Constructor for PressureVesselDesignStandard.
     *
     * @param name a {@link java.lang.String} object
     * @param equipmentInn a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public PressureVesselDesignStandard(String name, MechanicalDesign equipmentInn) {
        super(name, equipmentInn);
        safetyMargins = computeSafetyMargins();
    }

    public double calcWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MechanicalDesignMarginResult getSafetyMargins() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
