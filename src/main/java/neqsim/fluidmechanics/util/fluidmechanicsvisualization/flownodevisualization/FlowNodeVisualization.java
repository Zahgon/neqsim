/*
 * FlowNodeVisualization.java
 *
 * Created on 5. august 2001, 16:27
 */
package neqsim.fluidmechanics.util.fluidmechanicsvisualization.flownodevisualization;

import neqsim.fluidmechanics.flownode.FlowNodeInterface;

/**
 * FlowNodeVisualization class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FlowNodeVisualization implements FlowNodeVisualizationInterface {

    public double[] temperature = new double[2];

    public double[] reynoldsNumber = new double[2];

    public double[] interfaceTemperature = new double[2];

    public double[] pressure = new double[2];

    public double[] velocity = new double[2];

    public double[] phaseFraction = new double[2];

    public double[] wallContactLength = new double[2];

    public double[][] bulkComposition, interfaceComposition, effectiveMassTransferCoefficient, effectiveSchmidtNumber;

    public double[][] molarFlux;

    public double interphaseContactLength = 0.0;

    public double nodeCenter;

    public int numberOfComponents = 0;

    /**
     * Constructor for FlowNodeVisualization.
     */
    public FlowNodeVisualization() {
    }

    @Override
    public void setData(FlowNodeInterface node) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfComponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterphaseContactLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWallContactLength(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressure(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getReynoldsNumber(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDistanceToCenterOfNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterfaceTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVelocity(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getBulkComposition(int i, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInterfaceComposition(int i, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMolarFlux(int i, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEffectiveMassTransferCoefficient(int i, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEffectiveSchmidtNumber(int i, int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPhaseFraction(int phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
