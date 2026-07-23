package neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * AmineDiffusivity class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class AmineDiffusivity extends SiddiqiLucasMethod {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AmineDiffusivity.class);

    /**
     * Constructor for AmineDiffusivity.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public AmineDiffusivity(PhysicalProperties liquidPhase) {
        super(liquidPhase);
    }

    @Override
    public void calcEffectiveDiffusionCoefficients() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcBinaryDiffusionCoefficient(int i, int j, int method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] calcDiffusionCoefficients(int binaryDiffusionCoefficientMethod, int multicomponentDiffusionMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
