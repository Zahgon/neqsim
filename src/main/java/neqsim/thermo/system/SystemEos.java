package neqsim.thermo.system;

/**
 * Base class for system with EOS.
 *
 * @author Even Solbraa
 */
public abstract class SystemEos extends neqsim.thermo.system.SystemThermo {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for SystemEos.
     */
    public SystemEos() {
        this(298.15, 1.0, false);
    }

    /**
     * Constructor for SystemEos.
     *
     * @param T The temperature in unit Kelvin
     * @param P The pressure in unit bara (absolute pressure)
     * @param checkForSolids Set true to do solid phase check and calculations
     */
    public SystemEos(double T, double P, boolean checkForSolids) {
        super(T, P, checkForSolids);
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
