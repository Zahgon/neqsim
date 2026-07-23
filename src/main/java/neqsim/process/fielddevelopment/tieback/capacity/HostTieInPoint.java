package neqsim.process.fielddevelopment.tieback.capacity;

import java.io.Serializable;

/**
 * Mapping between production-profile rates and an attached host process model stream.
 *
 * <p>
 * The tie-in planner uses this object when a {@code HostFacility} has an attached process model. The configured stream
 * is scaled to the base-plus-accepted-satellite load, the process is run, and equipment capacity constraints are
 * inspected. Conversion factors translate field-production units into the flow unit used by the NeqSim stream.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class HostTieInPoint implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Process stream reference, for example "Host Feed" or "HP Sep.gasOut".
     */
    private final String processStreamReference;

    /**
     * Flow unit used when setting the process stream rate.
     */
    private final String processRateUnit;

    /**
     * Optional fixed base process rate in the process-rate unit.
     */
    private double baseProcessRate = Double.NaN;

    /**
     * Process-rate-unit factor per MSm3/d gas.
     */
    private double gasToProcessRateFactor = 1.0;

    /**
     * Process-rate-unit factor per bbl/d oil.
     */
    private double oilToProcessRateFactor = 0.0;

    /**
     * Process-rate-unit factor per m3/d water.
     */
    private double waterToProcessRateFactor = 0.0;

    /**
     * Process-rate-unit factor per m3/d total liquid.
     */
    private double liquidToProcessRateFactor = 0.0;

    /**
     * Creates a tie-in point for a process stream.
     *
     * @param processStreamReference stream reference resolved by {@code ProcessSystem}
     * @param processRateUnit flow unit used by the target stream
     */
    public HostTieInPoint(String processStreamReference, String processRateUnit) {
        this.processStreamReference = processStreamReference;
        this.processRateUnit = processRateUnit == null || processRateUnit.trim().isEmpty() ? "kg/hr" : processRateUnit;
    }

    public String getProcessStreamReference() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getProcessRateUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBaseProcessRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HostTieInPoint setBaseProcessRate(double baseProcessRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HostTieInPoint setGasToProcessRateFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HostTieInPoint setOilToProcessRateFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HostTieInPoint setWaterToProcessRateFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public HostTieInPoint setLiquidToProcessRateFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double toProcessRate(ProductionLoad load) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
