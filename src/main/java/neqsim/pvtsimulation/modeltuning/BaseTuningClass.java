package neqsim.pvtsimulation.modeltuning;

import neqsim.pvtsimulation.simulation.SimulationInterface;

/**
 * BaseTuningClass class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class BaseTuningClass implements TuningInterface {

    private SimulationInterface simulation = null;

    private boolean tunePlusMolarMass = false;

    private boolean tuneVolumeCorrection = false;

    public double saturationTemperature = 273.15;

    public double saturationPressure = 273.15;

    /**
     * Constructor for BaseTuningClass.
     *
     * @param simulationClass a {@link neqsim.pvtsimulation.simulation.SimulationInterface} object
     */
    public BaseTuningClass(SimulationInterface simulationClass) {
        this.simulation = simulationClass;
    }

    @Override
    public SimulationInterface getSimulation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSaturationConditions(double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTunePlusMolarMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTunePlusMolarMass(boolean tunePlusMolarMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isTuneVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTuneVolumeCorrection(boolean tuneVolumeCorrection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
