package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentIdealGas;
import neqsim.thermo.mixingrule.EosMixingRulesInterface;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;

/**
 * Phase model for an ideal gas. Compressibility is fixed to unity and thermodynamic properties are calculated from
 * ideal-gas relations.
 *
 * @author esol
 */
public class PhaseIdealGas extends Phase {

    private static final long serialVersionUID = 1000L;

    @Override
    public double getZ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for PhaseIdealGas.
     */
    public PhaseIdealGas() {
        thermoPropertyModelName = "ideal gas";
        Z = 1.0;
    }

    @Override
    public PhaseIdealGas clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EosMixingRulesInterface getMixingRule() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRuleGEModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void resetMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void updateMolarVolume() {
        if (pressure > 0) {
            setMolarVolume(R * temperature / pressure);
            Z = 1.0;
        }
    }

    @Override
    public void setTemperature(double temp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPressure(double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCvres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
