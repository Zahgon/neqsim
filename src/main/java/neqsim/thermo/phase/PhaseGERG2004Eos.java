package neqsim.thermo.phase;

import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentGERG2004;
import neqsim.thermo.util.jni.GERG2004EOS;

/**
 * PhaseGERG2004Eos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseGERG2004Eos extends PhaseEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private transient GERG2004EOS gergEOS = new GERG2004EOS();

    double[] xFracGERG = new double[18];

    int IPHASE = 0;

    boolean okVolume = true;

    double enthalpy = 0.0;

    double entropy = 0.0;

    double gibbsEnergy = 0.0;

    double CpGERG = 0.0;

    double CvGERG = 0.0;

    double internalEnery = 0.0;

    double JTcoef = 0.0;

    /**
     * Constructor for PhaseGERG2004Eos.
     */
    public PhaseGERG2004Eos() {
        thermoPropertyModelName = "GERG-EoS 2008";
    }

    @Override
    public PhaseGERG2004Eos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setxFracGERG() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGibbsEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInternalEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
