/*
 * ComponentGENRTLmodifiedHV.java
 *
 * Created on 18. juli 2000, 18:36
 */
package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGENRTLmodifiedHV class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGENRTLmodifiedHV extends ComponentGeNRTL {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ComponentGENRTLmodifiedHV.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGENRTLmodifiedHV(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] HVgijT, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
