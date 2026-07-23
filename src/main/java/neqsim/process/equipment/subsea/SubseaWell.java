package neqsim.process.equipment.subsea;

import java.util.ArrayList;
import java.util.UUID;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.pipeline.AdiabaticTwoPhasePipe;
import neqsim.process.equipment.reservoir.SimpleReservoir;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.util.Adjuster;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.process.mechanicaldesign.subsea.WellCostEstimator.WellLocationType;
import neqsim.process.mechanicaldesign.subsea.WellMechanicalDesign;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Subsea well equipment class.
 *
 * <p>
 * Represents a subsea well including wellbore, casing, tubing and completion. The well uses an internal
 * {@link AdiabaticTwoPhasePipe} to model tubing flow performance (VLP), and provides well design properties for
 * mechanical design and cost estimation.
 * </p>
 *
 * <h2>Well Types</h2>
 * <ul>
 * <li><b>OIL_PRODUCER</b> - Oil production well</li>
 * <li><b>GAS_PRODUCER</b> - Gas production well</li>
 * <li><b>WATER_INJECTOR</b> - Water injection well</li>
 * <li><b>GAS_INJECTOR</b> - Gas injection well</li>
 * <li><b>OBSERVATION</b> - Observation/monitoring well</li>
 * </ul>
 *
 * <h2>Completion Types</h2>
 * <ul>
 * <li><b>CASED_PERFORATED</b> - Standard cased and perforated completion</li>
 * <li><b>OPEN_HOLE</b> - Open hole completion with screens or gravel pack</li>
 * <li><b>GRAVEL_PACK</b> - Gravel pack completion for sand control</li>
 * <li><b>ICD</b> - Inflow control device completion</li>
 * <li><b>AICD</b> - Autonomous inflow control device (water/gas shut-off)</li>
 * <li><b>MULTI_ZONE</b> - Multi-zone intelligent completion</li>
 * </ul>
 *
 * <h2>Design Standards</h2>
 * <ul>
 * <li>NORSOK D-010 - Well Integrity in Drilling and Well Operations</li>
 * <li>API 5CT - Casing and Tubing</li>
 * <li>ISO 11960 - Steel Pipes for Use as Casing or Tubing</li>
 * <li>API RP 90 - Annular Casing Pressure Management</li>
 * </ul>
 *
 * <h2>Usage Example</h2>
 *
 * <pre>{@code
 * SubseaWell well = new SubseaWell("Producer-1", reservoirStream);
 * well.setWellType(SubseaWell.WellType.OIL_PRODUCER);
 * well.setMeasuredDepth(3800.0);
 * well.setTrueVerticalDepth(3200.0);
 * well.setWaterDepth(350.0);
 * well.setCompletionType(SubseaWell.CompletionType.CASED_PERFORATED);
 * well.setTubingDiameter(0.1397); // 5.5 inch
 * well.getPipeline().setDiameter(0.1397);
 * well.getPipeline().setLength(3800.0);
 * well.run();
 *
 * // Mechanical design and cost
 * well.initMechanicalDesign();
 * WellMechanicalDesign design = (WellMechanicalDesign) well.getMechanicalDesign();
 * design.calcDesign();
 * design.calculateCostEstimate();
 * String report = design.toJson();
 * }</pre>
 *
 * @author asmund
 * @version 2.0
 * @see WellMechanicalDesign
 * @see SubseaTree
 */
public class SubseaWell extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001;

    /**
     * Well type classification.
     */
    public enum WellType {

        /**
         * Oil production well.
         */
        OIL_PRODUCER("Oil Producer"),
        /**
         * Gas production well.
         */
        GAS_PRODUCER("Gas Producer"),
        /**
         * Water injection well.
         */
        WATER_INJECTOR("Water Injector"),
        /**
         * Gas injection well.
         */
        GAS_INJECTOR("Gas Injector"),
        /**
         * Observation/monitoring well.
         */
        OBSERVATION("Observation");

        private final String displayName;

        WellType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Completion type.
     */
    public enum CompletionType {

        /**
         * Cased and perforated.
         */
        CASED_PERFORATED("Cased & Perforated"),
        /**
         * Open hole with screens.
         */
        OPEN_HOLE("Open Hole"),
        /**
         * Gravel pack for sand control.
         */
        GRAVEL_PACK("Gravel Pack"),
        /**
         * Inflow control devices.
         */
        ICD("ICD"),
        /**
         * Autonomous inflow control devices.
         */
        AICD("AICD"),
        /**
         * Multi-zone intelligent completion.
         */
        MULTI_ZONE("Multi-Zone");

        private final String displayName;

        CompletionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Rig type used for drilling.
     */
    public enum RigType {

        /**
         * Semi-submersible drilling rig.
         */
        SEMI_SUBMERSIBLE("Semi-Submersible"),
        /**
         * Drillship.
         */
        DRILLSHIP("Drillship"),
        /**
         * Jack-up rig.
         */
        JACK_UP("Jack-Up"),
        /**
         * Platform rig (from fixed facility).
         */
        PLATFORM_RIG("Platform Rig");

        private final String displayName;

        RigType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // ============ Well Geometry ============
    /**
     * Height (elevation change) in meters.
     */
    public double height = 1000.0;

    /**
     * Well length (measured depth of tubing) in meters.
     */
    public double length = 1200.0;

    /**
     * Measured depth (MD) of the well in meters.
     */
    private double measuredDepth = 3800.0;

    /**
     * True vertical depth (TVD) in meters.
     */
    private double trueVerticalDepth = 3200.0;

    /**
     * Water depth at wellhead in meters.
     */
    private double waterDepth = 350.0;

    /**
     * Kick-off point depth in meters MD.
     */
    private double kickOffPoint = 1500.0;

    /**
     * Maximum inclination angle in degrees.
     */
    private double maxInclination = 45.0;

    // ============ Well Classification ============
    /**
     * Well type.
     */
    private WellType wellType = WellType.OIL_PRODUCER;

    /**
     * Completion type.
     */
    private CompletionType completionType = CompletionType.CASED_PERFORATED;

    /**
     * Rig type.
     */
    private RigType rigType = RigType.SEMI_SUBMERSIBLE;

    /**
     * Well location and tree installation basis for cost estimates.
     */
    private WellLocationType wellLocationType = WellLocationType.SUBSEA_WET_TREE;

    // ============ Casing Program ============
    /**
     * Conductor casing OD in inches.
     */
    private double conductorOD = 30.0;

    /**
     * Conductor casing depth in meters MD.
     */
    private double conductorDepth = 100.0;

    /**
     * Surface casing OD in inches.
     */
    private double surfaceCasingOD = 20.0;

    /**
     * Surface casing depth in meters MD.
     */
    private double surfaceCasingDepth = 800.0;

    /**
     * Intermediate casing OD in inches.
     */
    private double intermediateCasingOD = 13.375;

    /**
     * Intermediate casing depth in meters MD.
     */
    private double intermediateCasingDepth = 2500.0;

    /**
     * Production casing OD in inches.
     */
    private double productionCasingOD = 9.625;

    /**
     * Production casing depth in meters MD.
     */
    private double productionCasingDepth = 3800.0;

    /**
     * Production liner OD in inches (0 = no liner).
     */
    private double productionLinerOD = 7.0;

    /**
     * Production liner depth in meters MD (0 = no liner).
     */
    private double productionLinerDepth = 0.0;

    // ============ Tubing ============
    /**
     * Tubing OD in inches.
     */
    private double tubingOD = 5.5;

    /**
     * Tubing weight in lb/ft.
     */
    private double tubingWeight = 23.0;

    /**
     * Tubing grade per API 5CT.
     */
    private String tubingGrade = "L80";

    // ============ Drilling ============
    /**
     * Estimated drilling duration in days.
     */
    private double drillingDays = 55.0;

    /**
     * Estimated completion duration in days.
     */
    private double completionDays = 20.0;

    /**
     * Rig day rate in USD.
     */
    private double rigDayRate = 350000.0;

    // ============ Well Barriers ============
    /**
     * Whether well has DHSV (downhole safety valve / SSSV).
     */
    private boolean hasDHSV = true;

    /**
     * Number of well barrier elements in primary barrier.
     */
    private int primaryBarrierElements = 4;

    /**
     * Number of well barrier elements in secondary barrier.
     */
    private int secondaryBarrierElements = 3;

    // ============ Design Conditions ============
    /**
     * Maximum expected wellhead pressure in bara.
     */
    private double maxWellheadPressure = 345.0;

    /**
     * Maximum expected bottomhole temperature in Celsius.
     */
    private double maxBottomholeTemperature = 120.0;

    /**
     * Reservoir pressure in bara.
     */
    private double reservoirPressure = 400.0;

    /**
     * Reservoir temperature in Celsius.
     */
    private double reservoirTemperature = 100.0;

    /**
     * Internal pipeline for tubing flow model.
     */
    AdiabaticTwoPhasePipe pipeline;

    /**
     * Mechanical design instance.
     */
    private WellMechanicalDesign mechanicalDesign;

    /**
     * Constructor for SubseaWell.
     *
     * @param name Name of well
     * @param instream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public SubseaWell(String name, StreamInterface instream) {
        super(name);
        setInletStream(instream);
        pipeline = new AdiabaticTwoPhasePipe("pipeline", instream);
    }

    public AdiabaticTwoPhasePipe getPipeline() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============ Getters and Setters ============
    public WellType getWellType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellType(WellType wellType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CompletionType getCompletionType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompletionType(CompletionType completionType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RigType getRigType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRigType(RigType rigType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WellLocationType getWellLocationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellLocationType(WellLocationType wellLocationType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMeasuredDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMeasuredDepth(double measuredDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTrueVerticalDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTrueVerticalDepth(double trueVerticalDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterDepth(double waterDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKickOffPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKickOffPoint(double kickOffPoint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxInclination() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxInclination(double maxInclination) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConductorOD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConductorOD(double conductorOD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConductorDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConductorDepth(double conductorDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSurfaceCasingOD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurfaceCasingOD(double surfaceCasingOD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSurfaceCasingDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSurfaceCasingDepth(double surfaceCasingDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntermediateCasingOD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIntermediateCasingOD(double intermediateCasingOD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIntermediateCasingDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIntermediateCasingDepth(double intermediateCasingDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductionCasingOD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductionCasingOD(double productionCasingOD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductionCasingDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductionCasingDepth(double productionCasingDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductionLinerOD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductionLinerOD(double productionLinerOD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductionLinerDepth() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductionLinerDepth(double productionLinerDepth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTubingOD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubingOD(double tubingOD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubingDiameter(double diameterM) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTubingWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubingWeight(double tubingWeight) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTubingGrade() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTubingGrade(String tubingGrade) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDrillingDays() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDrillingDays(double drillingDays) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompletionDays() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCompletionDays(double completionDays) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRigDayRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRigDayRate(double rigDayRate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDHSV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHasDHSV(boolean hasDHSV) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getPrimaryBarrierElements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPrimaryBarrierElements(int count) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSecondaryBarrierElements() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSecondaryBarrierElements(int count) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxWellheadPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxWellheadPressure(double maxWellheadPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxBottomholeTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxBottomholeTemperature(double maxBottomholeTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirPressure(double reservoirPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReservoirTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirTemperature(double reservoirTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProducer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInjector() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfCasingStrings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
