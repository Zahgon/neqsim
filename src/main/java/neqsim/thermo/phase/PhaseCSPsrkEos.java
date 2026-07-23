package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentCSPsrk;
import neqsim.thermo.component.ComponentEosInterface;

/**
 * PhaseCSPsrkEos class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseCSPsrkEos extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double f_scale_mix = 0;

    double h_scale_mix = 0;

    PhaseSrkEos refBWRSPhase = null;

    double brefBWRSPhase = 0;

    double acrefBWRSPhase = 0;

    double mrefBWRSPhase = 0;

    /**
     * Constructor for PhaseCSPsrkEos.
     */
    public PhaseCSPsrkEos() {
        refBWRSPhase = new PhaseBWRSEos();
        // refBWRSPhase = new PhaseSrkEos();
        refBWRSPhase.addComponent("methane", 1.0, 1.0, 0);
        refBWRSPhase.calcMolarVolume(false);
        brefBWRSPhase = (Math.pow(2.0, 1.0 / 3.0) - 1.0) / 3.0 * R * refBWRSPhase.getComponent(0).getTC() / refBWRSPhase.getComponent(0).getPC();
        mrefBWRSPhase = (0.48 + 1.574 * refBWRSPhase.getComponent(0).getAcentricFactor() - 0.175 * refBWRSPhase.getComponent(0).getAcentricFactor() * refBWRSPhase.getComponent(0).getAcentricFactor());
        acrefBWRSPhase = 1.0 / (9.0 * (Math.pow(2.0, 1.0 / 3.0) - 1.0)) * R * R * refBWRSPhase.getComponent(0).getTC() * refBWRSPhase.getComponent(0).getTC() / refBWRSPhase.getComponent(0).getPC();
    }

    @Override
    public PhaseCSPsrkEos clone() {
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
    public double getF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF_scale_mix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // 6-8 feb.
    public void setF_scale_mix(double f_scale_mix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH_scale_mix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setH_scale_mix(double h_scale_mix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBrefBWRSPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBrefBWRSPhase(double brefBWRSPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAcrefBWRSPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAcrefBWRSPhase(double acrefBWRSPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.thermo.phase.PhaseSrkEos getRefBWRSPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefBWRSPhase(neqsim.thermo.phase.PhaseBWRSEos refBWRSPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
