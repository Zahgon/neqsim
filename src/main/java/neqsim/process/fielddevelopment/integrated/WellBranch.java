package neqsim.process.fielddevelopment.integrated;

/**
 * A well branch in an integrated production network.
 *
 * <p>
 * A well branch connects a fixed-pressure reservoir node to a downstream node (typically a wellhead or a manifold). Its
 * deliverability is represented by a {@link WellDeliverabilityCurve} (a reduced IPR + VLP surrogate). The branch is
 * reservoir-pressure aware: the curve is built at a reference reservoir pressure and the delivered rate scales with the
 * actual reservoir node pressure, so the same branch can be reused as the reservoir depletes during a
 * production-profile run.
 * </p>
 *
 * <p>
 * An optional choke factor (0..1) and a gas-lift uplift factor (&ge; 1) multiply the deliverability, allowing chokes
 * and gas lift to participate directly in the network equilibrium.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see NetworkNewtonSolver
 * @see WellDeliverabilityCurve
 */
public class WellBranch implements NetworkBranch {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final String fromNode;

    private final String toNode;

    private final WellDeliverabilityCurve curve;

    // bara
    private double referenceReservoirPressure;

    // 0..1
    private double chokeFactor = 1.0;

    // >= 1.0, gas-lift deliverability uplift
    private double liftFactor = 1.0;

    // Sm3/day (diagnostic)
    private double lastRate;

    /**
     * Creates a well branch.
     *
     * @param name unique branch name
     * @param reservoirNode upstream reservoir node name
     * @param downstreamNode downstream node name (wellhead/manifold)
     * @param curve well deliverability curve
     * @param referenceReservoirPressureBara reservoir pressure at which the curve was built, in bara
     */
    public WellBranch(String name, String reservoirNode, String downstreamNode, WellDeliverabilityCurve curve, double referenceReservoirPressureBara) {
        this.name = name;
        this.fromNode = reservoirNode;
        this.toNode = downstreamNode;
        this.curve = curve;
        this.referenceReservoirPressure = referenceReservoirPressureBara;
    }

    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFromNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getToNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double flow(double reservoirPressureBara, double downstreamPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setChokeFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getChokeFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiftFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiftFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceReservoirPressure(double referenceReservoirPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WellDeliverabilityCurve getCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
