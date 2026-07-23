package neqsim.thermo.system;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseHydrate;
import neqsim.thermo.phase.PhasePCSAFTRahmat;
import neqsim.thermo.phase.PhasePureComponentSolid;

/**
 * This class defines a thermodynamic system using the PC-SAFT EoS equation of state.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SystemPCSAFT extends SystemSrkEos {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SystemPCSAFT.class);

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemPCSAFT.
     */
    public SystemPCSAFT() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemPCSAFT.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     */
    public SystemPCSAFT(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemPCSAFT.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemPCSAFT(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "PCSAFT-EOS";
        attractiveTermNumber = 0;
        // Recreates phases created in super constructor SystemSrkEos
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i] = new PhasePCSAFTRahmat();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
        }
        commonInitialization();
        if (solidPhaseCheck) {
            setNumberOfPhases(5);
            phaseArray[numberOfPhases - 1] = new PhasePureComponentSolid();
            phaseArray[numberOfPhases - 1].setTemperature(T);
            phaseArray[numberOfPhases - 1].setPressure(P);
            phaseArray[numberOfPhases - 1].setRefPhase(phaseArray[1].getRefPhase());
        }
        if (hydrateCheck) {
            phaseArray[numberOfPhases - 1] = new PhaseHydrate();
            phaseArray[numberOfPhases - 1].setTemperature(T);
            phaseArray[numberOfPhases - 1].setPressure(P);
            phaseArray[numberOfPhases - 1].setRefPhase(phaseArray[1].getRefPhase());
        }
        this.useVolumeCorrection(false);
    }

    @Override
    public void addTBPfraction(String componentName2, double numberOfMoles, double molarMass, double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemPCSAFT clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void commonInitialization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
