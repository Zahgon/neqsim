package neqsim.process.safety.overpressure;

import java.io.Serializable;

/**
 * Immutable description of one relief load contributing to a shared disposal (flare or vent) network.
 *
 * <p>
 * Each contribution captures the governing relief load of a single protected item together with a flag indicating
 * whether that load is concurrent with the other contributions in the network (for example, all items exposed to the
 * same fire zone relieve simultaneously per API STD 521 section 5.3).
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ReliefLoadContribution implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String itemName;

    private final ReliefCause cause;

    private final ReliefPhase phase;

    private final double massFlowKgPerS;

    private final boolean simultaneous;

    /**
     * Creates a relief load contribution.
     *
     * @param itemName the protected-item name; not null
     * @param cause the governing relief cause; not null
     * @param phase the relief phase; not null
     * @param massFlowKgPerS the governing relief mass flow [kg/s]
     * @param simultaneous true if this load is concurrent with the other network contributions
     */
    public ReliefLoadContribution(String itemName, ReliefCause cause, ReliefPhase phase, double massFlowKgPerS, boolean simultaneous) {
        this.itemName = itemName;
        this.cause = cause;
        this.phase = phase;
        this.massFlowKgPerS = massFlowKgPerS;
        this.simultaneous = simultaneous;
    }

    public String getItemName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefCause getCause() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefPhase getPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassFlowKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMassFlowKgPerHr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSimultaneous() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
