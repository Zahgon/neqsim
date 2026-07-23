package neqsim.thermo.component;

import neqsim.thermo.ThermodynamicModelSettings;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseUMRCPAvolcor;

/**
 * ComponentUMRCPAvolcor class.
 *
 * <p>
 * Volume-translated UMR-CPA component. It combines the UMR-CPA physical and association term (inherited from
 * {@link ComponentUMRCPA}) with the consistent Peneloux volume translation of {@link ComponentPRvolcor}. The
 * translation parameter <i>c</i> and its mole-number derivatives (C<sub>i</sub>, C<sub>ij</sub>, C<sub>iT</sub>) are
 * injected into the reduced residual Helmholtz energy mole-derivatives, so the translation propagates consistently into
 * the fugacity coefficient, partial molar volumes and all caloric derivatives.
 * </p>
 *
 * <p>
 * The translation acts only on the cubic (physical) part of the Helmholtz energy (Option A): the per-component <i>c</i>
 * equals the inherited UMR-CPA Peneloux shift, which is the PR shift for non-associating compounds and zero for
 * associating compounds until a dedicated UMR-CPA Rackett Z is regressed. The Wertheim association term is left
 * unchanged.
 * </p>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentUMRCPAvolcor extends ComponentUMRCPA {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Per-component volume translation parameter c [m^3/mol].
     */
    private double c;

    /**
     * Temperature derivative of the volume translation parameter dc/dT.
     */
    private double cT;

    /**
     * Mole-number derivatives of the extensive translation parameter C with respect to component j.
     */
    public double[] Cij = new double[ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    /**
     * First mole-number derivative of the extensive translation parameter C.
     */
    public double Ci = 0;

    /**
     * Cross temperature/mole-number derivative of the extensive translation parameter C.
     */
    private double CiT = 0;

    /**
     * Constructor for ComponentUMRCPAvolcor.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentUMRCPAvolcor(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        c = calcc();
        cT = calccT();
    }

    /**
     * Constructor for ComponentUMRCPAvolcor.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentUMRCPAvolcor(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
        c = calcc();
        cT = calccT();
    }

    public double calcc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calccT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double temp, double pres, double totMoles, double beta, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getcT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void Finit(PhaseInterface phase, double temp, double pres, double totMoles, double beta, int numberOfComponents, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCiT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCij(int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
