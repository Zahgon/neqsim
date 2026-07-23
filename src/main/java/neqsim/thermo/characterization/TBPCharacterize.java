/*
 * TBPCharacterize.java
 *
 * Created on 3. januar 2003, 10:03
 */
package neqsim.thermo.characterization;

import neqsim.thermo.system.SystemInterface;

/**
 * TBPCharacterize class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class TBPCharacterize extends PlusCharacterize {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    int startPlus = 7;

    int endPlus = 20;

    double[] calcTBPfractions = null;

    double[] TBPdens = null;

    double[] TBPmoles = null;

    double[] TBPdensDenom = null;

    double[] TBP_Mnom = null;

    double[] TBP_M = null;

    /**
     * Constructor for TBPCharacterize.
     */
    public TBPCharacterize() {
    }

    /**
     * Constructor for TBPCharacterize.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public TBPCharacterize(SystemInterface system) {
        this.system = system;
        firstPlusFractionNumber = 7;
        lastPlusFractionNumber = 40;
    }

    @Override
    public boolean groupTBPfractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addTBPFractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean saveCharacterizedFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getTBPfractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCoefs(double coef, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTBPfractions(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTBPfractions(double[] TBPfractions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solveAB() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCoefs(double[] coefs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getTBPdens() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTBPdens(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTBPdens(double[] TBPdens) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getTBP_M() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTBP_M(double[] TBP_M) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int[] getCarbonNumberVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCarbonNumberVector(int[] carbonNumberVector) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCalcTBPfractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalcTBPfractions(double[] calcTBPfractions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getPlusCoefs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPlusCoefs(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPlusCoefs(double[] plusCoefs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensPlus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDensPlus(double densPlus) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isPseudocomponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addPlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addHeavyEnd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
