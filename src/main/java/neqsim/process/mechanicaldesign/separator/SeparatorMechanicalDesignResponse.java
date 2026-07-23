package neqsim.process.mechanicaldesign.separator;

import neqsim.process.mechanicaldesign.MechanicalDesignResponse;

/**
 * Response class for separator mechanical design JSON export.
 *
 * <p>
 * Extends {@link MechanicalDesignResponse} with separator-specific parameters including vessel sizing, internals, and
 * process design data per API 12J and ASME VIII.
 * </p>
 *
 * @author esol
 * @version 1.0
 */
public class SeparatorMechanicalDesignResponse extends MechanicalDesignResponse {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    // ============================================================================
    // Separator-Specific Parameters
    // ============================================================================
    /**
     * Separator orientation (horizontal, vertical).
     */
    private String orientation;

    /**
     * Separator type (two-phase, three-phase, test separator).
     */
    private String separatorType;

    /**
     * Gas load factor (K-factor).
     */
    private double gasLoadFactor;

    /**
     * Volumetric design safety factor.
     */
    private double volumeSafetyFactor;

    /**
     * Liquid level fraction (Fg).
     */
    private double liquidLevelFraction;

    /**
     * Liquid retention time [s].
     */
    private double retentionTime;

    /**
     * Demister type (wire mesh, vane, cyclone).
     */
    private String demisterType;

    /**
     * Demister efficiency.
     */
    private double demisterEfficiency;

    /**
     * Number of inlet nozzles.
     */
    private int numberOfInletNozzles;

    /**
     * Inlet nozzle diameter [mm].
     */
    private double inletNozzleDiameter;

    /**
     * Gas outlet nozzle diameter [mm].
     */
    private double gasOutletNozzleDiameter;

    /**
     * Liquid outlet nozzle diameter [mm].
     */
    private double liquidOutletNozzleDiameter;

    /**
     * Water outlet nozzle diameter (for 3-phase) [mm].
     */
    private double waterOutletNozzleDiameter;

    /**
     * Head type (hemispherical, 2:1 ellipsoidal, torispherical).
     */
    private String headType;

    /**
     * Head thickness [mm].
     */
    private double headThickness;

    /**
     * Shell course thickness [mm].
     */
    private double shellThickness;

    /**
     * Design code (ASME VIII Div 1, Div 2).
     */
    private String designCode;

    /**
     * Gas design velocity [m/s].
     */
    private double gasDesignVelocity;

    /**
     * Actual gas velocity [m/s].
     */
    private double actualGasVelocity;

    /**
     * Allowable gas velocity [m/s].
     */
    private double allowableGasVelocity;

    /**
     * Design gas flow [Am³/h].
     */
    private double designGasFlow;

    /**
     * Design liquid flow [m³/h].
     */
    private double designLiquidFlow;

    /**
     * Design water flow (for 3-phase) [m³/h].
     */
    private double designWaterFlow;

    /**
     * Normal liquid level [m].
     */
    private double normalLiquidLevel;

    /**
     * High liquid level [m].
     */
    private double highLiquidLevel;

    /**
     * Low liquid level [m].
     */
    private double lowLiquidLevel;

    /**
     * Oil-water interface level (for 3-phase) [m].
     */
    private double interfaceLevel;

    /**
     * Liquid surge volume [m³].
     */
    private double surgeVolume;

    /**
     * Liquid holdup volume [m³].
     */
    private double holdupVolume;

    /**
     * Empty vessel weight [kg].
     */
    private double emptyVesselWeight;

    /**
     * Operating liquid volume [m³].
     */
    private double operatingLiquidVolume;

    /**
     * Liquid density [kg/m³].
     */
    private double liquidDensity;

    /**
     * Gas density [kg/m³].
     */
    private double gasDensity;

    // ============================================================================
    // Liquid Level Design Parameters (added January 2026)
    // ============================================================================
    /**
     * Effective length for liquid separation [m].
     */
    private double effectiveLengthLiquid;

    /**
     * Effective length for gas separation [m].
     */
    private double effectiveLengthGas;

    // ============================================================================
    // Process Design Parameters (added for TR3500 compliance)
    // ============================================================================
    /**
     * Foam allowance factor.
     */
    private double foamAllowanceFactor;

    /**
     * Design droplet diameter for gas-liquid separation [um].
     */
    private double dropletDiameterGasLiquid;

    /**
     * Design droplet diameter for liquid-liquid separation [um].
     */
    private double dropletDiameterLiquidLiquid;

    /**
     * Design pressure margin factor.
     */
    private double designPressureMarginFactor;

    /**
     * Design temperature margin [C].
     */
    private double designTemperatureMarginC;

    /**
     * Maximum gas velocity [m/s].
     */
    private double maxGasVelocity;

    /**
     * Maximum liquid velocity [m/s].
     */
    private double maxLiquidVelocity;

    /**
     * Demister pressure drop [mbar].
     */
    private double demisterPressureDrop;

    /**
     * Demister void fraction.
     */
    private double demisterVoidFraction;

    /**
     * Minimum oil retention time [min].
     */
    private double minOilRetentionTime;

    /**
     * Minimum water retention time [min].
     */
    private double minWaterRetentionTime;

    // ============================================================================
    // Liquid Level Design Parameters (added January 2026)
    // ============================================================================
    /**
     * High-High Liquid Level fraction of ID.
     */
    private double hhllFraction;

    /**
     * High Liquid Level fraction of ID.
     */
    private double hllFraction;

    /**
     * Normal Liquid Level fraction of ID.
     */
    private double nllFraction;

    /**
     * Low Liquid Level fraction of ID.
     */
    private double lllFraction;

    /**
     * Weir height fraction of ID.
     */
    private double weirFraction;

    /**
     * High Interface Level fraction of ID.
     */
    private double hilFraction;

    /**
     * Normal Interface Level fraction of ID.
     */
    private double nilFraction;

    /**
     * Low Interface Level fraction of ID.
     */
    private double lilFraction;

    // ============================================================================
    // Entrainment Performance Results
    // ============================================================================
    /**
     * Whether detailed entrainment calculation was used.
     */
    private boolean detailedEntrainmentUsed;

    /**
     * Oil-in-gas entrainment fraction [0-1].
     */
    private double oilInGasFraction;

    /**
     * Water-in-gas entrainment fraction [0-1].
     */
    private double waterInGasFraction;

    /**
     * Gas-in-oil carry-under fraction [0-1].
     */
    private double gasInOilFraction;

    /**
     * Gas-in-water carry-under fraction [0-1].
     */
    private double gasInWaterFraction;

    /**
     * Oil-in-water entrainment fraction [0-1].
     */
    private double oilInWaterFraction;

    /**
     * Water-in-oil entrainment fraction [0-1].
     */
    private double waterInOilFraction;

    /**
     * Overall gas-liquid separation efficiency [0-1].
     */
    private double overallGasLiquidEfficiency;

    /**
     * Mist eliminator efficiency [0-1].
     */
    private double mistEliminatorEfficiency;

    /**
     * K-factor utilization (actual/design) [0-1].
     */
    private double kFactorUtilization;

    /**
     * Whether the mist eliminator is flooded.
     */
    private boolean mistEliminatorFlooded;

    /**
     * Liquid-in-gas calibration factor.
     */
    private double liquidInGasCalibrationFactor = 1.0;

    /**
     * Gas carry-under calibration factor.
     */
    private double gasCarryUnderCalibrationFactor = 1.0;

    /**
     * Liquid-liquid calibration factor.
     */
    private double liquidLiquidCalibrationFactor = 1.0;

    /**
     * Detailed entrainment JSON (transient, not serialized in response).
     */
    private transient String entrainmentDetailJson;

    /**
     * High-High Liquid Level [m].
     */
    private double hhll;

    /**
     * High Liquid Level [m] - duplicate for explicit naming.
     */
    private double hll;

    /**
     * Normal Liquid Level [m] - duplicate for explicit naming.
     */
    private double nll;

    /**
     * Low Liquid Level [m] - duplicate for explicit naming.
     */
    private double lll;

    /**
     * Weir height [m].
     */
    private double weirHeight;

    /**
     * High Interface Level [m].
     */
    private double hil;

    /**
     * Normal Interface Level [m].
     */
    private double nil;

    /**
     * Low Interface Level [m].
     */
    private double lil;

    // ============================================================================
    // Constructors
    // ============================================================================
    /**
     * Default constructor.
     */
    public SeparatorMechanicalDesignResponse() {
        setEquipmentType("Separator");
        setDesignStandard("ASME VIII / API 12J");
    }

    /**
     * Constructor from SeparatorMechanicalDesign.
     *
     * @param mecDesign the separator mechanical design
     */
    public SeparatorMechanicalDesignResponse(SeparatorMechanicalDesign mecDesign) {
        super(mecDesign);
        setEquipmentType("Separator");
        setDesignStandard("ASME VIII / API 12J");
        populateFromSeparatorDesign(mecDesign);
    }

    public void populateFromSeparatorDesign(SeparatorMechanicalDesign mecDesign) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Getters and Setters
    // ============================================================================
    public String getOrientation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOrientation(String orientation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSeparatorType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSeparatorType(String separatorType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasLoadFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasLoadFactor(double gasLoadFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolumeSafetyFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVolumeSafetyFactor(double volumeSafetyFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidLevelFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidLevelFraction(double liquidLevelFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRetentionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRetentionTime(double retentionTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDemisterType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDemisterType(String demisterType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDemisterEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDemisterEfficiency(double demisterEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfInletNozzles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfInletNozzles(int numberOfInletNozzles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletNozzleDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletNozzleDiameter(double inletNozzleDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasOutletNozzleDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasOutletNozzleDiameter(double gasOutletNozzleDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidOutletNozzleDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidOutletNozzleDiameter(double liquidOutletNozzleDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterOutletNozzleDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterOutletNozzleDiameter(double waterOutletNozzleDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getHeadType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeadType(String headType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeadThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeadThickness(double headThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getShellThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setShellThickness(double shellThickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDesignCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignCode(String designCode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasDesignVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasDesignVelocity(double gasDesignVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualGasVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActualGasVelocity(double actualGasVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAllowableGasVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAllowableGasVelocity(double allowableGasVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignGasFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignGasFlow(double designGasFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignLiquidFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignLiquidFlow(double designLiquidFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignWaterFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignWaterFlow(double designWaterFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNormalLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNormalLiquidLevel(double normalLiquidLevel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHighLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHighLiquidLevel(double highLiquidLevel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLowLiquidLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLowLiquidLevel(double lowLiquidLevel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInterfaceLevel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInterfaceLevel(double interfaceLevel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSurgeVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurgeVolume(double surgeVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHoldupVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHoldupVolume(double holdupVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEmptyVesselWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEmptyVesselWeight(double emptyVesselWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOperatingLiquidVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOperatingLiquidVolume(double operatingLiquidVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLiquidDensity(double liquidDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasDensity(double gasDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Getters and Setters for Process Design Parameters
    // ============================================================================
    public double getFoamAllowanceFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFoamAllowanceFactor(double foamAllowanceFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDropletDiameterGasLiquid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDropletDiameterGasLiquid(double dropletDiameterGasLiquid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDropletDiameterLiquidLiquid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDropletDiameterLiquidLiquid(double dropletDiameterLiquidLiquid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignPressureMarginFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignPressureMarginFactor(double designPressureMarginFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDesignTemperatureMarginC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignTemperatureMarginC(double designTemperatureMarginC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxGasVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxGasVelocity(double maxGasVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxLiquidVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxLiquidVelocity(double maxLiquidVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDemisterPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDemisterPressureDrop(double demisterPressureDrop) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDemisterVoidFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDemisterVoidFraction(double demisterVoidFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinOilRetentionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinOilRetentionTime(double minOilRetentionTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinWaterRetentionTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinWaterRetentionTime(double minWaterRetentionTime) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================================
    // Getters for Entrainment Performance Results
    // ============================================================================
    public boolean isDetailedEntrainmentUsed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilInGasFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterInGasFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasInOilFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasInWaterFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilInWaterFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterInOilFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallGasLiquidEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMistEliminatorEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKFactorUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMistEliminatorFlooded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidInGasCalibrationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasCarryUnderCalibrationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidLiquidCalibrationFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEntrainmentDetailJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
