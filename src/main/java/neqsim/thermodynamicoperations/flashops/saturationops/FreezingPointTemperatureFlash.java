package neqsim.thermodynamicoperations.flashops.saturationops;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * freezingPointTemperatureFlash class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class FreezingPointTemperatureFlash extends ConstantDutyTemperatureFlash implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FreezingPointTemperatureFlash.class);

    public boolean noFreezeFlash = true;

    public int Niterations = 0;

    public String name = "Frz";

    public String phaseName = "oil";

    /**
     * Constructor for freezingPointTemperatureFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public FreezingPointTemperatureFlash(SystemInterface system) {
        super(system);
    }

    /**
     * Constructor for freezingPointTemperatureFlash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Freeze a boolean
     */
    public FreezingPointTemperatureFlash(SystemInterface system, boolean Freeze) {
        super(system);
        noFreezeFlash = Freeze;
    }

    public double calcFunc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void printToFile(String name, String[] FCompNames, double[] FCompTemp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
