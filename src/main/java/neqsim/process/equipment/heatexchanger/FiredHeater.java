package neqsim.process.equipment.heatexchanger;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Duty-controlled fired heater with thermal efficiency modeling.
 *
 * <p>
 * Models a process heater where the process stream is heated by burning fuel. Unlike a simple {@link Heater} which
 * applies duty directly, this class accounts for thermal efficiency, fuel consumption, stack losses, and CO2 emissions.
 * </p>
 *
 * <p>
 * The user specifies the desired outlet temperature, and the heater calculates the required absorbed duty, fuel
 * consumption (based on thermal efficiency and fuel LHV), and flue gas emissions.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * FiredHeater heater = new FiredHeater("Crude Heater", feedStream);
 * heater.setOutTemperature(273.15 + 350.0); // Outlet temperature in K
 * heater.setThermalEfficiency(0.85); // 85% efficiency
 * heater.setFuelLHV(48.0e6); // J/kg (natural gas)
 * heater.setFuelCO2Factor(2.75); // kg CO2 per kg fuel
 * heater.run();
 * double fuelRate = heater.getFuelConsumption("kg/hr");
 * double co2 = heater.getCO2Emissions("kg/hr");
 * double firedDuty = heater.getFiredDuty("kW");
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public class FiredHeater extends Heater {

    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(FiredHeater.class);

    /**
     * Thermal efficiency (fraction, 0.0 to 1.0). Default 0.85.
     */
    private double thermalEfficiency = 0.85;

    /**
     * Fuel lower heating value in J/kg. Default 48 MJ/kg (natural gas).
     */
    private double fuelLHV = 48.0e6;

    /**
     * CO2 emission factor in kg CO2 per kg fuel. Default 2.75 (natural gas).
     */
    private double fuelCO2Factor = 2.75;

    /**
     * NOx emission factor in kg NOx per GJ fired duty. Default 0.08.
     */
    private double noxFactor = 0.08;

    /**
     * Stack temperature in K. Default 423.15 K (150 C).
     */
    private double stackTemperature = 423.15;

    // Computed results
    // W
    private double absorbedDuty = 0.0;

    // W
    private double firedDuty = 0.0;

    private double fuelConsumptionKgPerSec = 0.0;

    private double co2EmissionsKgPerSec = 0.0;

    private double noxEmissionsKgPerSec = 0.0;

    // W
    private double stackLoss = 0.0;

    /**
     * Creates a fired heater with the specified name.
     *
     * @param name equipment name
     */
    public FiredHeater(String name) {
        super(name);
    }

    /**
     * Creates a fired heater with an inlet stream.
     *
     * @param name equipment name
     * @param inletStream inlet process stream
     */
    public FiredHeater(String name, StreamInterface inletStream) {
        super(name, inletStream);
    }

    public void setThermalEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThermalEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFuelLHV(double lhvJPerKg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelLHV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFuelCO2Factor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNoxFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStackTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStackTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAbsorbedDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFiredDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStackLoss(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFuelConsumption(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2Emissions(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNOxEmissions(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Converts power from Watts to the specified unit.
     *
     * @param valueW power in Watts
     * @param unit target unit
     * @return converted value
     */
    private double convertPower(double valueW, String unit) {
        if ("kW".equals(unit)) {
            return valueW / 1.0e3;
        } else if ("MW".equals(unit)) {
            return valueW / 1.0e6;
        } else if ("BTU/hr".equals(unit)) {
            return valueW * 3.412142;
        }
        // default Watts
        return valueW;
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
