package neqsim.process.equipment.tank;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.design.AutoSizeable;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.capacity.CapacityConstrainedEquipment;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.tank.TankMechanicalDesign;
import neqsim.process.util.monitor.TankResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Tank class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Tank extends ProcessEquipmentBaseClass implements AutoSizeable, CapacityConstrainedEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Tank.class);

    /**
     * Mechanical design for the tank.
     */
    private TankMechanicalDesign mechanicalDesign;

    /**
     * Whether tank has been auto-sized.
     */
    private boolean autoSized = false;

    /**
     * Design liquid level (fraction).
     */
    private double designLiquidLevel = 0.5;

    /**
     * Design liquid residence time (seconds).
     */
    private double designResidenceTime = 300.0;

    /**
     * Design volume (m3).
     */
    private double designVolume = 0.0;

    /**
     * Minimum residence time allowed (seconds).
     */
    private double minResidenceTime = 60.0;

    /**
     * Maximum liquid level allowed (fraction).
     */
    private double maxLiquidLevel = 0.9;

    /**
     * Minimum liquid level allowed (fraction).
     */
    private double minLiquidLevel = 0.1;

    /**
     * Tank capacity constraints map.
     */
    private java.util.Map<String, neqsim.process.equipment.capacity.CapacityConstraint> tankCapacityConstraints = new java.util.LinkedHashMap<String, neqsim.process.equipment.capacity.CapacityConstraint>();

    /**
     * Whether capacity analysis is enabled.
     */
    private boolean tankCapacityAnalysisEnabled = false;

    SystemInterface thermoSystem;

    SystemInterface gasSystem;

    SystemInterface waterSystem;

    SystemInterface liquidSystem;

    SystemInterface thermoSystemCloned;

    Stream gasOutStream;

    Stream liquidOutStream;

    private int numberOfInputStreams = 0;

    Mixer inletStreamMixer = new Mixer("Separator Inlet Stream Mixer");

    private double efficiency = 1.0;

    private double liquidCarryoverFraction = 0.0;

    private double gasCarryunderFraction = 0.0;

    private double volume = 136000.0;

    double steelWallTemperature = 298.15;

    double steelWallMass = 1840.0 * 1000.0;

    double steelWallArea = 15613.0;

    double heatTransferNumber = 5.0;

    double steelCp = 450.0;

    double separatorLength = 40.0;

    double separatorDiameter = 60.0;

    double liquidVolume = 235.0;

    double gasVolume = 15.0;

    private double liquidLevel = liquidVolume / (liquidVolume + gasVolume);

    /**
     * Constructor for Tank.
     *
     * @param name name of tank
     */
    public Tank(String name) {
        super(name);
        setCalculateSteadyState(true);
        initMechanicalDesign();
    }

    /**
     * Constructor for Tank.
     *
     * @param name a {@link java.lang.String} object
     * @param inletStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public Tank(String name, StreamInterface inletStream) {
        this(name);
        setInletStream(inletStream);
    }

    @Override
    public TankMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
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
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutComposition(SystemInterface thermoSystem) {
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

    public double getLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVolume(double volume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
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
    public neqsim.util.validation.ValidationResult validateSetup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // AutoSizeable Implementation
    // ============================================================================
    @Override
    public void autoSize(double safetyFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void autoSize(String companyStandard, String trDocument) {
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
     * Initialize tank capacity constraints.
     */
    private void initializeTankCapacityConstraints() {
        tankCapacityConstraints.clear();
        // Liquid level constraint
        neqsim.process.equipment.capacity.CapacityConstraint levelConstraint = new neqsim.process.equipment.capacity.CapacityConstraint("liquidLevel", "-", neqsim.process.equipment.capacity.CapacityConstraint.ConstraintType.HARD);
        levelConstraint.setDesignValue(designLiquidLevel);
        levelConstraint.setMinValue(minLiquidLevel);
        levelConstraint.setMaxValue(maxLiquidLevel);
        levelConstraint.setUnit("-");
        levelConstraint.setDescription("Liquid level fraction (0-1)");
        levelConstraint.setValueSupplier(this::getLiquidLevel);
        tankCapacityConstraints.put("liquidLevel", levelConstraint);
        // Residence time constraint
        neqsim.process.equipment.capacity.CapacityConstraint residenceConstraint = new neqsim.process.equipment.capacity.CapacityConstraint("residenceTime", "s", neqsim.process.equipment.capacity.CapacityConstraint.ConstraintType.SOFT);
        residenceConstraint.setDesignValue(designResidenceTime);
        residenceConstraint.setMinValue(minResidenceTime);
        residenceConstraint.setUnit("s");
        residenceConstraint.setDescription("Liquid residence time");
        residenceConstraint.setValueSupplier(() -> {
            if (liquidSystem != null) {
                double liquidFlowRate = liquidSystem.getFlowRate("m3/hr") / 3600.0;
                return liquidFlowRate > 0 ? liquidVolume / liquidFlowRate : Double.MAX_VALUE;
            }
            return Double.MAX_VALUE;
        });
        tankCapacityConstraints.put("residenceTime", residenceConstraint);
        // Volume utilization constraint
        if (designVolume > 0) {
            neqsim.process.equipment.capacity.CapacityConstraint volumeConstraint = new neqsim.process.equipment.capacity.CapacityConstraint("volumeUtilization", "m3", neqsim.process.equipment.capacity.CapacityConstraint.ConstraintType.SOFT);
            volumeConstraint.setDesignValue(designVolume);
            volumeConstraint.setMaxValue(designVolume);
            volumeConstraint.setUnit("m3");
            volumeConstraint.setDescription("Volume utilization vs design");
            volumeConstraint.setValueSupplier(() -> liquidVolume + gasVolume);
            tankCapacityConstraints.put("volumeUtilization", volumeConstraint);
        }
    }

    public void setDesignLiquidLevel(double level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignResidenceTime(double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignResidenceTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinResidenceTime(double time) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinResidenceTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxLiquidLevel(double level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinLiquidLevel(double level) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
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
}
