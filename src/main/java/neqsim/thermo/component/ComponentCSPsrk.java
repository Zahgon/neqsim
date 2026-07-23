package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseCSPsrkEos;
import neqsim.thermo.phase.PhaseInterface;

/**
 * ComponentCSPsrk class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentCSPsrk extends ComponentSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double f_scale_mix_i = 0;

    double h_scale_mix_i = 0;

    PhaseCSPsrkEos refPhaseBWRS = null;

    /**
     * Constructor for ComponentCSPsrk.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentCSPsrk(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    /**
     * Constructor for ComponentCSPsrk.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentCSPsrk(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentCSPsrk clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double temperature, double pressure, double totalNumberOfMoles, double beta, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponentphases, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF_scale_mix_i() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setF_scale_mix_i(double f_scale_mix_i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH_scale_mix_i() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setH_scale_mix_i(double h_scale_mix_i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.phase.PhaseCSPsrkEos getRefPhaseBWRS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefPhaseBWRS(neqsim.thermo.phase.PhaseCSPsrkEos refPhaseBWRS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
