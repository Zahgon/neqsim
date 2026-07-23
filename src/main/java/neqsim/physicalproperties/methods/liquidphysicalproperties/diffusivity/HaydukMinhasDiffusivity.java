package neqsim.physicalproperties.methods.liquidphysicalproperties.diffusivity;

import neqsim.physicalproperties.system.PhysicalProperties;

/**
 * Hayduk-Minhas diffusivity model for liquid hydrocarbon systems.
 *
 * <p>
 * This model is more accurate for oil/gas applications than Siddiqi-Lucas, particularly for hydrocarbon solvents. It
 * provides separate correlations for paraffin and aqueous solvents.
 * </p>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Hayduk, W. and Minhas, B.S. (1982). "Correlations for prediction of molecular diffusivities in liquids." Can. J.
 * Chem. Eng., 60, 295-299.</li>
 * </ul>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class HaydukMinhasDiffusivity extends Diffusivity {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Minimum validated temperature [K].
     */
    private static final double T_MIN = 200.0;

    /**
     * Maximum validated temperature [K].
     */
    private static final double T_MAX = 600.0;

    /**
     * Solvent type enumeration.
     */
    public enum SolventType {

        /**
         * Paraffin/hydrocarbon solvent.
         */
        PARAFFIN,
        /**
         * Aqueous solvent.
         */
        AQUEOUS,
        /**
         * Auto-detect based on composition.
         */
        AUTO
    }

    private SolventType solventType = SolventType.AUTO;

    /**
     * Constructor for HaydukMinhasDiffusivity.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public HaydukMinhasDiffusivity(PhysicalProperties liquidPhase) {
        super(liquidPhase);
    }

    /**
     * Constructor with solvent type specification.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     * @param solventType the type of solvent (PARAFFIN, AQUEOUS, or AUTO)
     */
    public HaydukMinhasDiffusivity(PhysicalProperties liquidPhase, SolventType solventType) {
        super(liquidPhase);
        this.solventType = solventType;
    }

    public void setSolventType(SolventType solventType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SolventType getSolventType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Detect whether the system is aqueous or hydrocarbon-based.
     *
     * @return true if aqueous, false if hydrocarbon
     */
    private boolean isAqueousSolvent() {
        if (solventType == SolventType.AQUEOUS) {
            return true;
        }
        if (solventType == SolventType.PARAFFIN) {
            return false;
        }
        // Auto-detect: check water content
        try {
            double waterMoleFraction = 0.0;
            for (int i = 0; i < liquidPhase.getPhase().getNumberOfComponents(); i++) {
                String name = liquidPhase.getPhase().getComponent(i).getComponentName().toLowerCase();
                if (name.equals("water") || name.equals("h2o")) {
                    waterMoleFraction = liquidPhase.getPhase().getComponent(i).getx();
                    break;
                }
            }
            return waterMoleFraction > 0.5;
        } catch (Exception e) {
            // Default to paraffin if detection fails
            return false;
        }
    }

    /**
     * Get the molar volume at normal boiling point for component i.
     *
     * @param i component index
     * @return molar volume in cm³/mol
     */
    private double getMolarVolumeAtBoilingPoint(int i) {
        // Use Le Bas method or stored value
        // V_b ≈ V_c / 0.285 or from normal liquid density
        // kg/mol ->
        double molarMass = liquidPhase.getPhase().getComponent(i).getMolarMass() * 1000;
        // g/mol
        // normalLiquidDensity is in g/cm³
        double normalLiquidDensity = liquidPhase.getPhase().getComponent(i).getNormalLiquidDensity();
        if (normalLiquidDensity > 0) {
            // V = M / rho [cm³/mol] = [g/mol] / [g/cm³]
            return molarMass / normalLiquidDensity;
        }
        // Fallback: estimate from critical volume using Tyn-Calus method
        // getCriticalVolume() returns cm³/mol
        double Vc = liquidPhase.getPhase().getComponent(i).getCriticalVolume();
        if (Vc > 0) {
            return 0.285 * Math.pow(Vc, 1.048);
        }
        // Default estimate based on molar mass (rough approximation)
        // Typical liquid molar volumes are 50-300 cm³/mol
        // Very rough estimate
        return 0.285 * molarMass;
    }

    @Override
    public double calcBinaryDiffusionCoefficient(int i, int j, int method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double[][] calcDiffusionCoefficients(int binaryDiffusionCoefficientMethod, int multicomponentDiffusionMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
