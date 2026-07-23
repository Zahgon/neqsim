package neqsim.process.equipment.powergeneration;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.ProcessEquipmentBaseClass;

/**
 * Simple solar panel model converting solar irradiance to electrical power.
 *
 * @author esol
 */
public class SolarPanel extends ProcessEquipmentBaseClass {

    private static final long serialVersionUID = 1000;

    static Logger logger = LogManager.getLogger(SolarPanel.class);

    // W/m^2
    private double irradiance;

    // m^2
    private double panelArea;

    // Fraction
    private double efficiency = 0.2;

    // W
    private double power = 0.0;

    /**
     * Default constructor.
     */
    public SolarPanel() {
        this("SolarPanel");
    }

    /**
     * Create a solar panel with a given name.
     *
     * @param name name of equipment
     */
    public SolarPanel(String name) {
        super(name);
    }

    /**
     * Create a solar panel with initial parameters.
     *
     * @param name name of equipment
     * @param irradiance solar irradiance [W/m^2]
     * @param panelArea panel area [m^2]
     * @param efficiency electrical efficiency (0-1)
     */
    public SolarPanel(String name, double irradiance, double panelArea, double efficiency) {
        this(name);
        this.irradiance = irradiance;
        this.panelArea = panelArea;
        this.efficiency = efficiency;
    }

    public void setIrradiance(double irradiance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPanelArea(double panelArea) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEfficiency(double efficiency) {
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
