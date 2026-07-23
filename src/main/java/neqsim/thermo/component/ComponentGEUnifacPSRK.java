package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseGEUnifac;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGEUnifacPSRK class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGEUnifacPSRK extends ComponentGEUnifac {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double[][] bij = new double[1][1];

    double[][] cij = new double[1][1];

    /**
     * Constructor for ComponentGEUnifacPSRK.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGEUnifacPSRK(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    public double calcaij(PhaseInterface phase, int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcaijdT(PhaseInterface phase, int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calclnGammak(int k, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calclnGammakdT(int k, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
