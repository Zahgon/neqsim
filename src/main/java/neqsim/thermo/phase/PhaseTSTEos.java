package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentTST;

/**
 * PhaseTSTEos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseTSTEos extends PhaseEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseTSTEos.
     */
    public PhaseTSTEos() {
        uEOS = 2.5;
        wEOS = -1.5;
        delta1 = 1.0 + Math.sqrt(2.0);
        delta2 = 1.0 - Math.sqrt(2.0);
    }

    @Override
    public PhaseTSTEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
