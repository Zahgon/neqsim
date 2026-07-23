package neqsim.physicalproperties.methods.gasphysicalproperties.diffusivity;

import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * WilkeLeeDiffusivity class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class WilkeLeeDiffusivity extends Diffusivity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    double[][] binaryDiffusionCoefficients;

    double[][] binaryLennardJonesOmega;

    /**
     * Constructor for WilkeLeeDiffusivity.
     *
     * @param gasPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public WilkeLeeDiffusivity(PhysicalProperties gasPhase) {
        super(gasPhase);
        binaryDiffusionCoefficients = new double[gasPhase.getPhase().getNumberOfComponents()][gasPhase.getPhase().getNumberOfComponents()];
        binaryLennardJonesOmega = new double[gasPhase.getPhase().getNumberOfComponents()][gasPhase.getPhase().getNumberOfComponents()];
    }

    @Override
    public double calcBinaryDiffusionCoefficient(int i, int j, int method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
