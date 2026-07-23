package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * VolumeFlowTransmitter class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class VolumeFlowTransmitter extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private int measuredPhaseNumber = 0;

    /**
     * Constructor for VolumeFlowTransmitter.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public VolumeFlowTransmitter(StreamInterface stream) {
        this("volume flow rate", stream);
    }

    /**
     * Constructor for VolumeFlowTransmitter.
     *
     * @param name Name of VolumeFlowTransmitter
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public VolumeFlowTransmitter(String name, StreamInterface stream) {
        super(name, "m^3/hr", stream);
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

    public int getMeasuredPhaseNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredPhaseNumber(int measuredPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
