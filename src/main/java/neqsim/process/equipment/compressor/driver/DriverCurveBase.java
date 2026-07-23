package neqsim.process.equipment.compressor.driver;

import java.io.Serializable;

/**
 * Abstract base class for driver curve implementations.
 *
 * <p>
 * Provides common functionality for driver power, torque, and efficiency calculations. Subclasses implement
 * driver-specific behavior.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public abstract class DriverCurveBase implements DriverCurve, Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Rated power in kW.
     */
    protected double ratedPower;

    /**
     * Rated speed in RPM.
     */
    protected double ratedSpeed;

    /**
     * Minimum speed in RPM.
     */
    protected double minSpeed;

    /**
     * Maximum speed in RPM.
     */
    protected double maxSpeed;

    /**
     * Design efficiency at rated conditions.
     */
    protected double designEfficiency;

    /**
     * Ambient temperature in Celsius.
     */
    // ISO standard
    protected double ambientTemperature = 15.0;

    /**
     * Altitude in meters above sea level.
     */
    protected double altitude = 0.0;

    /**
     * Default constructor.
     */
    protected DriverCurveBase() {
    }

    /**
     * Constructor with basic parameters.
     *
     * @param ratedPower rated power in kW
     * @param ratedSpeed rated speed in RPM
     * @param designEfficiency design efficiency (0-1)
     */
    protected DriverCurveBase(double ratedPower, double ratedSpeed, double designEfficiency) {
        this.ratedPower = ratedPower;
        this.ratedSpeed = ratedSpeed;
        this.designEfficiency = designEfficiency;
        this.minSpeed = 0.0;
        // 5% overspeed typically allowed
        this.maxSpeed = ratedSpeed * 1.05;
    }

    @Override
    public double getRatedPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRatedSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMinSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMaxSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAvailableTorque(double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean canSupplyPower(double requiredPower, double speed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAmbientTemperature(double temperatureCelsius) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAmbientTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAltitude(double altitudeMeters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getAltitude() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedPower(double ratedPower) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatedSpeed(double ratedSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinSpeed(double minSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxSpeed(double maxSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignEfficiency(double designEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
