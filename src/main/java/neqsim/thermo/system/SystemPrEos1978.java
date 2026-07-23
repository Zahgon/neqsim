package neqsim.thermo.system;

/**
 * This class defines a thermodynamic system using the Peng Robinson v. 1978 equation of state
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SystemPrEos1978 extends SystemPrEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemPrEos1978.
     */
    public SystemPrEos1978() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemPrEos1978.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     */
    public SystemPrEos1978(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemPrEos1978.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemPrEos1978(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "PR78-EoS";
        attractiveTermNumber = 6;
    }

    @Override
    public SystemPrEos1978 clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
