package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkCPAstatoil;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * HydrateInhibitorConcentrationFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class HydrateInhibitorConcentrationFlash extends ConstantDutyTemperatureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(HydrateInhibitorConcentrationFlash.class);

    double hydT = 273.15;

    String inhibitor = "MEG";

    /**
     * Constructor for HydrateInhibitorConcentrationFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param inhibitor a {@link java.lang.String} object
     * @param hydrateTemperature a double
     */
    public HydrateInhibitorConcentrationFlash(SystemInterface system, String inhibitor, double hydrateTemperature) {
        super(system);
        hydT = hydrateTemperature;
        this.inhibitor = inhibitor;
    }

    public void stop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
