package neqsim.thermo.system;

/**
 * This class defines a thermodynamic system using the SRK with Mathias Copeman equation of state.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SystemSrkMathiasCopeman extends SystemSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemSrkMathiasCopeman.
     */
    public SystemSrkMathiasCopeman() {
        this(289.15, 1.0, false);
    }

    /**
     * Constructor for SystemSrkMathiasCopeman.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     */
    public SystemSrkMathiasCopeman(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemSrkMathiasCopeman.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemSrkMathiasCopeman(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "Mathias-Copeman-SRK-EOS";
        attractiveTermNumber = 4;
    }

    @Override
    public SystemSrkMathiasCopeman clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
