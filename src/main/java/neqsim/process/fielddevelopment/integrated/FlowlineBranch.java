package neqsim.process.fielddevelopment.integrated;

/**
 * A flowline (or generic pressure-drop) branch in an integrated production network.
 *
 * <p>
 * The branch represents the hydraulic resistance between two nodes using a quadratic pressure-drop law that captures
 * both laminar/friction and turbulent/kinetic contributions plus a static elevation head:
 * </p>
 *
 * <p>
 * dP = pUp - pDown = staticHead + a&middot;q + b&middot;q&sup2;
 * </p>
 *
 * <p>
 * where {@code a} (bar per Sm3/day) and {@code b} (bar per (Sm3/day)&sup2;) are friction coefficients and
 * {@code staticHead} (bar) is the elevation/hydrostatic term. Given the two node pressures the branch inverts this
 * relation to return the volumetric flow, which lets it slot directly into the {@link NetworkNewtonSolver} node-balance
 * equations. Coefficients can be set directly, derived from a single reference operating point, or fitted to a detailed
 * multiphase pipe model with {@link #fromBeggsBrillSample}.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see NetworkNewtonSolver
 */
public class FlowlineBranch implements NetworkBranch {

    private static final long serialVersionUID = 1000L;

    private final String name;

    private final String fromNode;

    private final String toNode;

    // a, bar per Sm3/day
    private double linearCoeff;

    // b, bar per (Sm3/day)^2
    private double quadraticCoeff;

    // bar
    private double staticHead;

    // Sm3/day (diagnostic)
    private double lastRate;

    /**
     * Creates a flowline branch with explicit pressure-drop coefficients.
     *
     * @param name unique branch name
     * @param fromNode upstream node name
     * @param toNode downstream node name
     * @param linearCoeff linear friction coefficient a in bar per Sm3/day
     * @param quadraticCoeff quadratic friction coefficient b in bar per (Sm3/day)&sup2;
     * @param staticHeadBar static elevation head in bar (positive = upstream below downstream)
     */
    public FlowlineBranch(String name, String fromNode, String toNode, double linearCoeff, double quadraticCoeff, double staticHeadBar) {
        this.name = name;
        this.fromNode = fromNode;
        this.toNode = toNode;
        this.linearCoeff = linearCoeff;
        this.quadraticCoeff = quadraticCoeff;
        this.staticHead = staticHeadBar;
    }

    public static FlowlineBranch fromReferencePoint(String name, String fromNode, String toNode, double referencePressureDropBar, double referenceRateSm3PerDay, double staticHeadBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static FlowlineBranch fromBeggsBrillSample(String name, String fromNode, String toNode, neqsim.process.equipment.pipeline.PipeBeggsAndBrills pipe) {
        throw new UnsupportedOperationException("STUB: not implemented");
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
    public double flow(double upstreamPressureBara, double downstreamPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLinearCoeff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getQuadraticCoeff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStaticHead() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLastRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
