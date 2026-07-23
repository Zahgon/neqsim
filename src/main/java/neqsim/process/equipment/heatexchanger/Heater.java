/*
 * Heater.java
 *
 * Created on 15. mars 2001, 14:17
 */
package neqsim.process.equipment.heatexchanger;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.design.AutoSizeable;
import neqsim.process.electricaldesign.heatexchanger.HeatExchangerElectricalDesign;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.instrumentdesign.heatexchanger.HeatExchangerInstrumentDesign;
import neqsim.process.mechanicaldesign.heatexchanger.HeatExchangerMechanicalDesign;
import neqsim.process.util.monitor.HeaterResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Heater class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Heater extends TwoPortEquipment implements HeaterInterface, neqsim.process.equipment.capacity.CapacityConstrainedEquipment, AutoSizeable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Heater.class);

    boolean setTemperature = false;

    boolean setOutPressure = false;

    SystemInterface system;

    protected double temperatureOut = 0;

    protected double dT = 0.0;

    protected double pressureOut = 0;

    private boolean setEnergyInput = false;

    private double energyInput = 0.0;

    private double pressureDrop = 0.0;

    private String temperatureUnit = "K";

    private String pressureUnit = "bara";

    double coolingMediumTemperature = 278.15;

    // Design temperature limits for capacity constraint checking
    /**
     * Maximum outlet temperature limit in Kelvin. Double.MAX_VALUE means no limit.
     */
    private double maxOutletTemperatureLimit = Double.MAX_VALUE;

    /**
     * Minimum outlet temperature limit in Kelvin. 0.0 means no limit.
     */
    private double minOutletTemperatureLimit = 0.0;

    /**
     * Unit for temperature limits (for display/reporting purposes).
     */
    private String temperatureLimitUnit = "K";

    // Results from previous calculation
    protected double lastTemperature = 0.0;

    protected double lastPressure = 0.0;

    protected double lastFlowRate = 0.0;

    protected double lastOutPressure = 0.0;

    protected double lastOutTemperature = 0.0;

    protected double lastDuty = 0.0;

    protected double lastPressureDrop = 0.0;

    protected double[] lastComposition = null;

    protected transient HeatExchangerMechanicalDesign mechanicalDesign;

    HeatExchangerElectricalDesign electricalDesign;

    HeatExchangerInstrumentDesign instrumentDesign;

    private UtilityStreamSpecification utilitySpecification = new UtilityStreamSpecification();

    /**
     * Constructor for Heater.
     *
     * @param name name of heater
     */
    public Heater(String name) {
        super(name);
    }

    /**
     * Constructor for Heater.
     *
     * @param name a {@link java.lang.String} object
     * @param inStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public Heater(String name, StreamInterface inStream) {
        super(name);
        this.inStream = inStream;
        system = inStream.getThermoSystem().clone();
        outStream = new Stream("outStream", system);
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
    public HeatExchangerElectricalDesign getElectricalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initElectricalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public HeatExchangerInstrumentDesign getInstrumentDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initInstrumentDesign() {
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

    public UtilityStreamSpecification getUtilitySpecification() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUtilitySpecification(UtilityStreamSpecification specification) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUtilitySupplyTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUtilityReturnTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUtilityApproachTemperature(double approach, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUtilityHeatCapacityRate(double heatCapacityRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUtilityOverallHeatTransferCoefficient(double u) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setdT(double dT) {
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

    public boolean hasOutletPressureSpecification() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecifiedOutletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSpecifiedOutletPressureUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Set the outlet temperature of the heater.
     *
     * @param temperature Temperature in Kelvin
     * @deprecated use {@link #setOutletTemperature(double)} instead
     */
    @Override
    @Deprecated
    public void setOutTemperature(double temperature) {
        setOutletTemperature(temperature);
    }

    @Override
    public void setOutletTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutTP(double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean needRecalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnergyInput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Map<String, Map<String, Object>> getEquipmentState(String temperatureUnit, String pressureUnit, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnergyInput(double energyInput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDuty(double energyInput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxDesignDuty(double maxDuty) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxDesignDuty(double maxDuty, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxDesignDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxDesignDuty(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Temperature Limit Methods
    // ============================================================================
    public void setMaxOutletTemperature(double maxTemp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxOutletTemperature(double maxTemp, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxOutletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxOutletTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinOutletTemperature(double minTemp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinOutletTemperature(double minTemp, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinOutletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinOutletTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMaxOutletTemperatureLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMinOutletTemperatureLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSetEnergyInput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSetEnergyInput(boolean setEnergyInput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureDrop(double pressureDrop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Setter for the field <code>outStream</code>.
     *
     * @param outStream the outStream to set
     */
    @Deprecated
    public void setOutStream(StreamInterface outStream) {
        setOutletStream(outStream);
    }

    @Override
    public double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExergyChange(String unit, double surroundingTemperature) {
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
    // AutoSizeable Implementation
    // ============================================================================
    /**
     * Flag indicating if heater has been auto-sized.
     */
    private boolean autoSized = false;

    /**
     * Minimum default design duty in Watts when current duty is zero.
     */
    // 100 kW
    private static final double MIN_DEFAULT_DESIGN_DUTY = 100000.0;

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
}
