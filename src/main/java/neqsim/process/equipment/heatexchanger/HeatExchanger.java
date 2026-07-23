/*
 * HeatExchanger.java
 *
 * Created on 15. mars 2001, 14:17
 */
package neqsim.process.equipment.heatexchanger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import neqsim.process.conditionmonitor.ConditionMonitorSpecifications;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.heatexchanger.HeatExchangerMechanicalDesign;
import neqsim.process.ml.StateVector;
import neqsim.process.ml.StateVectorProvider;
import neqsim.process.util.monitor.HXResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * HeatExchanger class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class HeatExchanger extends Heater implements HeatExchangerInterface, StateVectorProvider, neqsim.process.equipment.capacity.CapacityConstrainedEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Design mode for the heat exchanger.
     *
     * @author NeqSim Development Team
     * @version 1.0
     */
    public enum DesignMode {

        /**
         * Sizing mode: given UA, compute outlet temperatures (default).
         */
        SIZING,
        /**
         * Rating mode: compute UA from geometry and fluid properties, then find outlet temperatures.
         */
        RATING
    }

    boolean setTemperature = false;

    StreamInterface[] outStream = new Stream[2];

    StreamInterface[] inStream = new Stream[2];

    SystemInterface system;

    double NTU;

    protected double temperatureOut = 0;

    protected double dT = 0.0;

    double dH = 0.0;

    private double UAvalue = 500.0;

    double duty = 0.0;

    private double hotColdDutyBalance = 1.0;

    boolean firstTime = true;

    public double guessOutTemperature = 273.15 + 130.0;

    public String guessOutTemperatureUnit = "K";

    int outStreamSpecificationNumber = 0;

    public double thermalEffectiveness = 0.0;

    private String flowArrangement = "concentric tube counterflow";

    private boolean useDeltaT = false;

    private double deltaT = 1.0;

    /**
     * Design mode: SIZING (default, uses user-supplied UA) or RATING (calculates UA).
     */
    private DesignMode designMode = DesignMode.SIZING;

    /**
     * Tube-side shell-and-tube geometry for rating mode.
     */
    private transient neqsim.process.mechanicaldesign.heatexchanger.ThermalDesignCalculator ratingCalculator;

    /**
     * Number of shell passes for LMTD correction (1 = TEMA E, 2 = TEMA F).
     */
    private int shellPasses = 1;

    /**
     * Calculated overall U value from rating mode (W/(m2*K)).
     */
    private double ratingU = 0.0;

    /**
     * Heat transfer area used in rating mode (m2).
     */
    private double ratingArea = 0.0;

    // ============ Capacity Constraint Fields ============
    /**
     * Design duty in Watts for capacity constraint.
     */
    private double designDuty = 0.0;

    /**
     * Design UA value in W/K for capacity constraint.
     */
    private double designUAValue = 0.0;

    /**
     * Minimum approach temperature in K.
     */
    private double minApproachTemperature = 5.0;

    /**
     * Maximum shell-side pressure drop in bar.
     */
    private double maxShellPressureDrop = 0.5;

    /**
     * Maximum tube-side pressure drop in bar.
     */
    private double maxTubePressureDrop = 0.5;

    /**
     * Capacity constraints map.
     */
    private java.util.Map<String, neqsim.process.equipment.capacity.CapacityConstraint> hxCapacityConstraints = new java.util.LinkedHashMap<String, neqsim.process.equipment.capacity.CapacityConstraint>();

    /**
     * Flag for HX-specific capacity analysis.
     */
    private boolean hxCapacityAnalysisEnabled = true;

    /**
     * Cached inlet stream 2 temperature for needRecalculation check.
     */
    private double lastInStream2Temperature = 0.0;

    /**
     * Cached inlet stream 2 pressure for needRecalculation check.
     */
    private double lastInStream2Pressure = 0.0;

    /**
     * Cached inlet stream 2 flow rate for needRecalculation check.
     */
    private double lastInStream2FlowRate = 0.0;

    /**
     * Cached UA value for needRecalculation check.
     */
    private double lastUAvalue = 0.0;

    /**
     * Cached inlet stream 2 composition for needRecalculation check.
     */
    private double[] lastInStream2Composition = null;

    // Dynamic simulation fields
    /**
     * Metal wall mass in kg.
     */
    private double wallMass = 0.0;

    /**
     * Metal wall specific heat capacity in J/(kg*K).
     */
    private double wallCp = 500.0;

    /**
     * Metal wall temperature in Kelvin — state variable for dynamic simulation.
     */
    private double wallTemperature = Double.NaN;

    /**
     * Shell-side fluid holdup volume in m3.
     */
    private double shellHoldupVolume = 0.0;

    /**
     * Tube-side fluid holdup volume in m3.
     */
    private double tubeHoldupVolume = 0.0;

    /**
     * Shell-side heat transfer coefficient in W/(m2*K).
     */
    private double shellSideHtc = 500.0;

    /**
     * Tube-side heat transfer coefficient in W/(m2*K).
     */
    private double tubeSideHtc = 1000.0;

    /**
     * Heat transfer area in m2 (for dynamic model).
     */
    private double heatTransferArea = 0.0;

    /**
     * Whether the dynamic heat exchanger model is enabled.
     */
    private boolean dynamicModelEnabled = false;

    /**
     * Shell-side fluid temperature in K — state variable for fluid accumulation model.
     */
    private double shellFluidTemperature = Double.NaN;

    /**
     * Tube-side fluid temperature in K — state variable for fluid accumulation model.
     */
    private double tubeFluidTemperature = Double.NaN;

    /**
     * Constructor for HeatExchanger.
     *
     * @param name name of heat exchanger
     */
    public HeatExchanger(String name) {
        super(name);
    }

    /**
     * Constructor for HeatExchanger.
     *
     * @param name name of heat exchanger
     * @param inStream1 input stream
     */
    public HeatExchanger(String name, StreamInterface inStream1) {
        this(name, inStream1, inStream1);
    }

    /**
     * Constructor for HeatExchanger.
     *
     * @param name name of heat exchanger
     * @param inStream1 input stream 1
     * @param inStream2 input stream 2
     */
    public HeatExchanger(String name, StreamInterface inStream1, StreamInterface inStream2) {
        this(name);
        this.inStream[0] = inStream1;
        this.inStream[1] = inStream2;
        outStream[0] = inStream1.clone();
        outStream[1] = inStream2.clone();
        setName(name);
    }

    public void addInStream(StreamInterface inStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFeedStream(int number, StreamInterface inStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public HeatExchangerMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdT(double dT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getInStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutStream(int streamNumber, StreamInterface outStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runSpecifiedStream(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runDeltaT(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean needRecalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Updates cached state for needRecalculation checks. Saves both HeatExchanger stream-2 state and Heater base-class
     * stream-1 state so that super.needRecalculation() returns false when inputs are unchanged.
     */
    private void updateLastState() {
        // Save stream 2 state (HeatExchanger-specific)
        if (inStream[1] != null && inStream[1].getThermoSystem() != null) {
            lastInStream2Temperature = inStream[1].getThermoSystem().getTemperature();
            lastInStream2Pressure = inStream[1].getThermoSystem().getPressure();
            lastInStream2FlowRate = inStream[1].getThermoSystem().getFlowRate("kg/hr");
        }
        lastUAvalue = UAvalue;
        // Save Heater base-class state (stream 0) so super.needRecalculation() works correctly.
        // The Heater's inStream field (not shadowed array) refers to stream 0 via the constructor.
        if (inStream[0] != null && inStream[0].getThermoSystem() != null) {
            lastTemperature = inStream[0].getThermoSystem().getTemperature();
            lastPressure = inStream[0].getThermoSystem().getPressure();
            lastFlowRate = inStream[0].getThermoSystem().getFlowRate("kg/hr");
        }
        lastDuty = getDuty();
        lastOutPressure = pressureOut;
        lastOutTemperature = temperatureOut;
        lastPressureDrop = getPressureDrop();
        // Composition tracking for both streams
        if (inStream[0] != null && inStream[0].getThermoSystem() != null) {
            lastComposition = inStream[0].getThermoSystem().getMolarComposition().clone();
        }
        if (inStream[1] != null && inStream[1].getThermoSystem() != null) {
            lastInStream2Composition = inStream[1].getThermoSystem().getMolarComposition().clone();
        }
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getUAvalue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUAvalue(double UAvalue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGuessOutTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGuessOutTemperature(double guessOutTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGuessOutTemperature(double guessOutTemperature, String unit) {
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
    public void runConditionAnalysis(ProcessEquipmentInterface refExchanger) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runConditionAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThermalEffectiveness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThermalEffectiveness(double thermalEffectiveness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFlowArrangement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowArrangement(String flowArrangement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DesignMode getDesignMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Updates the rating calculator with current stream fluid properties. Extracts density, viscosity, Cp, and thermal
     * conductivity from both inlet streams.
     */
    private void updateRatingCalculatorFromStreams() {
        if (ratingCalculator == null) {
            return;
        }
        // Tube-side properties from stream 0 (process side)
        try {
            SystemInterface tubeFluid = inStream[0].getThermoSystem();
            tubeFluid.initProperties();
            double tubeDensity = tubeFluid.getDensity("kg/m3");
            double tubeViscosity = tubeFluid.getViscosity("kg/msec");
            double tubeCp = tubeFluid.getCp("J/kgK");
            double tubeConductivity = tubeFluid.getThermalConductivity("W/mK");
            double tubeMassFlow = tubeFluid.getFlowRate("kg/sec");
            boolean heating = outStream[0].getTemperature() > inStream[0].getTemperature();
            ratingCalculator.setTubeSideFluid(tubeDensity, tubeViscosity, tubeCp, tubeConductivity, tubeMassFlow, heating);
        } catch (Exception ex) {
            // Use defaults if property extraction fails
        }
        // Shell-side properties from stream 1 (utility side)
        try {
            SystemInterface shellFluid = inStream[1].getThermoSystem();
            shellFluid.initProperties();
            double shellDensity = shellFluid.getDensity("kg/m3");
            double shellViscosity = shellFluid.getViscosity("kg/msec");
            double shellCp = shellFluid.getCp("J/kgK");
            double shellConductivity = shellFluid.getThermalConductivity("W/mK");
            double shellMassFlow = shellFluid.getFlowRate("kg/sec");
            ratingCalculator.setShellSideFluid(shellDensity, shellViscosity, shellCp, shellConductivity, shellMassFlow);
        } catch (Exception ex) {
            // Use defaults if property extraction fails
        }
    }

    public void setDesignMode(DesignMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public neqsim.process.mechanicaldesign.heatexchanger.ThermalDesignCalculator getRatingCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatingCalculator(neqsim.process.mechanicaldesign.heatexchanger.ThermalDesignCalculator calculator) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRatingArea(double area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatingArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRatingU() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellPasses(int shellPasses) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getShellPasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcThermalEffectivenes(double NTU, double Cr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHotColdDutyBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHotColdDutyBalance(double hotColdDutyBalance) {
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

    // ============================================================================
    // AutoSizeable Implementation (overrides Heater methods for two-stream HX)
    // ============================================================================
    @Override
    public void autoSize(double safetyFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void setAutoSized(boolean autoSized) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Internal auto-sized flag for heat exchanger.
     */
    private boolean hxAutoSized = false;

    @Override
    public boolean isAutoSized() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getSizingReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseDeltaT(boolean useDeltaT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeltaT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDeltaT(double deltaT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StateVector getStateVector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Builder builder(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // CapacityConstrainedEquipment Implementation
    // ============================================================================
    public void setDesignDuty(double duty) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignUAValue(double uaValue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignUAValue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinApproachTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinApproachTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxShellPressureDrop(double pressureDrop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTubePressureDrop(double pressureDrop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getApproachTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Initialize heat exchanger specific capacity constraints.
     */
    private void initializeHxCapacityConstraints() {
        hxCapacityConstraints.clear();
        // Duty utilization constraint
        if (designDuty > 0) {
            neqsim.process.equipment.capacity.CapacityConstraint dutyConstraint = new neqsim.process.equipment.capacity.CapacityConstraint("dutyUtilization", "W", neqsim.process.equipment.capacity.CapacityConstraint.ConstraintType.DESIGN);
            dutyConstraint.setDesignValue(designDuty);
            dutyConstraint.setDescription("Heat duty utilization");
            dutyConstraint.setValueSupplier(() -> Math.abs(this.duty));
            hxCapacityConstraints.put("dutyUtilization", dutyConstraint);
        }
        // UA utilization constraint
        if (designUAValue > 0) {
            neqsim.process.equipment.capacity.CapacityConstraint uaConstraint = new neqsim.process.equipment.capacity.CapacityConstraint("uaUtilization", "W/K", neqsim.process.equipment.capacity.CapacityConstraint.ConstraintType.SOFT);
            uaConstraint.setDesignValue(designUAValue);
            uaConstraint.setDescription("UA value utilization");
            uaConstraint.setValueSupplier(() -> this.UAvalue);
            hxCapacityConstraints.put("uaUtilization", uaConstraint);
        }
        // Approach temperature constraint (inverse - we want to be above minimum)
        if (minApproachTemperature > 0) {
            neqsim.process.equipment.capacity.CapacityConstraint approachConstraint = new neqsim.process.equipment.capacity.CapacityConstraint("approachTemperature", "K", neqsim.process.equipment.capacity.CapacityConstraint.ConstraintType.SOFT);
            approachConstraint.setDesignValue(minApproachTemperature);
            approachConstraint.setDescription("Minimum temperature approach");
            // Utilization is inverted: approaches 100% as we get close to minimum
            approachConstraint.setValueSupplier(() -> {
                double approach = getApproachTemperature();
                return approach > 0 ? minApproachTemperature / approach : 1.0;
            });
            hxCapacityConstraints.put("approachTemperature", approachConstraint);
        }
    }

    @Override
    public boolean isCapacityAnalysisEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setCapacityAnalysisEnabled(boolean enabled) {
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

    // ============ Dynamic Simulation Getters/Setters ============
    public double getWallMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWallMass(double wallMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWallCp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWallCp(double wallCp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWallTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWallTemperature(double wallTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShellHoldupVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellHoldupVolume(double shellHoldupVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTubeHoldupVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeHoldupVolume(double tubeHoldupVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShellSideHtc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellSideHtc(double shellSideHtc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTubeSideHtc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubeSideHtc(double tubeSideHtc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatTransferArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatTransferArea(double heatTransferArea) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDynamicModelEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDynamicModelEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder class for constructing HeatExchanger instances with a fluent API.
     *
     * <p>
     * Provides a readable and maintainable way to construct heat exchangers with hot and cold stream configurations,
     * thermal specifications, and flow arrangements.
     * </p>
     *
     * @author NeqSim
     * @version 1.0
     */
    public static class Builder {

        private final String name;

        private StreamInterface hotStream = null;

        private StreamInterface coldStream = null;

        private double uaValue = 500.0;

        private double thermalEffectiveness = -1.0;

        private double deltaT = -1.0;

        private double outTemperature = -1.0;

        private String outTemperatureUnit = "K";

        private int outStreamSpecificationNumber = -1;

        private String flowArrangement = "concentric tube counterflow";

        private double guessOutTemperature = 273.15 + 130.0;

        private String guessOutTemperatureUnit = "K";

        /**
         * Creates a new Builder with the specified heat exchanger name.
         *
         * @param name the name of the heat exchanger
         */
        public Builder(String name) {
            this.name = name;
        }

        public Builder hotStream(StreamInterface stream) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder coldStream(StreamInterface stream) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder UAvalue(double ua) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder thermalEffectiveness(double effectiveness) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder deltaT(double deltaT) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder outTemperature(double temperature, String unit, int streamNumber) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder flowArrangement(String arrangement) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder guessOutTemperature(double temperature, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public HeatExchanger build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
