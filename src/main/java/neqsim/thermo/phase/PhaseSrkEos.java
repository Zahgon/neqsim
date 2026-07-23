/*
 * PhaseSrkEos.java
 *
 * Created on 3. juni 2000, 14:38
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentSrk;

/**
 * PhaseSrkEos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseSrkEos extends PhaseEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseSrkEos.
     */
    public PhaseSrkEos() {
        // mixRule = mixSelect.getMixingRule(2);
        thermoPropertyModelName = "SRK-EoS";
        uEOS = 1;
        wEOS = 0;
        delta1 = 1;
        delta2 = 0;
    }

    @Override
    public PhaseSrkEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
