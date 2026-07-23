package neqsim.pvtsimulation.regression;

/**
 * Data point for Differential Liberation Expansion (DLE) experiment.
 *
 * @author ESOL
 * @version 1.0
 */
public class DLEDataPoint {

    private double pressure;

    private double rs;

    private double bo;

    private double oilDensity;

    private double temperature;

    private double gasGravity = Double.NaN;

    private double oilViscosity = Double.NaN;

    /**
     * Create a DLE data point.
     *
     * @param pressure pressure in bar
     * @param rs solution gas-oil ratio (Sm³/Sm³)
     * @param bo oil formation volume factor (m³/Sm³)
     * @param oilDensity oil density (kg/m³)
     * @param temperature temperature in K
     */
    public DLEDataPoint(double pressure, double rs, double bo, double oilDensity, double temperature) {
        this.pressure = pressure;
        this.rs = rs;
        this.bo = bo;
        this.oilDensity = oilDensity;
        this.temperature = temperature;
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRs(double rs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBo(double bo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilDensity(double oilDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasGravity(double gasGravity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilViscosity(double oilViscosity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
