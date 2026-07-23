package neqsim.pvtsimulation.simulation;

import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * GOR class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class GOR extends BasePVTsimulation {

    double[] temperature = null;

    double[] pressure = null;

    double[] Sm3gas, m3oil;

    private double[] Bofactor;

    private double[] GOR = null;

    double oilVolumeStdCond = 0;

    /**
     * Constructor for GOR.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public GOR(SystemInterface tempSystem) {
        super(tempSystem);
        temperature = new double[1];
        pressure = new double[1];
        temperature[0] = tempSystem.getTemperature();
        pressure[0] = tempSystem.getPressure();
    }

    public void setTemperaturesAndPressures(double[] temperature, double[] pressure) {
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
