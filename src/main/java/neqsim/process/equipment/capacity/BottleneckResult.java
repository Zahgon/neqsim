package neqsim.process.equipment.capacity;

import neqsim.process.equipment.ProcessEquipmentInterface;

/**
 * Result class containing information about the bottleneck equipment and constraint.
 *
 * <p>
 * This class is returned by ProcessSystem.findBottleneck() and contains the equipment that is limiting process
 * capacity, along with the specific constraint that is most limiting.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class BottleneckResult {

    /**
     * The equipment that is the bottleneck.
     */
    private final ProcessEquipmentInterface equipment;

    /**
     * The most limiting constraint on the bottleneck equipment.
     */
    private final CapacityConstraint constraint;

    /**
     * The utilization of the bottleneck constraint.
     */
    private final double utilization;

    /**
     * Creates a bottleneck result.
     *
     * @param equipment the bottleneck equipment (may be null if no constraints defined)
     * @param constraint the limiting constraint (may be null if no constraints defined)
     * @param utilization the utilization as fraction (1.0 = 100%)
     */
    public BottleneckResult(ProcessEquipmentInterface equipment, CapacityConstraint constraint, double utilization) {
        this.equipment = equipment;
        this.constraint = constraint;
        this.utilization = utilization;
    }

    public static BottleneckResult empty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasBottleneck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessEquipmentInterface getEquipment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEquipmentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CapacityConstraint getConstraint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConstraintName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUtilizationPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isNearLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMarginPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
