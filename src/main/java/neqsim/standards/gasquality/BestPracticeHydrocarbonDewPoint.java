package neqsim.standards.gasquality;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * BestPracticeHydrocarbonDewPoint class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class BestPracticeHydrocarbonDewPoint extends neqsim.standards.Standard {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(BestPracticeHydrocarbonDewPoint.class);

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    String dewPointTemperatureUnit = "C";

    String pressureUnit = "bar";

    double dewPointTemperature = 273.0;

    double dewPointTemperatureSpec = -12.0;

    double specPressure = 50.0;

    double initTemperature = 273.15 - 20.0;

    SystemInterface thermoSystem;

    ThermodynamicOperations thermoOps;

    /**
     * Constructor for BestPracticeHydrocarbonDewPoint.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public BestPracticeHydrocarbonDewPoint(SystemInterface thermoSystem) {
        super("StatoilBestPracticeHydrocarbonDewPoint", "hydrocarbon dew point calculation method");
        // System.out.println("setting model GERG water...");
        this.thermoSystem = new SystemSrkEos(initTemperature, specPressure);
        for (int i = 0; i < thermoSystem.getPhase(0).getNumberOfComponents(); i++) {
            if (!thermoSystem.getPhase(0).getComponent(i).getName().equals("water")) {
                this.thermoSystem.addComponent(thermoSystem.getPhase(0).getComponent(i).getName(), thermoSystem.getPhase(0).getComponent(i).getNumberOfmoles());
            }
        }
        this.thermoSystem.setMixingRule(2);
        thermoSystem.init(0);
        thermoSystem.init(1);
        this.thermoOps = new ThermodynamicOperations(this.thermoSystem);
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
