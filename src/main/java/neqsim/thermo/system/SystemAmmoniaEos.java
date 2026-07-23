package neqsim.thermo.system;

import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseAmmoniaEos;

/**
 * Thermodynamic system using a simplified ammonia reference equation of state.
 *
 * @author esol
 */
public class SystemAmmoniaEos extends SystemEos {

    private static final long serialVersionUID = 1000L;

    /**
     * Constructor for SystemAmmoniaEos.
     */
    public SystemAmmoniaEos() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemAmmoniaEos.
     *
     * @param T a double
     * @param P a double
     */
    public SystemAmmoniaEos(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemAmmoniaEos.
     *
     * @param T a double
     * @param P a double
     * @param checkForSolids a boolean
     */
    public SystemAmmoniaEos(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "Ammonia-EOS";
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i] = new PhaseAmmoniaEos();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
        }
        this.useVolumeCorrection(false);
        addComponent("ammonia", 1.0);
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i].getPhysicalProperties().setViscosityModel("PFCT");
            phaseArray[i].getPhysicalProperties().setConductivityModel("PFCT");
        }
    }

    @Override
    public SystemAmmoniaEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String componentName, double moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(ComponentInterface inComponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
