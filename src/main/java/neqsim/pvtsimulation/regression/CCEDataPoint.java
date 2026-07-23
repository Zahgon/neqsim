package neqsim.pvtsimulation.regression;

/**
 * Data point for Constant Composition Expansion (CCE) experiment.
 *
 * @author ESOL
 * @version 1.0
 */
public class CCEDataPoint {

    private double pressure;

    private double relativeVolume;

    private double temperature;

    private double yFactor = Double.NaN;

    private double compressibility = Double.NaN;

    /**
     * Create a CCE data point.
     *
     * @param pressure pressure in bar
     * @param relativeVolume relative volume V/Vsat
     * @param temperature temperature in K
     */
    public CCEDataPoint(double pressure, double relativeVolume, double temperature) {
        this.pressure = pressure;
        this.relativeVolume = relativeVolume;
        this.temperature = temperature;
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRelativeVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRelativeVolume(double relativeVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getYFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setYFactor(double yFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompressibility(double compressibility) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
