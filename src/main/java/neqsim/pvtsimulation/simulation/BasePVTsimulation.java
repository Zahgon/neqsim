package neqsim.pvtsimulation.simulation;

import neqsim.statistics.parameterfitting.nonlinearparameterfitting.LevenbergMarquardt;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * BasePVTsimulation class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class BasePVTsimulation implements SimulationInterface {

    private SystemInterface thermoSystem = null;

    private SystemInterface baseThermoSystem = null;

    public ThermodynamicOperations thermoOps = null;

    private double pressure;

    public double[] pressures = { 381.5, 338.9, 290.6, 242.3, 194.1, 145.8, 145.8, 97.5, 49.3 };

    public double temperature = Double.NaN;

    double[][] experimentalData = null;

    double saturationVolume = 0;

    double saturationPressure = 0;

    double saturationTemperature;

    double Zsaturation = 0;

    String temperatureUnit = "K";

    public LevenbergMarquardt optimizer = new LevenbergMarquardt();

    /**
     * Constructor for BasePVTsimulation.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public BasePVTsimulation(SystemInterface tempSystem) {
        // tempSystem.clone();
        thermoSystem = tempSystem;
        thermoOps = new ThermodynamicOperations(getThermoSystem());
        baseThermoSystem = thermoSystem.clone();
    }

    public void setExperimentalData(double[][] expData) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSaturationPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getBaseThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermoSystem(SystemInterface thermoSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTemperature(double temperature, String temperatureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getPressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressures(double[] pressures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public LevenbergMarquardt getOptimizer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getZsaturation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSaturationTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
