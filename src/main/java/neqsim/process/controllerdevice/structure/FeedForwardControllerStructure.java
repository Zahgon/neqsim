package neqsim.process.controllerdevice.structure;

import neqsim.process.controllerdevice.ControllerDeviceInterface;
import neqsim.process.measurementdevice.MeasurementDeviceInterface;

/**
 * Feed-forward control structure combining a feedback controller with a feed-forward contribution based on a measured
 * disturbance.
 *
 * @author esol
 */
public class FeedForwardControllerStructure implements ControlStructureInterface {

    private static final long serialVersionUID = 1000;

    private final ControllerDeviceInterface feedbackController;

    private final MeasurementDeviceInterface disturbanceMeasurement;

    private double feedForwardGain = 0.0;

    private double output = 0.0;

    private boolean isActive = true;

    /**
     * Create a feed-forward control structure.
     *
     * @param feedbackController feedback controller
     * @param disturbanceMeasurement measurement providing disturbance signal
     */
    public FeedForwardControllerStructure(ControllerDeviceInterface feedbackController, MeasurementDeviceInterface disturbanceMeasurement) {
        this.feedbackController = feedbackController;
        this.disturbanceMeasurement = disturbanceMeasurement;
    }

    public void setFeedForwardGain(double gain) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setActive(boolean isActive) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
