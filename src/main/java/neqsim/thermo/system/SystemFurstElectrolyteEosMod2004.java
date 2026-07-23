package neqsim.thermo.system;

import neqsim.thermo.phase.PhaseModifiedFurstElectrolyteEosMod2004;

/**
 * This class defines a thermodynamic system using the electrolyte the Modified Furst Electrolyte Eos.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SystemFurstElectrolyteEosMod2004 extends SystemSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemFurstElectrolyteEosMod2004.
     */
    public SystemFurstElectrolyteEosMod2004() {
        this(298.15, 1.0);
    }

    /**
     * Constructor for SystemFurstElectrolyteEosMod2004.
     *
     * @param T a double
     * @param P a double
     */
    public SystemFurstElectrolyteEosMod2004(double T, double P) {
        super(T, P);
        modelName = "Electrolyte-ScRK-EOS";
        attractiveTermNumber = 2;
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i] = new PhaseModifiedFurstElectrolyteEosMod2004();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
        }
    }

    @Override
    public SystemFurstElectrolyteEosMod2004 clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
