package neqsim.physicalproperties.methods.commonphasephysicalproperties.viscosity;

import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Lee-Gonzalez-Eakin gas viscosity correlation (1966).
 *
 * <p>
 * This is a simple correlation for estimating natural gas viscosity, suitable for first-order estimates when more
 * sophisticated methods are not required.
 * </p>
 *
 * <p>
 * The correlation is: μ = K * exp(X * ρ^Y)
 * </p>
 *
 * <p>
 * where:
 * <ul>
 * <li>K = (9.4 + 0.02*M) * T^1.5 / (209 + 19*M + T)</li>
 * <li>X = 3.5 + 986/T + 0.01*M</li>
 * <li>Y = 2.4 - 0.2*X</li>
 * <li>M = molecular weight (g/mol)</li>
 * <li>T = temperature (Rankine)</li>
 * <li>ρ = density (g/cm³)</li>
 * </ul>
 *
 * <p>
 * Reference: Lee, A.L., Gonzalez, M.H., and Eakin, B.E., "The Viscosity of Natural Gases", Journal of Petroleum
 * Technology, paper SPE-1340-PA, 1966.
 * </p>
 *
 * <p>
 * As noted in the Whitson wiki (https://wiki.whitson.com/bopvt/visc_correlations/#lee-correlation), this correlation is
 * not widely used in industry anymore but provides simple first-order estimates.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 * @see LBCViscosityMethod
 * @see PFCTViscosityMethod
 */
public class LeeViscosityMethod extends Viscosity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for LeeViscosityMethod.
     *
     * @param phase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public LeeViscosityMethod(PhysicalProperties phase) {
        super(phase);
    }

    @Override
    public double calcViscosity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcViscosity(double temperatureK, double densityKgM3, double molarMassKgMol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcLowPressureViscosity(double temperatureK, double molarMassKgMol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
