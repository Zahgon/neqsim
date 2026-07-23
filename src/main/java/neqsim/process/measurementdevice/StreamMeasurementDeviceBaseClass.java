package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;

/**
 * Abstract MeasurementDeviceBaseClass class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public abstract class StreamMeasurementDeviceBaseClass extends MeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected StreamInterface stream = null;

    /**
     * Constructor for MeasurementDeviceBaseClass.
     *
     * @param name Name of the object
     * @param unit Engineering unit of the measurement
     * @param stream Streaminterface object to measure from
     */
    public StreamMeasurementDeviceBaseClass(String name, String unit, StreamInterface stream) {
        super(name, unit);
        setStream(stream);
    }

    public StreamInterface getStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
