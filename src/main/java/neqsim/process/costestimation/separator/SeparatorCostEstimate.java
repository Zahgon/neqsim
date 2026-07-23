package neqsim.process.costestimation.separator;

import neqsim.process.costestimation.UnitCostEstimateBaseClass;
import neqsim.process.mechanicaldesign.separator.SeparatorMechanicalDesign;

/**
 * Cost estimation class for separators.
 *
 * <p>
 * This class provides separator-specific cost estimation methods using chemical engineering cost correlations for
 * pressure vessels.
 * </p>
 *
 * @author ESOL
 * @version 2.0
 */
public class SeparatorCostEstimate extends UnitCostEstimateBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Constructor for SeparatorCostEstimate.
     *
     * @param mechanicalEquipment a {@link neqsim.process.mechanicaldesign.separator.SeparatorMechanicalDesign} object
     */
    public SeparatorCostEstimate(SeparatorMechanicalDesign mechanicalEquipment) {
        super(mechanicalEquipment);
        setEquipmentType("vessel");
    }

    @Override
    protected double calcPurchasedEquipmentCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
