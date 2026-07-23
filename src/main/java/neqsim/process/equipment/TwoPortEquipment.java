package neqsim.process.equipment;

import java.util.Collections;
import java.util.List;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;

/**
 * Abstract class defining ProcessEquipment with one inlet and one outlet.
 *
 * @author ASMF
 * @version $Id: $Id
 */
public abstract class TwoPortEquipment extends ProcessEquipmentBaseClass implements TwoPortInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected StreamInterface inStream;

    protected StreamInterface outStream;

    /**
     * Constructor for TwoPortEquipment.
     *
     * @param name Name of TwoPortEquipment
     */
    public TwoPortEquipment(String name) {
        super(name);
    }

    /**
     * Constructor for TwoPortEquipment.
     *
     * @param name Name of TwoPortEquipment
     * @param stream Stream to set as inlet Stream. A clone of stream is set as outlet stream.
     */
    public TwoPortEquipment(String name, StreamInterface stream) {
        this(name);
        this.setInletStream(stream);
    }

    @Override
    public double getInletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getInletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.util.validation.ValidationResult validateSetup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
