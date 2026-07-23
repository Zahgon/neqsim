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
 * ViscosityWaxOilSim class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ViscosityWaxOilSim extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ViscosityWaxOilSim.class);

    double[] temperature = null;

    double[] pressure = null;

    private double[] waxFraction = null;

    private double[] gasViscosity;

    private double[] oilViscosity;

    private double[] oilwaxDispersionViscosity;

    private double[] aqueousViscosity;

    private double[] shareRate;

    /**
     * Constructor for ViscosityWaxOilSim.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public ViscosityWaxOilSim(SystemInterface tempSystem) {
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

    public double[] getGasViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getOilViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getAqueousViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getShareRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShareRate(double[] shareRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getOilwaxDispersionViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
