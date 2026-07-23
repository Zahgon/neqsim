package neqsim.process.equipment.stream;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;

/**
 * VirtualStream class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class VirtualStream extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(VirtualStream.class);

    protected StreamInterface refStream = null;

    protected StreamInterface outStream = null;

    protected double flowRate;

    protected String flowUnit;

    protected boolean setFlowRate = false;

    protected double temperature;

    protected String temperatureUnit;

    protected boolean setTemperature = false;

    protected double pressure;

    protected String pressureUnit;

    protected boolean setPressure = false;

    protected double[] composition;

    protected String compositionUnit;

    protected boolean setComposition = false;

    /**
     * Constructor for VirtualStream.
     *
     * @param name a {@link java.lang.String} object
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public VirtualStream(String name, StreamInterface stream) {
        super(name);
        refStream = stream;
    }

    /**
     * Constructor for VirtualStream.
     *
     * @param name a {@link java.lang.String} object
     */
    public VirtualStream(String name) {
        super(name);
    }

    public void setReferenceStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowRate(double rate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setComposition(double[] comps, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temp, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pres, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean solved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
