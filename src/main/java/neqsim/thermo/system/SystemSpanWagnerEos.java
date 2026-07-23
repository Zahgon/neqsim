package neqsim.thermo.system;

import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhasePureComponentSolid;
import neqsim.thermo.phase.PhaseSpanWagnerEos;

/**
 * Thermodynamic system using the Span-Wagner reference equation for CO2.
 *
 * @author esol
 */
public class SystemSpanWagnerEos extends SystemEos {

    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemSpanWagnerEos.
     */
    public SystemSpanWagnerEos() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemSpanWagnerEos.
     *
     * @param T a double
     * @param P a double
     */
    public SystemSpanWagnerEos(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemSpanWagnerEos.
     *
     * @param T a double
     * @param P a double
     * @param checkForSolids a boolean
     */
    public SystemSpanWagnerEos(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "Span-Wagner";
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i] = new PhaseSpanWagnerEos();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
            phaseArray[i].setType(phaseType[i]);
        }
        if (solidPhaseCheck) {
            setNumberOfPhases(4);
            phaseArray[numberOfPhases - 1] = new PhasePureComponentSolid();
            phaseArray[numberOfPhases - 1].setTemperature(T);
            phaseArray[numberOfPhases - 1].setPressure(P);
            phaseArray[numberOfPhases - 1].setRefPhase(phaseArray[1].getRefPhase());
        }
        this.useVolumeCorrection(false);
        addComponent("CO2", 1.0);
        commonInitialization();
    }

    @Override
    public SystemSpanWagnerEos clone() {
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

    public void commonInitialization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
