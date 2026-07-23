package neqsim.pvtsimulation.regression;

/**
 * Data point for Constant Volume Depletion (CVD) experiment.
 *
 * @author ESOL
 * @version 1.0
 */
public class CVDDataPoint {

    private double pressure;

    private double liquidDropout;

    private double zFactor;

    private double temperature;

    private double[] gasComposition;

    private double cumulativeMolesProduced = Double.NaN;

    /**
     * Create a CVD data point.
     *
     * @param pressure pressure in bar
     * @param liquidDropout liquid dropout volume %
     * @param zFactor gas compressibility factor
     * @param temperature temperature in K
     */
    public CVDDataPoint(double pressure, double liquidDropout, double zFactor, double temperature) {
        this.pressure = pressure;
        this.liquidDropout = liquidDropout;
        this.zFactor = zFactor;
        this.temperature = temperature;
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidDropout() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidDropout(double liquidDropout) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getZFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setZFactor(double zFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGasComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasComposition(double[] gasComposition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCumulativeMolesProduced() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCumulativeMolesProduced(double cumulativeMolesProduced) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
