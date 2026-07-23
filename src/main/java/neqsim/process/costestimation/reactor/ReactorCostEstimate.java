package neqsim.process.costestimation.reactor;

import neqsim.process.costestimation.CostEstimationCalculator;
import neqsim.process.costestimation.UnitCostEstimateBaseClass;
import neqsim.process.mechanicaldesign.reactor.ReactorMechanicalDesign;

/**
 * Screening-level purchased equipment cost estimator for reactor vessels.
 *
 * <p>
 * The estimate combines a vertical pressure-vessel cost with catalyst, bed internals, distributors, and nozzles. It is
 * intended for early reservoir-to-market and topside process screening where the reactor duty is represented by a
 * NeqSim reactor unit and {@link ReactorMechanicalDesign} has produced vessel and catalyst dimensions.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class ReactorCostEstimate extends UnitCostEstimateBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Typical loaded catalyst purchase cost in USD per kg for screening estimates.
     */
    private double catalystCostUSDPerKg = 8.0;

    /**
     * Fraction of vessel cost added for distributors, support grids, nozzles, and instrumentation.
     */
    private double internalsFraction = 0.45;

    /**
     * Fixed distributor/support allowance per catalyst bed in USD.
     */
    private double bedAllowanceUSD = 25000.0;

    /**
     * Constructor for ReactorCostEstimate.
     *
     * @param mechanicalEquipment the reactor mechanical design
     */
    public ReactorCostEstimate(ReactorMechanicalDesign mechanicalEquipment) {
        super(mechanicalEquipment);
        setEquipmentType("reactor");
    }

    public void setCatalystCostUSDPerKg(double catalystCostUSDPerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInternalsFraction(double internalsFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected double calcPurchasedEquipmentCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
