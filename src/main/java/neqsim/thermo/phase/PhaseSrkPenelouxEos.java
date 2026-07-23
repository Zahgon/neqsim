package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentSrkPeneloux;

/**
 * PhaseSrkPenelouxEos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseSrkPenelouxEos extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseSrkPenelouxEos.
     */
    public PhaseSrkPenelouxEos() {
    }

    @Override
    public PhaseSrkPenelouxEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
