package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseInterface;

/**
 * ComponentSrkCPAs class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentSrkCPAs extends ComponentSrkCPA {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for ComponentSrkCPAs.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public ComponentSrkCPAs(String name, double moles, double molesInPhase, int compIndex, PhaseInterface phase) {
        super(name, moles, molesInPhase, compIndex, phase);
    }

    /**
     * Constructor for ComponentSrkCPAs.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public ComponentSrkCPAs(int number, double TC, double PC, double M, double a, double moles, PhaseInterface phase) {
        super(number, TC, PC, M, a, moles, phase);
    }

    @Override
    public ComponentSrkCPAs clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double calc_lngi2(PhaseInterface phase) { return 0.475 / (1.0 - 0.475 * phase.getB() /
   * phase.getTotalVolume()) * getBi() / phase.getTotalVolume(); }
   */
    @Override
    public double calc_lngi(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double calc_lngi(PhaseInterface phase) { double nbet = phase.getB() / 4.0 / phase.getVolume(); double dlngdb
   * = 1.9 / (1.0 - 1.9 * nbet); double nbeti = nbet / phase.getB() * getBi(); return dlngdb * nbeti; }
   */
    @Override
    public double calc_lngidV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngij(int j, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
