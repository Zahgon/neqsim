/*
 * EnhancementFactor.java
 *
 * Created on 3. august 2001, 08:45
 */
package neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.nonequilibriumfluidboundary.filmmodelboundary.reactivefilmmodel.enhancementfactor;

import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface;
import neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.finitevolumeboundary.fluidboundarysystem.FluidBoundarySystemInterface;

/**
 * EnhancementFactor class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class EnhancementFactor implements EnhancementFactorInterface {

    protected double[] enhancementVec = null;

    protected double[] hattaNumber = null;

    protected FluidBoundaryInterface fluidBoundary;

    protected FluidBoundarySystemInterface nonReactiveInterface, reactiveInterface;

    /**
     * Constructor for EnhancementFactor.
     */
    public EnhancementFactor() {
    }

    /**
     * Constructor for EnhancementFactor.
     *
     * @param fluidBoundary a
     * {@link neqsim.fluidmechanics.flownode.fluidboundary.heatmasstransfercalc.FluidBoundaryInterface} object
     */
    public EnhancementFactor(FluidBoundaryInterface fluidBoundary) {
        this();
        this.fluidBoundary = fluidBoundary;
        enhancementVec = new double[fluidBoundary.getBulkSystem().getPhases()[0].getNumberOfComponents()];
        hattaNumber = new double[fluidBoundary.getBulkSystem().getPhases()[0].getNumberOfComponents()];
    }

    public void calcEnhancementVec(int phase, int enhancementType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcEnhancementVec(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEnhancementVec(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getEnhancementVec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnhancementVec(int index, double enhancementVec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnhancementVec(double[] enhancementVec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOnesVec(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getHattaNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHattaNumber(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHattaNumber(double[] hattaNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
    /*
   * public FluidBoundarySystemInterface getNumericInterface(){ return numericInterface; }
   */
}
