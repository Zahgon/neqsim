package neqsim.thermo.phase;

// import org.ejml.data.DenseMatrix64F;
import neqsim.thermo.component.ComponentSrkCPA;
import neqsim.thermo.component.ComponentSrkCPAs;

/**
 * PhaseSrkCPAs class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseSrkCPAs extends PhaseSrkCPA {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseSrkCPAs.
     */
    public PhaseSrkCPAs() {
    }

    @Override
    public PhaseSrkCPAs clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_g() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calc_lngVVV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
