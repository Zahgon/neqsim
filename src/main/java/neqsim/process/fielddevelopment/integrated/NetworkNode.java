package neqsim.process.fielddevelopment.integrated;

import java.io.Serializable;

/**
 * A node in an integrated production network.
 *
 * <p>
 * Nodes are connection points between branches ({@link NetworkBranch}). A node carries a pressure that is either fixed
 * (a boundary condition such as a reservoir datum pressure or an export sink pressure) or solved for by
 * {@link NetworkNewtonSolver}. An optional external rate models a source (injection, positive) or sink (offtake,
 * negative) attached directly to the node.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 * @see NetworkNewtonSolver
 * @see NetworkBranch
 */
public class NetworkNode implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Classification of a network node.
     */
    public enum NodeType {

        /**
         * Reservoir datum with a fixed (boundary) pressure that drives inflow.
         */
        RESERVOIR,
        /**
         * A pipe/manifold junction whose pressure is solved for.
         */
        JUNCTION,
        /**
         * A gathering manifold whose pressure is solved for.
         */
        MANIFOLD,
        /**
         * A fixed-pressure boundary sink (separator inlet, export header).
         */
        SINK,
        /**
         * A fixed-pressure boundary source.
         */
        SOURCE
    }

    private final String name;

    private NodeType type;

    private boolean pressureFixed;

    // bara
    private double pressure;

    // Sm3/day, positive = injection into node, negative = offtake
    private double externalRate;

    /**
     * Creates a network node.
     *
     * @param name unique node name
     * @param type node classification
     * @param pressureBara initial or fixed pressure in bara
     * @param pressureFixed true if the pressure is a boundary condition (not solved for)
     */
    public NetworkNode(String name, NodeType type, double pressureBara, boolean pressureFixed) {
        this.name = name;
        this.type = type;
        this.pressure = pressureBara;
        this.pressureFixed = pressureFixed;
    }

    public static NetworkNode reservoir(String name, double reservoirPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static NetworkNode manifold(String name, double initialPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static NetworkNode sink(String name, double sinkPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public NodeType getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPressureFixed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureFixed(boolean fixed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getExternalRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExternalRate(double rateSm3PerDay) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
