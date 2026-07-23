package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.separator.ThreePhaseSeparator;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.Recycle;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SeparationTrainModuleSimple class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SeparationTrainModuleSimple extends ProcessModuleBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected StreamInterface feedStream = null;

    protected StreamInterface gasExitStream = null;

    protected StreamInterface oilExitStream = null;

    // ThreePhaseSeparator thirdStageSeparator = null;
    Separator gasInletScrubber = null;

    Cooler oilCooler;

    // bar'
    double secondstagePressure = 15.00;

    // bar
    double thirdstagePressure = 1.50;

    double heatedOilTemperature = 273.15 + 50;

    double exitGasScrubberTemperature = 273.15 + 30;

    double firstStageCompressorAfterCoolerTemperature = 273.15 + 30;

    double exportOilTemperature = 273.15 + 30;

    /**
     * Constructor for SeparationTrainModuleSimple.
     *
     * @param name a {@link java.lang.String} object
     */
    public SeparationTrainModuleSimple(String name) {
        super(name);
    }

    @Override
    public void addInputStream(String streamName, StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutputStream(String streamName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeModule() {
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

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
