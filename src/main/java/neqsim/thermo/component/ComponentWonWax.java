package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentWonWax class.
 *
 * @author rahmat
 * @version $Id: $Id
 */
public class ComponentWonWax extends ComponentSolid {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentWonWax.class);

    /**
     * Constructor for ComponentWonWax.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentWonWax(String name, double moles, double molesInPhase, int compIndex) {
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

    public double getWonActivityCoefficient(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWonVolume(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWonParam(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
