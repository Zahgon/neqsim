package neqsim.thermo.phase;

import org.netlib.util.doubleW;
import neqsim.thermo.component.ComponentEOSCGEos;
import neqsim.thermo.component.ComponentEosInterface;

/**
 * Phase implementation using the EOS-CG mixture model.
 */
public class PhaseEOSCGEos extends PhaseGERG2008Eos {

    private static final long serialVersionUID = 1000;

    public PhaseEOSCGEos() {
        thermoPropertyModelName = "EOS-CG";
    }

    @Override
    public PhaseEOSCGEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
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
    public double[] getProperties_GERG2008() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public doubleW[] getAlpha0_GERG2008() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public doubleW[][] getAlphares_GERG2008() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdN(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdV(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdNdT(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdPdTVn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
