package neqsim.thermo.mixingrule;

import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Utility class for estimating binary interaction parameters (BIPs) using correlations from the literature.
 *
 * <p>
 * This class implements BIP estimation methods commonly used in PVT modeling, as described in the Whitson wiki
 * (https://wiki.whitson.com/eos/bips/). The correlations are particularly useful for petroleum fluid characterization
 * where experimental BIP data is not available.
 * </p>
 *
 * <h2>Available Methods:</h2>
 * <ul>
 * <li><b>Chueh-Prausnitz (1967)</b> - Based on critical volumes, suitable for HC-HC pairs</li>
 * <li><b>Katz-Firoozabadi (1978)</b> - Designed for methane-C7+ interactions</li>
 * </ul>
 *
 * <h2>Usage Example:</h2>
 *
 * <pre>
 * {@code
 * SystemInterface fluid = new SystemSrkEos(373.15, 100.0);
 * fluid.addComponent("methane", 1.0);
 * fluid.addComponent("n-heptane", 0.1);
 *
 * // Calculate BIP using Chueh-Prausnitz
 * double kij = BIPEstimator.estimateChuehPrausnitz(fluid.getComponent("methane"), fluid.getComponent("n-heptane"));
 *
 * // Or apply to entire system
 * BIPEstimator.applyEstimatedBIPs(fluid, BIPEstimationMethod.CHUEH_PRAUSNITZ);
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 * @see BIPEstimationMethod
 */
public final class BIPEstimator {

    /**
     * Hydrocarbon classification used by Hg-hydrocarbon Tb/MW kij correlations.
     */
    public enum MercuryHydrocarbonType {

        /**
         * Paraffinic hydrocarbons.
         */
        PARAFFINIC,
        /**
         * Naphthenic hydrocarbons.
         */
        NAPHTHENIC,
        /**
         * Aromatic hydrocarbons.
         */
        AROMATIC
    }

    /**
     * Default exponent for Chueh-Prausnitz correlation.
     */
    public static final double DEFAULT_CHUEH_PRAUSNITZ_EXPONENT = 3.0;

    /**
     * Ethane molecular weight in g/mol used as lower bound for Hg-hydrocarbon correlation.
     */
    private static final double ETHANE_MW_G_PER_MOL = 30.07;

    /**
     * SRK-Twu paraffinic A coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_A_PARAFFINIC = -0.00041;

    /**
     * SRK-Twu paraffinic B coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_B_PARAFFINIC = -0.00025;

    /**
     * SRK-Twu paraffinic C coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_C_PARAFFINIC = 0.17611;

    /**
     * SRK-Twu naphthenic A coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_A_NAPHTHENIC = 0.00140;

    /**
     * SRK-Twu naphthenic B coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_B_NAPHTHENIC = -0.00452;

    /**
     * SRK-Twu naphthenic C coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_C_NAPHTHENIC = -0.06382;

    /**
     * SRK-Twu aromatic A coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_A_AROMATIC = 0.00313;

    /**
     * SRK-Twu aromatic B coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_B_AROMATIC = -0.00693;

    /**
     * SRK-Twu aromatic C coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_SRK_C_AROMATIC = -0.48925;

    /**
     * PR-MC paraffinic A coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_A_PARAFFINIC = -0.00041;

    /**
     * PR-MC paraffinic B coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_B_PARAFFINIC = -0.00038;

    /**
     * PR-MC paraffinic C coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_C_PARAFFINIC = 0.17513;

    /**
     * PR-MC naphthenic A coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_A_NAPHTHENIC = 0.00117;

    /**
     * PR-MC naphthenic B coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_B_NAPHTHENIC = -0.00432;

    /**
     * PR-MC naphthenic C coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_C_NAPHTHENIC = -0.00973;

    /**
     * PR-MC aromatic A coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_A_AROMATIC = 0.00296;

    /**
     * PR-MC aromatic B coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_B_AROMATIC = -0.00666;

    /**
     * PR-MC aromatic C coefficient in kij = A*Tb + B*MW + C.
     */
    private static final double HG_PR_C_AROMATIC = -0.46288;

    /**
     * Katz-Firoozabadi coefficient A for methane BIPs with C7+.
     */
    private static final double KATZ_FIROOZABADI_A = 0.0289;

    /**
     * Katz-Firoozabadi coefficient B for methane BIPs with C7+.
     */
    private static final double KATZ_FIROOZABADI_B = 0.0429;

    /**
     * Private constructor to prevent instantiation.
     */
    private BIPEstimator() {
    }

    public static double estimateChuehPrausnitz(ComponentInterface comp1, ComponentInterface comp2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateChuehPrausnitz(ComponentInterface comp1, ComponentInterface comp2, double exponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateKatzFiroozabadi(ComponentInterface methaneComp, ComponentInterface heavyComp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean canEstimateMercuryHydrocarbonKij(ComponentInterface comp1, ComponentInterface comp2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double estimateMercuryHydrocarbonKij(ComponentInterface comp1, ComponentInterface comp2, boolean usePR) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static MercuryHydrocarbonType classifyHydrocarbonType(ComponentInterface hydrocarbon) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Check whether component is elemental mercury.
     *
     * @param comp component to check
     * @return true if component is elemental mercury
     */
    private static boolean isMercury(ComponentInterface comp) {
        if (comp == null) {
            return false;
        }
        String name = comp.getComponentName().toLowerCase().trim();
        return name.equals("mercury") || name.equals("hg") || name.equals("hg0");
    }

    public static double estimate(ComponentInterface comp1, ComponentInterface comp2, BIPEstimationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void applyEstimatedBIPs(SystemInterface fluid, BIPEstimationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void applyEstimatedBIPs(SystemInterface fluid, BIPEstimationMethod method, boolean overwriteExisting) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void applyMethaneC7PlusBIPs(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double[][] calculateBIPMatrix(SystemInterface fluid, BIPEstimationMethod method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void printBIPMatrix(SystemInterface fluid, double[][] bipMatrix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
