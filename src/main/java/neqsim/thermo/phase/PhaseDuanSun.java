package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentGeDuanSun;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.util.exception.IsNaNException;
import neqsim.util.exception.TooManyIterationsException;

/**
 * PhaseDuanSun class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseDuanSun extends PhaseGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double[][] alpha;

    String[][] mixRule;

    double[][] intparam;

    double[][] Dij;

    double GE = 0.0;

    /**
     * Constructor for PhaseDuanSun.
     */
    public PhaseDuanSun() {
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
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

    @Override
    public void setDij(double[][] Dij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDijT(double[][] DijT) {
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
    public double getGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws IsNaNException, TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
