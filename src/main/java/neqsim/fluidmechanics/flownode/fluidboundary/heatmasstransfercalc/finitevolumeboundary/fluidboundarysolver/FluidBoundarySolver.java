/*
 * FluidBoundarySolver.java
 *
 * Created on 8. august 2001, 14:51
 */
package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysolver;

import Jama.Matrix;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.FluidBoundarySystemInterface;
import neqsim.mathlib.generalmath.TDMAsolve;

/**
 * FluidBoundarySolver class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FluidBoundarySolver implements FluidBoundarySolverInterface {

    FluidBoundarySystemInterface boundary;

    double[][] xNew;

    protected Matrix[] solMatrix;

    protected Matrix[] diffMatrix;

    protected double[] a;

    protected double[] b;

    protected double[] c;

    protected double[] r;

    boolean reactive = false;

    /**
     * Constructor for FluidBoundarySolver.
     */
    public FluidBoundarySolver() {
    }

    /**
     * Constructor for FluidBoundarySolver.
     *
     * @param boundary a
     * {@link neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.FluidBoundarySystemInterface}
     * object
     */
    public FluidBoundarySolver(FluidBoundarySystemInterface boundary) {
        this.boundary = boundary;
        this.initProfiles();
        a = new double[boundary.getNumberOfNodes()];
        b = new double[boundary.getNumberOfNodes()];
        c = new double[boundary.getNumberOfNodes()];
        r = new double[boundary.getNumberOfNodes()];
        solMatrix = new Matrix[boundary.getNode(0).getBulkSystem().getPhases()[0].getNumberOfComponents()];
        diffMatrix = new Matrix[boundary.getNode(0).getBulkSystem().getPhases()[0].getNumberOfComponents()];
        for (int k = 0; k < boundary.getNode(0).getBulkSystem().getPhases()[0].getNumberOfComponents(); k++) {
            diffMatrix[k] = new Matrix(a, 1).transpose();
            solMatrix[k] = new Matrix(a, 1).transpose();
        }
    }

    /**
     * Constructor for FluidBoundarySolver.
     *
     * @param boundary a
     * {@link neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.FluidBoundarySystemInterface}
     * * object
     * @param reactive a boolean
     */
    public FluidBoundarySolver(FluidBoundarySystemInterface boundary, boolean reactive) {
        this(boundary);
        this.reactive = reactive;
    }

    public void initProfiles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initComposition(int iter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComponentConservationMatrix(int componentNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarFlux(int componentNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
