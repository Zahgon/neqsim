package neqsim.standards.oilquality;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * BS&amp;W - Basic Sediment and Water determination for crude oil.
 *
 * <p>
 * Calculates the volume fraction of water and sediment in crude oil, per practices described in ASTM D4007 (centrifuge
 * method) and API MPMS Chapter 10. BS&amp;W is a critical specification for:
 * </p>
 * <ul>
 * <li>Crude oil custody transfer (typically max 0.5% or 1.0%)</li>
 * <li>Pipeline tariff calculations</li>
 * <li>Refinery intake quality</li>
 * <li>Storage tank management</li>
 * </ul>
 *
 * <p>
 * This implementation determines the water volume fraction in the liquid phase at given conditions via thermodynamic
 * flash and reports it as BS&amp;W percentage.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * Standard_BSW standard = new Standard_BSW(oilFluid);
 * standard.calculate();
 * double bsw = standard.getValue("BSW"); // vol%
 * boolean onSpec = standard.isOnSpec(); // checks against max limit
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public class Standard_BSW extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(Standard_BSW.class);

    /**
     * BS&amp;W in volume percent.
     */
    private double bswVolPct = Double.NaN;

    /**
     * Water cut in volume percent.
     */
    private double waterCutVolPct = Double.NaN;

    /**
     * Maximum allowed BS&amp;W in volume percent (for specification check).
     */
    private double maxBSW = 0.5;

    /**
     * Measurement temperature in Celsius.
     */
    private double measurementTemperatureC = 60.0;

    /**
     * Measurement pressure in bara.
     */
    private double measurementPressure = 1.01325;

    /**
     * Constructor for Standard_BSW.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object representing the oil
     */
    public Standard_BSW(SystemInterface thermoSystem) {
        super("Standard_BSW", "BS&W - Basic Sediment and Water (ASTM D4007 / API MPMS Ch10)", thermoSystem);
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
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

    public double getMaxBSW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxBSW(double maxBSW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeasurementTemperatureC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasurementTemperatureC(double temperatureC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeasurementPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasurementPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
