package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.compressor.CompressorInterface;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * PropaneCoolingModule class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class PropaneCoolingModule extends ProcessModuleBaseClass {

    /**
     * Constructor for PropaneCoolingModule.
     *
     * @param name a {@link java.lang.String} object
     */
    public PropaneCoolingModule(String name) {
        super(name);
    }

    public void setCondenserTemperature(double condenserTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVaporizerTemperature(double vaporizerTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    StreamInterface refrigerantStream;

    // Kelvin
    private double condenserTemperature = 273.15 + 30.0;

    // Kelvin
    private double vaporizerTemperature = 273.15 - 40.0;

    @Override
    public void addInputStream(String streamName, StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutputStream(String streamName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeModule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSpecification(String specificationName, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
