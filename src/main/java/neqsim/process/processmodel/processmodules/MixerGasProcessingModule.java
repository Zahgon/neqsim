package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.pump.Pump;
import neqsim.process.equipment.pump.PumpInterface;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.Recycle;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * MixerGasProcessingModule class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class MixerGasProcessingModule extends ProcessModuleBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    StreamInterface feedStream;

    StreamInterface gasExitStream;

    StreamInterface oilExitStream;

    StreamInterface glycolFeedStream;

    StreamInterface glycolExitStream;

    Separator glycolScrubber;

    Separator inletSeparator;

    // bar'
    double inletSepTemperature = 50.00;

    double gasScrubberTemperature = 30.00;

    double firstStageOutPressure = 110.0;

    double glycolScrubberTemperature = 20.0;

    double secondStageOutPressure = 200.0;

    double glycolInjectionRate = 10.0;

    double exportGasTemperature = 273.15 + 30.0;

    double liquidPumpPressure = 150.0;

    Compressor secondStageCompressor;

    Pump oilPump;

    Cooler secondStageAfterCooler;

    /**
     * Constructor for MixerGasProcessingModule.
     *
     * @param name a {@link java.lang.String} object
     */
    public MixerGasProcessingModule(String name) {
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
    public void initializeModule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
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
