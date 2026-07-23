/*
 * Rackett.java
 *
 * Created on 2. April 2026
 */
package neqsim.physicalproperties.methods.liquidphysicalproperties.density;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.liquidphysicalproperties.LiquidPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.DensityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Spencer-Danner modified Rackett equation for saturated liquid density.
 *
 * <p>
 * The Rackett equation relates saturated liquid molar volume to reduced temperature using a single substance-specific
 * parameter Z_RA. The Spencer-Danner modification (1972) uses an empirical Z_RA parameter fitted to experimental data
 * instead of the critical compressibility factor Z_c.
 * </p>
 *
 * <p>
 * For mixtures, the method uses the Li (1971) mixing rule:
 * </p>
 * <ul>
 * <li>Z_RA_m = sum(x_i * Z_RA_i)</li>
 * <li>Tc_m = sum(x_i * Vc_i * Tc_i) / sum(x_i * Vc_i)</li>
 * <li>Pc_m = R * Tc_m * sum(x_i * Z_c_i) / sum(x_i * Vc_i)</li>
 * </ul>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Rackett, H.G., J. Chem. Eng. Data 15, 514-517 (1970)</li>
 * <li>Spencer, C.F. and Danner, R.P., J. Chem. Eng. Data 17, 236-241 (1972)</li>
 * <li>Poling, B.E. et al., The Properties of Gases and Liquids, 5th ed., McGraw-Hill (2001), Chapter 4</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Rackett extends LiquidPhysicalPropertyMethod implements DensityInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1002;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Rackett.class);

    /**
     * Gas constant in cm3 bar / (mol K).
     */
    private static final double R_CM3_BAR = 83.14;

    /**
     * Constructor for Rackett.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Rackett(PhysicalProperties liquidPhase) {
        super(liquidPhase);
    }

    @Override
    public Rackett clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the Rackett parameter Z_RA for a component.
     *
     * <p>
     * Priority order:
     * </p>
     * <ol>
     * <li>Database Z_RA value (Component.getRacketZ()) if positive</li>
     * <li>Estimated from critical compressibility: Z_RA = 0.29056 - 0.08775 * omega (Yamada-Gunn, 1973)</li>
     * </ol>
     *
     * @param compIdx component index in the phase
     * @return Z_RA dimensionless Rackett parameter
     */
    private double getZRA(int compIdx) {
        double zra = liquidPhase.getPhase().getComponent(compIdx).getRacketZ();
        if (zra > 0.0) {
            return zra;
        }
        // Yamada-Gunn correlation: Z_RA = 0.29056 - 0.08775 * omega
        double omega = liquidPhase.getPhase().getComponent(compIdx).getAcentricFactor();
        return 0.29056 - 0.08775 * omega;
    }
}
