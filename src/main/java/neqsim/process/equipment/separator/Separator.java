/*
 * Separator.java
 *
 * Created on 12. mars 2001, 19:48
 */
package neqsim.process.equipment.separator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.process.design.AutoSizeable;
import neqsim.process.electricaldesign.separator.SeparatorElectricalDesign;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.capacity.CapacityConstrainedEquipment;
import neqsim.process.equipment.capacity.CapacityConstraint;
import neqsim.process.equipment.capacity.StandardConstraintType;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.separator.entrainment.InletDeviceModel;
import neqsim.process.equipment.separator.entrainment.MultiphaseFlowRegime;
import neqsim.process.equipment.separator.entrainment.SeparatorPerformanceCalculator;
import neqsim.process.equipment.separator.sectiontype.ManwaySection;
import neqsim.process.equipment.separator.sectiontype.MeshSection;
import neqsim.process.equipment.separator.sectiontype.NozzleSection;
import neqsim.process.equipment.separator.sectiontype.SeparatorSection;
import neqsim.process.equipment.separator.sectiontype.ValveSection;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.instrumentdesign.separator.SeparatorInstrumentDesign;
import neqsim.process.mechanicaldesign.separator.SeparatorMechanicalDesign;
import neqsim.process.ml.StateVector;
import neqsim.process.ml.StateVectorProvider;
import neqsim.process.util.fire.SeparatorFireExposure;
import neqsim.process.util.monitor.SeparatorResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSoreideWhitson;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Separator class.
 *
 * <h2>Capacity Utilization Calculations</h2>
 *
 * <p>
 * To get meaningful capacity utilization results from {@link #getCapacityUtilization()}, the following parameters must
 * be set on the separator:
 * </p>
 *
 * <ol>
 * <li><b>Internal diameter</b> — {@link #setInternalDiameter(double)} [m]. Default: 1.0 m. Defines the cross-sectional
 * area available for gas flow.</li>
 * <li><b>Separator length</b> — {@link #setSeparatorLength(double)} [m]. Default: 5.0 m. Used for volume
 * calculations.</li>
 * <li><b>Orientation</b> — {@link #setOrientation(String)}, either {@code "horizontal"} (default) or
 * {@code "vertical"}. Determines how gas cross-sectional area is computed.</li>
 * <li><b>Design gas load factor (K-factor)</b> — {@link #setDesignGasLoadFactor(double)} [m/s]. Default: 0.11 m/s. This
 * is the design K-factor from the Souders-Brown equation. Typical range: 0.07–0.15 m/s for horizontal separators,
 * 0.04–0.10 m/s for vertical scrubbers.</li>
 * <li><b>Design liquid level fraction</b> (vertical only) — {@link #setDesignLiquidLevelFraction(double)}. Default:
 * 0.8. The fraction of cross-sectional area occupied by liquid at design conditions.</li>
 * </ol>
 *
 * <p>
 * <b>Gas-only (dry gas) operation:</b> If the feed contains no liquid phase, the utilization is still computed using a
 * default liquid density of 1000 kg/m³ ({@link #DEFAULT_LIQUID_DENSITY_FOR_SIZING}). This ensures scrubbers and dry-gas
 * separators still report a meaningful gas velocity utilization.
 * </p>
 *
 * <p>
 * <b>Example usage:</b>
 * </p>
 *
 * <pre>
 * Separator scrubber = new Separator("inlet scrubber", feedStream);
 * scrubber.setInternalDiameter(1.5); // 1.5 m ID
 * scrubber.setSeparatorLength(4.0); // 4.0 m length
 * scrubber.setOrientation("vertical");
 * scrubber.setDesignGasLoadFactor(0.08); // K = 0.08 m/s
 * scrubber.run();
 *
 * double utilization = scrubber.getCapacityUtilization(); // e.g. 0.75 = 75%
 * </pre>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Separator extends ProcessEquipmentBaseClass implements SeparatorInterface, StateVectorProvider, CapacityConstrainedEquipment, AutoSizeable {

    /**
     * Lazily initializes {@link #gasOutStream} and {@link #liquidOutStream} from the inlet stream mixer if they have not
     * yet been created.
     *
     * <p>
     * The constructor {@code Separator(String name)} does not create the gas/liquid outlet streams — they are normally
     * created by {@link #setInletStream(StreamInterface)}. Some construction paths (notably the JSON process builder used
     * by the MCP server's {@code runDynamic} tool, and code that takes a separator's outlet stream before any inlet has
     * been wired) can therefore trigger an NPE when the dynamic engine calls {@link #runTransient(double, UUID)} or when
     * downstream equipment dereferences {@code separator.getGasOutStream().getFluid()}.
     * </p>
     *
     * <p>
     * This helper makes that initialization defensive: if at least one inlet stream is present in
     * {@link #inletStreamMixer}, both outlet streams are created from a clone of the first inlet's thermo system. If no
     * inlet has been wired, an {@link IllegalStateException} with an actionable message is thrown instead of a silent NPE
     * further down the call stack.
     * </p>
     */
    private void ensureOutputStreamsInitialized() {
        if (gasOutStream != null && liquidOutStream != null) {
            return;
        }
        if (inletStreamMixer.getNumberOfInputStreams() == 0) {
            throw new IllegalStateException("Separator '" + getName() + "' has no inlet stream — gas/liquid outlet streams cannot be initialized. Wire an" + " inlet via setInletStream(...) (Java) or the 'inlet' field on the separator (JSON" + " process builder) before accessing gasOutStream/liquidOutStream or running transient.");
        }
        StreamInterface inlet = inletStreamMixer.getStream(0);
        SystemInterface inletFluid = inlet.getThermoSystem();
        if (inletFluid == null) {
            throw new IllegalStateException("Separator '" + getName() + "' inlet stream '" + inlet.getName() + "' has no thermo system — cannot initialize outlet streams.");
        }
        if (gasOutStream == null) {
            gasOutStream = new Stream("gasOutStream", inletFluid.clone());
        }
        if (liquidOutStream == null) {
            liquidOutStream = new Stream("liquidOutStream", inletFluid.clone());
        }
    }

    public void initializeTransientCalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Separator.class);

    SystemInterface thermoSystem;

    SystemInterface gasSystem;

    SystemInterface waterSystem;

    SystemInterface liquidSystem;

    SystemInterface thermoSystemCloned;

    SystemInterface thermoSystem2;

    boolean isInitTransient = false;

    /**
     * Orientation of separator. "horizontal" or "vertical"
     */
    private String orientation = "horizontal";

    StreamInterface gasOutStream;

    StreamInterface liquidOutStream;

    private double pressureDrop = 0.0;

    public int numberOfInputStreams = 0;

    Mixer inletStreamMixer = new Mixer("Separator Inlet Stream Mixer");

    private double efficiency = 1.0;

    private double liquidCarryoverFraction = 0.0;

    private double gasCarryunderFraction = 0.0;

    private String specifiedStream = "feed";

    private double oilInGas = 0.0;

    private String oilInGasSpec = "mole";

    private double waterInGas = 0.0;

    private String waterInGasSpec = "mole";

    private double gasInLiquid = 0.0;

    private String gasInLiquidSpec = "mole";

    /**
     * Liquid level height in meters. Initialised to 50% of internal diameter during construction.
     */
    protected double liquidLevel = 0.0;

    private static final double MIN_HEADSPACE_FRACTION = 0.05;

    private static final double MIN_HEADSPACE_VOLUME = 1.0e-6;

    /**
     * Default liquid density for sizing calculations when no liquid phase is present [kg/m³]. Assumes water density for
     * conservative sizing.
     */
    public static final double DEFAULT_LIQUID_DENSITY_FOR_SIZING = 1000.0;

    double liquidVolume;

    double gasVolume;

    ArrayList<SeparatorSection> separatorSection = new ArrayList<SeparatorSection>();

    SeparatorMechanicalDesign separatorMechanicalDesign;

    SeparatorElectricalDesign electricalDesign;

    SeparatorInstrumentDesign instrumentDesign;

    private double lastEnthalpy;

    private double lastFlowRate;

    private double lastPressure;

    // Heat input capabilities
    private boolean setHeatInput = false;

    // W (watts)
    private double heatInput = 0.0;

    private String heatInputUnit = "W";

    // Design capacity parameters
    /**
     * Default design gas load factor (K-factor) [m/s]. Used to detect user overrides.
     */
    private static final double DEFAULT_DESIGN_GAS_LOAD_FACTOR = 0.11;

    /**
     * Design gas load factor (K-factor) from mechanical design [m/s].
     */
    private double designGasLoadFactor = DEFAULT_DESIGN_GAS_LOAD_FACTOR;

    /**
     * Liquid level fraction (Fg) from mechanical design.
     */
    private double designLiquidLevelFraction = 0.8;

    /**
     * Maximum gas volumetric flow rate from design [m3/s].
     */
    private double maxDesignGasFlowRate = Double.MAX_VALUE;

    // Separator internals parameters
    /**
     * Weir height in meters — liquid spills over the weir to the outlet.
     */
    private double weirHeight = 0.0;

    /**
     * Weir length (crest length) in meters across the separator.
     */
    private double weirLength = 0.0;

    /**
     * Boot (sump) volume in m3 for water/heavy liquid collection.
     */
    private double bootVolume = 0.0;

    /**
     * Mist eliminator pressure drop coefficient (dP = coeff * rho * v^2 / 2).
     */
    private double mistEliminatorDpCoeff = 0.0;

    /**
     * Mist eliminator thickness in meters.
     */
    private double mistEliminatorThickness = 0.0;

    /**
     * Whether to enforce capacity limits during simulation.
     */
    private boolean enforceCapacityLimits = false;

    /**
     * Capacity constraints map for this separator.
     */
    private Map<String, CapacityConstraint> capacityConstraints = new LinkedHashMap<String, CapacityConstraint>();

    /**
     * Optional detailed performance calculator using droplet size distributions and grade efficiency curves. When
     * enabled, this replaces the simple entrainment fractions with physics-based calculations. Marked transient because
     * it is not serializable by default.
     */
    private transient SeparatorPerformanceCalculator performanceCalculator;

    /**
     * Whether to use the detailed performance calculator for entrainment computation. When false (default), the simple
     * entrainment fraction model is used.
     */
    private boolean useDetailedEntrainmentCalculation = false;

    /**
     * Constructor for Separator.
     *
     * @param name Name of separator
     */
    public Separator(String name) {
        super(name);
        initMechanicalDesign();
        // Set backward-compatible geometry defaults on MechanicalDesign (single source
        // of truth)
        separatorMechanicalDesign.setInnerDiameter(1.0);
        separatorMechanicalDesign.setTantanLength(5.0);
        liquidLevel = 0.5 * getInternalDiameter();
        liquidVolume = calcLiquidVolume();
        enforceHeadspace();
        setCalculateSteadyState(true);
        initElectricalDesign();
        initInstrumentDesign();
        initializeCapacityConstraints();
    }

    /**
     * Constructor for Separator.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public Separator(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
        numberOfInputStreams++;
    }

    @Override
    public SeparatorMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SeparatorElectricalDesign getElectricalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initElectricalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SeparatorInstrumentDesign getInstrumentDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initInstrumentDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addStream(StreamInterface newStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLiquidOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getGas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLiquid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Map<String, Map<String, Object>> getEquipmentState(String temperatureUnit, String pressureUnit, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEntrainment(double val, String specType, String specifiedStream, String phaseFrom, String phaseTo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void updateEntrainmentFromPerformanceCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void finalizePhaseOutlet(StreamInterface outletStream, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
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

    protected void updateEntrainmentForTransient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTempPres(double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidCarryoverFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidCarryoverFraction(double liquidCarryoverFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasCarryunderFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasCarryunderFraction(double gasCarryunderFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDetailedEntrainmentCalculation(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDetailedEntrainmentCalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SeparatorPerformanceCalculator getPerformanceCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPerformanceCalculator(SeparatorPerformanceCalculator calculator) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnhancedEntrainmentCalculation(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnhancedEntrainmentCalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletDeviceType(InletDeviceModel.InletDeviceType deviceType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletPipeDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasLiquidSurfaceTension(double sigma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MultiphaseFlowRegime.FlowRegime getInletFlowRegime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKFactorUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMistEliminatorFlooded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setLiquidLevel(double liquidlev) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureDrop(double pressureDrop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInternalDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInternalDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the internal radius [m], computed from the internal diameter.
     *
     * @return half of the internal diameter
     */
    private double getInternalRadius() {
        return getInternalDiameter() / 2.0;
    }

    /**
     * Returns the cross-sectional area of the separator [m2], computed from the internal diameter.
     *
     * @return pi/4 * D^2
     */
    private double getSepCrossArea() {
        double d = getInternalDiameter();
        return Math.PI * d * d / 4.0;
    }

    /**
     * Returns the total separator volume [m3], computed from cross-sectional area and length.
     *
     * @return cross-sectional area * length
     */
    private double getSeparatorVolume() {
        return getSepCrossArea() * getSeparatorLength();
    }

    public boolean hasGeometry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasSuperficialVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasLoadFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasLoadFactor(int phaseNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeRatedGasLoadFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeRatedGasLoadFactor(int phaseNum) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Design Capacity Methods
    // ============================================================================
    public double getDesignGasLoadFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignGasLoadFactor(double kFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxAllowableGasVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxAllowableGasFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCapacityUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSinglePhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isOverloaded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isSimulationValid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<String> getSimulationValidationErrors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isWithinOperatingEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getOperatingEnvelopeViolation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnforceCapacityLimits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnforceCapacityLimits(boolean enforce) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void sizeFromFlow(double safetyFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== AutoSizeable Implementation ====================
    /**
     * Flag indicating if separator has been auto-sized.
     */
    private boolean autoSized = false;

    /**
     * Minimum default design volume flow in m3/hr for zero flow cases.
     */
    // 100 m3/hr
    private static final double MIN_DEFAULT_VOLUME_FLOW = 100.0;

    @Override
    public void autoSize(double safetyFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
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

    public void initDesignFromFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getOrientation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOrientation(String orientation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double liquidArea(double level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcLiquidVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Keeps cached gas/liquid holdup volumes aligned with current geometry and level.
     */
    private void updateHoldupVolumes() {
        liquidVolume = calcLiquidVolume();
        enforceHeadspace();
    }

    protected void enforceHeadspace() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxLiquidHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double getMinGasVolume() {
        if (getSeparatorVolume() <= 0.0) {
            return 0.0;
        }
        double candidate = Math.max(getSeparatorVolume() * MIN_HEADSPACE_FRACTION, MIN_HEADSPACE_VOLUME);
        if (candidate >= getSeparatorVolume()) {
            return 0.5 * getSeparatorVolume();
        }
        return candidate;
    }

    private double clampLiquidHeight(double height) {
        double maxHeight = getMaxLiquidHeight();
        if (maxHeight <= 0.0) {
            return 0.0;
        }
        if (Double.isNaN(height)) {
            return 0.0;
        }
        double clamped = Math.max(0.0, Math.min(height, maxHeight));
        if (clamped >= maxHeight) {
            double epsilon = Math.max(maxHeight * 1.0e-6, 1.0e-6);
            clamped = Math.max(0.0, maxHeight - epsilon);
        }
        return clamped;
    }

    public double getInnerSurfaceArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWettedArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUnwettedArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SeparatorFireExposure.FireExposureResult evaluateFireExposure(SeparatorFireExposure.FireScenarioConfig config) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SeparatorFireExposure.FireExposureResult evaluateFireExposure(SeparatorFireExposure.FireScenarioConfig config, neqsim.process.equipment.flare.Flare flare, double flareGroundDistanceM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double levelFromVolume(double volumeTarget) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the separator tan-tan length [m]. The value is stored in the MechanicalDesign (single source of truth).
     *
     * @return separator length in metres
     */
    public double getSeparatorLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSeparatorLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWeirHeight(double height) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeirHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWeirLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeirLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBootVolume(double volume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBootVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMistEliminatorDpCoeff(double coefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMistEliminatorDpCoeff() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMistEliminatorThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMistEliminatorThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWeirOverflowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMistEliminatorPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SeparatorSection getSeparatorSection(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SeparatorSection getSeparatorSection(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<SeparatorSection> getSeparatorSections() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSeparatorSection(String name, String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignLiquidLevelFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignLiquidLevelFraction(double designLiquidLevelFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExergyChange(String unit, double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getFeedStream() {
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

    @Override
    public void setHeatInput(double heatInput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setHeatInput(double heatInput, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatDuty(double heatDuty) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatDuty(double heatDuty, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDuty(double heatDuty) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDuty(double heatDuty, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHeatInput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHeatInput(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isSetHeatInput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExergyChange(String unit) {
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
    public StateVector getStateVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * private class SeparatorReport extends Object{ public Double gasLoadFactor; SeparatorReport(){ gasLoadFactor =
   * getGasLoadFactor(); } }
   *
   * public SeparatorReport getReport(){ return this.new SeparatorReport(); }
   */
    @Override
    public neqsim.util.validation.ValidationResult validateSetup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== CapacityConstrainedEquipment Interface Implementation
    // ====================
    protected void initializeCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKValueLimit(double limit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDropletCutSizeLimit(double limitMicrons) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletMomentumLimit(double limitPa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinOilRetentionTime(double minMinutes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinWaterRetentionTime(double minMinutes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConstraintSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Map<String, CapacityConstraint> getCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public CapacityConstraint getBottleneckConstraint() {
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
    public void addCapacityConstraint(CapacityConstraint constraint) {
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

    // ==================== Constraint Selection Methods ====================
    public void useConstraints(String... constraintNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void enableConstraints(String... constraintNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void disableConstraints(String... constraintNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useEquinorConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useAPIConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useGasScrubberConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useGasCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useLiquidCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void useAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean disableConstraint(String constraintName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isConstraintEnabled(String constraintName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<String> getEnabledConstraintNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Separator Performance Calculations ====================
    // These methods calculate operating performance parameters as used in
    // separator rating studies per Equinor TR3500 and API 12J standards.
    /**
     * Default K-value limit per Equinor TR3500 SR-50535 [m/s]. K-value must be less than this limit related to HLL.
     */
    public static final double DEFAULT_K_VALUE_LIMIT = 0.15;

    /**
     * Default droplet cut size limit per Equinor TR3500 SR-50535 [m]. Droplet cut size must be less than 150 µm (150e-6
     * m).
     */
    public static final double DEFAULT_DROPLET_CUTSIZE_LIMIT = 150e-6;

    /**
     * Default inlet momentum flux limit per Equinor Revamp Limit [Pa].
     */
    public static final double DEFAULT_INLET_MOMENTUM_LIMIT = 16000.0;

    /**
     * Default minimum oil retention time per API 12J [minutes]. Typically 3-5 minutes for oil gravities above 35° API.
     */
    public static final double DEFAULT_MIN_OIL_RETENTION_TIME = 3.0;

    /**
     * Default minimum water retention time per API 12J [minutes].
     */
    public static final double DEFAULT_MIN_WATER_RETENTION_TIME = 3.0;

    public double calcGasAreaAboveLevel(double liquidLevelHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcGasVelocityAboveLevel(double liquidLevelHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKValue(double liquidLevelHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcKValueAtHLL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isKValueWithinLimit(double limit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isKValueWithinLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcDropletCutSize(double effectiveGasLength, double freeHeightAboveLiquid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcDropletCutSizeAtHLL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDropletCutSizeWithinLimit(double limitMicrons) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDropletCutSizeWithinLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcInletMomentumFlux(double nozzleDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcInletMomentumFlux() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInletMomentumWithinLimit(double limitPa) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInletMomentumWithinLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcSegmentArea(double diameter, double levelHeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcOilRetentionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcWaterRetentionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isOilRetentionTimeAboveMinimum(double minMinutes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isOilRetentionTimeAboveMinimum() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWaterRetentionTimeAboveMinimum(double minMinutes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWaterRetentionTimeAboveMinimum() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWithinAllLimits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPerformanceSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Custom deserialization to reinitialize transient fields.
     *
     * <p>
     * After deserialization, the capacity constraints need to be reinitialized because the valueSupplier lambdas are
     * transient and cannot be serialized. This method clears any deserialized constraints and creates fresh ones with
     * proper value suppliers bound to this separator instance.
     * </p>
     *
     * @param in the ObjectInputStream to read from
     * @throws java.io.IOException if an I/O error occurs
     * @throws ClassNotFoundException if the class of a serialized object cannot be found
     */
    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        // Reinitialize capacity constraints with fresh value suppliers
        // The map was deserialized but lambdas (transient) are null
        if (capacityConstraints == null) {
            capacityConstraints = new LinkedHashMap<String, CapacityConstraint>();
        } else {
            capacityConstraints.clear();
        }
        initializeCapacityConstraints();
    }

    public static Builder builder(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder class for constructing Separator instances with a fluent API.
     *
     * <p>
     * Provides a readable and maintainable way to construct separators with geometry, orientation, efficiency, and
     * entrainment specifications.
     * </p>
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class Builder {

        private final String name;

        private StreamInterface inletStream = null;

        private String orientation = "horizontal";

        private double separatorLength = 5.0;

        private double internalDiameter = 1.0;

        private double liquidLevel = -1.0;

        private double designLiquidLevelFraction = 0.8;

        private double pressureDrop = 0.0;

        private double efficiency = 1.0;

        private double liquidCarryoverFraction = 0.0;

        private double gasCarryunderFraction = 0.0;

        private double oilInGas = 0.0;

        private String oilInGasSpec = "mole";

        private double waterInGas = 0.0;

        private String waterInGasSpec = "mole";

        private double gasInLiquid = 0.0;

        private String gasInLiquidSpec = "mole";

        private String specifiedStream = "feed";

        private double heatInput = 0.0;

        private boolean calculateSteadyState = true;

        /**
         * Creates a new Builder with the specified separator name.
         *
         * @param name the name of the separator
         */
        public Builder(String name) {
            this.name = name;
        }

        public Builder inletStream(StreamInterface stream) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder orientation(String orientation) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder horizontal() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder vertical() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder length(double length) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder diameter(double diameter) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder liquidLevel(double level) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder designLiquidLevelFraction(double fraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder pressureDrop(double dp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder efficiency(double eff) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder liquidCarryover(double fraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasCarryunder(double fraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder oilInGas(double value, String spec) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder waterInGas(double value, String spec) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasInLiquid(double value, String spec) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder specifiedStream(String streamType) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder heatInput(double heat) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder transientMode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder steadyStateMode() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Separator build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
