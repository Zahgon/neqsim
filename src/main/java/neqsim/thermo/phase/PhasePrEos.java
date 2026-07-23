package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentPR;

/**
 * PhasePrEos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhasePrEos extends PhaseEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhasePrEos.
     */
    public PhasePrEos() {
        thermoPropertyModelName = "PR-EoS";
        uEOS = 2;
        wEOS = -1;
        delta1 = 1.0 + Math.sqrt(2.0);
        delta2 = 1.0 - Math.sqrt(2.0);
    }

    @Override
    public PhasePrEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
