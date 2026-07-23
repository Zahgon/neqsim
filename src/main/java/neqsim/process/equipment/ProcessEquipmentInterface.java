package neqsim.process.equipment;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import neqsim.process.ProcessElementInterface;
import neqsim.process.SimulationInterface;
import neqsim.process.controllerdevice.ControllerDeviceInterface;
import neqsim.process.electricaldesign.ElectricalDesign;
import neqsim.process.equipment.capacity.CapacityConstraint;
import neqsim.process.equipment.iec81346.ReferenceDesignation;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.instrumentdesign.InstrumentDesign;
import neqsim.process.mechanicaldesign.DesignConditions;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;

/**
 * ProcessEquipmentInterface interface.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public interface ProcessEquipmentInterface extends ProcessElementInterface, SimulationInterface {

    /**
     * reportResults.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[][] reportResults();

    default void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get a <code>mechanicalDesign</code> for the equipment.
     *
     * @return a {@link neqsim.process.mechanicaldesign.MechanicalDesign} object
     */
    public MechanicalDesign getMechanicalDesign();

    default neqsim.process.mechanicaldesign.DesignConditions getDesignConditions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default void setDesignConditions(DesignConditions designConditions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default void initElectricalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default ElectricalDesign getElectricalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default void initInstrumentDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default InstrumentDesign getInstrumentDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean needRecalculation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * getSpecification.
     *
     * @return a {@link java.lang.String} object
     */
    public String getSpecification();

    /**
     * setSpecification.
     *
     * @param specification a {@link java.lang.String} object
     */
    public void setSpecification(String specification);

    /**
     * displayResult.
     */
    public void displayResult();

    /**
     * setRegulatorOutSignal.
     *
     * @param signal a double
     */
    public void setRegulatorOutSignal(double signal);

    /**
     * setController.
     *
     * @param controller a {@link neqsim.process.controllerdevice.ControllerDeviceInterface} object
     */
    public void setController(ControllerDeviceInterface controller);

    /**
     * getController.
     *
     * @return a {@link neqsim.process.controllerdevice.ControllerDeviceInterface} object
     */
    public ControllerDeviceInterface getController();

    public default void addController(String tag, ControllerDeviceInterface controller) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default ControllerDeviceInterface getController(String tag) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default Collection<ControllerDeviceInterface> getControllers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default SystemInterface getFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * getThermoSystem.
     *
     * @return a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SystemInterface getThermoSystem();

    /**
     * getMassBalance in kg/sec.
     *
     * @return The mass balance of the process equipment in kg/sec.
     */
    public double getMassBalance();

    /**
     * Getter for the field <code>pressure</code>.
     *
     * @return Pressure in bara
     */
    public double getPressure();

    /**
     * Getter for the field <code>pressure</code> converted to specified unit.
     *
     * @param unit a {@link java.lang.String} object
     * @return a double
     */
    public double getPressure(String unit);

    /**
     * Getter for the field <code>temperature</code> converted to specified unit.
     *
     * @param unit a {@link java.lang.String} object
     * @return a double
     */
    public double getTemperature(String unit);

    /**
     * Getter for the field <code>temperature</code>.
     *
     * @return a double
     */
    public double getTemperature();

    /**
     * Setter for the field <code>pressure</code>.
     *
     * @param pressure a double
     */
    public void setPressure(double pressure);

    /**
     * Setter for the field <code>temperature</code>.
     *
     * @param temperature Temperature in Kelvin
     */
    public void setTemperature(double temperature);

    /**
     * runConditionAnalysis.
     *
     * @param refExchanger a {@link neqsim.process.equipment.ProcessEquipmentInterface} object
     */
    public void runConditionAnalysis(ProcessEquipmentInterface refExchanger);

    /**
     * getConditionAnalysisMessage.
     *
     * @return a {@link java.lang.String} object
     */
    public String getConditionAnalysisMessage();

    /**
     * Get exergy change production of the process equipment.
     *
     * @param unit Supported units are J and kJ
     * @param surroundingTemperature The surrounding temperature in Kelvin
     * @return change in exergy in specified unit
     */
    public double getExergyChange(String unit, double surroundingTemperature);

    /**
     * getResultTable.
     *
     * @return an array of {@link java.lang.String} objects
     */
    public String[][] getResultTable();

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o);

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode();

    /**
     * Serializes the Process Equipment along with its state to a JSON string.
     *
     * @return json string.
     */
    public String toJson();

    public default String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getReport_json();

    public default double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getExergyChange(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getExergyDestruction(String unit, double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getExergyDestruction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getCapacityDuty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getCapacityMax() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getRestCapacity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default neqsim.util.validation.ValidationResult validateSetup() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isSimulationValid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default List<String> getSimulationValidationErrors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isWithinOperatingEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default String getOperatingEnvelopeViolation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================
    // Unified outlet property access
    // ============================================================
    public default double getOutletTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getOutletPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getOutletFlowRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================
    // Equipment state as Map (for Python/JSON integration)
    // ============================================================
    public default Map<String, Map<String, Object>> getEquipmentState(String temperatureUnit, String pressureUnit, String flowUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static Map<String, Object> createStateEntry(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================
    // IEC 81346 Reference Designation Support
    // ============================================================
    public default ReferenceDesignation getReferenceDesignation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setReferenceDesignation(ReferenceDesignation referenceDesignation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default String getReferenceDesignationString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================
    // Capacity Constraint Support (universal for all equipment)
    // ============================================================
    public default Map<String, CapacityConstraint> getCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void addCapacityConstraint(CapacityConstraint constraint) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default int applyMechanicalDesignCapacityConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default CapacityConstraint getBottleneckConstraint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isCapacityExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isHardLimitExceeded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getMaxUtilization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getMaxUtilizationPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getAvailableMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getAvailableMarginPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isNearCapacityLimit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default Map<String, Double> getUtilizationSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void isActive(boolean active) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isLockedInactive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setLockedInactive(boolean lockedInactive) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getMinimumFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setMinimumFlow(double minimumFlow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
