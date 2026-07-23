package neqsim.process.measurementdevice;

import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * pHProbe class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class pHProbe extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected SystemInterface reactiveThermoSystem;

    protected ThermodynamicOperations thermoOps;

    private double alkalinity = 0.0;

    private transient StreamInterface lastMeasuredStream;

    private double lastMeasuredAlkalinity = Double.NaN;

    private double lastMeasuredPH = Double.NaN;

    private boolean hasCachedPH = false;

    /**
     * Constructor for pHProbe.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public pHProbe(StreamInterface stream) {
        this("phProbe", stream);
    }

    /**
     * Constructor for pHProbe.
     *
     * @param name Name of pHProbe
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public pHProbe(String name, StreamInterface stream) {
        super(name, "", stream);
    }

    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAlkalinity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAlkalinity(double alkalinity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
