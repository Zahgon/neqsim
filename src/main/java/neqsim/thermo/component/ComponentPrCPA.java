package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseCPAInterface;
import neqsim.thermo.phase.PhaseInterface;

/**
 * Abstract class ComponentPrCPA.
 *
 * @author Even Solbraa
 */
public abstract class ComponentPrCPA extends ComponentPR implements ComponentCPAInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int cpaon = 1;

    double[] xsite;

    /**
     * Constructor for ComponentPrCPA.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentPrCPA(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        xsite = new double[numberOfAssociationSites];
        if ((numberOfAssociationSites != 0 || Math.abs(aCPA) > 1e-6) && cpaon == 1) {
            // System.out.println("ass sites: " + numberOfAssociationSites);
            // System.out.println("aSRK " + a + " aCPA " + aCPA);
            // System.out.println("bSRK " + b + " bCPA " + bCPA);
            for (int j = 0; j < getNumberOfAssociationSites(); j++) {
                setXsite(j, 0.0);
            }
            a = aCPA;
            b = bCPA;
            setAttractiveTerm(1);
        }
    }

    /**
     * Constructor for ComponentPrCPA.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentPrCPA(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
        xsite = new double[numberOfAssociationSites];
        for (int j = 0; j < getNumberOfAssociationSites(); j++) {
            setXsite(j, 1.0);
        }
        if ((numberOfAssociationSites != 0 || Math.abs(aCPA) > 1e-6) && cpaon == 1) {
            a = aCPA;
            b = bCPA;
        }
        setAttractiveTerm(1);
    }

    @Override
    public double getVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ComponentPrCPA clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calca() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcb() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAttractiveTerm(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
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

    public double dFCPAdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngi(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngi2(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getXsite() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXsite(double[] xsite) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setXsite(int i, double xsite) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
