package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentWater;
import neqsim.thermo.util.steam.Iapws_if97;

/**
 * Phase implementation using the IAPWS-IF97 reference equations for pure water.
 *
 * @author esol
 */
public class PhaseWaterIAPWS extends PhaseEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    // J/mol
    private double enthalpy = 0.0;

    // J/mol/K
    private double entropy = 0.0;

    // J/mol/K
    private double cp = 0.0;

    // J/mol/K
    private double cv = 0.0;

    // J/mol
    private double gibbsEnergy = 0.0;

    // J/mol
    private double internalEnergy = 0.0;

    // m/s
    private double soundSpeed = 0.0;

    /**
     * Default constructor.
     */
    public PhaseWaterIAPWS() {
        thermoPropertyModelName = "IAPWS-IF97";
    }

    @Override
    public PhaseWaterIAPWS clone() {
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
    public double getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGibbsEnergy() {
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
    public double getSoundSpeed() {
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
}
