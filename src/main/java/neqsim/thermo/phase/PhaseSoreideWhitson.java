package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentSoreideWhitson;

/**
 * PhaseSoreideWhitson implements the Søreide-Whitson Peng-Robinson EoS with modified alpha and mixing rule.
 *
 * @author sviat
 */
public class PhaseSoreideWhitson extends PhasePrEos {

    private static final long serialVersionUID = 1L;

    private double salinityConcentration = 0.0;

    private double salinity = 0.0;

    /**
     * Constructs a PhaseSoreideWhitson object and initializes EoS parameters.
     */
    public PhaseSoreideWhitson() {
        thermoPropertyModelName = "Soreide-Whitson-PR-EoS";
    }

    @Override
    public PhaseSoreideWhitson clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Set salinity for the phase (mol/kg or as used in Soreide-Whitson)
    public void setSalinityConcentration(double salinityConcentration) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSalinityConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSalinity(double salinity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSalinity(double salinity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
