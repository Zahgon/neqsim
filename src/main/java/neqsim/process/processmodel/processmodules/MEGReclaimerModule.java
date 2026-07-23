package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.heatexchanger.Heater;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.pump.Pump;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * MEGReclaimerModule class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class MEGReclaimerModule extends ProcessModuleBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MEGReclaimerModule.class);

    protected StreamInterface streamToReclaimer = null;

    protected StreamInterface streamToWaterRemoval = null;

    protected StreamInterface streamFromBoosterCompressor = null;

    protected StreamInterface streamWithWaste = null;

    ThrottlingValve inletValve = null;

    Mixer inletMixer = null;

    protected Separator flashSeparator = null;

    Pump MEGRecircPump = null;

    Heater MEGrecircHeater = null;

    ThrottlingValve recircValve = null;

    Heater vacumCooler = null;

    double reclaimerPressure = 0.17;

    /**
     * Constructor for MEGReclaimerModule.
     *
     * @param name a {@link java.lang.String} object
     */
    public MEGReclaimerModule(String name) {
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
    public void initializeStreams() {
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

    public void setOperationPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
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
}
