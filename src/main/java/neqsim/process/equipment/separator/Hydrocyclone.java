package neqsim.process.equipment.separator;

import java.util.UUID;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Hydrocyclone class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class Hydrocyclone extends Separator {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double PDR = 1.4;

    double rejectRatio = 0.9;

    double underflowPressure = 1.0;

    double overflowPressure = 1.0;

    double separationEfficiency = 0.9;

    double oilInAqueous = 100e-6;

    StreamInterface waterOutStream = new Stream("waterOutStream", waterSystem);

    /**
     * Constructor for Hydrocyclone.
     *
     * @param name name of hydrosycolen
     */
    public Hydrocyclone(String name) {
        super(name);
    }

    /**
     * Constructor for Hydrocyclone.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public Hydrocyclone(String name, StreamInterface inletStream) {
        super(name, inletStream);
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getWaterOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOilOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
