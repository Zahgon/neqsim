package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * MolarMassAnalyser class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class MolarMassAnalyser extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for MolarMassAnalyser.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public MolarMassAnalyser(StreamInterface stream) {
        this("molar mass analyser", stream);
    }

    /**
     * Constructor for MolarMassAnalyser.
     *
     * @param name Name of MolarMassAnalyser
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public MolarMassAnalyser(String name, StreamInterface stream) {
        super(name, "gr/mol", stream);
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
