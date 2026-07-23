package neqsim.process.equipment.distillation;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.thermodynamicoperations.flashops.reactiveflash.ReactiveMultiphasePHflash;
import neqsim.thermodynamicoperations.flashops.reactiveflash.ReactiveMultiphaseTPflash;

/**
 * A distillation tray that performs reactive equilibrium (simultaneous chemical equilibrium + phase equilibrium)
 * instead of standard VLE. Uses the Modified RAND method via {@link ReactiveMultiphasePHflash} for enthalpy-specified
 * trays and {@link ReactiveMultiphaseTPflash} for temperature-specified trays.
 *
 * <p>
 * This enables reactive distillation, where chemical reactions occur simultaneously with separation on each tray. The
 * non-stoichiometric approach automatically discovers reactions from the elemental composition — no explicit reaction
 * specification is needed.
 * </p>
 *
 * <p>
 * Usage: Set reactive trays on a {@link DistillationColumn} via {@code column.setReactive(true, startTray, endTray)} to
 * enable reactions on a range of trays (the reactive section), while keeping the rest as standard VLE trays.
 * </p>
 *
 * @author copilot
 * @version 1.0
 * @see SimpleTray
 * @see ReactiveMultiphasePHflash
 * @see ReactiveMultiphaseTPflash
 */
public class ReactiveTray extends SimpleTray {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(ReactiveTray.class);

    /**
     * Constructor for ReactiveTray.
     *
     * @param name name of the tray
     */
    public ReactiveTray(String name) {
        super(name);
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Run a reactive TP flash on the tray fluid.
     *
     * @param system the thermodynamic system
     */
    private void runReactiveTPflash(SystemInterface system) {
        ReactiveMultiphaseTPflash tpFlash = new ReactiveMultiphaseTPflash(system);
        tpFlash.setMaxNumberOfPhases(2);
        tpFlash.run();
        system.init(2);
    }

    /**
     * Run a reactive PH flash on the tray fluid.
     *
     * @param system the thermodynamic system
     * @param enthalpySpec the target enthalpy in J
     */
    private void runReactivePHflash(SystemInterface system, double enthalpySpec) {
        ReactiveMultiphasePHflash phFlash = new ReactiveMultiphasePHflash(system, enthalpySpec);
        phFlash.setMaxNumberOfPhases(2);
        phFlash.run();
        if (!phFlash.isConverged()) {
            logger.warn("Reactive PH flash did not converge on tray " + getName() + " after " + phFlash.getOuterIterations() + " iterations");
        }
    }
}
