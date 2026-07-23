/*
 * ProcessModuleBaseClass.java
 *
 * Created on 1. november 2006, 22:07
 */
package neqsim.process.processmodel;

import java.util.UUID;
import neqsim.process.SimulationBaseClass;
import neqsim.process.controllerdevice.ControllerDeviceInterface;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.mechanicaldesign.MechanicalDesign;
import neqsim.process.util.report.Report;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Abstract ProcessModuleBaseClass class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public abstract class ProcessModuleBaseClass extends SimulationBaseClass implements ModuleInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected String preferedThermodynamicModel = "";

    protected boolean isInitializedModule = false;

    protected boolean isInitializedStreams = false;

    private boolean isCalcDesign = false;

    private neqsim.process.processmodel.ProcessSystem operations = new neqsim.process.processmodel.ProcessSystem();

    /**
     * Constructor for ProcessModuleBaseClass.
     *
     * @param name a {@link java.lang.String} object
     */
    public ProcessModuleBaseClass(String name) {
        super(name);
    }

    @Override
    public String getPreferedThermodynamicModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPreferedThermodynamicModel(String preferedThermodynamicModel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setRegulatorOutSignal(double signal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setController(ControllerDeviceInterface controller) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ControllerDeviceInterface getController() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * calcDesign.
     */
    public abstract void calcDesign();

    /**
     * setDesign.
     */
    public abstract void setDesign();

    @Override
    public String[][] reportResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isCalcDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setIsCalcDesign(boolean isCalcDesign) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public neqsim.process.processmodel.ProcessSystem getOperations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // TODO: Check if all the equipment is solved correctly
    @Override
    public boolean solved() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getSpecification() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSpecification(String specificationName, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSpecification(String specification) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Object getUnit(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setProperty(String propertyName, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProperty(String propertyName, double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPressure(double pressure) {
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
    public double getExergyDestruction(String unit, double surroundingTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runConditionAnalysis(ProcessEquipmentInterface refExchanger) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getConditionAnalysisMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getReport_json() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run_step(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTemperature(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int disableAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int enableAllConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
