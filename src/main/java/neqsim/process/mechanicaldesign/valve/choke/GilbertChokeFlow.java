package neqsim.process.mechanicaldesign.valve.choke;

import neqsim.thermo.system.SystemInterface;

/**
 * Gilbert (1954) empirical correlation for two-phase critical choke flow.
 *
 * <p>
 * This is the pioneering empirical correlation for multiphase flow through production chokes, developed from California
 * oil field data. It is widely used for quick estimates and field calculations.
 * </p>
 *
 * <p>
 * <b>Gilbert Equation:</b>
 * </p>
 *
 * <pre>
 * q_L = (P_wh * d ^ 1.89) / (C * GLR ^ 0.546)
 * </pre>
 *
 * <p>
 * where:
 * </p>
 * <ul>
 * <li>q_L = liquid flow rate (STB/day)</li>
 * <li>P_wh = upstream/wellhead pressure (psig)</li>
 * <li>d = choke diameter (64ths of an inch)</li>
 * <li>GLR = gas-liquid ratio (scf/STB)</li>
 * <li>C = 10 (Gilbert's original constant)</li>
 * </ul>
 *
 * <p>
 * <b>Key Assumptions:</b>
 * </p>
 * <ul>
 * <li>Critical (choked) flow only - downstream pressure has no effect</li>
 * <li>No slip between gas and liquid phases</li>
 * <li>Based on California oil wells with specific fluid properties</li>
 * </ul>
 *
 * <p>
 * <b>Applicability Range:</b>
 * </p>
 * <ul>
 * <li>GLR: 300 - 50,000 scf/STB</li>
 * <li>Oil gravity: API 20-40</li>
 * <li>Pressure: 100-5000 psig</li>
 * </ul>
 *
 * <p>
 * Related correlations with different constants:
 * </p>
 * <ul>
 * <li><b>Baxendell (1958):</b> C = 9.56, exponents: d^1.93, GLR^0.546</li>
 * <li><b>Ros (1960):</b> C = 17.4, exponents: d^2.0, GLR^0.5</li>
 * <li><b>Achong (1961):</b> C = 3.82, exponents: d^1.88, GLR^0.65</li>
 * </ul>
 *
 * <p>
 * <b>Reference:</b> Gilbert, W.E. (1954). "Flowing and Gas-Lift Well Performance." API Drilling and Production
 * Practice.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class GilbertChokeFlow extends MultiphaseChokeFlow {

    private static final long serialVersionUID = 1L;

    /**
     * Correlation constant (Gilbert = 10, Baxendell = 9.56, Ros = 17.4, Achong = 3.82).
     */
    private double correlationConstant = 10.0;

    /**
     * Diameter exponent (Gilbert = 1.89, Baxendell = 1.93, Ros = 2.0, Achong = 1.88).
     */
    private double diameterExponent = 1.89;

    /**
     * GLR exponent (Gilbert = 0.546, Baxendell = 0.546, Ros = 0.5, Achong = 0.65).
     */
    private double glrExponent = 0.546;

    /**
     * Correlation type for identifying which variant is used.
     */
    public enum CorrelationType {

        /**
         * Original Gilbert (1954) correlation.
         */
        GILBERT,
        /**
         * Baxendell (1958) correlation.
         */
        BAXENDELL,
        /**
         * Ros (1960) correlation.
         */
        ROS,
        /**
         * Achong (1961) correlation.
         */
        ACHONG,
        /**
         * Custom user-defined constants.
         */
        CUSTOM
    }

    private CorrelationType correlationType = CorrelationType.GILBERT;

    /**
     * Default constructor using Gilbert's original constants.
     */
    public GilbertChokeFlow() {
        // Already embedded in correlation constant
        this.dischargeCoefficient = 1.0;
        setCorrelationType(CorrelationType.GILBERT);
    }

    /**
     * Constructor with choke diameter.
     *
     * @param chokeDiameter choke throat diameter in meters
     */
    public GilbertChokeFlow(double chokeDiameter) {
        super(chokeDiameter);
        this.dischargeCoefficient = 1.0;
        setCorrelationType(CorrelationType.GILBERT);
    }

    /**
     * Constructor with correlation type selection.
     *
     * @param correlationType the correlation variant to use
     */
    public GilbertChokeFlow(CorrelationType correlationType) {
        this.dischargeCoefficient = 1.0;
        setCorrelationType(correlationType);
    }

    public void setCorrelationType(CorrelationType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CorrelationType getCorrelationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateMassFlowRate(SystemInterface fluid, double upstreamPressure, double downstreamPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates GLR in field units (scf/STB).
     *
     * @param fluid thermodynamic system
     * @return GLR in scf/STB
     */
    private double calculateGLR_scf_stb(SystemInterface fluid) {
        double GLR_sm3_sm3 = calculateGLR(fluid);
        if (Double.isInfinite(GLR_sm3_sm3)) {
            return Double.POSITIVE_INFINITY;
        }
        // Convert Sm3/Sm3 to scf/STB
        // 1 Sm3 = 35.3147 scf, 1 Sm3 = 6.28981 STB
        return GLR_sm3_sm3 * 35.3147 / 6.28981;
    }

    /**
     * Gets liquid density from fluid.
     *
     * @param fluid thermodynamic system
     * @return liquid density in kg/m3
     */
    private double getLiquidDensity(SystemInterface fluid) {
        if (fluid.hasPhaseType("oil")) {
            return fluid.getPhase(fluid.getPhaseIndex("oil")).getDensity("kg/m3");
        }
        if (fluid.hasPhaseType("aqueous")) {
            return fluid.getPhase(fluid.getPhaseIndex("aqueous")).getDensity("kg/m3");
        }
        // Default oil density
        return 800.0;
    }

    /**
     * Calculates liquid-only mass flow (pure liquid case).
     *
     * @param fluid thermodynamic system
     * @param P1 upstream pressure in Pa
     * @param P2 downstream pressure in Pa
     * @return mass flow rate in kg/s
     */
    private double calculateLiquidOnlyMassFlow(SystemInterface fluid, double P1, double P2) {
        double rhoLiquid = getLiquidDensity(fluid);
        double deltaP = Math.max(P1 - P2, 0);
        double A = getChokeArea();
        return 0.85 * A * Math.sqrt(2.0 * rhoLiquid * deltaP);
    }

    @Override
    public double calculateDownstreamPressure(SystemInterface fluid, double upstreamPressure, double massFlowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateCriticalPressureRatio(double gasQuality, double specificHeatRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateRequiredChokeDiameter(SystemInterface fluid, double upstreamPressure, double liquidFlowRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // Setters for custom correlation constants
    public void setCorrelationConstant(double constant) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCorrelationConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDiameterExponent(double exponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiameterExponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGlrExponent(double exponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGlrExponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getModelName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
