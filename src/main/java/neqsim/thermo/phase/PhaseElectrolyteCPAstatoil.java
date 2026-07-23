/*
 * PhaseElectrolyteCPAstatoil.java
 *
 * Created on 3. juni 2000, 14:38
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentElectrolyteCPAstatoil;

/**
 * PhaseElectrolyteCPAstatoil class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseElectrolyteCPAstatoil extends PhaseElectrolyteCPA {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseElectrolyteCPAstatoil.
     */
    public PhaseElectrolyteCPAstatoil() {
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PhaseElectrolyteCPAstatoil clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_g() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
