package neqsim.process.equipment.adsorber;

import java.util.UUID;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.adsorber.AdsorberMechanicalDesign;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * SimpleAdsorber class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SimpleAdsorber extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    boolean setTemperature = false;

    StreamInterface[] outStream = new Stream[2];

    StreamInterface[] inStream = new Stream[2];

    SystemInterface system;

    protected double temperatureOut = 0;

    protected double dT = 0.0;

    private int numberOfStages = 5;

    private double numberOfTheoreticalStages = 3.0;

    double absorptionEfficiency = 0.5;

    private double HTU = 0.85;

    private double NTU = 2.0;

    private double stageEfficiency = 0.25;

    /**
     * Constructor for SimpleAdsorber.
     *
     * @param name name of the unit operation
     */
    public SimpleAdsorber(String name) {
        super(name);
    }

    /**
     * Constructor for SimpleAdsorber.
     *
     * @param name name of the unit operation
     * @param inStream1 a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public SimpleAdsorber(String name, StreamInterface inStream1) {
        this(name);
        this.inStream[0] = inStream1;
        this.inStream[1] = inStream1;
        outStream[0] = inStream1.clone();
        outStream[1] = inStream1.clone();
        setName(name);
        SystemInterface systemOut1 = inStream1.getThermoSystem().clone();
        outStream[0].setThermoSystem(systemOut1);
        double molCO2 = inStream1.getThermoSystem().getPhase(0).getComponent("CO2").getNumberOfmoles();
        System.out.println("mol CO2 " + molCO2);
        SystemInterface systemOut0 = inStream1.getThermoSystem().clone();
        systemOut0.init(0);
        systemOut0.addComponent("MDEA", molCO2 * absorptionEfficiency);
        systemOut0.addComponent("water", molCO2 * absorptionEfficiency * 10.0);
        systemOut0.chemicalReactionInit();
        systemOut0.createDatabase(true);
        systemOut0.setMixingRule(4);
        outStream[1].setThermoSystem(systemOut0);
        outStream[1].run();
    }

    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setdT(double dT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getOutletStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Getter for the field <code>outStream</code>.
     *
     * @param i a int
     * @return a {@link neqsim.process.equipment.stream.StreamInterface} object
     * @deprecated use {@link #getOutletStream(int)} instead
     */
    @Deprecated
    public StreamInterface getOutStream(int i) {
        return getOutletStream(i);
    }

    public StreamInterface getInStream(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * setOutTemperature.
     *
     * @param temperature outlet temperature in Kelvin
     * @deprecated use {@link #setOutletTemperature(double)} instead
     */
    @Deprecated
    public void setOutTemperature(double temperature) {
        setOutletTemperature(temperature);
    }

    public double getOutletTemperature(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get temperature of outstream i.
     *
     * @param i a int
     * @return outlet temperature in Kelvin
     * @deprecated use {@link #getOutletTemperature(int)} instead
     */
    @Deprecated
    public double getOutTemperature(int i) {
        return getOutletTemperature(i);
    }

    public double getInTemperature(int i) {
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

    public void setAproachToEquilibrium(double eff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNumberOfTheoreticalStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfTheoreticalStages(double numberOfTheoreticalStages) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfStages() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfStages(int numberOfStages) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStageEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStageEfficiency(double stageEfficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHTU() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHTU(double HTU) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNTU() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNTU(double NTU) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMassBalance(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AdsorberMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
