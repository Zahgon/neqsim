package neqsim.pvtsimulation.simulation;

import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.pvtsimulation.util.parameterfitting.WaxFunction;
import neqsim.statistics.parameterfitting.SampleSet;
import neqsim.statistics.parameterfitting.SampleValue;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.database.NeqSimDataBase;

/**
 * WaxFractionSim class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class WaxFractionSim extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(WaxFractionSim.class);

    double[] temperature = null;

    double[] pressure = null;

    private double[] waxFraction = null;

    double[] Sm3gas;

    double[] m3oil;

    private double[] Bofactor;

    private double[] GOR = null;

    double oilVolumeStdCond = 0;

    /**
     * Constructor for WaxFractionSim.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public WaxFractionSim(SystemInterface tempSystem) {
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

    public double[] getWaxFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
