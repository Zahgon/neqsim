package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;

/**
 * NMVOCAnalyser class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class NMVOCAnalyser extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for NMVOCAnalyser.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public NMVOCAnalyser(StreamInterface stream) {
        this("NM VOC Analyser", stream);
    }

    /**
     * Constructor for NMVOCAnalyser.
     *
     * @param name Name of NMVOCAnalyser
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public NMVOCAnalyser(String name, StreamInterface stream) {
        super(name, "kg/hr", stream);
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getnmVOCFlowRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
