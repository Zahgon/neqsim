package neqsim.process.mechanicaldesign.absorber;

import neqsim.process.costestimation.absorber.AbsorberCostEstimate;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.absorber.SimpleTEGAbsorber;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.separator.SeparatorInterface;
import neqsim.process.equipment.separator.sectiontype.SeparatorSection;
import neqsim.process.mechanicaldesign.designstandards.PressureVesselDesignStandard;
import neqsim.process.mechanicaldesign.designstandards.SeparatorDesignStandard;
import neqsim.process.mechanicaldesign.separator.SeparatorMechanicalDesign;

/**
 * AbsorberMechanicalDesign class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class AbsorberMechanicalDesign extends SeparatorMechanicalDesign {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Wall thickness in mm.
     */
    private double wallThickness = 0.02;

    /**
     * Outer diameter of the absorber.
     */
    private double outerDiameter = 0.0;

    /**
     * Gas load factor for sizing calculations.
     */
    double gasLoadFactor = 1.0;

    /**
     * Volume safety factor for design margin.
     */
    double volumeSafetyFactor = 1.0;

    /**
     * Constructor for AbsorberMechanicalDesign.
     *
     * @param equipment a {@link neqsim.process.equipment.ProcessEquipmentInterface} object
     */
    public AbsorberMechanicalDesign(ProcessEquipmentInterface equipment) {
        super(equipment);
        costEstimate = new AbsorberCostEstimate(this);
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
