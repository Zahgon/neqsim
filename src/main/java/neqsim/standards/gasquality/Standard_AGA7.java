package neqsim.standards.gasquality;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Implementation of AGA Report No. 7 / ISO 12242 - Measurement of gas flow in closed conduits - Ultrasonic meters for
 * gas.
 *
 * <p>
 * AGA 7 (and the international standard ISO 12242) specifies performance requirements and installation conditions for
 * multi-path ultrasonic transit-time gas meters used for custody transfer of natural gas. Ultrasonic meters are now the
 * dominant technology for fiscal-quality metering in the gas industry.
 * </p>
 *
 * <p>
 * Key calculations provided:
 * </p>
 * <ul>
 * <li>Speed of sound in the gas at flowing conditions (from thermodynamic EOS)</li>
 * <li>Gas density at flowing conditions</li>
 * <li>Volume flow rate at line conditions and at standard conditions</li>
 * <li>Reynolds number for installation evaluation</li>
 * <li>Speed of sound comparison: measured vs. calculated (diagnostic)</li>
 * <li>Meter verification diagnostics (SOS deviation, path velocity ratios)</li>
 * </ul>
 *
 * <p>
 * Per AGA 7/ISO 12242, the maximum allowable error for an ultrasonic meter is +/-0.7% for flow rates between qt and
 * qmax, and +/-1.4% between qmin and qt.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class Standard_AGA7 extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(Standard_AGA7.class);

    /**
     * Pipe internal diameter in meters.
     */
    // 12 inch default
    private double pipeDiameter = 0.3048;

    /**
     * Flowing pressure in bara.
     */
    private double flowingPressure = 70.0;

    /**
     * Flowing temperature in K.
     */
    private double flowingTemperature = 288.15;

    /**
     * Measured average velocity in m/s.
     */
    private double measuredVelocity = 10.0;

    /**
     * Measured speed of sound in m/s (from USM).
     */
    private double measuredSpeedOfSound = 0.0;

    /**
     * Calculated speed of sound in m/s (from EOS).
     */
    private double calculatedSpeedOfSound = 0.0;

    /**
     * Gas density at flowing conditions in kg/m3.
     */
    private double flowingDensity = 0.0;

    /**
     * Gas density at standard conditions in kg/m3.
     */
    private double standardDensity = 0.0;

    /**
     * Dynamic viscosity at flowing conditions in Pa*s.
     */
    private double viscosity = 0.0;

    /**
     * Volume flow rate at line conditions in m3/h.
     */
    private double lineVolumeFlowRate = 0.0;

    /**
     * Volume flow rate at standard conditions in Sm3/h.
     */
    private double standardVolumeFlowRate = 0.0;

    /**
     * Mass flow rate in kg/h.
     */
    private double massFlowRate = 0.0;

    /**
     * Reynolds number based on pipe diameter.
     */
    private double reynoldsNumber = 0.0;

    /**
     * Speed of sound deviation between measured and calculated in %.
     */
    private double sosDeviation = 0.0;

    /**
     * Maximum allowable SOS deviation for diagnostics in %.
     */
    private double sosDeviationLimit = 0.2;

    /**
     * Constructor for Standard_AGA7.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public Standard_AGA7(SystemInterface thermoSystem) {
        super("Standard_AGA7", "Measurement of gas flow by ultrasonic meters (AGA 7 / ISO 12242)", thermoSystem);
    }

    public void setPipeDiameter(double diameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowingConditions(double pressureBara, double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredVelocity(double velocityMs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredSpeedOfSound(double sosMs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSOSDeviationLimit(double limitPercent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
