package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;

/**
 * ComponentGeNRTL class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentGeNRTL extends ComponentGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double r = 0;

    double q = 0;

    /**
     * Constructor for ComponentGeNRTL.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentGeNRTL(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    @Override
    public double getGamma(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt, double[][] HValpha, double[][] HVgij, double[][] intparam, String[][] mixRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double fugcoefDiffPres(PhaseInterface phase, int numberOfComponents, double temperature, double pressure,
   * PhaseType pt){ dfugdp = (Math.log(fugcoef(phase, numberOfComponents, temperature, pressure+0.01,
   * pt))-Math.log(fugcoef(phase, numberOfComponents, temperature, pressure-0.01, pt)))/0.02; return dfugdp; }
   *
   * public double fugcoefDiffTemp(PhaseInterface phase, int numberOfComponents, double temperature, double pressure,
   * PhaseType pt){ dfugdt = (Math.log(fugcoef(phase, numberOfComponents, temperature+0.01, pressure,
   * pt))-Math.log(fugcoef(phase, numberOfComponents, temperature-0.01, pressure, pt)))/0.02; return dfugdt; }
   */
    public double getr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getq() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
