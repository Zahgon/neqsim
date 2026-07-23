package neqsim.process.safety.scenario;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.safety.BoundaryConditions;
import neqsim.process.safety.cfd.CfdSourceTermCase;
import neqsim.process.safety.dispersion.GasDispersionAnalyzer;
import neqsim.process.safety.dispersion.GasDispersionResult;
import neqsim.process.safety.inventory.TrappedInventoryCalculator;
import neqsim.process.safety.inventory.TrappedInventoryCalculator.InventoryResult;
import neqsim.process.safety.release.LeakModel;
import neqsim.process.safety.release.ReleaseOrientation;
import neqsim.process.safety.release.SourceTermResult;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Generates leak source terms and gas dispersion screening scenarios from a process flowsheet.
 *
 * <p>
 * The generator walks {@link ProcessSystem} unit operations, discovers standalone streams and equipment outlet streams,
 * builds a {@link LeakModel} for each pressurized stream candidate, and sends the resulting {@link SourceTermResult} to
 * {@link GasDispersionAnalyzer}. Optional scenario taxonomy, weather envelopes, trapped-inventory results and
 * consequence branches make the output suitable for structured QRA and CFD source-term handoffs.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class ReleaseDispersionScenarioGenerator implements Serializable {

    private static final long serialVersionUID = 1000L;

    private static final double DEFAULT_HOLE_DIAMETER_M = 0.01;

    private static final double DEFAULT_FULL_BORE_DIAMETER_M = 0.10;

    private static final double DEFAULT_INVENTORY_VOLUME_M3 = 1.0;

    private static final double DEFAULT_RELEASE_DURATION_SECONDS = 300.0;

    private static final double DEFAULT_TIME_STEP_SECONDS = 5.0;

    private final ProcessSystem processSystem;

    private BoundaryConditions boundaryConditions = BoundaryConditions.defaultConditions();

    private double holeDiameterM = DEFAULT_HOLE_DIAMETER_M;

    private double fullBoreDiameterM = DEFAULT_FULL_BORE_DIAMETER_M;

    private double inventoryVolumeM3 = DEFAULT_INVENTORY_VOLUME_M3;

    private double releaseDurationSeconds = DEFAULT_RELEASE_DURATION_SECONDS;

    private double timeStepSeconds = DEFAULT_TIME_STEP_SECONDS;

    private double releaseHeightM = 1.0;

    private double minimumMassFlowRateKgPerS = 1.0e-9;

    private double minimumPressureBara = 1.2;

    private double backPressureBara = BoundaryConditions.defaultConditions().getAtmosphericPressureBar();

    private boolean backPressureManuallySet;

    private ReleaseOrientation releaseOrientation = ReleaseOrientation.HORIZONTAL;

    private GasDispersionAnalyzer.ModelSelection modelSelection = GasDispersionAnalyzer.ModelSelection.AUTO;

    private String toxicComponentName;

    private double toxicThresholdPpm = Double.NaN;

    private boolean scenarioTaxonomyEnabled;

    private final List<ReleaseCase> releaseCases = new ArrayList<ReleaseCase>();

    private final List<WeatherCase> weatherCases = new ArrayList<WeatherCase>();

    private InventoryResult trappedInventoryResult;

    private final List<ConsequenceBranch> consequenceBranches = defaultConsequenceBranches();

    /**
     * Creates a release-dispersion scenario generator.
     *
     * @param processSystem process system to scan for stream release candidates
     */
    public ReleaseDispersionScenarioGenerator(ProcessSystem processSystem) {
        if (processSystem == null) {
            throw new IllegalArgumentException("processSystem cannot be null");
        }
        this.processSystem = processSystem;
    }

    public ReleaseDispersionScenarioGenerator boundaryConditions(BoundaryConditions boundaryConditions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator holeDiameter(double holeDiameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator holeDiameter(double holeDiameter, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator fullBoreDiameter(double diameter, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator inventoryVolume(double inventoryVolumeM3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator trappedInventory(InventoryResult inventoryResult) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator trappedInventory(TrappedInventoryCalculator inventoryCalculator) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator releaseDuration(double releaseDurationSeconds, double timeStepSeconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator releaseHeight(double releaseHeightM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator minimumPressure(double minimumPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator minimumMassFlowRate(double minimumMassFlowRateKgPerS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator backPressure(double backPressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator releaseOrientation(ReleaseOrientation releaseOrientation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator modelSelection(GasDispersionAnalyzer.ModelSelection modelSelection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator toxicEndpoint(String componentName, double thresholdPpm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator useDefaultScenarioTaxonomy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator releaseCases(ReleaseCase... releaseCases) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator addWeatherCase(String name, BoundaryConditions conditions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator weatherCases(List<WeatherCase> weatherCases) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator useDefaultWeatherEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator consequenceBranches(List<ConsequenceBranch> branches) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReleaseDispersionScenarioGenerator useDefaultConsequenceBranches() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ReleaseDispersionScenario> generateScenarios() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<CfdSourceTermCase> generateCfdSourceTermCases() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<ReleaseCase> defaultReleaseTaxonomy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<WeatherCase> defaultWeatherEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static List<ConsequenceBranch> defaultConsequenceBranches() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a neutral-sector weather case.
     *
     * @param name weather case name
     * @param windDirectionDeg wind direction in degrees
     * @return weather case
     */
    private static WeatherCase sectorWeather(String name, double windDirectionDeg) {
        return new WeatherCase(name, BoundaryConditions.builder().ambientTemperature(10.0, "C").windSpeed(5.0).windDirection(windDirectionDeg).pasquillStabilityClass('D').isOffshore(true).surfaceRoughness(0.0002).build());
    }

    /**
     * Discovers stream release candidates from standalone streams and equipment outlet streams.
     *
     * @return stream candidates passing basic pressure and flow screening
     */
    private List<StreamCandidate> discoverStreamCandidates() {
        List<StreamCandidate> candidates = new ArrayList<StreamCandidate>();
        Set<String> seenStreamKeys = new HashSet<String>();
        for (ProcessEquipmentInterface equipment : processSystem.getUnitOperations()) {
            if (equipment instanceof StreamInterface) {
                addCandidate(candidates, seenStreamKeys, equipment, (StreamInterface) equipment);
            }
            for (StreamInterface stream : equipment.getOutletStreams()) {
                addCandidate(candidates, seenStreamKeys, equipment, stream);
            }
        }
        return candidates;
    }

    /**
     * Adds a stream candidate if it is valid and has not already been added.
     *
     * @param candidates target candidate list
     * @param seenStreamKeys identity keys already added
     * @param equipment owning or producing equipment
     * @param stream stream to evaluate
     */
    private void addCandidate(List<StreamCandidate> candidates, Set<String> seenStreamKeys, ProcessEquipmentInterface equipment, StreamInterface stream) {
        if (stream == null || !isEligibleStream(stream)) {
            return;
        }
        String key = streamIdentityKey(stream);
        if (seenStreamKeys.add(key)) {
            candidates.add(new StreamCandidate(equipment, stream));
        }
    }

    /**
     * Checks whether a stream should be screened for release dispersion.
     *
     * @param stream stream to check
     * @return true if the stream has a fluid, positive flow and sufficient pressure
     */
    private boolean isEligibleStream(StreamInterface stream) {
        try {
            SystemInterface fluid = stream.getThermoSystem();
            return fluid != null && stream.getFlowRate("kg/sec") >= minimumMassFlowRateKgPerS && stream.getPressure("bara") >= minimumPressureBara;
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Generates one release-dispersion scenario from a stream candidate.
     *
     * @param candidate stream candidate to screen
     * @param releaseCase release taxonomy case
     * @param weatherCase weather case
     * @return generated scenario, or null if source-term generation gives no release
     */
    private ReleaseDispersionScenario generateScenario(StreamCandidate candidate, ReleaseCase releaseCase, WeatherCase weatherCase) {
        StreamInterface stream = candidate.stream;
        double effectiveHoleDiameterM = releaseCase.effectiveHoleDiameter(fullBoreDiameterM, holeDiameterM);
        double effectiveInventoryVolumeM3 = effectiveInventoryVolume();
        BoundaryConditions weather = weatherCase.getBoundaryConditions();
        String scenarioName = scenarioName(candidate, releaseCase, weatherCase);
        SourceTermResult sourceTerm = LeakModel.builder().fluid(stream.getThermoSystem()).holeDiameter(effectiveHoleDiameterM).orientation(releaseOrientation).vesselVolume(effectiveInventoryVolumeM3).backPressure(backPressureFor(weather), "bar").scenarioName(scenarioName).build().calculateSourceTerm(releaseDurationSeconds, timeStepSeconds);
        if (sourceTerm.getPeakMassFlowRate() <= 0.0) {
            return null;
        }
        GasDispersionAnalyzer.Builder builder = GasDispersionAnalyzer.builder().scenarioName(scenarioName).fluid(stream.getThermoSystem()).sourceTerm(sourceTerm).boundaryConditions(weather).releaseHeight(releaseHeightM).modelSelection(modelSelection);
        if (toxicComponentName != null && Double.isFinite(toxicThresholdPpm)) {
            builder.toxicEndpoint(toxicComponentName, toxicThresholdPpm);
        }
        GasDispersionResult dispersionResult = builder.build().analyze();
        return new ReleaseDispersionScenario(safeName(processSystem.getName(), "process"), scenarioName, safeName(candidate.equipment.getName(), "equipment"), candidate.equipment.getClass().getSimpleName(), safeName(stream.getName(), "stream"), stream.getPressure("bara"), stream.getTemperature(), stream.getFlowRate("kg/sec"), effectiveHoleDiameterM, effectiveInventoryVolumeM3, releaseDurationSeconds, releaseHeightM, releaseOrientation, releaseCase, weatherCase, sourceTerm, dispersionResult, trappedInventoryResult, componentMoleFractions(stream.getThermoSystem()), consequenceBranches);
    }

    /**
     * Gets the active release case list.
     *
     * @return active release cases
     */
    private List<ReleaseCase> activeReleaseCases() {
        if (scenarioTaxonomyEnabled) {
            if (releaseCases.isEmpty()) {
                return defaultReleaseTaxonomy();
            }
            return new ArrayList<ReleaseCase>(releaseCases);
        }
        return Collections.singletonList(ReleaseCase.CONFIGURED);
    }

    /**
     * Gets the active weather case list.
     *
     * @return active weather cases
     */
    private List<WeatherCase> activeWeatherCases() {
        if (weatherCases.isEmpty()) {
            return Collections.singletonList(new WeatherCase("configured-weather", boundaryConditions));
        }
        return new ArrayList<WeatherCase>(weatherCases);
    }

    /**
     * Gets the effective inventory volume for source-term calculations.
     *
     * @return inventory volume in m3
     */
    private double effectiveInventoryVolume() {
        if (trappedInventoryResult != null) {
            return effectiveVolume(trappedInventoryResult);
        }
        return inventoryVolumeM3;
    }

    /**
     * Gets the source-term back pressure for a weather case.
     *
     * @param weather weather conditions
     * @return back pressure in bara
     */
    private double backPressureFor(BoundaryConditions weather) {
        if (backPressureManuallySet) {
            return backPressureBara;
        }
        return weather.getAtmosphericPressureBar();
    }

    /**
     * Creates a readable scenario name.
     *
     * @param candidate stream candidate
     * @param releaseCase release case
     * @param weatherCase weather case
     * @return scenario name
     */
    private static String scenarioName(StreamCandidate candidate, ReleaseCase releaseCase, WeatherCase weatherCase) {
        String equipmentName = safeName(candidate.equipment.getName(), "equipment");
        String streamName = safeName(candidate.stream.getName(), "stream");
        return "Leak from " + equipmentName + " / " + streamName + " - " + releaseCase.getCaseName() + " - " + weatherCase.getName();
    }

    /**
     * Returns a fallback name when a process object name is empty.
     *
     * @param name original name
     * @param fallback fallback name
     * @return non-empty name
     */
    private static String safeName(String name, String fallback) {
        if (name == null || name.trim().isEmpty()) {
            return fallback;
        }
        return name;
    }

    /**
     * Converts a diameter value to meters.
     *
     * @param value diameter value
     * @param unit diameter unit
     * @return diameter in m
     */
    private static double toMeters(double value, String unit) {
        if (value <= 0.0) {
            throw new IllegalArgumentException("diameter must be positive");
        }
        if ("mm".equalsIgnoreCase(unit)) {
            return value / 1000.0;
        }
        if ("in".equalsIgnoreCase(unit)) {
            return value * 0.0254;
        }
        return value;
    }

    /**
     * Gets an effective source volume from a trapped inventory result.
     *
     * @param inventoryResult trapped inventory result
     * @return gas volume, or total volume when gas volume is zero
     */
    private static double effectiveVolume(InventoryResult inventoryResult) {
        if (inventoryResult.getTotalGasVolumeM3() > 0.0) {
            return inventoryResult.getTotalGasVolumeM3();
        }
        return inventoryResult.getTotalVolumeM3();
    }

    /**
     * Creates a stable stream identity key for duplicate suppression.
     *
     * @param stream stream to identify
     * @return identity key
     */
    private static String streamIdentityKey(StreamInterface stream) {
        String name = stream.getName() == null ? "" : stream.getName();
        return System.identityHashCode(stream) + ":" + name;
    }

    /**
     * Creates component mole-fraction metadata.
     *
     * @param fluid stream fluid
     * @return component mole fraction map
     */
    private static Map<String, Double> componentMoleFractions(SystemInterface fluid) {
        Map<String, Double> composition = new LinkedHashMap<String, Double>();
        if (fluid == null) {
            return composition;
        }
        SystemInterface clonedFluid = fluid.clone();
        try {
            clonedFluid.init(0);
            PhaseInterface phase = clonedFluid.getPhase(0);
            for (int index = 0; index < phase.getNumberOfComponents(); index++) {
                ComponentInterface component = phase.getComponent(index);
                composition.put(component.getComponentName(), Double.valueOf(component.getx()));
            }
        } catch (Exception ex) {
            return composition;
        }
        return composition;
    }

    /**
     * Stream candidate discovered from the flowsheet.
     */
    private static final class StreamCandidate implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final ProcessEquipmentInterface equipment;

        private final StreamInterface stream;

        /**
         * Creates a stream candidate.
         *
         * @param equipment equipment that owns or produces the stream
         * @param stream stream to screen
         */
        private StreamCandidate(ProcessEquipmentInterface equipment, StreamInterface stream) {
            this.equipment = equipment;
            this.stream = stream;
        }
    }

    /**
     * Built-in release cases for industrial screening taxonomies.
     */
    public enum ReleaseCase {

        /**
         * Single configured leak case using the generator hole diameter.
         */
        CONFIGURED("configured leak", "configured", Double.NaN, Double.NaN, "Single user-configured hole size."),
        /**
         * Five millimetre process leak.
         */
        FIVE_MM_HOLE("5 mm process leak", "hole-size", 0.005, 1.0e-3, "Small process leak screening case."),
        /**
         * Ten millimetre process leak.
         */
        TEN_MM_HOLE("10 mm process leak", "hole-size", 0.010, 3.0e-4, "Medium process leak screening case."),
        /**
         * Twenty-five millimetre process leak.
         */
        TWENTY_FIVE_MM_HOLE("25 mm process leak", "hole-size", 0.025, 1.0e-4, "Large process leak screening case."),
        /**
         * Fifty millimetre process leak.
         */
        FIFTY_MM_HOLE("50 mm process leak", "hole-size", 0.050, 3.0e-5, "Major process leak screening case."),
        /**
         * Full-bore rupture using the configured full-bore diameter.
         */
        FULL_BORE_RUPTURE("full-bore rupture", "rupture", Double.NaN, 1.0e-6, "Full-bore rupture; diameter is taken from fullBoreDiameter()."),
        /**
         * Flange leak screening case.
         */
        FLANGE_LEAK("flange leak", "failure-mode", 0.010, 1.0e-3, "Representative flange or gasket leak."),
        /**
         * Instrument connection leak screening case.
         */
        INSTRUMENT_LEAK("instrument leak", "failure-mode", 0.005, 2.0e-3, "Small-bore instrument connection leak."),
        /**
         * Dropped-object damage screening case.
         */
        DROPPED_OBJECT_DAMAGE("dropped-object damage", "failure-mode", 0.050, 1.0e-5, "Large leak caused by impact or dropped object damage.");

        private final String caseName;

        private final String category;

        private final double holeDiameterM;

        private final double screeningFrequencyPerYear;

        private final String description;

        /**
         * Creates a release case.
         *
         * @param caseName readable case name
         * @param category case category
         * @param holeDiameterM representative hole diameter in m
         * @param screeningFrequencyPerYear generic screening frequency in 1/year
         * @param description case description
         */
        ReleaseCase(String caseName, String category, double holeDiameterM, double screeningFrequencyPerYear, String description) {
            this.caseName = caseName;
            this.category = category;
            this.holeDiameterM = holeDiameterM;
            this.screeningFrequencyPerYear = screeningFrequencyPerYear;
            this.description = description;
        }

        public String getCaseName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getCategory() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getScreeningFrequencyPerYear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Gets the effective hole diameter.
         *
         * @param fullBoreDiameterM full-bore diameter in m
         * @param configuredHoleDiameterM configured hole diameter in m
         * @return effective hole diameter in m
         */
        private double effectiveHoleDiameter(double fullBoreDiameterM, double configuredHoleDiameterM) {
            if (this == CONFIGURED) {
                return configuredHoleDiameterM;
            }
            if (this == FULL_BORE_RUPTURE) {
                return fullBoreDiameterM;
            }
            return holeDiameterM;
        }
    }

    /**
     * Named weather case for batch consequence screening.
     */
    public static class WeatherCase implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String name;

        private final BoundaryConditions boundaryConditions;

        /**
         * Creates a weather case.
         *
         * @param name weather case name
         * @param boundaryConditions boundary conditions
         */
        public WeatherCase(String name, BoundaryConditions boundaryConditions) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("weather case name must not be empty");
            }
            if (boundaryConditions == null) {
                throw new IllegalArgumentException("boundaryConditions must not be null");
            }
            this.name = name;
            this.boundaryConditions = boundaryConditions;
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public BoundaryConditions getBoundaryConditions() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Object> toMap() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Consequence branch for ignition and no-ignition outcomes.
     */
    public static class ConsequenceBranch implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String branchId;

        private final String consequenceType;

        private final double conditionalProbability;

        private final String ignitionTiming;

        private final String description;

        /**
         * Creates a consequence branch.
         *
         * @param branchId stable branch id
         * @param consequenceType consequence type, for example Jet fire or VCE
         * @param conditionalProbability branch probability conditional on the release, from 0 to 1
         * @param ignitionTiming ignition timing, for example immediate, delayed or none
         * @param description branch description
         */
        public ConsequenceBranch(String branchId, String consequenceType, double conditionalProbability, String ignitionTiming, String description) {
            if (conditionalProbability < 0.0 || conditionalProbability > 1.0) {
                throw new IllegalArgumentException("conditionalProbability must be in [0,1]");
            }
            this.branchId = branchId == null ? "branch" : branchId;
            this.consequenceType = consequenceType == null ? "unspecified" : consequenceType;
            this.conditionalProbability = conditionalProbability;
            this.ignitionTiming = ignitionTiming == null ? "unspecified" : ignitionTiming;
            this.description = description == null ? "" : description;
        }

        public String getBranchId() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getConsequenceType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getConditionalProbability() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getIgnitionTiming() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Object> toMap() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Result from one automatically generated release-dispersion scenario.
     */
    public static class ReleaseDispersionScenario implements Serializable {

        private static final long serialVersionUID = 1000L;

        private final String processName;

        private final String scenarioName;

        private final String equipmentName;

        private final String equipmentType;

        private final String streamName;

        private final double streamPressureBara;

        private final double streamTemperatureK;

        private final double streamMassFlowRateKgPerS;

        private final double holeDiameterM;

        private final double inventoryVolumeM3;

        private final double releaseDurationSeconds;

        private final double releaseHeightM;

        private final ReleaseOrientation releaseOrientation;

        private final ReleaseCase releaseCase;

        private final WeatherCase weatherCase;

        private final SourceTermResult sourceTerm;

        private final GasDispersionResult dispersionResult;

        private final InventoryResult trappedInventoryResult;

        private final Map<String, Double> componentMoleFractions;

        private final List<ConsequenceBranch> consequenceBranches;

        /**
         * Creates a release-dispersion scenario result.
         *
         * @param processName process system name
         * @param scenarioName scenario name
         * @param equipmentName equipment name
         * @param equipmentType equipment Java type
         * @param streamName stream name
         * @param streamPressureBara stream pressure in bara
         * @param streamTemperatureK stream temperature in K
         * @param streamMassFlowRateKgPerS stream mass flow rate in kg/s
         * @param holeDiameterM leak hole diameter in m
         * @param inventoryVolumeM3 representative inventory volume in m3
         * @param releaseDurationSeconds source-term duration in s
         * @param releaseHeightM release height in m
         * @param releaseOrientation release orientation
         * @param releaseCase release taxonomy case
         * @param weatherCase weather case
         * @param sourceTerm source-term result
         * @param dispersionResult dispersion screening result
         * @param trappedInventoryResult optional trapped inventory result
         * @param componentMoleFractions stream component mole fractions
         * @param consequenceBranches consequence branches
         */
        public ReleaseDispersionScenario(String processName, String scenarioName, String equipmentName, String equipmentType, String streamName, double streamPressureBara, double streamTemperatureK, double streamMassFlowRateKgPerS, double holeDiameterM, double inventoryVolumeM3, double releaseDurationSeconds, double releaseHeightM, ReleaseOrientation releaseOrientation, ReleaseCase releaseCase, WeatherCase weatherCase, SourceTermResult sourceTerm, GasDispersionResult dispersionResult, InventoryResult trappedInventoryResult, Map<String, Double> componentMoleFractions, List<ConsequenceBranch> consequenceBranches) {
            this.processName = processName;
            this.scenarioName = scenarioName;
            this.equipmentName = equipmentName;
            this.equipmentType = equipmentType;
            this.streamName = streamName;
            this.streamPressureBara = streamPressureBara;
            this.streamTemperatureK = streamTemperatureK;
            this.streamMassFlowRateKgPerS = streamMassFlowRateKgPerS;
            this.holeDiameterM = holeDiameterM;
            this.inventoryVolumeM3 = inventoryVolumeM3;
            this.releaseDurationSeconds = releaseDurationSeconds;
            this.releaseHeightM = releaseHeightM;
            this.releaseOrientation = releaseOrientation;
            this.releaseCase = releaseCase;
            this.weatherCase = weatherCase;
            this.sourceTerm = sourceTerm;
            this.dispersionResult = dispersionResult;
            this.trappedInventoryResult = trappedInventoryResult;
            this.componentMoleFractions = new LinkedHashMap<String, Double>(componentMoleFractions);
            this.consequenceBranches = new ArrayList<ConsequenceBranch>(consequenceBranches);
        }

        public String getProcessName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getScenarioName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getEquipmentName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getEquipmentType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getStreamName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getStreamPressureBara() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getStreamTemperatureK() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getStreamMassFlowRateKgPerS() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHoleDiameterM() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getInventoryVolumeM3() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReleaseDurationSeconds() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReleaseHeightM() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ReleaseOrientation getReleaseOrientation() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getReleaseCaseName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getReleaseCaseCategory() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getReleaseFrequencyPerYear() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getWeatherCaseName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public BoundaryConditions getBoundaryConditions() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public SourceTermResult getSourceTerm() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public GasDispersionResult getDispersionResult() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public InventoryResult getTrappedInventoryResult() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Double> getComponentMoleFractions() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<ConsequenceBranch> getConsequenceBranches() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean hasFlammableCloud() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean hasToxicEndpoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public CfdSourceTermCase toCfdSourceTermCase() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Map<String, Object> toMap() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
