package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentWax class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ComponentWax extends ComponentSolid {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentWax.class);

    /**
     * Constructor for ComponentWax.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentWax(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public double fugcoef(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef2(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
