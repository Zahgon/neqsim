package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * PressureTransmitter class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class PressureTransmitter extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PressureTransmitter.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public PressureTransmitter(StreamInterface stream) {
        this("Pressure Transmitter", stream);
    }

    /**
     * Constructor for PressureTransmitter.
     *
     * @param name Name of PressureTransmitter
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public PressureTransmitter(String name, StreamInterface stream) {
        super(name, "bar", stream);
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void applyFieldValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
