package neqsim.process.safety.vacuum;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.unit.PressureUnit;
import neqsim.util.unit.TemperatureUnit;

/**
 * Vacuum-collapse (external-pressure / implosion) screening for a blocked-in vessel that cools.
 *
 * <p>
 * Implements the HAZOP "Less Pressure" deviation caused by cooling or condensation of a blocked-in (rigid,
 * fixed-volume) vapour space. When a vessel is isolated full of vapour and then loses heat — ambient cooling after
 * shutdown, contact with a cold medium, condensing steam, or hot vapour drawn into a cold line — the vapour contracts
 * and condenses at constant volume, so the internal pressure falls. If the internal pressure drops below the vessel
 * external-pressure (vacuum) rating the shell can buckle/implode.
 * </p>
 *
 * <p>
 * The analysis performs a constant-volume cooling sweep with NeqSim {@code TVflash}: the blocked-in inventory is held
 * at the fixed vessel volume while the temperature is reduced from the initial state to the cold-end temperature. At
 * each step the equilibrium internal pressure (including any vapour condensation) is computed. The minimum internal
 * pressure is compared with atmospheric pressure (to quantify the vacuum) and with the vessel external-pressure rating
 * (the verdict). A screening-level make-up (pad-gas / vacuum-breaker) requirement is estimated to keep the vessel above
 * a chosen set point.
 * </p>
 *
 * <p>
 * This is a screening calculation. It assumes a rigid vessel, a closed (blocked-in) inventory with no in-breathing, and
 * thermodynamic equilibrium at each temperature. It does not size the vacuum-relief device transient; the make-up
 * estimate is an ideal-gas inventory difference for orientation only.
 * </p>
 *
 * <p>
 * <b>References:</b>
 * <ul>
 * <li>API STD 521 — Pressure-relieving and Depressuring Systems (vacuum / external pressure cases)</li>
 * <li>API STD 2000 — Venting Atmospheric and Low-pressure Storage Tanks (thermal in-breathing)</li>
 * <li>ASME Section VIII Div. 1, UG-28 — design for external pressure</li>
 * <li>IEC 61882 — HAZOP "Less Pressure" deviation</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class VacuumCollapseAnalyzer implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger logger = LogManager.getLogger(VacuumCollapseAnalyzer.class);

    /**
     * Universal gas constant in J/(mol·K).
     */
    private static final double R_GAS = 8.314462618;

    /**
     * Default atmospheric pressure in bara.
     */
    private static final double STANDARD_ATMOSPHERE_BARA = 1.01325;

    /**
     * Default make-up gas molar mass (nitrogen) in kg/mol.
     */
    private static final double DEFAULT_MAKEUP_MOLAR_MASS = 0.0280134;

    private final SystemInterface fluid;

    private final double vesselVolumeM3;

    private double initialPressureBara = Double.NaN;

    private double initialTemperatureK = Double.NaN;

    private double coldEndTemperatureK = Double.NaN;

    private double atmosphericPressureBara = STANDARD_ATMOSPHERE_BARA;

    private double externalRatingBara = 0.0;

    private boolean ratingProvided = false;

    private double makeupSetpointBara = STANDARD_ATMOSPHERE_BARA;

    private boolean makeupSetpointProvided = false;

    private double makeupMolarMass = DEFAULT_MAKEUP_MOLAR_MASS;

    private int coolingSteps = 20;

    /**
     * Construct a vacuum-collapse analyzer.
     *
     * @param fluid blocked-in inventory; must already have components and a mixing rule configured
     * @param vesselVolumeM3 rigid internal vessel volume in m3; must be positive
     * @throws IllegalArgumentException if the fluid is null or the volume is non-positive
     */
    public VacuumCollapseAnalyzer(SystemInterface fluid, double vesselVolumeM3) {
        if (fluid == null) {
            throw new IllegalArgumentException("fluid must not be null");
        }
        if (vesselVolumeM3 <= 0.0) {
            throw new IllegalArgumentException("vesselVolumeM3 must be positive");
        }
        this.fluid = fluid;
        this.vesselVolumeM3 = vesselVolumeM3;
    }

    public VacuumCollapseAnalyzer setInitialConditions(double pressure, String pressureUnit, double temperature, String temperatureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumCollapseAnalyzer setColdEndTemperature(double temperature, String temperatureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumCollapseAnalyzer setExternalPressureRating(double pressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumCollapseAnalyzer setAtmosphericPressure(double pressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumCollapseAnalyzer setMakeupSetpoint(double pressure, String pressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumCollapseAnalyzer setMakeupGasMolarMass(double molarMassKgPerMol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumCollapseAnalyzer setCoolingSteps(int steps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VacuumCollapseResult analyze() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the vapour mole fraction of the current state.
     *
     * @param state the fluid state after a flash
     * @return vapour mole fraction in [0, 1]; 0 when no gas phase is present
     */
    private double vaporMoleFraction(SystemInterface state) {
        if (!state.hasPhaseType("gas")) {
            return 0.0;
        }
        double total = state.getTotalNumberOfMoles();
        if (total <= 0.0) {
            return Double.NaN;
        }
        return state.getPhase("gas").getNumberOfMolesInPhase() / total;
    }

    /**
     * Scales the absolute inventory of the closed system by the given factor while preserving composition.
     *
     * <p>
     * Implemented as per-component mole additions because {@code setTotalNumberOfMoles} only sets the scalar total and
     * leaves the component moles unchanged, corrupting the average molar mass and density.
     * </p>
     *
     * @param state the fluid state to scale
     * @param factor multiplicative scaling factor; values &lt;= 0, NaN, or equal to 1 are ignored
     */
    private void scaleMoles(SystemInterface state, double factor) {
        if (factor <= 0.0 || Double.isNaN(factor) || Math.abs(factor - 1.0) < 1.0e-12) {
            return;
        }
        int nc = state.getNumberOfComponents();
        for (int i = 0; i < nc; i++) {
            double cur = state.getComponent(i).getNumberOfmoles();
            state.addComponent(i, cur * (factor - 1.0));
        }
        state.init(0);
    }

    /**
     * Verdict of a vacuum-collapse screening.
     */
    public enum VacuumVerdict {

        /**
         * Internal pressure stays at or above atmospheric; no vacuum develops.
         */
        NO_VACUUM,
        /**
         * A partial vacuum develops but stays within the external-pressure rating.
         */
        VACUUM_WITHIN_RATING,
        /**
         * Internal pressure falls below the external-pressure rating; the shell may collapse.
         */
        VACUUM_EXCEEDS_RATING
    }

    /**
     * A single point on the constant-volume cooling curve.
     */
    public static class CoolingPoint implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Temperature in K.
         */
        public final double temperatureK;

        /**
         * Equilibrium internal pressure in bara.
         */
        public final double pressureBara;

        /**
         * Vapour mole fraction in [0, 1].
         */
        public final double vaporMoleFraction;

        /**
         * Construct a cooling-curve point.
         *
         * @param temperatureK temperature in K
         * @param pressureBara internal pressure in bara
         * @param vaporMoleFraction vapour mole fraction in [0, 1]
         */
        public CoolingPoint(double temperatureK, double pressureBara, double vaporMoleFraction) {
            this.temperatureK = temperatureK;
            this.pressureBara = pressureBara;
            this.vaporMoleFraction = vaporMoleFraction;
        }
    }
}
