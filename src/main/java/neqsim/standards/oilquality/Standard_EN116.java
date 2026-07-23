package neqsim.standards.oilquality;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * Estimated Cold Filter Plugging Point (CFPP) - EN 116 (screening correlation).
 *
 * <p>
 * The CFPP is the highest temperature at which a given volume of fuel fails to pass through a standardised filtration
 * device within a specified time when cooled. It characterises the low-temperature operability of diesel and heating
 * oils and is widely used in European specifications.
 * </p>
 *
 * <p>
 * <b>This class returns an estimate, not a laboratory measurement.</b> For untreated middle distillates the CFPP
 * closely tracks the cloud point (wax appearance temperature), which is obtained internally from
 * {@link Standard_ASTM_D2500}:
 * </p>
 *
 * <pre>
 * {@code
 * CFPP[C] = cloudPoint[C] + offset
 * }
 * </pre>
 *
 * <p>
 * The default offset is {@code 0.0 C} (CFPP equal to cloud point). For untreated fuels the CFPP is commonly within a
 * few degrees of the cloud point; cold-flow additives can depress the CFPP well below the cloud point, in which case
 * the offset should be set from response testing. The offset is configurable. For rigorous work, calibrate against EN
 * 116 laboratory data.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * Standard_EN116 cfpp = new Standard_EN116(dieselFluid);
 * cfpp.setOffset(-2.0);
 * cfpp.calculate();
 * double cfppC = cfpp.getValue("CFPP", "C");
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public class Standard_EN116 extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(Standard_EN116.class);

    /**
     * Cold filter plugging point in Celsius.
     */
    private double cfppC = Double.NaN;

    /**
     * Cloud point in Celsius used as the basis.
     */
    private double cloudPointC = Double.NaN;

    /**
     * Offset added to the cloud point to obtain CFPP, in Celsius.
     */
    private double offsetC = 0.0;

    /**
     * Optional maximum CFPP specification limit in Celsius (NaN = no limit).
     */
    private double maxCfppSpecC = Double.NaN;

    /**
     * Constructor for Standard_EN116.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object representing the fuel
     */
    public Standard_EN116(SystemInterface thermoSystem) {
        super("Standard_EN116", "EN 116 - Estimated Cold Filter Plugging Point", thermoSystem);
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

    public void setOffset(double offset) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOffset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxCfppSpec(double maxCfpp, String maxCfppUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearMaxCfppSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Converts a temperature from Celsius to the requested unit.
     *
     * @param valueC temperature value in Celsius (may be NaN)
     * @param unit target unit, one of {@code "C"}, {@code "K"}, {@code "F"}, {@code "R"}
     * @return the converted temperature, or the Celsius value if the unit is unrecognised
     */
    private double convertTempFromC(double valueC, String unit) {
        if (Double.isNaN(valueC) || unit == null) {
            return valueC;
        }
        if ("K".equalsIgnoreCase(unit)) {
            return valueC + 273.15;
        } else if ("F".equalsIgnoreCase(unit)) {
            return valueC * 9.0 / 5.0 + 32.0;
        } else if ("R".equalsIgnoreCase(unit)) {
            return (valueC + 273.15) * 9.0 / 5.0;
        }
        return valueC;
    }

    /**
     * Converts a temperature in the supplied unit to Celsius.
     *
     * @param value temperature value
     * @param unit source unit, one of {@code "C"}, {@code "K"}, {@code "F"}, {@code "R"}
     * @return the temperature in Celsius
     */
    private double convertTempToC(double value, String unit) {
        if (unit == null) {
            return value;
        }
        if ("K".equalsIgnoreCase(unit)) {
            return value - 273.15;
        } else if ("F".equalsIgnoreCase(unit)) {
            return (value - 32.0) * 5.0 / 9.0;
        } else if ("R".equalsIgnoreCase(unit)) {
            return value * 5.0 / 9.0 - 273.15;
        }
        return value;
    }
}
