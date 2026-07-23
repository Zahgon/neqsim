package neqsim.thermo.characterization;

import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * PlusCharacterize class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class PlusCharacterize implements java.io.Serializable, CharacteriseInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PlusCharacterize.class);

    double[] TBPfractions = null;

    boolean firsttime = true;

    double MPlus = 300.0;

    double zPlus = 0.3;

    double densPlus = 0.98;

    private double densLastTBP = 0.78;

    int[] carbonNumberVector = null;

    protected boolean pseudocomponents = true;

    int firstPlusFractionNumber = 1;

    int lastPlusFractionNumber = 80;

    // (lastPlusFractionNumber-firstPlusFractionNumber)*50;
    int numberOfPseudocomponents = 5;

    int length = 0;

    double[] coefs = { 4.4660105006, -1.1266303727, 0.80, 0.0408709562 };

    double[] SRKcoefs = { 4.4660105006, -1.1266303727, 8.1927423578, -3.4668277785 };

    double[] PRcoefs = { 4.4660105006, -1.1266303727, 8.1927423578, -3.4668277785 };

    double[] plusCoefs = { 0.0007774204804, -0.02390179 };

    SystemInterface system = null;

    /**
     * Constructor for PlusCharacterize.
     */
    public PlusCharacterize() {
    }

    /**
     * Constructor for PlusCharacterize.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public PlusCharacterize(SystemInterface system) {
        this.system = system;
    }

    @Override
    public boolean hasPlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeavyTBPtoPlus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void solve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[] getCoefs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCoef(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCoefs(double[] coefs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCoefs(double coef, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void generatePlusFractions(int start, int end, double zplus, double Mplus) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addHeavyEnd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void generateTBPFractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addCharacterizedPlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addPseudoTBPfraction(int start, int end) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int[] getCarbonNumberVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCarbonNumberVector(int[] carbonNumberVector) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getFirstPlusFractionNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getLastPlusFractionNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFirstPlusFractionNumber(int firstPlusFractionNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getStartPlus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMPlus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMPlus(double MPlus) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getZPlus() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setZPlus(double zPlus) {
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

    public void setDensPlus(double densPlus) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean groupTBPfractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfPseudocomponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfPseudocomponents(int numberOfPseudocomponents) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isPseudocomponents() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPseudocomponents(boolean pseudocomponents) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void removeTBPfraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addTBPFractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensLastTBP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDensLastTBP(double densLastTBP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void characterizePlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
