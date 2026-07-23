package neqsim.thermodynamicoperations.flashops.saturationops;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkSchwartzentruberEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * FreezeOut class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class FreezeOut extends ConstantDutyTemperatureFlash implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FreezeOut.class);

    public double[] FCompTemp = new double[10];

    public String[] FCompNames = new String[10];

    public boolean noFreezeFlash = true;

    /**
     * Constructor for FreezeOut.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public FreezeOut(SystemInterface system) {
        super(system);
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // end Main
    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
