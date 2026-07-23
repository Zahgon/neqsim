package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * addIonToScaleSaturation class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class AddIonToScaleSaturation extends ConstantDutyTemperatureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AddIonToScaleSaturation.class);

    String saltName = "";

    String scaleSaltName = "";

    String nameOfIonToBeAdded = "";

    int phaseNumber = 1;

    String[][] resultTable = null;

    /**
     * Constructor for addIonToScaleSaturation.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param phaseNumber a int
     * @param scaleSaltName a {@link java.lang.String} object
     * @param nameOfIonToBeAdded a {@link java.lang.String} object
     */
    public AddIonToScaleSaturation(SystemInterface system, int phaseNumber, String scaleSaltName, String nameOfIonToBeAdded) {
        super(system);
        this.phaseNumber = phaseNumber;
        this.scaleSaltName = scaleSaltName;
        this.nameOfIonToBeAdded = nameOfIonToBeAdded;
        logger.info("ok ");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
