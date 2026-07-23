package neqsim.process.equipment.heatexchanger;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * LNG cryogenic multi-stream heat exchanger model (plate-fin / brazed aluminium).
 *
 * <p>
 * Provides a comprehensive set of capabilities for MCHE design and analysis:
 * </p>
 * <ol>
 * <li><b>Rigorous H-T curves</b> &mdash; TP-flash at every zone boundary (P1).</li>
 * <li><b>Per-stream pressure drop</b> &mdash; linear or correlated P interpolation (P2).</li>
 * <li><b>Exergy analysis</b> &mdash; zone-by-zone entropy generation and eta-II (P3).</li>
 * <li><b>Adaptive zone refinement</b> &mdash; auto-refines near phase boundaries (P4).</li>
 * <li><b>Manglik-Bergles fin correlations</b> &mdash; offset-strip j/f factors (P5).</li>
 * <li><b>Two-phase pressure drop</b> &mdash; Lockhart-Martinelli separated flow (P6).</li>
 * <li><b>Dynamic cool-down transient</b> &mdash; lumped thermal mass model (P7).</li>
 * <li><b>Core sizing</b> &mdash; BAHX L x W x H from duty and fin geometry (P8).</li>
 * <li><b>Freeze-out detection</b> &mdash; CO2 and heavy HC solid risk per zone (P9).</li>
 * <li><b>Flow maldistribution</b> &mdash; MITA correction factor (P10).</li>
 * </ol>
 *
 * @author NeqSim
 * @version 4.0
 */
public class LNGHeatExchanger extends MultiStreamHeatExchanger2 {

    private static final long serialVersionUID = 1004;

    private static final Logger logger = LogManager.getLogger(LNGHeatExchanger.class);

    /**
     * Default reference temperature for exergy calculations: 15 deg C (288.15 K).
     */
    private static final double DEFAULT_REFERENCE_TEMP_K = 288.15;

    /**
     * CO2 triple point temperature in deg C (-56.6 deg C).
     */
    private static final double CO2_FREEZE_TEMP_C = -56.6;

    /**
     * Mercury safe limit in ppb for aluminium BAHX.
     */
    private static final double MERCURY_SAFE_LIMIT_PPB = 10.0;

    // ═══════════════════════════════════════════════════════════════════
    // Inner data classes
    // ═══════════════════════════════════════════════════════════════════
    /**
     * Plate-fin geometry for offset-strip, wavy, plain, or perforated fins.
     *
     * <p>
     * Used by the Manglik-Bergles correlations (P5) to compute heat-transfer (j) and friction (f) factors and by core
     * sizing (P8) to determine exchanger dimensions.
     * </p>
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class FinGeometry implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Fin type.
         */
        private String type = "offset-strip";

        /**
         * Fin height in metres.
         */
        private double finHeight = 0.006;

        /**
         * Fin thickness in metres.
         */
        private double finThickness = 0.0003;

        /**
         * Fin pitch (centre-to-centre spacing) in metres.
         */
        private double finPitch = 0.0016;

        /**
         * Offset strip length in metres (for offset-strip fins).
         */
        private double stripLength = 0.003;

        /**
         * Plate (parting sheet) thickness in metres.
         */
        private double plateThickness = 0.0016;

        /**
         * Fin thermal conductivity in W/(m K) — aluminium default.
         */
        private double finConductivity = 170.0;

        /**
         * Default constructor with standard BAHX fin geometry.
         */
        public FinGeometry() {
        }

        /**
         * Construct with key dimensions.
         *
         * @param finHeight fin height in m
         * @param finPitch fin pitch in m
         * @param finThickness fin thickness in m
         * @param stripLength offset strip length in m
         */
        public FinGeometry(double finHeight, double finPitch, double finThickness, double stripLength) {
            this.finHeight = finHeight;
            this.finPitch = finPitch;
            this.finThickness = finThickness;
            this.stripLength = stripLength;
        }

        public double getHydraulicDiameter() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSigma() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBeta() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        // ── Getters and setters ──
        public String getType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setType(String type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFinHeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFinHeight(double finHeight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFinThickness() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFinThickness(double finThickness) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFinPitch() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFinPitch(double finPitch) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getStripLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setStripLength(double stripLength) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPlateThickness() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setPlateThickness(double plateThickness) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFinConductivity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFinConductivity(double finConductivity) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * BAHX core geometry for sizing results (P8).
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class CoreGeometry implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Core length in metres (flow direction).
         */
        private double length = 0.0;

        /**
         * Core width in metres (perpendicular to flow, header direction).
         */
        private double width = 0.0;

        /**
         * Core height (stack-up) in metres.
         */
        private double height = 0.0;

        /**
         * Number of layers per stream.
         */
        private int numberOfLayers = 10;

        /**
         * Core weight in kg.
         */
        private double weight = 0.0;

        /**
         * Default constructor.
         */
        public CoreGeometry() {
        }

        public double getLength() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setLength(double length) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWidth() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWidth(double width) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getHeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setHeight(double height) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getNumberOfLayers() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setNumberOfLayers(int numberOfLayers) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWeight() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setWeight(double weight) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getVolume() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Snapshot of a single time step in a cool-down transient (P7).
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class TransientPoint implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * Time in hours.
         */
        public final double timeHours;

        /**
         * Average metal temperature in deg C.
         */
        public final double metalTempC;

        /**
         * Fluid outlet temperature in deg C.
         */
        public final double fluidOutTempC;

        /**
         * Instantaneous duty in kW.
         */
        public final double dutyKW;

        /**
         * Construct a transient data point.
         *
         * @param timeHours time in hours
         * @param metalTempC average metal temperature in deg C
         * @param fluidOutTempC fluid outlet temperature in deg C
         * @param dutyKW instantaneous duty in kW
         */
        public TransientPoint(double timeHours, double metalTempC, double fluidOutTempC, double dutyKW) {
            this.timeHours = timeHours;
            this.metalTempC = metalTempC;
            this.fluidOutTempC = fluidOutTempC;
            this.dutyKW = dutyKW;
        }
    }

    // ── Configuration fields ─────────────────────────────────────────────
    /**
     * Number of axial zones for discretisation.
     */
    private int numberOfZones = 20;

    /**
     * Exchanger type description.
     */
    private String exchangerType = "BAHX";

    /**
     * Reference temperature for exergy calculations (K).
     */
    private double referenceTemperatureK = DEFAULT_REFERENCE_TEMP_K;

    /**
     * Whether to enable adaptive zone refinement (P4).
     */
    private boolean adaptiveRefinement = false;

    /**
     * Maximum zones after adaptive refinement (P4).
     */
    private int maxAdaptiveZones = 100;

    /**
     * Enthalpy gradient threshold for adaptive refinement (P4).
     */
    private double adaptiveThresholdFactor = 2.0;

    /**
     * Flow maldistribution factor applied to MITA (P10). 1.0 = ideal.
     */
    private double flowMaldistributionFactor = 1.0;

    /**
     * Maximum allowable thermal gradient in deg C per meter (thermal stress).
     */
    private double maxAllowableThermalGradient = 5.0;

    /**
     * Fin geometry per stream (P5), null entries use no fin correlation.
     */
    private List<FinGeometry> streamFinGeometry = new ArrayList<>();

    /**
     * Core geometry for sizing (P8).
     */
    private CoreGeometry coreGeometry = new CoreGeometry();

    /**
     * Core thermal mass in kJ/K for transient model (P7).
     */
    private double coreThermalMassKJK = 0.0;

    // ── Stream tracking ──────────────────────────────────────────────────
    /**
     * Whether each registered stream is hot (true) or cold (false).
     */
    private List<Boolean> registeredIsHot = new ArrayList<>();

    /**
     * Pressure drop per registered stream (bar). Zero means isobaric.
     */
    private List<Double> streamPressureDrops = new ArrayList<>();

    /**
     * Manual hot/cold hints for pending streams (before registration).
     */
    private List<Boolean> pendingIsHot = new ArrayList<>();

    /**
     * Number of registered streams (tracked because parent has no accessor).
     */
    private int streamCount = 0;

    /**
     * Pending streams from addInStream() or list constructor.
     */
    private transient List<StreamInterface> pendingStreams = new ArrayList<>();

    // ── Result fields ────────────────────────────────────────────────────
    /**
     * Minimum internal temperature approach across all zones (deg C).
     */
    private double minimumInternalTemperatureApproach = Double.MAX_VALUE;

    /**
     * Zone index (0-based from cold end) where MITA occurs.
     */
    private int mitaZoneIndex = -1;

    /**
     * Per-zone UA values (W/K).
     */
    private double[] uaPerZone;

    /**
     * Per-zone minimum temperature approach (deg C).
     */
    private double[] mitaPerZone;

    /**
     * Hot composite curve [nPoints][2]: col 0 = cumulative duty (kW), col 1 = temp (deg C).
     */
    private double[][] hotCompositeCurve;

    /**
     * Cold composite curve [nPoints][2]: col 0 = cumulative duty (kW), col 1 = temp (deg C).
     */
    private double[][] coldCompositeCurve;

    /**
     * Per-zone exergy destruction (kW).
     */
    private double[] exergyDestructionPerZone;

    /**
     * Total exergy destruction across all zones (kW).
     */
    private double totalExergyDestruction = 0.0;

    /**
     * Second-law (exergetic) efficiency, dimensionless 0&ndash;1.
     */
    private double secondLawEfficiency = 0.0;

    /**
     * Per-zone CO2 freeze-out risk flag (P9).
     */
    private boolean[] freezeOutRiskPerZone;

    /**
     * Per-zone temperature in deg C for freeze-out assessment (P9).
     */
    private double[] zoneTempProfileHotC;

    /**
     * Per-zone temperature in deg C for freeze-out assessment - cold side (P9).
     */
    private double[] zoneTempProfileColdC;

    /**
     * Per-zone thermal gradient in deg C per metre (thermal stress).
     */
    private double[] thermalGradientPerZone;

    /**
     * Whether any thermal-stress warning was triggered.
     */
    private boolean thermalStressWarning = false;

    /**
     * Per-stream detailed pressure drop from correlations in bar (P5/P6).
     */
    private double[] computedStreamDP;

    /**
     * Per-stream j-factor results (P5).
     */
    private double[] streamJFactor;

    /**
     * Per-stream f-factor results (P5).
     */
    private double[] streamFFactor;

    /**
     * Cool-down transient results (P7).
     */
    private List<TransientPoint> transientResults = new ArrayList<>();

    /**
     * Mercury risk assessment result.
     */
    private boolean mercuryRiskPresent = false;

    /**
     * Mercury risk detail message.
     */
    private String mercuryRiskMessage = "";

    // ════════════════════════════════════════════════════════════════════
    // Constructors
    // ════════════════════════════════════════════════════════════════════
    /**
     * Constructor for LNGHeatExchanger.
     *
     * @param name name of the heat exchanger
     */
    public LNGHeatExchanger(String name) {
        super(name);
    }

    /**
     * Constructor for LNGHeatExchanger with initial streams.
     *
     * <p>
     * Streams are auto-classified as hot or cold based on inlet temperature when {@link #run(UUID)} is called. The hotter
     * stream(s) become hot and the colder one(s) become cold.
     * </p>
     *
     * @param name name of the heat exchanger
     * @param inStreams list of inlet streams
     */
    public LNGHeatExchanger(String name, List<StreamInterface> inStreams) {
        super(name);
        if (pendingStreams == null) {
            pendingStreams = new ArrayList<>();
        }
        for (StreamInterface s : inStreams) {
            pendingStreams.add(s);
        }
    }

    // ════════════════════════════════════════════════════════════════════
    // Stream management
    // ════════════════════════════════════════════════════════════════════
    @Override
    public void addInStream(StreamInterface inStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addInStreamMSHE(StreamInterface inStream, String streamType, Double outletTemp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStreamIsHot(int streamIndex, boolean isHot) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ════════════════════════════════════════════════════════════════════
    // Configuration setters / getters
    // ════════════════════════════════════════════════════════════════════
    public void setNumberOfZones(int zones) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfZones() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExchangerType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getExchangerType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStreamPressureDrop(int streamIndex, double deltaPBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStreamPressureDrop(int streamIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceTemperature(double tempC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReferenceTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdaptiveRefinement(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean getAdaptiveRefinement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxAdaptiveZones(int max) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxAdaptiveZones() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdaptiveThresholdFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAdaptiveThresholdFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowMaldistributionFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFlowMaldistributionFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxAllowableThermalGradient(double gradientCPerM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxAllowableThermalGradient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStreamFinGeometry(int streamIndex, FinGeometry fin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FinGeometry getStreamFinGeometry(int streamIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoreGeometry(CoreGeometry geom) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CoreGeometry getCoreGeometry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoreThermalMass(double thermalMassKJK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCoreThermalMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ════════════════════════════════════════════════════════════════════
    // Result getters
    // ════════════════════════════════════════════════════════════════════
    public double getMITA() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMITA(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMITAZoneIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getUAPerZone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getMITAPerZone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getHotCompositeCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getColdCompositeCurve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getExergyDestructionPerZone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalExergyDestruction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSecondLawEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean[] getFreezeOutRiskPerZone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasFreezeOutRisk() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getThermalGradientPerZone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasThermalStressWarning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getComputedStreamDP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getStreamJFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getStreamFFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<TransientPoint> getTransientResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMercuryRiskPresent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMercuryRiskMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.mechanicaldesign.heatexchanger.HeatExchangerDesignFeasibilityReport generateFeasibilityReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getZoneTempProfileHotC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getZoneTempProfileColdC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ════════════════════════════════════════════════════════════════════
    // Run
    // ════════════════════════════════════════════════════════════════════
    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ════════════════════════════════════════════════════════════════════
    // Internal methods
    // ════════════════════════════════════════════════════════════════════
    /**
     * Register pending streams with the parent, auto-classifying as hot or cold.
     */
    private void registerPendingStreams() {
        while (pendingIsHot.size() < pendingStreams.size()) {
            pendingIsHot.add(null);
        }
        List<Double> temps = new ArrayList<>();
        for (StreamInterface s : pendingStreams) {
            temps.add(s.getFluid().getTemperature("C"));
        }
        double avgTemp = 0.0;
        for (double t : temps) {
            avgTemp += t;
        }
        avgTemp /= temps.size();
        for (int i = 0; i < pendingStreams.size(); i++) {
            String type;
            if (pendingIsHot.get(i) != null) {
                type = pendingIsHot.get(i) ? "hot" : "cold";
            } else {
                type = temps.get(i) >= avgTemp ? "hot" : "cold";
                if (pendingStreams.size() == 2 && Math.abs(temps.get(0) - temps.get(1)) < 0.01) {
                    type = (i == 0) ? "hot" : "cold";
                }
            }
            addInStreamMSHE(pendingStreams.get(i), type, null);
        }
        pendingStreams.clear();
        pendingIsHot.clear();
    }

    /**
     * Rigorous zone-by-zone analysis with TP-flash at every zone boundary.
     *
     * <p>
     * This is the core method that distinguishes this class from the parent. For each stream, the temperature range is
     * divided into {@code numberOfZones} intervals and a full TP-flash is performed at each boundary. This captures the
     * non-linear enthalpy-temperature relationship across phase transitions (methane condensation, MR evaporation), which
     * is where the MITA pinch typically occurs in LNG exchangers.
     * </p>
     *
     * <p>
     * Includes adaptive zone refinement (P4), freeze-out detection (P9), flow maldistribution (P10), and thermal stress
     * assessment.
     * </p>
     */
    private void computeRigorousZoneData() {
        if (streamCount < 2) {
            return;
        }
        // ── Step 0: Determine effective zone count (P4 adaptive refinement) ──
        int effectiveZones = numberOfZones;
        List<Double> zoneFractions = buildUniformFractions(numberOfZones);
        // First pass with uniform zones to detect phase boundaries
        if (adaptiveRefinement) {
            List<Double> refinedFractions = computeAdaptiveFractions(zoneFractions);
            if (refinedFractions.size() - 1 <= maxAdaptiveZones) {
                zoneFractions = refinedFractions;
                effectiveZones = zoneFractions.size() - 1;
            }
        }
        int nPoints = effectiveZones + 1;
        // ── Step 1: Rigorous TP-flash at each zone boundary ──────────────
        // kJ/kg
        double[][] streamH = new double[streamCount][nPoints];
        // kJ/(kg·K)
        double[][] streamS = new double[streamCount][nPoints];
        double[][] streamTempC = new double[streamCount][nPoints];
        // for 2-phase DP
        double[][] streamVapFrac = new double[streamCount][nPoints];
        // kg/m3
        double[][] streamDensity = new double[streamCount][nPoints];
        // Pa·s
        double[][] streamViscosity = new double[streamCount][nPoints];
        double[] massFlowKgS = new double[streamCount];
        double[] inletTempC = new double[streamCount];
        double[] outletTempC = new double[streamCount];
        for (int i = 0; i < streamCount; i++) {
            StreamInterface inStr = getInStream(i);
            inletTempC[i] = getInTemperature(i);
            outletTempC[i] = getOutTemperature(i);
            double pIn = inStr.getPressure("bara");
            double deltaP = (i < streamPressureDrops.size()) ? streamPressureDrops.get(i) : 0.0;
            massFlowKgS[i] = inStr.getFlowRate("kg/sec");
            SystemInterface baseFluid = inStr.getFluid().clone();
            for (int z = 0; z < nPoints; z++) {
                double frac = zoneFractions.get(z);
                double temp = inletTempC[i] + frac * (outletTempC[i] - inletTempC[i]);
                double pres = pIn - frac * deltaP;
                if (pres < 0.01) {
                    pres = 0.01;
                }
                SystemInterface zoneFluid = baseFluid.clone();
                zoneFluid.setTemperature(temp, "C");
                zoneFluid.setPressure(pres, "bara");
                ThermodynamicOperations ops = new ThermodynamicOperations(zoneFluid);
                ops.TPflash();
                zoneFluid.initThermoProperties();
                streamH[i][z] = zoneFluid.getEnthalpy("kJ/kg");
                streamS[i][z] = zoneFluid.getEntropy("kJ/kgK");
                streamTempC[i][z] = temp;
                // Capture phase info for two-phase DP (P6) and freeze-out (P9)
                int nPhases = zoneFluid.getNumberOfPhases();
                if (nPhases > 1 && zoneFluid.hasPhaseType("gas")) {
                    int gasIdx = zoneFluid.getPhaseNumberOfPhase("gas");
                    streamVapFrac[i][z] = zoneFluid.getPhase(gasIdx).getBeta();
                } else if (nPhases == 1 && zoneFluid.hasPhaseType("gas")) {
                    streamVapFrac[i][z] = 1.0;
                } else {
                    streamVapFrac[i][z] = 0.0;
                }
                streamDensity[i][z] = zoneFluid.getDensity("kg/m3");
                if (nPhases > 0) {
                    streamViscosity[i][z] = zoneFluid.getPhase(0).getViscosity("kg/msec");
                }
            }
        }
        // ── Step 2: Build composite curves (cold end to hot end) ─────────
        hotCompositeCurve = new double[nPoints][2];
        coldCompositeCurve = new double[nPoints][2];
        uaPerZone = new double[effectiveZones];
        mitaPerZone = new double[effectiveZones];
        exergyDestructionPerZone = new double[effectiveZones];
        freezeOutRiskPerZone = new boolean[effectiveZones];
        thermalGradientPerZone = new double[effectiveZones];
        zoneTempProfileHotC = new double[nPoints];
        zoneTempProfileColdC = new double[nPoints];
        minimumInternalTemperatureApproach = Double.MAX_VALUE;
        mitaZoneIndex = -1;
        totalExergyDestruction = 0.0;
        thermalStressWarning = false;
        double cumHotDuty = 0.0;
        double cumColdDuty = 0.0;
        // Cold end (p=0)
        hotCompositeCurve[0][0] = 0.0;
        hotCompositeCurve[0][1] = compositeTempAdaptive(streamTempC, massFlowKgS, true, effectiveZones, 0);
        coldCompositeCurve[0][0] = 0.0;
        coldCompositeCurve[0][1] = compositeTempAdaptive(streamTempC, massFlowKgS, false, effectiveZones, 0);
        zoneTempProfileHotC[0] = hotCompositeCurve[0][1];
        zoneTempProfileColdC[0] = coldCompositeCurve[0][1];
        for (int p = 1; p <= effectiveZones; p++) {
            int hotZPrev = effectiveZones - p + 1;
            int hotZCurr = effectiveZones - p;
            int coldZPrev = p - 1;
            int coldZCurr = p;
            double hotZoneDuty = 0.0;
            double coldZoneDuty = 0.0;
            for (int i = 0; i < streamCount; i++) {
                if (registeredIsHot.get(i)) {
                    hotZoneDuty += massFlowKgS[i] * (streamH[i][hotZCurr] - streamH[i][hotZPrev]);
                } else {
                    coldZoneDuty += massFlowKgS[i] * (streamH[i][coldZCurr] - streamH[i][coldZPrev]);
                }
            }
            cumHotDuty += hotZoneDuty;
            cumColdDuty += coldZoneDuty;
            double hotTempP = compositeTempAdaptive(streamTempC, massFlowKgS, true, effectiveZones, p);
            double coldTempP = compositeTempAdaptive(streamTempC, massFlowKgS, false, effectiveZones, p);
            hotCompositeCurve[p][0] = cumHotDuty;
            hotCompositeCurve[p][1] = hotTempP;
            coldCompositeCurve[p][0] = cumColdDuty;
            coldCompositeCurve[p][1] = coldTempP;
            zoneTempProfileHotC[p] = hotTempP;
            zoneTempProfileColdC[p] = coldTempP;
        }
        // ── Step 3: Per-zone MITA, UA, exergy, freeze-out, thermal stress ──
        for (int p = 0; p < effectiveZones; p++) {
            double hotT1 = hotCompositeCurve[p][1];
            double coldT1 = coldCompositeCurve[p][1];
            double hotT2 = hotCompositeCurve[p + 1][1];
            double coldT2 = coldCompositeCurve[p + 1][1];
            double dT1 = hotT1 - coldT1;
            double dT2 = hotT2 - coldT2;
            double minApproach = Math.min(dT1, dT2);
            // P10: Flow maldistribution correction on MITA
            if (flowMaldistributionFactor < 1.0) {
                minApproach = minApproach * flowMaldistributionFactor;
            }
            mitaPerZone[p] = minApproach;
            if (minApproach < minimumInternalTemperatureApproach) {
                minimumInternalTemperatureApproach = minApproach;
                mitaZoneIndex = p;
            }
            // UA per zone via LMTD
            double zoneDuty = hotCompositeCurve[p + 1][0] - hotCompositeCurve[p][0];
            if (dT1 > 0.01 && dT2 > 0.01) {
                double lmtd;
                if (Math.abs(dT1 - dT2) < 0.01) {
                    lmtd = (dT1 + dT2) / 2.0;
                } else {
                    lmtd = (dT1 - dT2) / Math.log(dT1 / dT2);
                }
                double uaRaw = Math.abs(zoneDuty) * 1000.0 / lmtd;
                // P10: Maldistribution penalty on UA
                uaPerZone[p] = uaRaw * flowMaldistributionFactor;
            }
            // Exergy destruction
            double entropyGen = 0.0;
            for (int i = 0; i < streamCount; i++) {
                int zIn;
                int zOut;
                if (registeredIsHot.get(i)) {
                    zIn = effectiveZones - p - 1;
                    zOut = effectiveZones - p;
                } else {
                    zIn = p;
                    zOut = p + 1;
                }
                entropyGen += massFlowKgS[i] * (streamS[i][zOut] - streamS[i][zIn]);
            }
            exergyDestructionPerZone[p] = referenceTemperatureK * Math.abs(entropyGen);
            totalExergyDestruction += exergyDestructionPerZone[p];
            // P9: Freeze-out detection
            double minZoneTemp = Math.min(Math.min(hotT1, hotT2), Math.min(coldT1, coldT2));
            freezeOutRiskPerZone[p] = minZoneTemp < CO2_FREEZE_TEMP_C;
            // Thermal stress: gradient = |dT| / zone_length
            if (coreGeometry != null && coreGeometry.getLength() > 0.0) {
                double zoneLength = coreGeometry.getLength() / effectiveZones;
                double maxDT = Math.max(Math.abs(hotT2 - hotT1), Math.abs(coldT2 - coldT1));
                thermalGradientPerZone[p] = maxDT / zoneLength;
                if (thermalGradientPerZone[p] > maxAllowableThermalGradient) {
                    thermalStressWarning = true;
                }
            }
        }
        // ── Step 4: Second-law efficiency ────────────────────────────────
        double exergyInput = 0.0;
        double exergyOutput = 0.0;
        for (int i = 0; i < streamCount; i++) {
            double dH = streamH[i][nPoints - 1] - streamH[i][0];
            double dS = streamS[i][nPoints - 1] - streamS[i][0];
            double exergyChange = massFlowKgS[i] * (dH - referenceTemperatureK * dS);
            if (exergyChange < 0.0) {
                exergyInput += Math.abs(exergyChange);
            } else {
                exergyOutput += exergyChange;
            }
        }
        if (exergyInput > 1e-6) {
            secondLawEfficiency = exergyOutput / exergyInput;
        }
        // ── Step 5: Detailed DP correlations (P5/P6) ─────────────────────
        computeDetailedPressureDrop(streamDensity, streamViscosity, streamVapFrac, massFlowKgS, effectiveZones);
        logger.info(String.format("LNG HX rigorous: zones=%d, MITA=%.2f C (zone %d), eta_II=%.1f%%, " + "exergy_dest=%.1f kW, freezeRisk=%b, thermalStress=%b", effectiveZones, minimumInternalTemperatureApproach, mitaZoneIndex, secondLawEfficiency * 100.0, totalExergyDestruction, hasFreezeOutRisk(), thermalStressWarning));
    }

    // ════════════════════════════════════════════════════════════════════
    // P4: Adaptive zone refinement
    // ════════════════════════════════════════════════════════════════════
    /**
     * Build uniform fractional positions from 0.0 to 1.0.
     *
     * @param zones number of zones
     * @return list of nPoints = zones+1 fraction values
     */
    private List<Double> buildUniformFractions(int zones) {
        List<Double> fracs = new ArrayList<>();
        for (int z = 0; z <= zones; z++) {
            fracs.add((double) z / zones);
        }
        return fracs;
    }

    /**
     * Refine zone fractions near phase boundaries where enthalpy gradient is steep (P4).
     *
     * <p>
     * Uses a first-pass enthalpy scan on the first stream to detect zones where |dH/dT| exceeds
     * {@link #adaptiveThresholdFactor} times the average gradient. Such zones are bisected to improve resolution near
     * phase transitions.
     * </p>
     *
     * @param uniformFracs initial uniform fraction list
     * @return refined fraction list with additional points near phase boundaries
     */
    private List<Double> computeAdaptiveFractions(List<Double> uniformFracs) {
        if (streamCount < 1) {
            return uniformFracs;
        }
        // Quick enthalpy scan on first stream
        StreamInterface refStream = getInStream(0);
        double tIn = getInTemperature(0);
        double tOut = getOutTemperature(0);
        double pIn = refStream.getPressure("bara");
        double dp = (streamPressureDrops.size() > 0) ? streamPressureDrops.get(0) : 0.0;
        SystemInterface baseFluid = refStream.getFluid().clone();
        int nUniform = uniformFracs.size();
        double[] hScan = new double[nUniform];
        for (int z = 0; z < nUniform; z++) {
            double frac = uniformFracs.get(z);
            double temp = tIn + frac * (tOut - tIn);
            double pres = pIn - frac * dp;
            if (pres < 0.01) {
                pres = 0.01;
            }
            SystemInterface zf = baseFluid.clone();
            zf.setTemperature(temp, "C");
            zf.setPressure(pres, "bara");
            ThermodynamicOperations ops = new ThermodynamicOperations(zf);
            ops.TPflash();
            zf.initThermoProperties();
            hScan[z] = zf.getEnthalpy("kJ/kg");
        }
        // Compute gradients
        double[] gradients = new double[nUniform - 1];
        double avgGradient = 0.0;
        for (int z = 0; z < nUniform - 1; z++) {
            gradients[z] = Math.abs(hScan[z + 1] - hScan[z]);
            avgGradient += gradients[z];
        }
        avgGradient /= (nUniform - 1);
        // Build refined fraction list by bisecting steep zones
        List<Double> refined = new ArrayList<>();
        refined.add(uniformFracs.get(0));
        for (int z = 0; z < nUniform - 1; z++) {
            if (gradients[z] > adaptiveThresholdFactor * avgGradient && refined.size() + (nUniform - z) < maxAdaptiveZones) {
                // Insert midpoint
                double mid = (uniformFracs.get(z) + uniformFracs.get(z + 1)) / 2.0;
                refined.add(mid);
            }
            refined.add(uniformFracs.get(z + 1));
        }
        return refined;
    }

    // ════════════════════════════════════════════════════════════════════
    // P5: Manglik-Bergles offset-strip fin correlations
    // ════════════════════════════════════════════════════════════════════
    /**
     * Compute Colburn j-factor and Fanning f-factor for offset-strip fins.
     *
     * <p>
     * Manglik and Bergles (1995) correlations valid for 120 &lt; Re &lt; 10,000. Parameters are dimensionless ratios
     * derived from fin geometry.
     * </p>
     *
     * @param re Reynolds number based on hydraulic diameter
     * @param fin fin geometry
     * @return double array [j, f] where j = Colburn factor, f = Fanning friction factor
     */
    private double[] manglikBerglesOSF(double re, FinGeometry fin) {
        if (re < 1.0) {
            re = 1.0;
        }
        double s = fin.getFinPitch() - fin.getFinThickness();
        double h = fin.getFinHeight() - fin.getFinThickness();
        double t = fin.getFinThickness();
        double ls = fin.getStripLength();
        double dh = fin.getHydraulicDiameter();
        // Dimensionless ratios
        double alpha = s / h;
        double delta = t / ls;
        double gamma = t / s;
        // j-factor correlation (Manglik & Bergles 1995, Eq. 1)
        double j = 0.6522 * Math.pow(re, -0.5403) * Math.pow(alpha, -0.1541) * Math.pow(delta, 0.1499) * Math.pow(gamma, -0.0678) * Math.pow(1.0 + 5.269e-5 * Math.pow(re, 1.340) * Math.pow(alpha, 0.504) * Math.pow(delta, 0.456) * Math.pow(gamma, -1.055), 0.1);
        // f-factor correlation (Manglik & Bergles 1995, Eq. 2)
        double f = 9.6243 * Math.pow(re, -0.7422) * Math.pow(alpha, -0.1856) * Math.pow(delta, 0.3053) * Math.pow(gamma, -0.2659) * Math.pow(1.0 + 7.669e-8 * Math.pow(re, 4.429) * Math.pow(alpha, 0.920) * Math.pow(delta, 3.767) * Math.pow(gamma, 0.236), 0.1);
        return new double[] { j, f };
    }

    // ════════════════════════════════════════════════════════════════════
    // P6: Two-phase pressure drop — Lockhart-Martinelli
    // ════════════════════════════════════════════════════════════════════
    /**
     * Compute two-phase pressure drop multiplier using the Lockhart-Martinelli separated flow model.
     *
     * <p>
     * The Martinelli parameter X_tt for turbulent-turbulent flow is computed from quality, density, and viscosity ratios.
     * The two-phase multiplier phi_L squared is then evaluated using the Chisholm (1967) C-parameter correlation.
     * </p>
     *
     * @param x vapour quality (mass fraction), 0 to 1
     * @param rhoL liquid density in kg/m3
     * @param rhoG gas density in kg/m3
     * @param muL liquid viscosity in Pa s
     * @param muG gas viscosity in Pa s
     * @return two-phase multiplier phi_L squared (dimensionless, &gt;= 1.0)
     */
    private double lockhartMartinelliPhiL2(double x, double rhoL, double rhoG, double muL, double muG) {
        if (x <= 0.001 || x >= 0.999) {
            // effectively single-phase
            return 1.0;
        }
        if (rhoG < 0.01 || muG < 1e-10 || muL < 1e-10) {
            return 1.0;
        }
        // Martinelli parameter X_tt for turbulent-turbulent flow
        double xtt = Math.pow((1.0 - x) / x, 0.9) * Math.pow(rhoG / rhoL, 0.5) * Math.pow(muL / muG, 0.1);
        // Chisholm C-parameter: C = 20 for turbulent-turbulent
        double c = 20.0;
        double phiL2 = 1.0 + c / xtt + 1.0 / (xtt * xtt);
        return phiL2;
    }

    /**
     * Compute detailed pressure drop per stream using Manglik-Bergles (P5) and Lockhart-Martinelli (P6) correlations.
     *
     * @param streamDensity density at each zone boundary [stream][point] in kg/m3
     * @param streamViscosity viscosity at each zone boundary [stream][point] in Pa s
     * @param streamVapFrac vapour fraction at each zone boundary [stream][point]
     * @param massFlowKgS mass flow rate per stream in kg/s
     * @param effectiveZones number of zones used
     */
    private void computeDetailedPressureDrop(double[][] streamDensity, double[][] streamViscosity, double[][] streamVapFrac, double[] massFlowKgS, int effectiveZones) {
        computedStreamDP = new double[streamCount];
        streamJFactor = new double[streamCount];
        streamFFactor = new double[streamCount];
        for (int i = 0; i < streamCount; i++) {
            FinGeometry fin = (i < streamFinGeometry.size()) ? streamFinGeometry.get(i) : null;
            if (fin == null) {
                // No fin geometry set, skip correlation-based DP
                continue;
            }
            double dh = fin.getHydraulicDiameter();
            double sigma = fin.getSigma();
            double totalDP = 0.0;
            double jSum = 0.0;
            double fSum = 0.0;
            int nPoints = effectiveZones + 1;
            // Assume core frontal area from core geometry if available, else 1 m2
            double aFrontal = 1.0;
            if (coreGeometry.getWidth() > 0 && coreGeometry.getHeight() > 0) {
                aFrontal = coreGeometry.getWidth() * coreGeometry.getHeight();
            }
            double aFreeFlow = sigma * aFrontal;
            // kg/(m2·s)
            double massVelocity = massFlowKgS[i] / aFreeFlow;
            for (int z = 0; z < effectiveZones; z++) {
                double rho = (streamDensity[i][z] + streamDensity[i][z + 1]) / 2.0;
                double mu = (streamViscosity[i][z] + streamViscosity[i][z + 1]) / 2.0;
                if (rho < 0.01 || mu < 1e-12) {
                    continue;
                }
                double re = massVelocity * dh / mu;
                double[] jf = manglikBerglesOSF(re, fin);
                jSum += jf[0];
                fSum += jf[1];
                // Zone length
                double zoneLength = (coreGeometry.getLength() > 0) ? coreGeometry.getLength() / effectiveZones : 1.0 / effectiveZones;
                // Single-phase friction DP for this zone
                double dpZone = 2.0 * jf[1] * (zoneLength / dh) * massVelocity * massVelocity / rho;
                // Two-phase correction (P6)
                double x = (streamVapFrac[i][z] + streamVapFrac[i][z + 1]) / 2.0;
                if (x > 0.001 && x < 0.999) {
                    // Need liquid and gas properties — use simplified split
                    double rhoL = rho / (1.0 - x + 0.001);
                    // approximation for LNG conditions
                    double rhoG = rho * 0.1;
                    double muL = mu;
                    double muG = mu * 0.05;
                    double phiL2 = lockhartMartinelliPhiL2(x, rhoL, rhoG, muL, muG);
                    dpZone *= phiL2;
                }
                totalDP += dpZone;
            }
            // Pa to bar
            computedStreamDP[i] = totalDP / 1e5;
            streamJFactor[i] = jSum / effectiveZones;
            streamFFactor[i] = fSum / effectiveZones;
        }
    }

    // ════════════════════════════════════════════════════════════════════
    // P7: Dynamic cool-down transient model
    // ════════════════════════════════════════════════════════════════════
    public void runCooldownTransient(double targetTempC, double ambientTempC, int timeSteps, double totalTimeHours) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ════════════════════════════════════════════════════════════════════
    // P8: Core sizing (BAHX L × W × H)
    // ════════════════════════════════════════════════════════════════════
    public void sizeCore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ════════════════════════════════════════════════════════════════════
    // Mercury risk assessment
    // ════════════════════════════════════════════════════════════════════
    public void assessMercuryRisk(double mercuryPPB) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ════════════════════════════════════════════════════════════════════
    // Composite temperature helpers
    // ════════════════════════════════════════════════════════════════════
    /**
     * Compute mass-flow-weighted composite temperature at a given position from cold end.
     *
     * @param inletTempC inlet temperatures in deg C per stream
     * @param outletTempC outlet temperatures in deg C per stream
     * @param massFlowKgS mass flow rates in kg/s per stream
     * @param hotSide true for hot composite, false for cold composite
     * @param posFromColdEnd position index from cold end (0 to numberOfZones)
     * @return weighted average temperature in deg C
     */
    private double compositeTemp(double[] inletTempC, double[] outletTempC, double[] massFlowKgS, boolean hotSide, int posFromColdEnd) {
        double weightedSum = 0.0;
        double massSum = 0.0;
        for (int i = 0; i < streamCount; i++) {
            if (registeredIsHot.get(i) != hotSide) {
                continue;
            }
            double frac;
            if (hotSide) {
                frac = (double) (numberOfZones - posFromColdEnd) / numberOfZones;
            } else {
                frac = (double) posFromColdEnd / numberOfZones;
            }
            double temp = inletTempC[i] + frac * (outletTempC[i] - inletTempC[i]);
            weightedSum += massFlowKgS[i] * temp;
            massSum += massFlowKgS[i];
        }
        return massSum > 0.0 ? weightedSum / massSum : 0.0;
    }

    /**
     * Compute mass-flow-weighted composite temperature using pre-computed per-zone temperatures.
     *
     * <p>
     * Used with adaptive zone refinement where zone positions are non-uniform.
     * </p>
     *
     * @param streamTempC pre-computed temperatures per stream per zone point
     * @param massFlowKgS mass flow rates in kg/s per stream
     * @param hotSide true for hot composite, false for cold composite
     * @param effectiveZones total number of effective zones
     * @param posFromColdEnd position index from cold end (0 to effectiveZones)
     * @return weighted average temperature in deg C
     */
    private double compositeTempAdaptive(double[][] streamTempC, double[] massFlowKgS, boolean hotSide, int effectiveZones, int posFromColdEnd) {
        double weightedSum = 0.0;
        double massSum = 0.0;
        for (int i = 0; i < streamCount; i++) {
            if (registeredIsHot.get(i) != hotSide) {
                continue;
            }
            int zIdx;
            if (hotSide) {
                zIdx = effectiveZones - posFromColdEnd;
            } else {
                zIdx = posFromColdEnd;
            }
            weightedSum += massFlowKgS[i] * streamTempC[i][zIdx];
            massSum += massFlowKgS[i];
        }
        return massSum > 0.0 ? weightedSum / massSum : 0.0;
    }
}
