package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentRK;

/**
 * PhaseRK class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseRK extends PhaseEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseRK.
     */
    public PhaseRK() {
        // mixRule = mixSelect.getMixingRule(2);
        uEOS = 1;
        wEOS = 0;
        delta1 = 1;
        delta2 = 0;
    }

    @Override
    public PhaseRK clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
