package neqsim.process.measurementdevice;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * MultiPhaseMeter class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class MultiPhaseMeter extends StreamMeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MultiPhaseMeter.class);

    double pressure = 1.01325;

    double temperature = 288.15;

    String unitT;

    String unitP;

    /**
     * Constructor for MultiPhaseMeter.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public MultiPhaseMeter(StreamInterface stream) {
        this("Multi Phase Meter", stream);
    }

    /**
     * Constructor for MultiPhaseMeter.
     *
     * @param name a {@link java.lang.String} object
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public MultiPhaseMeter(String name, StreamInterface stream) {
        super(name, "kg/hr", stream);
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure, String unitP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature, String unitT) {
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
