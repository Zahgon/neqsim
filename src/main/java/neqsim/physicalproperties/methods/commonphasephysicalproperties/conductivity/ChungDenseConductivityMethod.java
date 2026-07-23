package neqsim.physicalproperties.methods.commonphasephysicalproperties.conductivity;

import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.ThermodynamicConstantsInterface;

/**
 * Full Chung et al. (1988) thermal conductivity method including both dilute-gas and dense-fluid contributions. Works
 * for gas and liquid phases across all pressures.
 *
 * <p>
 * The dilute-gas contribution uses a modified Eucken correction with the Mason-Saxena mixing rule. The dense-fluid
 * contribution accounts for density effects via the parameter y = rho * Vc / 6.
 * </p>
 *
 * <p>
 * Reference: Chung, T.-H., Ajlan, M., Lee, L. L., Starling, K. E. (1988). Generalized multiparameter correlation for
 * nonpolar and polar fluid transport properties. Ind. Eng. Chem. Res. 27(4), 671-679.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ChungDenseConductivityMethod extends Conductivity implements ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Conversion factor from Chung conductivity units (1e-6 cal/(cm*s*K)) to W/(m*K).
     */
    private static final double CHUNG_TO_SI = 4.184e-4;

    /**
     * Constructor for ChungDenseConductivityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public ChungDenseConductivityMethod(PhysicalProperties phase) {
        super(phase);
    }

    @Override
    public double calcConductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the alpha correction factor for thermal conductivity.
     *
     * @param cv0 ideal gas Cv in J/(mol*K)
     * @param omega acentric factor
     * @param temp temperature in K
     * @param tc critical temperature in K
     * @return alpha correction factor
     */
    private double calcAlpha(double cv0, double omega, double temp, double tc) {
        double cvR = cv0 / R - 1.5;
        double beta = 0.7862 - 0.7109 * omega + 1.3168 * omega * omega;
        double z = 2.0 + 10.5 * (temp / tc) * (temp / tc);
        double psi = 1.0 + cvR * ((0.215 + 0.28288 * cvR - 1.061 * beta + 0.26665 * z) / (0.6366 + beta * z + 1.061 * cvR * beta));
        return psi;
    }
}
