package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.compressor.Compressor;
import neqsim.process.equipment.distillation.DistillationColumn;
import neqsim.process.equipment.expander.Expander;
import neqsim.process.equipment.heatexchanger.Cooler;
import neqsim.process.equipment.heatexchanger.HeatExchanger;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.splitter.Splitter;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.Recycle;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.equipment.valve.ValveInterface;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * DPCUModule class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class DPCUModule extends ProcessModuleBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ProcessModuleBaseClass.class);

    StreamInterface ethaneOvhComp;

    StreamInterface gasDistColumnExit;

    StreamInterface liquidDistColumnExit;

    StreamInterface feedStream;

    StreamInterface gasExitStream;

    StreamInterface oilExitStream;

    StreamInterface glycolFeedStream;

    StreamInterface glycolExitStream;

    Separator glycolScrubber;

    Separator inletSeparator;

    double inletSepTemperature = 50.00;

    double pressureAfterRedValve = 55.0;

    double gasScrubberTemperature = 30.00;

    double firstStageOutPressure = 110.0;

    double glycolScrubberTemperature = 20.0;

    double secondStageOutPressure = 200.0;

    double glycolInjectionRate = 10.0;

    double exportGasTemperature = 273.15 + 30.0;

    double liquidPumpPressure = 150.0;

    Separator LTseparator;

    HeatExchanger heatExchanger1;

    ThrottlingValve valve1;

    Expander expander;

    Compressor compressor1;

    Mixer mixer;

    DistillationColumn distColumn;

    /**
     * Constructor for DPCUModule.
     *
     * @param name a {@link java.lang.String} object
     */
    public DPCUModule(String name) {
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

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
