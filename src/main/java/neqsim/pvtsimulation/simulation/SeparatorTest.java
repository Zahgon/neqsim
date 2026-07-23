package neqsim.pvtsimulation.simulation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SeparatorTest class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class SeparatorTest extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SeparatorTest.class);

    double[] temperature = null;

    double[] pressure = null;

    double[] Sm3gas, m3oil;

    private double[] Bofactor;

    private double[] GOR = null;

    double oilVolumeStdCond = 0;

    /**
     * Constructor for SeparatorTest.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SeparatorTest(SystemInterface tempSystem) {
        super(tempSystem);
    }

    public void setSeparatorConditions(double[] temperature, double[] pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGOR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBofactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
