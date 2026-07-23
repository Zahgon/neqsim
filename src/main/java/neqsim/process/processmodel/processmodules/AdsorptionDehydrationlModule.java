package neqsim.process.processmodel.processmodules;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.adsorber.SimpleAdsorber;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessModuleBaseClass;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * AdsorptionDehydrationlModule class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class AdsorptionDehydrationlModule extends ProcessModuleBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AdsorptionDehydrationlModule.class);

    protected StreamInterface gasStreamToAdsorber = null;

    protected StreamInterface gasStreamFromAdsorber = null;

    protected SimpleAdsorber[] adsorber = null;

    double regenerationCycleTime = 1.0;

    double waterDewPontTemperature = 273.15 - 10.0;

    double designFlow = 1.0;

    double designAdsorptionTemperature = 298.0;

    double designRegenerationTemperature = 440.0;

    double designAdsorptionPressure = 60.0;

    int numberOfAdsorptionBeds = 3;

    double adsorberInternalDiameter = 1.0;

    double adsorbentFillingHeight = 3.0;

    /**
     * Constructor for AdsorptionDehydrationlModule.
     *
     * @param name a {@link java.lang.String} object
     */
    public AdsorptionDehydrationlModule(String name) {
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
    public ProcessEquipmentInterface getUnit(String unitName) {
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
    public void setSpecification(String specificationName, double value) {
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

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
