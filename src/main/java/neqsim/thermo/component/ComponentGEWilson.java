package neqsim.thermo.component;

import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGEWilson class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGEWilson extends ComponentGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ComponentGEWilson.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGEWilson(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    public double fugcoef(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWilsonActivityCoefficient(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCharEnergyParamter(PhaseInterface phase1, int comp1, int comp2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWilsonInteractionEnergy(PhaseInterface phase1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
