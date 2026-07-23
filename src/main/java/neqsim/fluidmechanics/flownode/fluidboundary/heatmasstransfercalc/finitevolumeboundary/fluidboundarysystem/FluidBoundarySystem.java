package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem;

import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarynode.FluidBoundaryNodeInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysolver.FluidBoundarySolver;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysolver.FluidBoundarySolverInterface;

/**
 * FluidBoundarySystem class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FluidBoundarySystem implements FluidBoundarySystemInterface {

    protected FluidBoundaryInterface boundary;

    protected int numberOfNodes = 10;

    protected double filmThickness = 0.01;

    protected FluidBoundaryNodeInterface[] nodes;

    protected boolean reactive = false;

    protected FluidBoundarySolverInterface solver;

    /**
     * Constructor for FluidBoundarySystem.
     */
    public FluidBoundarySystem() {
    }

    /**
     * Constructor for FluidBoundarySystem.
     *
     * @param boundary a {@link neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface}
     * object
     */
    public FluidBoundarySystem(FluidBoundaryInterface boundary) {
        this.boundary = boundary;
        reactive = false;
    }

    @Override
    public void addBoundary(FluidBoundaryInterface boundary) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfNodes(int nodes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FluidBoundaryNodeInterface getNode(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFilmThickness(double filmThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getNodeLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFilmThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FluidBoundaryInterface getFluidBoundary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void createSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
