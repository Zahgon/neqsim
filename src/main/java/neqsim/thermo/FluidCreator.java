package neqsim.thermo;

import neqsim.thermo.system.SystemInterface;

/**
 * Used to generate fluids of type SystemInterface.
 *
 * @author esol
 * @version $Id: $Id
 */
public final class FluidCreator {

    /**
     * Constant <code>hasWater=false</code>.
     */
    public static boolean hasWater = false;

    /**
     * Constant <code>autoSelectModel=false</code>.
     */
    public static boolean autoSelectModel = false;

    /**
     * Constant <code>thermoModel="srk"</code>.
     */
    public static String thermoModel = "srk";

    /**
     * Constant <code>thermoMixingRule="classic"</code>.
     */
    public static String thermoMixingRule = "classic";

    /**
     * Dummy constructor, not for use. Class is to be considered static.
     */
    private FluidCreator() {
    }

    public static SystemInterface create(String[] componentNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface create(String[] componentNames, double[] flowrate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface create(String fluidType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
