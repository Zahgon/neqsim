package neqsim.pvtsimulation.modeltuning;

import neqsim.pvtsimulation.simulation.SimulationInterface;

/**
 * TuneToSaturation class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class TuneToSaturation extends BaseTuningClass {

    /**
     * Constructor for TuneToSaturation.
     *
     * @param simulation a {@link neqsim.pvtsimulation.simulation.SimulationInterface} object
     */
    public TuneToSaturation(SimulationInterface simulation) {
        super(simulation);
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
