package neqsim.process.mechanicaldesign.adsorber;

import neqsim.process.costestimation.adsorber.PSACostEstimate;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.adsorber.SimpleAdsorber;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.separator.SeparatorInterface;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.process.mechanicaldesign.designstandards.PressureVesselDesignStandard;

/**
 * AdsorberMechanicalDesign class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AdsorberMechanicalDesign extends MechanicalDesign {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Wall thickness in mm.
     */
    private double wallThickness = 0.0;

    private double outerDiameter = 0.0;

    double molecularSieveWaterCapacity = 10.0;

    /**
     * Constructor for AdsorberMechanicalDesign.
     *
     * @param equipment a {@link neqsim.process.equipment.ProcessEquipmentInterface} object
     */
    public AdsorberMechanicalDesign(ProcessEquipmentInterface equipment) {
        super(equipment);
        costEstimate = new PSACostEstimate(this);
    }

    @Override
    public void readDesignSpecifications() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOuterDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWallThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWallThickness(double wallThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOuterDiameter(double outerDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
