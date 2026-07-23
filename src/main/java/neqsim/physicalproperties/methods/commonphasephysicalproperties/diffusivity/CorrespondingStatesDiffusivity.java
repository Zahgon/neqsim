package neqsim.physicalproperties.methods.commonphasephysicalproperties.diffusivity;

import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.phase.PhaseType;

/**
 * CorrespondingStatesDiffusivity class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class CorrespondingStatesDiffusivity extends Diffusivity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double[][] binaryDiffusionCoefficients;

    double[][] binaryLennardJonesOmega;

    /**
     * Constructor for CorrespondingStatesDiffusivity.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public CorrespondingStatesDiffusivity(PhysicalProperties phase) {
        super(phase);
        binaryDiffusionCoefficients = new double[phase.getPhase().getNumberOfComponents()][phase.getPhase().getNumberOfComponents()];
    }

    @Override
    public double calcBinaryDiffusionCoefficient(int i, int j, int method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
