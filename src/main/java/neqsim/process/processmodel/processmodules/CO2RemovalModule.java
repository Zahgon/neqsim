package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessModuleBaseClass;

/**
 * CO2RemovalModule class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class CO2RemovalModule extends ProcessModuleBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CO2RemovalModule.class);

    protected StreamInterface streamToAbsorber = null, streamFromAbsorber = null, gasFromCO2Stripper = null;

    protected Separator inletSeparator = null;

    /**
     * Constructor for CO2RemovalModule.
     *
     * @param name a {@link java.lang.String} object
     */
    public CO2RemovalModule(String name) {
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
    public void initializeStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initializeModule() {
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
