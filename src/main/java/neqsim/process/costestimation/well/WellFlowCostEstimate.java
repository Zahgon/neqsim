package neqsim.process.costestimation.well;

import neqsim.process.costestimation.UnitCostEstimateBaseClass;
import neqsim.process.mechanicaldesign.MechanicalDesign;

/**
 * Rough drilling-and-completion CAPEX estimate for a {@link neqsim.process.equipment.reservoir.WellFlow} unit.
 *
 * <p>
 * A producing or injecting well has no process-equipment shell weight, so the standard weight-based correlations return
 * zero. This class instead carries an all-in well CAPEX figure (drilling + completion + wellhead) that an agent can
 * override per case. Because the figure is already an installed, all-in number, the chemical-engineering module factors
 * (bare-module, total-module, grass-roots) are not applied on top of it.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class WellFlowCostEstimate extends UnitCostEstimateBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Rough all-in well CAPEX (drilling + completion + wellhead) in USD.
     */
    private double wellCapexUsd = 75.0e6;

    /**
     * Constructor with mechanical equipment.
     *
     * @param mechanicalEquipment the associated mechanical design
     */
    public WellFlowCostEstimate(MechanicalDesign mechanicalEquipment) {
        super(mechanicalEquipment);
        this.equipmentType = "well";
    }

    public double getWellCapexUsd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellCapexUsd(double wellCapexUsd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected double calcPurchasedEquipmentCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calculateCostEstimate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTotalCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
