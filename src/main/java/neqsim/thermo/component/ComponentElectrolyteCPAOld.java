package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseCPAInterface;
import neqsim.thermo.phase.PhaseInterface;

/**
 * ComponentElectrolyteCPAOld class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentElectrolyteCPAOld extends ComponentModifiedFurstElectrolyteEos implements ComponentCPAInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentElectrolyteCPAOld.class);

    int cpaon = 1;

    private double[][] xsitedni = new double[0][0];

    double[] xsite = new double[0];

    double[] xsiteOld = new double[0];

    double[] xsitedV = new double[0];

    double[] xsitedT = new double[0];

    /**
     * Constructor for ComponentElectrolyteCPAOld.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentElectrolyteCPAOld(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        xsite = new double[numberOfAssociationSites];
        xsitedV = new double[numberOfAssociationSites];
        xsiteOld = new double[numberOfAssociationSites];
        xsitedT = new double[numberOfAssociationSites];
        if (numberOfAssociationSites != 0 && cpaon == 1) {
            logger.info("ass sites: " + numberOfAssociationSites);
            logger.info("aSRK " + a + " aCPA " + aCPA);
            logger.info("bSRK " + b + " bCPA " + bCPA);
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
    }

    /**
     * Constructor for ComponentElectrolyteCPAOld.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentElectrolyteCPAOld(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
        xsite = new double[numberOfAssociationSites];
        xsitedV = new double[numberOfAssociationSites];
        xsiteOld = new double[numberOfAssociationSites];
        xsitedT = new double[numberOfAssociationSites];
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
    }

    @Override
    public ComponentElectrolyteCPAOld clone() {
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

    public double dFCPAdN(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdNdV(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdNdT(PhaseInterface phase, int numberOfComponents, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngidV(PhaseInterface phase) {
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

    @Override
    public double dFCPAdXidXj(int sitei, int sitej, int compj, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFCPAdXi(int site, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dFCPAdNdXidXdV(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calc_lngi(PhaseInterface phase) {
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
    public void setXsitedTdT(int i, double xsitedT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setXsitedni(int xnumb, int compnumb, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
