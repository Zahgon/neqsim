package neqsim.thermo.system;

/**
 * This class defines a thermodynamic system using the SRK Schwartzentruber equation of state.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SystemSrkSchwartzentruberEos extends SystemSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemSrkSchwartzentruberEos.
     */
    public SystemSrkSchwartzentruberEos() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemSrkSchwartzentruberEos.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     */
    public SystemSrkSchwartzentruberEos(double T, double P) {
        this(T, P, false);
    }

    /**
     * Constructor for SystemSrkSchwartzentruberEos.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemSrkSchwartzentruberEos(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
        modelName = "ScRK-EOS";
        attractiveTermNumber = 2;
    }

    @Override
    public SystemSrkSchwartzentruberEos clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
