package neqsim.physicalproperties.methods.commonphasephysicalproperties.diffusivity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.commonphasephysicalproperties.CommonPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.DiffusivityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Diffusivity class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Diffusivity extends CommonPhysicalPropertyMethod implements DiffusivityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Diffusivity.class);

    double[][] binaryDiffusionCoefficients;

    double[][] binaryLennardJonesOmega;

    double[] effectiveDiffusionCoefficient;

    /**
     * Constructor for Diffusivity.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Diffusivity(PhysicalProperties phase) {
        super(phase);
        binaryDiffusionCoefficients = new double[phase.getPhase().getNumberOfComponents()][phase.getPhase().getNumberOfComponents()];
        binaryLennardJonesOmega = new double[phase.getPhase().getNumberOfComponents()][phase.getPhase().getNumberOfComponents()];
        effectiveDiffusionCoefficient = new double[phase.getPhase().getNumberOfComponents()];
    }

    @Override
    public Diffusivity clone() {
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

    @Override
    public void calcEffectiveDiffusionCoefficients() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getFickBinaryDiffusionCoefficient(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEffectiveDiffusionCoefficient(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMaxwellStefanBinaryDiffusionCoefficient(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
