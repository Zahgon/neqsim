package neqsim.thermo.phase;

import org.netlib.util.doubleW;
import neqsim.thermo.component.ComponentAmmoniaEos;
import neqsim.thermo.component.ComponentEosInterface;
import neqsim.thermo.util.referenceequations.Ammonia2023;

/**
 * Phase implementation for the Ammonia2023 reference equation of state based on a multiparameter Helmholtz energy
 * formulation. Thermodynamic properties are evaluated from ideal and residual Helmholtz energy derivatives provided by
 * {@link neqsim.thermo.util.referenceequations.Ammonia2023}.
 *
 * @author esol
 */
public class PhaseAmmoniaEos extends PhaseEos {

    private static final long serialVersionUID = 1000L;

    private transient Ammonia2023 ammoniaUtil = new Ammonia2023(this);

    private double enthalpy;

    private double entropy;

    private double gibbsEnergy;

    private double Cp;

    private double Cv;

    private double internalEnergy;

    private double JTcoef;

    private double kappa;

    private double W;

    private transient doubleW[] a0;

    private transient doubleW[][] ar;

    /**
     * Constructor for PhaseAmmoniaEos.
     */
    public PhaseAmmoniaEos() {
        thermoPropertyModelName = "Ammonia Reference Eos";
    }

    @Override
    public PhaseAmmoniaEos clone() {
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
    public double getViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getThermalConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcPressuredV() {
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
    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public doubleW[] getAlpha0() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public doubleW[][] getAlphares() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getdPdTVn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getIsothermalCompressibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
