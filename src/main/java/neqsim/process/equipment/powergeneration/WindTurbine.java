package neqsim.process.equipment.powergeneration;

import java.util.UUID;
import neqsim.process.equipment.ProcessEquipmentBaseClass;

/**
 * Simple wind turbine model based on actuator disk theory.
 *
 * <p>
 * The power produced is given by 0.5 * rho_air * rotorArea * windSpeed^3 * powerCoefficient. Air density is assumed
 * constant.
 * </p>
 *
 * @author esol
 */
public class WindTurbine extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    // m/s
    private double windSpeed;

    // m^2
    private double rotorArea;

    // 0-1
    private double powerCoefficient;

    // kg/m3
    private double airDensity = 1.225;

    // W
    private double power;

    /**
     * Default constructor.
     */
    public WindTurbine() {
        this("WindTurbine");
    }

    /**
     * Construct a wind turbine with a given name.
     *
     * @param name name of the unit
     */
    public WindTurbine(String name) {
        super(name);
    }

    public void setWindSpeed(double windSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWindSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRotorArea(double rotorArea) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRotorArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPowerCoefficient(double powerCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPowerCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAirDensity(double airDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAirDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPower() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
