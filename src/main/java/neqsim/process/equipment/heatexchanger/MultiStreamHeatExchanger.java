/*
 * MultiStreamHeatExchanger.java
 *
 * Created on [Date]
 */
package neqsim.process.equipment.heatexchanger;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.conditionmonitor.ConditionMonitorSpecifications;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.util.monitor.MultiStreamHeatExchangerResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * MultiStreamHeatExchanger class.
 *
 * <p>
 * Extends the Heater class to support multiple input and output streams, enabling the simulation of complex heat
 * exchange processes such as those found in LNG heat exchangers.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class MultiStreamHeatExchanger extends Heater implements MultiStreamHeatExchangerInterface {

    private static final long serialVersionUID = 1001;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MultiStreamHeatExchanger.class);

    private boolean setTemperature = false;

    private List<StreamInterface> outStreams = new ArrayList<>();

    private List<StreamInterface> inStreams = new ArrayList<>();

    private SystemInterface system;

    private double NTU;

    protected double temperatureOut = 0;

    protected double dT = 0.0;

    private double temperatureApproach = 0.0;

    private boolean UAvalueIsSet = false;

    // Overall heat transfer coefficient times area
    private double UAvalue = 500.0;

    private double duty = 0.0;

    private double hotColdDutyBalance = 1.0;

    private boolean firstTime = true;

    // Default guess in K
    private double guessOutTemperature = 273.15 + 130.0;

    private String guessOutTemperatureUnit = "K";

    private int outStreamSpecificationNumber = 0;

    private double thermalEffectiveness = 0.0;

    // Default arrangement
    private String flowArrangement = "counterflow";

    private boolean useDeltaT = false;

    private double deltaT = 1.0;

    int MAX_ITERATIONS = 100;

    int iterations = 0;

    /**
     * Constructor for MultiStreamHeatExchanger.
     *
     * @param name Name of the heat exchanger
     */
    public MultiStreamHeatExchanger(String name) {
        super(name);
    }

    /**
     * Constructor for MultiStreamHeatExchanger with initial input streams.
     *
     * @param name Name of the heat exchanger
     * @param inStreams Initial list of input streams
     */
    public MultiStreamHeatExchanger(String name, List<StreamInterface> inStreams) {
        this(name);
        this.inStreams.addAll(inStreams);
        // Initialize outStreams as clones of inStreams
        for (StreamInterface inStream : inStreams) {
            StreamInterface outStream = inStream.clone();
            outStream.setName(name + "_Sout" + (outStreams.size() + 1));
            this.outStreams.add(outStream);
        }
        setName(name);
    }

    @Override
    public void addInStream(StreamInterface inStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // HERMANN - The stream type needs to be added - hot or cold
    // HERMANN - The stream outlet temp nesds to be added of defined
    // public void addInStream(StreamInterface inStream, String type, int outletTempertures) {
    // super(name);
    // this.hasReboiler = hasReboiler;
    // this.hasCondenser = hasCondenser;
    // distoperations = new neqsim.process.processmodel.ProcessSystem();
    // this.numberOfTrays = numberOfTraysLocal;
    @Override
    public void setFeedStream(int index, StreamInterface inStream) {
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
    public StreamInterface getInStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     *
     * @deprecated use {@link #setOutletTemperature(double)} instead
     */
    @Override
    @Deprecated
    public void setOutTemperature(double temperature) {
        setOutletTemperature(temperature);
    }

    @Override
    public double getOutTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInTemperature(int i) {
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

    @Override
    public double getUAvalue() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setUAvalue(double UAvalue) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGuessOutTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setGuessOutTemperature(double guessOutTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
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

    @Override
    public void runConditionAnalysis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getThermalEffectiveness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermalEffectiveness(double thermalEffectiveness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getFlowArrangement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setFlowArrangement(String flowArrangement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcThermalEffectiveness(double NTU, double Cr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHotColdDutyBalance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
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

    @Override
    public void setUseDeltaT(boolean useDeltaT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDeltaT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDeltaT(double deltaT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runSpecifiedStream(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureApproach() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureApproach(double temperatureApproach) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int numerOfFeedStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDuty(int streamNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
