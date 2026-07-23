package neqsim.pvtsimulation.simulation;

import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.util.parameterfitting.purecomponentparameterfitting.purecompviscosity.linearliquidmodel.ViscosityFunction;
import neqsim.statistics.parameterfitting.SampleSet;
import neqsim.statistics.parameterfitting.SampleValue;
import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardt;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * DensitySim class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class DensitySim extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(DensitySim.class);

    double[] temperature = null;

    double[] pressure = null;

    private double[] waxFraction = null;

    private double[] gasDensity;

    private double[] oilDensity;

    private double[] aqueousDensity;

    /**
     * Constructor for DensitySim.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public DensitySim(SystemInterface tempSystem) {
        super(tempSystem);
        temperature = new double[1];
        pressure = new double[1];
        temperature[0] = tempSystem.getTemperature();
        pressure[0] = tempSystem.getPressure();
    }

    public void setTemperaturesAndPressures(double[] temperature, double[] pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runTuning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getWaxFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGasDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getOilDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getAqueousDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
