package neqsim.process.equipment.valve;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.valve.ValveMechanicalDesign;
import neqsim.process.util.monitor.ValveResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * ThrottlingValve class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ThrottlingValve extends TwoPortEquipment implements ValveInterface, neqsim.process.equipment.capacity.CapacityConstrainedEquipment, neqsim.process.design.AutoSizeable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ThrottlingValve.class);

    SystemInterface thermoSystem;

    private boolean valveKvSet = false;

    private boolean isoThermal = false;

    double pressure = 0.0;

    private double Kv;

    private double maxMolarFlow = 1000.0;

    private double minMolarFlow = 0.0;

    private double maxValveOpening = 100.0;

    private double minValveOpening = 0.0;

    private double percentValveOpening = 100.0;

    private double requestedValveOpening = percentValveOpening;

    private double valveTravelTimeSec = 0.0;

    private double valveOpeningTravelTimeSec = Double.NaN;

    private double valveClosingTravelTimeSec = Double.NaN;

    private double valveTimeConstantSec = 0.0;

    private ValveTravelModel travelModel = ValveTravelModel.NONE;

    /**
     * Valve deadband in percent — signal changes smaller than this are ignored.
     */
    private double valveDeadband = 0.0;

    /**
     * Valve stiction band in percent — valve sticks until force overcomes this threshold.
     */
    private double valveStiction = 0.0;

    /**
     * Hysteresis band in percent — position offset between increasing/decreasing signal.
     */
    private double valveHysteresis = 0.0;

    /**
     * Last direction the valve moved: +1 = opening, -1 = closing, 0 = initial.
     */
    private int lastMoveDirection = 0;

    /**
     * Whether the valve is currently stuck due to stiction.
     */
    private boolean isStuck = true;

    /**
     * The valve position when it last became stuck.
     */
    private double stuckPosition = Double.NaN;

    double molarFlow = 0.0;

    private String pressureUnit = "bara";

    private boolean acceptNegativeDP = true;

    ValveMechanicalDesign valveMechanicalDesign;

    boolean isCalcPressure = false;

    private boolean gasValve = true;

    private double Fp = 1.0;

    private double deltaPressure = 0.0;

    private boolean allowChoked = false;

    private boolean allowLaminar = true;

    // critical pressure drop ratio for choked flow
    private double xt = 0.6;

    private double lastInletTemperature = Double.NaN;

    private double lastInletPressure = Double.NaN;

    private double lastInletFlowRate = Double.NaN;

    private double[] lastInletComposition = null;

    private double lastOutletPressure = Double.NaN;

    private double lastKv = Double.NaN;

    private double lastPercentValveOpening = Double.NaN;

    private double lastRequestedValveOpening = Double.NaN;

    private double lastDeltaPressure = Double.NaN;

    private double lastFp = Double.NaN;

    private double lastXt = Double.NaN;

    private String lastPressureUnit = null;

    private String lastSpecification = null;

    private boolean lastValveKvSet = false;

    private boolean lastIsoThermal = false;

    private boolean lastAcceptNegativeDP = false;

    private boolean lastIsCalcPressure = false;

    private boolean lastAllowChoked = false;

    private boolean lastAllowLaminar = false;

    /**
     * Flag indicating if valve has been auto-sized.
     */
    private boolean autoSized = false;

    /**
     * Maximum design AIV (Acoustic-Induced Vibration) power level in kW.
     */
    private double maxDesignAIV = 10.0;

    /**
     * * Constructor for ThrottlingValve.
     *
     * @param name name of valve
     */
    public ThrottlingValve(String name) {
        super(name);
        setCalculateSteadyState(true);
        initMechanicalDesign();
    }

    /**
     * Constructor for ThrottlingValve.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public ThrottlingValve(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
        initMechanicalDesign();
    }

    public double getDeltaPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCapacityDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCapacityMax() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOutletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ChokeCollapseResult analyseChokeCollapse() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public InadvertentValveOperationResult analyseInadvertentOperation(InadvertentValveOperationResult.ValveRole role, InadvertentValveOperationResult.IvoMode mode, double designPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean needRecalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void updateRecalculationState() {
        if (getInletStream() == null || getInletStream().getThermoSystem() == null) {
            lastInletComposition = null;
            return;
        }
        SystemInterface inThermo = getInletStream().getThermoSystem();
        lastInletTemperature = inThermo.getTemperature();
        lastInletPressure = inThermo.getPressure();
        lastInletFlowRate = inThermo.getFlowRate("kg/hr");
        lastInletComposition = inThermo.getMolarComposition();
        lastOutletPressure = pressure;
        lastKv = Kv;
        lastPercentValveOpening = percentValveOpening;
        lastRequestedValveOpening = requestedValveOpening;
        lastDeltaPressure = deltaPressure;
        lastFp = Fp;
        lastXt = xt;
        lastPressureUnit = pressureUnit;
        lastSpecification = getSpecification();
        lastValveKvSet = valveKvSet;
        lastIsoThermal = isoThermal;
        lastAcceptNegativeDP = acceptNegativeDP;
        lastIsCalcPressure = isCalcPressure;
        lastAllowChoked = allowChoked;
        lastAllowLaminar = allowLaminar;
    }

    private void finishRun(UUID id) {
        updateRecalculationState();
        outStream.setCalculationIdentifier(id);
        setCalculationIdentifier(id);
    }

    public void calcKv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMolarFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateOutletPressure(double KvAdjusted) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Adjusts the flow coefficient (Kv) based on the percentage valve opening.
     *
     * @param Kv Flow coefficient SI (for 100% opening)
     * @param percentValveOpening Percentage valve opening (0 to 100).
     * @return Adjusted flow coefficient (Kv)
     */
    private double adjustKv(double Kv, double percentValveOpening) {
        return getMechanicalDesign().getValveCharacterizationMethod().getActualKv(Kv, percentValveOpening);
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Run an isenthalpic (PH) flash and recover gracefully when the default first-order solver raises an IsNaN-derived
     * RuntimeException. The default {@code PHflash} (type 0) damped Newton iteration on 1/T is fragile for low-flow,
     * single-phase gas at high reduced pressure: an intermediate temperature can drive the cubic EOS into a region with
     * no positive compressibility-factor root, producing {@code PhasePrEos:molarVolumeAnalytical} NaN. The second-order
     * solver (type 1, {@code SysNewtonRhapsonPHflash}) re-initialises from a fresh TP flash and converges robustly on the
     * same well-posed problem, so it is used as the primary recovery. A multi-phase-check-disabled retry is kept as a
     * final fallback.
     *
     * @param thermoOps thermodynamic operations bound to the valve thermo system
     * @param enthalpy target total enthalpy in J
     */
    private void runPHflashWithNaNRetry(ThermodynamicOperations thermoOps, double enthalpy) {
        double preFlashTemperature = thermoSystem.getTemperature();
        try {
            thermoOps.PHflash(enthalpy, 0);
        } catch (RuntimeException ex) {
            Throwable cause = ex.getCause();
            boolean isNaN = (ex.getMessage() != null && ex.getMessage().contains("NaN")) || (cause != null && cause.getMessage() != null && cause.getMessage().contains("NaN"));
            if (!isNaN) {
                throw ex;
            }
            logger.debug("PHflash (type 0) produced NaN; retrying with second-order solver (type 1)");
            try {
                thermoSystem.setTemperature(preFlashTemperature);
                thermoOps.PHflash(enthalpy, 1);
            } catch (RuntimeException ex2) {
                logger.debug("Second-order PHflash also failed; retrying with multi-phase check disabled");
                boolean savedMpc = thermoSystem.doMultiPhaseCheck();
                thermoSystem.setMultiPhaseCheck(false);
                try {
                    thermoSystem.setTemperature(preFlashTemperature);
                    thermoSystem.init(0);
                    thermoOps.PHflash(enthalpy, 1);
                } finally {
                    thermoSystem.setMultiPhaseCheck(savedMpc);
                }
            }
        }
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static final double minimumMolarFlow = 1e-12;

    private double ensureValidMolarFlow(double flow) {
        if (Double.isFinite(flow)) {
            if (flow > minimumMolarFlow) {
                return flow;
            }
        }
        return 0.0;
    }

    private boolean isNegligibleFlow(double flow) {
        return !Double.isFinite(flow) || Math.abs(flow) <= minimumMolarFlow;
    }

    private void applyZeroFlowState(UUID id) {
        molarFlow = 0.0;
        double targetPressure = pressure;
        if (!(targetPressure > 0.0)) {
            try {
                targetPressure = getOutletStream().getThermoSystem().getPressure(pressureUnit);
            } catch (Exception ex) {
                targetPressure = getInletStream().getThermoSystem().getPressure(pressureUnit);
            }
        }
        try {
            // Preserve inlet composition by keeping component mole fractions
            // before setting total moles to zero
            thermoSystem.setTotalNumberOfMoles(0.0);
            thermoSystem.init(0);
        } catch (Exception ex) {
            logger.debug("Unable to initialize zero-flow state: {}", ex.getMessage());
        }
        thermoSystem.setPressure(targetPressure, pressureUnit);
        outStream.setThermoSystem(thermoSystem);
        finishRun(id);
    }

    public void runController(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double clampValveOpening(double value) {
        return Math.min(maxValveOpening, Math.max(minValveOpening, value));
    }

    private double applyTravelDynamics(double current, double target, double dt) {
        // Step 1: Apply deadband — ignore small signal changes
        double effectiveTarget = target;
        if (valveDeadband > 0.0 && Math.abs(target - current) < valveDeadband) {
            effectiveTarget = current;
        }
        // Step 2: Apply stiction — valve sticks until force exceeds stiction band
        if (valveStiction > 0.0) {
            if (Double.isNaN(stuckPosition)) {
                stuckPosition = current;
                isStuck = true;
            }
            if (isStuck) {
                if (Math.abs(effectiveTarget - stuckPosition) >= valveStiction) {
                    isStuck = false;
                    // Valve breaks free — jump to target
                } else {
                    effectiveTarget = stuckPosition;
                }
            } else {
                // Valve is moving — check if it should re-stick
                if (Math.abs(effectiveTarget - current) < valveStiction * 0.1) {
                    isStuck = true;
                    stuckPosition = current;
                    effectiveTarget = current;
                }
            }
        }
        // Step 3: Apply hysteresis — offset position based on direction
        if (valveHysteresis > 0.0 && Math.abs(effectiveTarget - current) > 1e-12) {
            int direction = effectiveTarget > current ? 1 : -1;
            if (direction != lastMoveDirection && lastMoveDirection != 0) {
                // Direction reversal — apply half hysteresis band as offset
                effectiveTarget = effectiveTarget - direction * valveHysteresis / 2.0;
            }
            lastMoveDirection = direction;
        }
        // Step 4: Apply rate limiting / lag as before
        if (travelModel == null || travelModel == ValveTravelModel.NONE) {
            return effectiveTarget;
        }
        double effectiveDt = Math.max(0.0, dt);
        switch(travelModel) {
            case LINEAR_RATE_LIMIT:
                double delta = effectiveTarget - current;
                if (Math.abs(delta) < 1e-12 || effectiveDt <= 0.0) {
                    return effectiveTarget;
                }
                double travelTime = delta >= 0.0 ? getEffectiveOpeningTravelTime() : getEffectiveClosingTravelTime();
                if (travelTime <= 0.0) {
                    return effectiveTarget;
                }
                double maxRate = 100.0 / travelTime;
                double maxChange = maxRate * effectiveDt;
                if (Math.abs(delta) <= maxChange) {
                    return effectiveTarget;
                }
                return current + Math.copySign(maxChange, delta);
            case FIRST_ORDER_LAG:
                double tau = valveTimeConstantSec > 0.0 ? valveTimeConstantSec : valveTravelTimeSec;
                if (tau <= 0.0 || effectiveDt <= 0.0) {
                    return effectiveTarget;
                }
                double alpha = 1.0 - Math.exp(-effectiveDt / tau);
                return current + alpha * (effectiveTarget - current);
            default:
                return effectiveTarget;
        }
    }

    private double getEffectiveOpeningTravelTime() {
        if (!Double.isNaN(valveOpeningTravelTimeSec)) {
            return Math.max(0.0, valveOpeningTravelTimeSec);
        }
        return Math.max(0.0, valveTravelTimeSec);
    }

    private double getEffectiveClosingTravelTime() {
        if (!Double.isNaN(valveClosingTravelTimeSec)) {
            return Math.max(0.0, valveClosingTravelTimeSec);
        }
        return Math.max(0.0, valveTravelTimeSec);
    }

    public void setMinimumValveOpening(double minopen) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaximumValveOpening(double maxopen) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaximumValveOpening() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValveDeadband(double deadband) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getValveDeadband() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValveStiction(double stiction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getValveStiction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValveHysteresis(double hysteresis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getValveHysteresis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinimumValveOpening() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getKv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCv(double Cv) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setKv(double Kv) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCv(double cv, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTravelTime(double travelTimeSec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTravelTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOpeningTravelTime(double travelTimeSec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOpeningTravelTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setClosingTravelTime(double travelTimeSec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getClosingTravelTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTravelTimeConstant(double timeConstantSec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTravelTimeConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTravelModel(ValveTravelModel travelModel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ValveTravelModel getTravelModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPercentValveOpening() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Map<String, Map<String, Object>> getEquipmentState(String temperatureUnit, String pressureUnit, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPercentValveOpening(double percentValveOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTargetPercentValveOpening() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTargetPercentValveOpening(double percentValveOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isValveKvSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setValveKvSet(boolean valveKvSet) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isIsoThermal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIsoThermal(boolean isoThermal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExergyChange(String unit, double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAcceptNegativeDP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAcceptNegativeDP(boolean acceptNegativeDP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ValveMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIsCalcOutPressure(boolean isSetPres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isGasValve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasValve(boolean gasValve) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFp(double fp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeltaPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDeltaPressure(double deltaPressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAllowChoked() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAllowChoked(boolean allowChoked) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAllowLaminar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAllowLaminar(boolean allowLaminar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Acoustic-Induced Vibration (AIV) Calculations
    // ============================================================================
    public double calculateAIV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateAIVLikelihoodOfFailure(double downstreamDiameter, double downstreamThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxDesignAIV(double aivKW) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxDesignAIV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // CapacityConstrainedEquipment Implementation
    // ============================================================================
    /**
     * Storage for capacity constraints.
     */
    private final java.util.Map<String, neqsim.process.equipment.capacity.CapacityConstraint> capacityConstraints = new java.util.LinkedHashMap<>();

    protected void initializeCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.util.Map<String, neqsim.process.equipment.capacity.CapacityConstraint> getCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.process.equipment.capacity.CapacityConstraint getBottleneckConstraint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isCapacityExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isHardLimitExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMaxUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addCapacityConstraint(neqsim.process.equipment.capacity.CapacityConstraint constraint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean removeCapacityConstraint(String constraintName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void clearCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // AutoSizeable Implementation
    // ============================================================================
    /**
     * Default design opening percentage for valve sizing (50% for good control range).
     */
    private static final double DESIGN_OPENING_PERCENT = 50.0;

    /**
     * Minimum design Cv when flow is zero or very low.
     */
    private static final double MIN_DEFAULT_CV = 1.0;

    @Override
    public void autoSize(double safetyFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void autoSize(double safetyFactor, double designOpeningPercent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimates Cv from flow rate using simplified correlation.
     *
     * <p>
     * This is a rough estimate when the standard calculation fails. Uses typical valve sizing rules of thumb.
     * </p>
     *
     * @param flowRateKghr mass flow rate in kg/hr
     * @return estimated Cv value
     */
    private double estimateCvFromFlow(double flowRateKghr) {
        // Rule of thumb: For liquids, Cv ≈ Q (gpm) for water at 1 psi drop
        // For gases, Cv ≈ Q (scfh) / 1360 at critical flow
        // Use a conservative estimate based on mass flow
        if (isGasValve()) {
            // Gas: assume typical conditions, rough estimate
            // Cv ≈ mass flow (kg/hr) / 50 (very rough rule of thumb)
            return Math.max(flowRateKghr / 50.0, MIN_DEFAULT_CV);
        } else {
            // Liquid: assume water-like, rough estimate
            // Cv ≈ volume flow (m3/hr) * 0.865 for water at 1 bar drop
            // Approximate for water-like
            double volumeFlow = flowRateKghr / 1000.0;
            return Math.max(volumeFlow * 0.865, MIN_DEFAULT_CV);
        }
    }

    /**
     * Estimates Cv for a valve with zero or negligible flow.
     *
     * <p>
     * For valves like bypass valves, emergency relief valves, or startup valves that normally have no flow, this method
     * estimates an appropriate Cv based on:
     * </p>
     * <ul>
     * <li>Connected stream design conditions (if available)</li>
     * <li>Pressure drop across the valve</li>
     * <li>Default minimum values based on valve type</li>
     * </ul>
     *
     * @param safetyFactor safety factor to apply
     * @return estimated design Cv
     */
    private double estimateCvForZeroFlowValve(double safetyFactor) {
        double estimatedCv = MIN_DEFAULT_CV;
        // Try to estimate from pressure conditions
        if (getInletStream() != null && getOutStream() != null) {
            double p1 = getInletStream().getPressure("bara");
            double p2 = getOutStream().getPressure("bara");
            double dp = Math.abs(p1 - p2);
            if (dp > 0.1) {
                // There's a pressure drop defined - estimate Cv for potential flow
                // Use a conservative estimate based on typical design flow for the pipe size
                // Assume the valve might need to pass up to 10% of typical process flow
                // For now, use pressure-based scaling
                if (isGasValve()) {
                    // For gas, Cv roughly scales with sqrt(P1^2 - P2^2) / P1
                    // Use conservative estimate: Cv = 10 * sqrt(dp) for small valves
                    estimatedCv = 10.0 * Math.sqrt(dp);
                } else {
                    // For liquid, Cv roughly scales with sqrt(dp)
                    estimatedCv = 5.0 * Math.sqrt(dp);
                }
            }
        }
        // Apply safety factor and ensure minimum
        estimatedCv = estimatedCv * safetyFactor;
        return Math.max(estimatedCv, MIN_DEFAULT_CV * safetyFactor);
    }

    @Override
    public void autoSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoSize(String company, String trDocument) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isAutoSized() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getSizingReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getSizingReportJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
