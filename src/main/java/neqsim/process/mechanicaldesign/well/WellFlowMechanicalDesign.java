package neqsim.process.mechanicaldesign.well;

import neqsim.process.costestimation.well.WellFlowCostEstimate;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.mechanicaldesign.MechanicalDesign;

/**
 * Mechanical-design wrapper for a {@link neqsim.process.equipment.reservoir.WellFlow} unit.
 *
 * <p>
 * A well has no process-vessel shell to size, so this class carries no weight and instead exposes a rough, configurable
 * all-in drilling-and-completion CAPEX through a {@link WellFlowCostEstimate}. This lets the whole-system cost rollups
 * ({@code ProcessCostEstimate} and {@code SystemMechanicalDesign}) include the subsurface CAPEX when estimating cost
 * from reservoir to market.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class WellFlowMechanicalDesign extends MechanicalDesign {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Constructor for WellFlowMechanicalDesign.
     *
     * @param processEquipment the well equipment
     */
    public WellFlowMechanicalDesign(ProcessEquipmentInterface processEquipment) {
        super(processEquipment);
        costEstimate = new WellFlowCostEstimate(this);
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellCapexUsd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellCapexUsd(double wellCapexUsd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
