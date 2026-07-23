package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * WaterContentAnalyser class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class WaterContentAnalyser extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for WaterContentAnalyser.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public WaterContentAnalyser(StreamInterface stream) {
        this("water analyser", stream);
    }

    /**
     * Constructor for WaterContentAnalyser.
     *
     * @param name Name of WaterContentAnalyser
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public WaterContentAnalyser(String name, StreamInterface stream) {
        super(name, "kg/day", stream);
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
}
