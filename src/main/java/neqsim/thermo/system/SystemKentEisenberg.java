package neqsim.thermo.system;

import neqsim.thermo.phase.PhaseKentEisenberg;
import neqsim.thermo.phase.PhasePureComponentSolid;
import neqsim.thermo.phase.PhaseSrkEos;

/**
 * This class defines a thermodynamic system using the Kent Eisenberg model.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SystemKentEisenberg extends SystemEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemKentEisenberg.
     */
    public SystemKentEisenberg() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemKentEisenberg.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     */
    public SystemKentEisenberg(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemKentEisenberg.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemKentEisenberg(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "Kent Eisenberg-model";
        attractiveTermNumber = 0;
        phaseArray[0] = new PhaseSrkEos();
        phaseArray[0].setTemperature(T);
        phaseArray[0].setPressure(P);
        for (int i = 1; i < numberOfPhases; i++) {
            // new PhaseGENRTLmodifiedWS();
            phaseArray[i] = new PhaseKentEisenberg();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
        }
        if (solidPhaseCheck) {
            setNumberOfPhases(4);
            phaseArray[numberOfPhases - 1] = new PhasePureComponentSolid();
            phaseArray[numberOfPhases - 1].setTemperature(T);
            phaseArray[numberOfPhases - 1].setPressure(P);
            phaseArray[numberOfPhases - 1].setRefPhase(phaseArray[1].getRefPhase());
        }
    }

    @Override
    public SystemKentEisenberg clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
