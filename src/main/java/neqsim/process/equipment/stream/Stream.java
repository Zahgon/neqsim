/*
 * Stream.java
 *
 * Created on 12. mars 2001, 13:11
 */
package neqsim.process.equipment.stream;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.measurementdevice.HydrocarbonDewPointAnalyser;
import neqsim.process.util.monitor.StreamResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.standards.gasquality.Standard_ISO6976;
import neqsim.standards.oilquality.Standard_ASTM_D6377;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.exception.InvalidInputException;

/**
 * Stream class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Stream extends ProcessEquipmentBaseClass implements StreamInterface, Cloneable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Stream.class);

    protected SystemInterface thermoSystem;

    // todo: is streamNumber ever anything besides 0 and 1? consider removing along
    // with
    // numberOfStreams?
    protected int streamNumber = 0;

    /**
     * Constant <code>numberOfStreams=0</code>.
     */
    protected static int numberOfStreams = 0;

    private double gasQuality = 0.5;

    protected StreamInterface stream = null;

    // Results from previous run
    protected double lastTemperature = 0.0;

    protected double lastPressure = 0.0;

    protected double lastFlowRate = 0.0;

    protected double[] lastComposition = null;

    /**
     * Cached specification for skip-if-unchanged check in {@link #run(UUID)}.
     */
    protected String lastSpecification = null;

    /**
     * Constructor for Stream.
     *
     * @param name name of stream
     */
    public Stream(String name) {
        super(name);
    }

    /**
     * Constructor for Stream.
     *
     * <p>
     * NB! This construct uses the input stream object internally, i.e., it is not cloned. Use
     * <code>streamObject.clone(newName)</code> rather than <code>new Stream(newName,streamObject)</code>
     * </p>
     *
     * @param name name of stream
     * @param stream Stream to use as internal Stream.
     */
    public Stream(String name, StreamInterface stream) {
        this(name);
        this.setStream(stream);
        numberOfStreams++;
        streamNumber = numberOfStreams;
    }

    /**
     * Constructor for Stream.
     *
     * <p>
     * NB! This construct uses the input thermoSystem object internally, i.e., it is not cloned.
     * </p>
     *
     * @param name name of stream
     * @param thermoSystem System to use as internal System.
     */
    public Stream(String name, SystemInterface thermoSystem) {
        super(name);
        this.thermoSystem = thermoSystem;
        numberOfStreams++;
        streamNumber = numberOfStreams;
    }

    public double getGasQuality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasQuality(double gasQuality) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHydrateEquilibriumTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolidFormationTemperature(String solidName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Stream clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Stream clone(String name) {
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
    public double getMolarRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermoSystem(SystemInterface thermoSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFluid(SystemInterface fluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermoSystemFromPhase(SystemInterface thermoSystem, String phaseTypeName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setEmptyThermoSystem(SystemInterface thermoSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFlowRate(double flowrate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTPflash() {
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
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runController(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void flashStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void phaseEnvelope() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double CCB(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double CCT(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double TVP(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTVP(double referenceTemperature, String unit, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRVP(double referenceTemperature, String unit, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRVP(double referenceTemperature, String unit, String returnUnit, String rvpMethod) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] reportResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object getProperty(String propertyName, String unit, String phase, String component) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double GCV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHydrocarbonDewPoint(String temperatureUnit, double refpressure, String refPressureUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGCV(String unit, double refTVolume, double refTCombustion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWI(String unit, double refTVolume, double refTCombustion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Standard_ISO6976 getISO6976(String unit, double refTVolume, double refTCombustion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double LCV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<String[]> getReport() {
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
}
