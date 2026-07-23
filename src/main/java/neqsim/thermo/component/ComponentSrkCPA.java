package neqsim.thermo.component;

import neqsim.thermo.phase.PhaseCPAInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseSrkCPA;

/**
 * ComponentSrkCPA class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentSrkCPA extends ComponentSrk implements ComponentCPAInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int cpaon = 1;

    double[] xsite = new double[0];

    private double[][] xsitedni = new double[0][0];

    double[] xsiteOld = new double[0];

    double[] xsitedV = new double[0];

    double[] xsitedT = new double[0];

    double[] xsitedTdT = new double[0];

    /**
     * Constructor for ComponentSrkCPA.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public ComponentSrkCPA(String name, double moles, double molesInPhase, int compIndex, PhaseInterface phase) {
        super(name, moles, molesInPhase, compIndex);
        xsite = new double[numberOfAssociationSites];
        xsitedni = new double[numberOfAssociationSites][phase.getNumberOfComponents()];
        xsitedV = new double[numberOfAssociationSites];
        xsitedT = new double[numberOfAssociationSites];
        xsitedTdT = new double[numberOfAssociationSites];
        xsiteOld = new double[numberOfAssociationSites];
        if (numberOfAssociationSites != 0 && cpaon == 1) {
            // System.out.println("ass sites: " + numberOfAssociationSites);
            // System.out.println("aSRK " + a + " aCPA " + aCPA);
            // System.out.println("bSRK " + b + " bCPA " + bCPA);
            for (int j = 0; j < getNumberOfAssociationSites(); j++) {
                setXsite(j, 1.0);
                setXsiteOld(j, 1.0);
                setXsitedV(j, 0.0);
                setXsitedT(j, 0.0);
            }
            if (Math.abs(aCPA) > 1e-6 && cpaon == 1) {
                a = aCPA;
                b = bCPA;
            }
            setAttractiveTerm(0);
        }
        // double[] surfTensInfluenceParamtemp = {-0.0286407191587279700,
        // -1.85760887578596, 0.520588, -0.1386439759, 1.1216308727071944};
        // this.surfTensInfluenceParam = surfTensInfluenceParamtemp;
    }

    /**
     * Constructor for ComponentSrkCPA.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public ComponentSrkCPA(int number, double TC, double PC, double M, double a, double moles, PhaseInterface phase) {
        super(number, TC, PC, M, a, moles);
        xsite = new double[numberOfAssociationSites];
        xsitedni = new double[numberOfAssociationSites][phase.getNumberOfComponents()];
        xsitedV = new double[numberOfAssociationSites];
        xsitedT = new double[numberOfAssociationSites];
        xsitedTdT = new double[numberOfAssociationSites];
        xsiteOld = new double[numberOfAssociationSites];
        if (numberOfAssociationSites != 0 && cpaon == 1) {
            for (int j = 0; j < getNumberOfAssociationSites(); j++) {
                setXsite(j, 1.0);
                setXsiteOld(j, 1.0);
                setXsitedV(j, 0.0);
                setXsitedT(j, 0.0);
            }
            if (Math.abs(aCPA) > 1e-6 && cpaon == 1) {
                a = aCPA;
                b = bCPA;
            }
            setAttractiveTerm(0);
        }
        // double[] surfTensInfluenceParamtemp = {-0.0286407191587279700,
        // -1.85760887578596, 0.520588, -0.1386439759, 1.1216308727071944};
        // this.surfTensInfluenceParam = surfTensInfluenceParamtemp;
    }

    @Override
    public ComponentSrkCPA clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAttractiveTerm(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void seta(double a) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setb(double a) {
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

    public double dFCPAdNdN(int j, PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_hCPAdn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFCPAdXi(int site, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdXidni(int site, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFCPAdXidXj(int sitei, int sitej, int compj, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFCPAdVdXi(int site, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFCPAdNdXi(int site, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdNdXidXdV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngi(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngidV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngij(int j, PhaseInterface phase) {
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

    @Override
    public double[] getXsitedV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setXsitedV(int i, double xsitedV) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getXsitedT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getXsitedTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setXsitedT(int i, double xsitedT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setXsitedTdT(int i, double xsitedTdT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getXsiteOld() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXsiteOld(double[] xsiteOld) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setXsiteOld(int i, double xsiteOld) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getXsitedni() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getXsitedni(int xNumb, int compNumbi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setXsitedni(double[][] xsitedni) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setXsitedni(int xnumb, int compnumb, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void resizeXsitedni(int numComp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSurfaceTenisionInfluenceParameter(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
