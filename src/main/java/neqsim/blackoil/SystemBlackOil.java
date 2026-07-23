package neqsim.blackoil;

import java.io.Serializable;

/**
 * Lightweight Black-Oil "system/stream" with standard totals and P/T. Not a full NeqSim SystemInterface (by design, to
 * keep it minimal).
 *
 * @author esol
 * @version 1.0
 */
public class SystemBlackOil implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    private final BlackOilPVTTable pvt;

    private final BlackOilFlash flash;

    private double P;

    private double T;

    private double Otot_std;

    private double Gtot_std;

    private double W_std;

    private BlackOilFlashResult last;

    /**
     * Constructor for SystemBlackOil.
     *
     * @param pvt a {@link neqsim.blackoil.BlackOilPVTTable} object
     * @param rho_o_sc a double
     * @param rho_g_sc a double
     * @param rho_w_sc a double
     */
    public SystemBlackOil(BlackOilPVTTable pvt, double rho_o_sc, double rho_g_sc, double rho_w_sc) {
        this.pvt = pvt;
        this.flash = new BlackOilFlash(pvt, rho_o_sc, rho_g_sc, rho_w_sc);
    }

    public SystemBlackOil copyShallow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double P) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStdTotals(double Otot_std, double Gtot_std, double W_std) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilStdTotal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasStdTotal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterStd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BlackOilFlashResult flash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBw() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilReservoirVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasReservoirVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterReservoirVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
