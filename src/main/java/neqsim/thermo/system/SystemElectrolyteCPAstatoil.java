package neqsim.thermo.system;

import neqsim.thermo.phase.PhaseElectrolyteCPAstatoil;
import neqsim.thermo.util.constants.FurstElectrolyteConstants;

/**
 * This class defines a thermodynamic system using the electrolyte CPA EoS Statoil model.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SystemElectrolyteCPAstatoil extends SystemFurstElectrolyteEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemElectrolyteCPAstatoil.
     */
    public SystemElectrolyteCPAstatoil() {
        this(298.15, 1.0);
    }

    /**
     * Constructor for SystemElectrolyteCPAstatoil.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     */
    public SystemElectrolyteCPAstatoil(double T, double P) {
        super(T, P);
        modelName = "Electrolyte-CPA-EOS-statoil";
        attractiveTermNumber = 15;
        for (int i = 0; i < numberOfPhases; i++) {
            phaseArray[i] = new PhaseElectrolyteCPAstatoil();
            phaseArray[i].setTemperature(T);
            phaseArray[i].setPressure(P);
        }
        FurstElectrolyteConstants.setFurstParams("electrolyteCPA");
        this.useVolumeCorrection(true);
    }

    @Override
    public SystemElectrolyteCPAstatoil clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
