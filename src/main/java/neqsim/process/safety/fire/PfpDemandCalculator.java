package neqsim.process.safety.fire;

import java.io.Serializable;

/**
 * Passive fire protection (PFP) demand calculator per API 521 / NORSOK S-001.
 *
 * <p>
 * Screens whether an exposed steel wall reaches its critical (allowable) temperature before the required survival time
 * under fire exposure, and if not, estimates the conduction-limited PFP (e.g. intumescent epoxy) thickness required to
 * meet the survival time.
 *
 * <p>
 * Method (lumped steel wall):
 * <ul>
 * <li>Bare-steel time to critical temperature: {@code t_bare = m″·Cp·ΔT / q_abs}, with steel mass per area
 * {@code m″ = ρ_steel·thickness} and absorbed flux {@code q_abs = α·q_inc}</li>
 * <li>If {@code t_bare ≥ t_req}, no PFP is required</li>
 * <li>Otherwise, the allowable steady heat input to still reach ΔT only at {@code t_req} is
 * {@code q_allow = m″·Cp·ΔT / t_req}, and the conduction-limited PFP thickness is
 * {@code L = k_pfp·(T_fire − T_steel,avg) / q_allow}</li>
 * </ul>
 * The required rating is mapped from the fire type and survival time (jet → "J", pool/hydrocarbon → "H"; duration 60 or
 * 120 min → H60/H120/J60).
 *
 * <p>
 * <b>References:</b> API STD 521 §4.5 (fire heat input) and §5.20 (depressuring), NORSOK S-001 (Technical safety), ISO
 * 22899-1 (jet-fire resistance test), UL 1709 / H-class hydrocarbon fire curve.
 *
 * @author ESOL
 * @version 1.0
 */
public class PfpDemandCalculator implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Steel density [kg/m³].
     */
    private static final double STEEL_DENSITY = 7850.0;

    /**
     * Steel specific heat [J/(kg·K)] (representative mean to ~500 °C).
     */
    private static final double STEEL_CP = 490.0;

    /**
     * Fire type for rating selection.
     */
    public enum FireType {

        /**
         * Pool / open hydrocarbon fire (H-class, UL 1709 curve).
         */
        POOL,
        /**
         * Jet fire (J-class, ISO 22899).
         */
        JET
    }

    /**
     * PFP rating classification.
     */
    public enum PfpRating {

        /**
         * No passive fire protection required.
         */
        NONE,
        /**
         * Hydrocarbon (pool) fire, 60 min endurance.
         */
        H60,
        /**
         * Hydrocarbon (pool) fire, 120 min endurance.
         */
        H120,
        /**
         * Jet fire, 60 min endurance.
         */
        J60,
        /**
         * Jet fire, 120 min endurance.
         */
        J120
    }

    private final double incidentHeatFluxWPerM2;

    private final double steelThicknessM;

    private double absorptivity = 0.9;

    private double initialTemperatureK = 288.15;

    private double criticalTemperatureK = 673.15;

    private double fireTemperatureK = 1173.15;

    private double pfpConductivityWPerMK = 0.2;

    private FireType fireType = FireType.POOL;

    /**
     * Construct a PFP demand calculator.
     *
     * @param incidentHeatFluxWPerM2 incident fire heat flux on the wall in W/m² (API 521: ~100 kW/m² pool, up to ~350
     * kW/m² jet)
     * @param steelThicknessM exposed steel wall thickness in m
     */
    public PfpDemandCalculator(double incidentHeatFluxWPerM2, double steelThicknessM) {
        if (incidentHeatFluxWPerM2 <= 0.0 || steelThicknessM <= 0.0) {
            throw new IllegalArgumentException("incident heat flux and steel thickness must be positive");
        }
        this.incidentHeatFluxWPerM2 = incidentHeatFluxWPerM2;
        this.steelThicknessM = steelThicknessM;
    }

    public PfpDemandCalculator setAbsorptivity(double alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PfpDemandCalculator setInitialTemperatureK(double tK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PfpDemandCalculator setCriticalTemperatureK(double tK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PfpDemandCalculator setFireTemperatureK(double tK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PfpDemandCalculator setPfpConductivityWPerMK(double kWPerMK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PfpDemandCalculator setFireType(FireType fireType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double steelMassPerAreaKgPerM2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double bareSteelTimeToCriticalS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PfpDemandResult evaluate(double requiredSurvivalTimeS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Select the PFP rating from the fire type and required survival time.
     *
     * @param pfpRequired whether PFP is required
     * @param requiredSurvivalTimeS required survival time in s
     * @return the PFP rating
     */
    private PfpRating selectRating(boolean pfpRequired, double requiredSurvivalTimeS) {
        if (!pfpRequired) {
            return PfpRating.NONE;
        }
        boolean longDuration = requiredSurvivalTimeS > 3600.0 + 1.0e-6;
        if (fireType == FireType.JET) {
            return longDuration ? PfpRating.J120 : PfpRating.J60;
        }
        return longDuration ? PfpRating.H120 : PfpRating.H60;
    }

    /**
     * Immutable result of a PFP demand evaluation.
     */
    public static class PfpDemandResult implements Serializable {

        private static final long serialVersionUID = 1L;

        private final double bareSteelTimeToCriticalS;

        private final double requiredSurvivalTimeS;

        private final boolean pfpRequired;

        private final double requiredPfpThicknessM;

        private final PfpRating rating;

        PfpDemandResult(double bareSteelTimeToCriticalS, double requiredSurvivalTimeS, boolean pfpRequired, double requiredPfpThicknessM, PfpRating rating) {
            this.bareSteelTimeToCriticalS = bareSteelTimeToCriticalS;
            this.requiredSurvivalTimeS = requiredSurvivalTimeS;
            this.pfpRequired = pfpRequired;
            this.requiredPfpThicknessM = requiredPfpThicknessM;
            this.rating = rating;
        }

        public double getBareSteelTimeToCriticalS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRequiredSurvivalTimeS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isPfpRequired() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRequiredPfpThicknessM() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getRequiredPfpThicknessMm() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public PfpRating getRating() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String summary() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
