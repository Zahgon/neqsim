package neqsim.process.util.heattransfer;

/**
 * Internal heat-transfer correlations for the gas-to-wall film coefficient inside pressure vessels.
 *
 * <p>
 * The class provides dimensionless correlations used by transient vessel models:
 * <ul>
 * <li><b>Natural convection</b> (Churchill-Chu) for the quiescent gas inside a vessel during blowdown /
 * depressurization, where the internal flow is buoyancy driven.</li>
 * <li><b>Mixed convection during filling</b> (Woodfield et al.) for a vessel being charged through an inlet jet, where
 * the jet-induced forced convection and the buoyancy both contribute.</li>
 * </ul>
 *
 * <p>
 * All methods are static and operate purely on dimensionless groups and SI fluid properties, so they are decoupled from
 * the NeqSim thermodynamic objects and can be reused by any transient model.
 *
 * <p>
 * <b>References:</b> Churchill and Chu (1975), Int. J. Heat Mass Transfer 18, 1323; Woodfield, Monde and Mitsutake
 * (2007), "Measurement of averaged heat transfer coefficients in high-pressure vessel during charging with hydrogen,
 * nitrogen or argon gas", J. Therm. Sci. Tech. 2(2), 180.
 *
 * @author ESOL
 * @version 1.0
 */
public final class VesselHeatTransferCorrelations {

    /**
     * Standard acceleration of gravity in m/s^2.
     */
    public static final double GRAVITY = 9.80665;

    private VesselHeatTransferCorrelations() {
    }

    public static double rayleigh(double thermalExpansionCoeff, double temperatureDifferenceK, double characteristicLengthM, double kinematicViscosity, double thermalDiffusivity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double reynolds(double density, double velocity, double diameterM, double dynamicViscosity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double churchillChuNusselt(double rayleigh, double prandtl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double woodfieldFillingNusselt(double reynoldsInletJet, double rayleighVesselHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double heatTransferCoefficient(double nusselt, double thermalConductivity, double characteristicLengthM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double rohsenowNucleateBoilingHeatFlux(double liquidDynamicViscosity, double latentHeat, double liquidDensity, double vaporDensity, double surfaceTension, double liquidSpecificHeat, double wallSuperheatK, double prandtlLiquid, double surfaceFluidConstant, double prandtlExponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
