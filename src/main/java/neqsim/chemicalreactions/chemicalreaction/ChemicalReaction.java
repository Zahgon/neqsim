/*
 * ChemicalReaction.java
 *
 * Created on 4. februar 2001, 15:32
 */
package neqsim.chemicalreactions.chemicalreaction;

import Jama.Matrix;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.NamedBaseClass;

/**
 * ChemicalReaction class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ChemicalReaction extends NamedBaseClass implements neqsim.thermo.ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    String[] names;

    String[] reactantNames;

    String[] productNames;

    double[] stocCoefs = new double[4];

    double[] reacCoefs;

    double[] prodCoefs;

    double[] moles;

    boolean shiftSignK = false;

    double[] K = new double[4];

    double rateFactor = 0;

    double activationEnergy;

    double refT;

    double G = 0;

    double lnK = 0;

    int numberOfReactants = 0;

    /**
     * Constructor for ChemicalReaction.
     *
     * @param name a {@link java.lang.String} object
     * @param names an array of {@link java.lang.String} objects
     * @param stocCoefs an array of type double
     * @param K an array of type double
     * @param r a double
     * @param activationEnergy a double
     * @param refT a double
     */
    public ChemicalReaction(String name, String[] names, double[] stocCoefs, double[] K, double r, double activationEnergy, double refT) {
        /*
     * this.names = names; this.stocCoefs = stocCoefs; this.K = K;
     */
        super(name);
        this.names = new String[names.length];
        this.moles = new double[names.length];
        this.stocCoefs = new double[stocCoefs.length];
        this.K = new double[K.length];
        this.rateFactor = r;
        this.refT = refT;
        this.activationEnergy = activationEnergy;
        System.arraycopy(names, 0, this.names, 0, names.length);
        System.arraycopy(stocCoefs, 0, this.stocCoefs, 0, stocCoefs.length);
        System.arraycopy(K, 0, this.K, 0, K.length);
        numberOfReactants = 0;
        for (int i = 0; i < names.length; i++) {
            // System.out.println("stoc coef: " + this.stocCoefs[i]);
            if (stocCoefs[i] < 0) {
                numberOfReactants++;
            }
        }
        reactantNames = new String[numberOfReactants];
        productNames = new String[names.length - numberOfReactants];
        // this.reacCoefs = new double[numberOfReactants];
        // this.prodCoefs = new double[names.length - numberOfReactants];
        int k = 0;
        int l = 0;
        for (int i = 0; i < names.length; i++) {
            if (stocCoefs[i] < 0) {
                // reacCoefs[k] = stocCoefs[i];
                reactantNames[k++] = this.names[i];
            } else {
                // prodCoefs[l] = stocCoefs[i];
                productNames[l++] = this.names[i];
            }
        }
    }

    public String[] getReactantNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRateFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRateFactor(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getStocCoefs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getProductNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKx(neqsim.thermo.system.SystemInterface system, int phaseNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKgamma(neqsim.thermo.system.SystemInterface system, int phaseNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSaturationRatio(neqsim.thermo.system.SystemInterface system, int phaseNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcK(neqsim.thermo.system.SystemInterface system, int phaseNumb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void initMoleNumbers(PhaseInterface phase, ComponentInterface[] components, double[][] Amatrix, double[] chemRefPot) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void init(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkK(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean reactantsContains(String[] names) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRateFactor(double rateFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActivationEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActivationEnergy(double activationEnergy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReactionHeat(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getK(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setK(double[] k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setK(int i, double Kd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
