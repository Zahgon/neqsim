package neqsim.process.safety.depressurization;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import neqsim.process.util.fire.FireHeatLoadCalculator;
import neqsim.process.util.fire.FirePreset;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Transient depressurization (blowdown) simulator for pressurized vessels.
 *
 * <p>
 * Solves the coupled mass and energy balance for a vessel discharging through an orifice or blowdown valve. Tracks
 * fluid temperature, pressure, inventory, and (optionally) a lumped wall metal temperature. Reports compliance against
 * API 521 §5.20 / BS EN ISO 23251 acceptance criteria:
 * <ul>
 * <li>50% of initial absolute pressure within 15 minutes (depressurization rate criterion)</li>
 * <li>Reach 7 barg within 15 minutes (fire-case criterion)</li>
 * <li>Minimum metal temperature does not fall below MDMT (cold blowdown criterion)</li>
 * </ul>
 *
 * <p>
 * Mass flow uses isenthalpic compressible orifice relations (choked / subsonic). The internal energy balance uses
 * Q_fire (optional, from API 521) minus enthalpy of discharged fluid. When wall-first fire heating is enabled, the
 * external fire duty heats the lumped wall and the fluid receives heat through the configured internal heat-transfer
 * coefficient.
 *
 * <p>
 * <b>References:</b> API STD 521 (7th Ed), BS EN ISO 23251, NORSOK P-001.
 *
 * @author ESOL
 * @version 1.0
 */
public class DepressurizationSimulator implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final double PRESSURE_MONOTONIC_ABSOLUTE_TOLERANCE_BARA = 1.0e-3;

    private static final double PRESSURE_MONOTONIC_RELATIVE_TOLERANCE = 1.0e-4;

    private static final double MASS_MONOTONIC_RELATIVE_TOLERANCE = 1.0e-9;

    private final SystemInterface fluid;

    // m3
    private final double vesselVolume;

    // m
    private final double orificeDiameter;

    private final double dischargeCoefficient;

    // Pa absolute
    private final double backPressure;

    // W (constant; user can scale by API 521 §4.3 if needed)
    private double fireHeatInput;

    // kg of metal (0 = ignore wall thermal mass)
    private double wallMass;

    // J/(kg.K) carbon steel default
    private double wallCp = 470.0;

    // W/(m2.K) inside film
    private double wallHeatTransferCoeff = 50.0;

    // m2 (internal heat transfer area)
    private double wallArea = 0.0;

    // true = external fire heats wall first
    private boolean fireHeatInputToWall = false;

    // true = compute q_fire(T_surface) each step
    private boolean temperatureDependentFire = false;

    // effective flame emissivity [-]
    private double fireEmissivity = 0.9;

    // effective radiating flame temperature [K]
    private double fireFlameTempK = 1100.0;

    // flame-to-surface convective film coefficient [W/(m2.K)]
    private double fireConvCoeff = 30.0;

    // fire-exposed surface area [m2]
    private double fireExposedArea = 0.0;

    // s
    private double timeStep = 1.0;

    // s (15 min default)
    private double maxTime = 900.0;

    // Pa absolute - stop when reached
    private double minPressure = 1.5e5;

    /**
     * Construct a depressurization simulator.
     *
     * @param fluid initial fluid in the vessel; must already have mixing rule set
     * @param vesselVolume internal vessel volume in m³
     * @param orificeDiameter blowdown orifice diameter in m
     * @param dischargeCoefficient orifice Cd (typical 0.61–0.85)
     * @param backPressure downstream absolute pressure in Pa (typically flare header)
     */
    public DepressurizationSimulator(SystemInterface fluid, double vesselVolume, double orificeDiameter, double dischargeCoefficient, double backPressure) {
        if (fluid == null) {
            throw new IllegalArgumentException("fluid must not be null");
        }
        if (vesselVolume <= 0.0 || orificeDiameter <= 0.0) {
            throw new IllegalArgumentException("vesselVolume and orificeDiameter must be positive");
        }
        this.fluid = fluid;
        this.vesselVolume = vesselVolume;
        this.orificeDiameter = orificeDiameter;
        this.dischargeCoefficient = dischargeCoefficient;
        this.backPressure = backPressure;
    }

    public DepressurizationSimulator setFireHeatInput(double qFire) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationSimulator setFireHeatInputToWall(boolean fireHeatInputToWall) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationSimulator setFireExposure(FirePreset preset, double exposedAreaM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationSimulator setFireExposure(double emissivity, double flameTempK, double convCoeff, double exposedAreaM2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationSimulator setWall(double wallMass, double wallArea, double wallSpecificHeat, double insideHTC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationSimulator setTimeStep(double dt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationSimulator setMaxTime(double tMax) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationSimulator setStopPressure(double pMin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DepressurizationResult run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Scale the total mole inventory of the fluid by the given factor while preserving the composition (mole fractions).
     * Each component's moles are adjusted by adding a delta of {@code currentMoles * (factor - 1)}. This is the correct
     * way to change the absolute inventory of a closed {@link SystemInterface}; {@code setTotalNumberOfMoles} only sets
     * the scalar total and leaves the component moles unchanged, corrupting the average molar mass.
     *
     * @param factor the multiplicative scaling factor for the total moles; values &lt;= 0, NaN or equal to 1 are ignored
     */
    private void scaleMoles(double factor) {
        if (factor <= 0.0 || Double.isNaN(factor) || Math.abs(factor - 1.0) < 1.0e-12) {
            return;
        }
        int nc = fluid.getNumberOfComponents();
        for (int i = 0; i < nc; i++) {
            double cur = fluid.getComponent(i).getNumberOfmoles();
            fluid.addComponent(i, cur * (factor - 1.0));
        }
        fluid.init(0);
    }

    // ----------------------------------------------------------------------
    // Result holder
    // ----------------------------------------------------------------------
    /**
     * Time-series result of a depressurization run with API 521 acceptance flags.
     */
    public static class DepressurizationResult implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Initial absolute pressure in bara.
         */
        public double initialPressureBara;

        /**
         * Fire heat input in W used in the transient.
         */
        public double fireHeatInputW;

        /**
         * True when the configured fire heat input is routed through the lumped wall model.
         */
        public boolean fireHeatInputRoutedToWall;

        /**
         * Number of VU-flash failures that used the conservative fallback state update.
         */
        public int vuFlashFallbackCount;

        /**
         * Time stamps in seconds.
         */
        public final List<Double> time = new ArrayList<>();

        /**
         * Pressure trajectory in bara.
         */
        public final List<Double> pressureBara = new ArrayList<>();

        /**
         * Fluid temperature trajectory in K.
         */
        public final List<Double> temperatureK = new ArrayList<>();

        /**
         * Mass inventory trajectory in kg.
         */
        public final List<Double> massKg = new ArrayList<>();

        /**
         * Wall metal temperature trajectory in K (= fluid T if no wall modelled).
         */
        public final List<Double> wallTempK = new ArrayList<>();

        /**
         * Instantaneous discharge mass flow in kg/s.
         */
        public final List<Double> massFlowKgPerS = new ArrayList<>();

        /**
         * Time to reach 50% of initial absolute pressure (s). NaN if not reached.
         */
        public double timeToHalfPressure = Double.NaN;

        /**
         * Time to reach 7 barg (8 bara). NaN if not reached.
         */
        public double timeTo7BargS = Double.NaN;

        /**
         * Minimum fluid temperature seen during blowdown (K).
         */
        public double minFluidTemperatureK = Double.POSITIVE_INFINITY;

        /**
         * Minimum wall metal temperature seen during blowdown (K).
         */
        public double minWallTemperatureK = Double.POSITIVE_INFINITY;

        /**
         * Maximum absolute pressure seen during blowdown (bara).
         */
        public double maxPressureBara = Double.NEGATIVE_INFINITY;

        /**
         * Maximum fluid temperature seen during blowdown (K).
         */
        public double maxFluidTemperatureK = Double.NEGATIVE_INFINITY;

        /**
         * Maximum wall metal temperature seen during blowdown (K).
         */
        public double maxWallTemperatureK = Double.NEGATIVE_INFINITY;

        /**
         * True if fluid pressure halved within 15 minutes (API 521 §5.20.2).
         */
        public boolean halfPressureCriterionMet;

        /**
         * True if reached 7 barg within 15 minutes (fire case).
         */
        public boolean sevenBargCriterionMet;

        /**
         * True if pressure never increases beyond numerical tolerance.
         */
        public boolean pressureMonotonicNonIncreasing = true;

        /**
         * True if inventory mass never increases beyond numerical tolerance.
         */
        public boolean massMonotonicNonIncreasing = true;

        void append(double t, double pBara, double tempK, double mass, double wallTempK, double mDot) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void evaluate(double p0Pa) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Interpolates the time where pressure crosses a target pressure.
         *
         * @param index index of the first point at or below the target pressure
         * @param targetPressurePa target pressure in Pa absolute
         * @return linearly interpolated crossing time in seconds
         */
        private double interpolatedCrossingTime(int index, double targetPressurePa) {
            if (index <= 0) {
                return time.get(index);
            }
            double previousPressurePa = pressureBara.get(index - 1) * 1.0e5;
            double currentPressurePa = pressureBara.get(index) * 1.0e5;
            double previousTime = time.get(index - 1);
            double currentTime = time.get(index);
            double pressureDropPa = previousPressurePa - currentPressurePa;
            if (Math.abs(pressureDropPa) < 1.0e-12) {
                return currentTime;
            }
            double fraction = (previousPressurePa - targetPressurePa) / pressureDropPa;
            if (fraction < 0.0) {
                fraction = 0.0;
            } else if (fraction > 1.0) {
                fraction = 1.0;
            }
            return previousTime + fraction * (currentTime - previousTime);
        }

        public boolean meetsMDMT(double mdmtK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public STS0131AcceptanceResult evaluateSTS0131(STS0131AcceptanceCriteria criteria) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String summary() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
