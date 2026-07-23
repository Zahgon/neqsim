package neqsim.standards.oilquality;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * True Vapor Pressure (TVP) - API MPMS Chapter 19 / GPA TP-15.
 *
 * <p>
 * The True Vapor Pressure is the equilibrium (bubble-point) pressure of a liquid at a specified reference temperature.
 * Unlike the Reid Vapor Pressure (ASTM D323/D6377, see {@link Standard_ASTM_D6377}), which is measured at a fixed 4:1
 * vapor-to-liquid ratio and 37.8 &deg;C, the TVP is the thermodynamic bubble-point pressure of the bulk liquid and can
 * be reported at any storage or transport temperature.
 * </p>
 *
 * <p>
 * TVP is the controlling parameter for storage-tank breathing losses, low-pressure separator and stabiliser design,
 * crude custody-transfer vapour-pressure limits, and the safe set point of pressure/vacuum relief on atmospheric and
 * low-pressure tanks (e.g. a common crude sales limit is a TVP at or below atmospheric pressure at the maximum storage
 * temperature).
 * </p>
 *
 * <p>
 * The TVP is computed directly from the equation of state with a bubble-point pressure flash at the reference
 * temperature, so it requires no empirical correlation.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * Standard_TVP tvp = new Standard_TVP(oilFluid);
 * tvp.setReferenceTemperature(50.0, "C");
 * tvp.calculate();
 * double tvpBara = tvp.getValue("TVP", "bara");
 * double tvpPsia = tvp.getValue("TVP", "psia");
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public class Standard_TVP extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(Standard_TVP.class);

    /**
     * Default unit for reported pressure values.
     */
    private String unit = "bara";

    /**
     * True vapor pressure at the reference temperature in bara.
     */
    private double tvp = Double.NaN;

    /**
     * Reference temperature value.
     */
    private double referenceTemperature = 37.8;

    /**
     * Reference temperature unit.
     */
    private String referenceTemperatureUnit = "C";

    /**
     * Optional maximum TVP specification limit in bara (NaN = no limit).
     */
    private double maxTvpSpecBara = Double.NaN;

    /**
     * Constructor for Standard_TVP.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object representing the oil
     */
    public Standard_TVP(SystemInterface thermoSystem) {
        super("Standard_TVP", "True Vapor Pressure (API MPMS Chapter 19)", thermoSystem);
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

    public void setReferenceTemperature(double refTemp, String refTempUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReferenceTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTvpSpec(double maxTvp, String maxTvpUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearMaxTvpSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
