package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;

/**
 * WellAllocator class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class WellAllocator extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected StreamInterface exportGasStream = null;

    protected StreamInterface exportOilStream = null;

    /**
     * Constructor for WellAllocator.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public WellAllocator(StreamInterface stream) {
        this("Well Allocator", stream);
    }

    /**
     * Constructor for WellAllocator.
     *
     * @param name a {@link java.lang.String} object
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public WellAllocator(String name, StreamInterface stream) {
        super(name, "kg/hr", stream);
    }

    public void setExportGasStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExportOilStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeasuredValue(String measurement, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
