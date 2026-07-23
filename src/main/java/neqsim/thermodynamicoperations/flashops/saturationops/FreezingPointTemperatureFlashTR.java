package neqsim.thermodynamicoperations.flashops.saturationops;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkSchwartzentruberEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * freezingPointTemperatureFlashTR class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class FreezingPointTemperatureFlashTR extends ConstantDutyTemperatureFlash implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FreezingPointTemperatureFlashTR.class);

    public boolean noFreezeFlash = true;

    public int Niterations = 0;

    public String[] FCompNames = new String[10];

    public double[] FCompTemp = new double[10];

    public int compnr;

    public String name = "Frz";

    public boolean CCequation = true;

    /**
     * Constructor for freezingPointTemperatureFlashTR.
     *
     * @param Freeze a boolean
     */
    public FreezingPointTemperatureFlashTR(boolean Freeze) {
        noFreezeFlash = Freeze;
    }

    /**
     * Constructor for freezingPointTemperatureFlashTR.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public FreezingPointTemperatureFlashTR(SystemInterface system) {
        super(system);
    }

    /**
     * Constructor for freezingPointTemperatureFlashTR.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Freeze a boolean
     */
    public FreezingPointTemperatureFlashTR(SystemInterface system, boolean Freeze) {
        super(system);
        noFreezeFlash = Freeze;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNiterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
