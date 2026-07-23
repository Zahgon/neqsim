package neqsim.thermo.phase;

/**
 * PhaseSolidComplex class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class PhaseSolidComplex extends PhaseSolid {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for PhaseSolidComplex.
     */
    public PhaseSolidComplex() {
        setType(PhaseType.SOLIDCOMPLEX);
    }

    @Override
    public PhaseSolidComplex clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
