/*
 * TemperatureTransmitter.java
 *
 * Created on 6. juni 2006, 15:24
 */
package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * TemperatureTransmitter class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class TemperatureTransmitter extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for TemperatureTransmitter.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public TemperatureTransmitter(StreamInterface stream) {
        this("Temperature Transmitter", stream);
    }

    /**
     * Constructor for TemperatureTransmitter.
     *
     * @param name Name of TemperatureTransmitter
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public TemperatureTransmitter(String name, StreamInterface stream) {
        super(name, "K", stream);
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
