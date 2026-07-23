package neqsim.pvtsimulation.simulation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SlimTubeSim class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SlimTubeSim extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SlimTubeSim.class);

    SystemInterface inectionGasSystem = null;

    private int numberOfSlimTubeNodes = 200;

    SystemInterface[] slimTubeNodeSystem = null;

    /**
     * Constructor for SlimTubeSim.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param injectionGas a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SlimTubeSim(SystemInterface tempSystem, SystemInterface injectionGas) {
        super(tempSystem);
        inectionGasSystem = injectionGas;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfSlimTubeNodes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfSlimTubeNodes(int numberOfSlimTubeNodes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
