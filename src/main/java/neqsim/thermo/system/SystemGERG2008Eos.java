package neqsim.thermo.system;

import neqsim.thermo.phase.PhaseGERG2008Eos;
import neqsim.thermo.phase.PhaseHydrate;
import neqsim.thermo.phase.PhasePureComponentSolid;
import neqsim.thermo.util.gerg.GERG2008Type;

/**
 * This class defines a thermodynamic system using the GERG2008Eos equation of state.
 *
 * <p>
 * The system can use either the standard GERG-2008 model or the GERG-2008-H2 variant with improved hydrogen parameters.
 * The default is the standard GERG-2008 model.
 * </p>
 *
 * @author victorigi
 * @version $Id: $Id
 */
// --- DISCLAIMER BEGIN ---
// This class is not yet done
// Some of the properties releated to the helmholtz energy and its derivatives
// are not yet implemented
// --- DISCLAIMER END ---
public class SystemGERG2008Eos extends SystemEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * The GERG-2008 model variant to use. Default is STANDARD.
     */
    private GERG2008Type gergModelType = GERG2008Type.STANDARD;

    /**
     * Constructor for SystemGERG2008Eos.
     */
    public SystemGERG2008Eos() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemGERG2008Eos.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     */
    public SystemGERG2008Eos(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemGERG2008Eos.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemGERG2008Eos(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "GERG2008-EOS";
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i] = new PhaseGERG2008Eos();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
        }
        if (solidPhaseCheck) {
            setNumberOfPhases(5);
            phaseArray[numberOfPhases - 1] = new PhasePureComponentSolid();
            phaseArray[numberOfPhases - 1].setTemperature(T);
            phaseArray[numberOfPhases - 1].setPressure(P);
            phaseArray[numberOfPhases - 1].setRefPhase(phaseArray[1].getRefPhase());
        }
        // What could set hydratecheck? Will never be true
        if (hydrateCheck) {
            phaseArray[numberOfPhases - 1] = new PhaseHydrate();
            phaseArray[numberOfPhases - 1].setTemperature(T);
            phaseArray[numberOfPhases - 1].setPressure(P);
            phaseArray[numberOfPhases - 1].setRefPhase(phaseArray[1].getRefPhase());
        }
        this.useVolumeCorrection(false);
        commonInitialization();
    }

    @Override
    public SystemGERG2008Eos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void commonInitialization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public GERG2008Type getGergModelType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGergModelType(GERG2008Type modelType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useHydrogenEnhancedModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUsingHydrogenEnhancedModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useAmmoniaExtendedModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUsingAmmoniaExtendedModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
