package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentDesmukhMather;
import neqsim.thermo.component.ComponentGEInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.util.exception.IsNaNException;
import neqsim.util.exception.TooManyIterationsException;

/**
 * PhaseDesmukhMather class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseDesmukhMather extends PhaseGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseDesmukhMather.class);

    double GE = 0.0;

    double[][] aij;

    double[][] bij;

    /**
     * Constructor for PhaseDesmukhMather.
     */
    public PhaseDesmukhMather() {
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAlpha(double[][] alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAij(double[][] alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBij(double[][] Bij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDij(double[][] Dij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDijT(double[][] DijT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBetaDesMatij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExcessGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExcessGibbsEnergy(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getActivityCoefficient(int k, int p) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getActivityCoefficient(int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIonicStrength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventMolarMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws IsNaNException, TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
