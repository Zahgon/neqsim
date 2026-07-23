package neqsim.pvtsimulation.simulation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SwellingTest class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class SwellingTest extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SwellingTest.class);

    double[] gasInjected = null;

    private double[] pressures = null;

    private double[] relativeOilVolume = null;

    SystemInterface injectionGas;

    /**
     * Constructor for SwellingTest.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SwellingTest(SystemInterface tempSystem) {
        super(tempSystem);
    }

    public void setInjectionGas(SystemInterface injectionGas) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCummulativeMolePercentGasInjected(double[] gasInjected) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getRelativeOilVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRelativeOilVolume(double[] relativeOilVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getPressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPressures(double[] pressures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
