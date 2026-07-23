package neqsim.thermo.component;

import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseEosInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhasePCSAFT;

/**
 * ComponentPCSAFT class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentPCSAFT extends ComponentSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private double dSAFTi = 1.0;

    private double dmSAFTdi = 1.0;

    double dghsSAFTdi;

    double dnSAFTdi = 1.0;

    double dahsSAFTdi = 1.0;

    double dlogghsSAFTdi = 1.0;

    private double F1dispVolTermdn = 1.0;

    private double F1dispSumTermdn = 1.0;

    private double F1dispI1dn = 1.0;

    private double F2dispI2dn = 1.0;

    private double F2dispZHCdn = 1.0;

    private double F2dispVolTermdn = 1.0;

    private double F2dispSumTermdn = 1;

    int useHS = 1;

    int useDISP1 = 1;

    int useDISP2 = 1;

    /**
     * Constructor for ComponentPCSAFT.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentPCSAFT(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
    }

    /**
     * Constructor for ComponentPCSAFT.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentPCSAFT(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentPCSAFT clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double temperature, double pressure, double totalNumberOfMoles, double beta, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void Finit(PhaseInterface phase, double temp, double pres, double totMoles, double beta, int numberOfComponents, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void initSAFTDerivatives(PhaseInterface phase, int numberOfComponents, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Reinitializes PC-SAFT quantities on a perturbed phase clone. Calls volInit() on the phase and then
     * initSAFTDerivatives() on each component, without triggering the full Finit chain.
     *
     * @param perturbedPhase the cloned and perturbed phase
     * @param numberOfComponents number of components
     * @param temperature temperature in K
     * @param pressure pressure in bara
     */
    private static void reinitSAFTOnPhase(PhasePCSAFT perturbedPhase, int numberOfComponents, double temperature, double pressure) {
        perturbedPhase.volInit();
        for (int i = 0; i < numberOfComponents; i++) {
            ((ComponentPCSAFT) perturbedPhase.getComponent(i)).initSAFTDerivatives(perturbedPhase, numberOfComponents, temperature, pressure);
        }
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP1_SAFTdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdmSAFTdi(PhaseInterface phase, int nuberOfComponents, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP2_SAFTdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispSumTermdn(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispSumTermdn(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdghsSAFTdi(PhaseInterface phase, int nuberOfComponents, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdahsSAFTdi(PhaseInterface phase, int nuberOfComponents, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdnSAFTdi(PhaseInterface phase, int nuberOfComponents, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdSAFTi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setdSAFTi(double di) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDghsSAFTdi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDghsSAFTdi(double dghsSAFTdi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDnSAFTdi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDnSAFTdi(double dnSAFTdi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdahsSAFTdi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setdahsSAFTdi(double dahsSAFTdi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDmSAFTdi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDmSAFTdi(double dmSAFTdi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDlogghsSAFTdi() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDlogghsSAFTdi(double dlogghsSAFTdi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
