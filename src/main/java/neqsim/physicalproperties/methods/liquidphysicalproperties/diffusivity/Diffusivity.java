package neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.liquidphysicalproperties.LiquidPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.DiffusivityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Diffusivity class.
 *
 * @author Even Solbraa
 */
abstract class Diffusivity extends LiquidPhysicalPropertyMethod implements DiffusivityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Diffusivity.class);

    double[][] binaryDiffusionCoefficients;

    double[] effectiveDiffusionCoefficient;

    /**
     * Constructor for Diffusivity.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Diffusivity(PhysicalProperties liquidPhase) {
        super(liquidPhase);
        binaryDiffusionCoefficients = new double[liquidPhase.getPhase().getNumberOfComponents()][liquidPhase.getPhase().getNumberOfComponents()];
        effectiveDiffusionCoefficient = new double[liquidPhase.getPhase().getNumberOfComponents()];
    }

    @Override
    public Diffusivity clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] calcDiffusionCoefficients(int binaryDiffusionCoefficientMethod, int multicomponentDiffusionMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcEffectiveDiffusionCoefficients() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMaxwellStefanBinaryDiffusionCoefficient(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEffectiveDiffusionCoefficient(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFickBinaryDiffusionCoefficient(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
