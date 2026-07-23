package neqsim.pvtsimulation.regression;

/**
 * Data point for separator test experiment.
 *
 * @author ESOL
 * @version 1.0
 */
public class SeparatorDataPoint {

    private double gor;

    private double bo;

    private double apiGravity;

    private double separatorPressure;

    private double separatorTemperature;

    private double reservoirTemperature;

    private double oilDensity = Double.NaN;

    private double gasGravity = Double.NaN;

    /**
     * Create a separator test data point.
     *
     * @param gor gas-oil ratio (Sm³/Sm³)
     * @param bo oil formation volume factor
     * @param apiGravity API gravity
     * @param separatorPressure separator pressure in bar
     * @param separatorTemperature separator temperature in K
     * @param reservoirTemperature reservoir temperature in K
     */
    public SeparatorDataPoint(double gor, double bo, double apiGravity, double separatorPressure, double separatorTemperature, double reservoirTemperature) {
        this.gor = gor;
        this.bo = bo;
        this.apiGravity = apiGravity;
        this.separatorPressure = separatorPressure;
        this.separatorTemperature = separatorTemperature;
        this.reservoirTemperature = reservoirTemperature;
    }

    public double getGor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGor(double gor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBo(double bo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getApiGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setApiGravity(double apiGravity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSeparatorPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSeparatorPressure(double separatorPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSeparatorTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSeparatorTemperature(double separatorTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirTemperature(double reservoirTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilDensity(double oilDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasGravity(double gasGravity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
